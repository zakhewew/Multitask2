package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

/**
 * Mini-jeu de saut : le joueur contrôle un demi-cercle posé sur un sol qui
 * défile horizontalement et doit sauter par-dessus des trous pour ne pas
 * tomber.
 *
 * <p>
 * Une touche configurable déclenche le saut lorsque le joueur repose sur le
 * sol. La vitesse de défilement et la fréquence d'apparition des trous
 * augmentent avec la difficulté. La partie se termine dès que le joueur
 * tombe dans un trou et sort par le bas de l'aire de jeu.
 * </p>
 */
public final class Jump implements Game {

  /** Largeur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 200;
  /** Hauteur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double HEIGHT = 100;
  /** Ordonnée de la surface du sol dans les coordonnées du modèle. */
  public static final double GROUND_Y = 70;
  /** Abscisse fixe du centre de la base du joueur dans les coordonnées du modèle. */
  public static final double PLAYER_X = 20;
  /** Rayon du demi-cercle représentant le joueur, en unités du modèle. */
  public static final double PLAYER_RADIUS = 5;

  /** Largeur minimale d'un trou dans le sol, en unités du modèle. */
  private static final double MIN_HOLE_WIDTH = 12;
  /** Largeur maximale d'un trou dans le sol, en unités du modèle. */
  private static final double MAX_HOLE_WIDTH = 28;
  /** Distance horizontale minimale séparant deux trous consécutifs. */
  private static final double MIN_HOLE_DISTANCE = 35;

  /** Vitesse de défilement initiale du sol, en unités par seconde. */
  private static final double BASE_OBSTACLE_SPEED = WIDTH / 4;
  /** Vitesse de défilement maximale du sol, en unités par seconde. */
  private static final double MAX_OBSTACLE_SPEED = 110;
  /** Intervalle initial entre deux apparitions de trous, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 2.8;
  /** Intervalle minimal entre deux apparitions de trous, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 1.0;

  /** Impulsion verticale initiale appliquée lors d'un saut, en unités par seconde. */
  private static final double JUMP_SPEED = 160;
  /** Accélération gravitationnelle appliquée au joueur en l'air, en unités par seconde carrée. */
  private static final double GRAVITY = 320;

  /** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;

  /**
   * Trou dans le sol se déplaçant horizontalement de droite à gauche.
   *
   * @param x     abscisse du bord gauche du trou dans les coordonnées du modèle
   * @param width largeur du trou, en unités du modèle
   */
  public record Hole(double x, double width) {

    /**
     * Valide les attributs du trou.
     *
     * @throws IllegalArgumentException si {@code x} ou {@code width} n'est pas
     *                                  fini ou sort des bornes autorisées
     */
    public Hole {
      if (!Double.isFinite(x) || !Double.isFinite(width)) {
        throw new IllegalArgumentException("Hole attributes must be finite.");
      }
      if (x < -2 * MAX_HOLE_WIDTH || x > WIDTH || width < MIN_HOLE_WIDTH || width > MAX_HOLE_WIDTH) {
        throw new IllegalArgumentException("Illegal hole attributes.");
      }
    }

    /**
     * Retourne un nouveau trou décalé vers la gauche de la distance donnée.
     *
     * @param dx distance horizontale parcourue vers la gauche, en unités du modèle
     * @return nouveau trou mis à jour à sa nouvelle abscisse
     */
    private Hole moveLeft(double dx) {
      return new Hole(x - dx, width);
    }
  }

  /**
   * Touche contrôlant le saut du joueur.
   *
   * @param jump touche permettant de faire sauter le joueur
   */
  public record Keys(Key jump) {

    /**
     * Valide la touche associée au mini-jeu.
     *
     * @throws NullPointerException si {@code jump} est {@code null}
     */
    public Keys {
      Objects.requireNonNull(jump);
    }
  }

  /** Touche configurée pour déclencher le saut du joueur. */
  private final Keys keys;
  /** Ordonnée courante de la base plate du demi-cercle représentant le joueur. */
  private double playerY;
  /** Vitesse verticale courante du joueur, en unités par seconde. */
  private double vy;
  /** Trous actuellement présents sur le sol. */
  private final List<Hole> holes;
  /** Temps restant avant la prochaine tentative d'apparition d'un trou, en secondes. */
  private double spawnTimer;
  /** Générateur utilisé pour choisir aléatoirement la largeur et l'espacement des trous. */
  private final Random random;

  /**
   * Crée le mini-jeu avec le joueur posé sur le sol et initialise le délai avant
   * l'apparition du premier trou.
   *
   * @param keys touche configurée pour faire sauter le joueur
   * @throws NullPointerException si {@code keys} est {@code null}
   */
  public Jump(Keys keys) {
    this.keys = Objects.requireNonNull(keys);
    holes = new ArrayList<>();
    playerY = GROUND_Y;
    vy = 0;
    spawnTimer = 1;
    random = new Random();
    super();
  }

  /**
   * Traite le déclenchement du saut, met à jour la chute du joueur, fait
   * apparaître et défiler les trous, puis vérifie si le joueur est tombé hors
   * de l'aire de jeu.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté du mini-jeu
   * @return {@code true} tant que le joueur n'est pas tombé sous le bord
   *         inférieur de l'aire de jeu, {@code false} sinon
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(input);
    movePlayer(dt);
    spawnHoles(dt, difficulty);
    moveHoles(dt, difficulty);
    return checkBorder();
  }

  /**
   * Déclenche une impulsion verticale vers le haut lors d'un nouvel appui sur
   * la touche de saut, uniquement si le joueur repose sur une portion solide du
   * sol.
   *
   * @param input état des entrées clavier
   */
  private void readInput(Input input) {
    if (input.isKeyJustPressed(keys.jump) && playerY == GROUND_Y && !isOverHole()) {
      vy = -JUMP_SPEED;
    }
  }

  /**
   * Applique la gravité à la vitesse verticale du joueur, met à jour son
   * ordonnée et le recale sur {@link #GROUND_Y} s'il atterrit sur du sol
   * solide.
   *
   * @param dt durée du pas de simulation, en secondes
   */
  private void movePlayer(double dt) {
    var prevY = playerY;
    vy += GRAVITY * dt;
    playerY += vy * dt;
    if (prevY <= GROUND_Y && playerY >= GROUND_Y && !isOverHole()) {
      playerY = GROUND_Y;
      vy = 0;
    }
  }

  /**
   * Indique si l'abscisse centrale du joueur se situe au-dessus d'un trou.
   *
   * @return {@code true} si {@link #PLAYER_X} appartient à l'intervalle
   *         horizontal d'au moins un trou, {@code false} sinon
   */
  private boolean isOverHole() {
    return holes.stream().anyMatch(h -> h.x <= PLAYER_X && PLAYER_X <= h.x + h.width);
  }

  /**
   * Diminue le délai d'attente et fait apparaître un nouveau trou sur le bord
   * droit lorsque le compte à rebours expire et qu'une distance minimale
   * {@link #MIN_HOLE_DISTANCE} sépare le dernier trou du bord droit.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté du mini-jeu
   */
  private void spawnHoles(double dt, double difficulty) {
    var spawnInterval = Game.interpolate(BASE_SPAWN_INTERVAL, MIN_SPAWN_INTERVAL, difficulty, MAX_DIFFICULTY);
    spawnTimer -= dt;
    if (spawnTimer < 0) {
      var canSpawn = holes.isEmpty() || WIDTH - (holes.getLast().x() + holes.getLast().width()) >= MIN_HOLE_DISTANCE;
      if (canSpawn) {
        holes.add(new Hole(WIDTH, random.nextDouble(MIN_HOLE_WIDTH, MAX_HOLE_WIDTH)));
        spawnTimer = spawnInterval * random.nextDouble(0.75, 1.25);
      }
    }
  }

  /**
   * Déplace tous les trous actifs vers la gauche à une vitesse interpolée entre
   * {@link #BASE_OBSTACLE_SPEED} et {@link #MAX_OBSTACLE_SPEED} selon la
   * difficulté.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté du mini-jeu
   */
  private void moveHoles(double dt, double difficulty) {
    var speed = Game.interpolate(BASE_OBSTACLE_SPEED, MAX_OBSTACLE_SPEED, difficulty, MAX_DIFFICULTY);
    holes.replaceAll(h -> h.moveLeft(dt * speed));
  }

  /**
   * Retire les trous complètement sortis par le bord gauche et vérifie que le
   * joueur n'a pas chuté sous le bas de l'aire de jeu.
   *
   * @return {@code true} si le sommet du joueur est encore au-dessus de
   *         {@link #HEIGHT}, {@code false} s'il est tombé hors de l'écran
   */
  private boolean checkBorder() {
    holes.removeIf(h -> h.x() + h.width() <= 0);
    return playerY - PLAYER_RADIUS < HEIGHT;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Set<Key> keysUsed() {
    return Set.of(keys.jump);
  }

  /**
   * Retourne l'ordonnée courante de la base plate du joueur.
   *
   * @return position verticale de la base du demi-cercle dans les coordonnées du
   *         modèle
   */
  public double playerY() {
    return playerY;
  }

  /**
   * Retourne les trous actuellement présents sur le sol.
   *
   * <p>
   * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
   * modifications effectuées lors des mises à jour suivantes du jeu.
   * </p>
   *
   * @return vue non modifiable de la liste des trous actifs
   */
  public List<Hole> holes() {
    return Collections.unmodifiableList(holes);
  }
}