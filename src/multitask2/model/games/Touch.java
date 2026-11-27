package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

/**
 * Mini-jeu de déplacement : le joueur dirige un cercle dans une zone carrée
 * pour toucher des cibles munies d'un compte à rebours avant qu'elles
 * n'expirent.
 *
 * <p>
 * Quatre touches configurables (haut, bas, gauche et droite) contrôlent le
 * déplacement du joueur. La cadence d'apparition des cibles augmente et leur
 * durée initiale diminue avec la difficulté. Si un compte à rebours atteint
 * zéro avant d'être touché, la partie se termine.
 * </p>
 */
public final class Touch implements Game {
	
	/** Rayon d'une cible à compte à rebours, en unités du modèle. */
  public static final double COUNTDOWN_RADIUS = 10;
  /** Rayon du cercle représentant le joueur, en unités du modèle. */
  public static final double PLAYER_RADIUS = 3;
  /** Vitesse de déplacement du joueur, en unités par seconde. */
  private static final double PLAYER_SPEED = 55;
  /** Intervalle initial entre deux apparitions de cibles, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 3.0;
  /** Intervalle minimal entre deux apparitions de cibles, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 1.5;
  /** Durée initiale d'un compte à rebours à difficulté nulle, en secondes. */
  private static final int BASE_DURATION_COUNTDOWN = 10;
  /** Durée minimale d'un compte à rebours à difficulté maximale, en secondes. */
  private static final int MIN_DURATION_COUNTDOWN = 6;
  /** Largeur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 200;
  /** Hauteur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double HEIGHT = 100;
	
	/** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;
  
  /**
   * Position en deux dimensions dans les coordonnées du modèle.
   *
   * @param x abscisse du point, finie et comprise dans {@code [0, WIDTH]}
   * @param y ordonnée du point, finie et comprise dans {@code [0, HEIGHT]}
   */
  public record Point(double x, double y) {

    /**
     * Valide les coordonnées du point.
     *
     * @throws IllegalArgumentException si {@code x} ou {@code y} n'est pas fini
     *                                  ou sort des limites de l'aire de jeu
     */
    public Point {
  		if (x < 0 || y < 0 || x > WIDTH || y > HEIGHT || !Double.isFinite(x) || !Double.isFinite(y)) {
  			throw new IllegalArgumentException("Illegal coordinates.");
  		}
  		
  	}  	
  }
  
  /**
   * Cible circulaire associée à un compte à rebours décroissant.
   *
   * @param center position du centre de la cible dans le modèle
   * @param time   temps restant avant expiration, en secondes
   */
  public record Countdown(Point center, double time) {

    /**
     * Valide les attributs de la cible.
     *
     * @throws NullPointerException     si {@code center} est {@code null}
     * @throws IllegalArgumentException si {@code time} n'est pas fini ou est
     *                                  strictement négatif
     */
    public Countdown {
  		Objects.requireNonNull(center);
  		if (!Double.isFinite(time) || time < 0) {
  			throw new IllegalArgumentException("Time has to be positive.");
  		}
  	}
  	
    /**
     * Indique si le joueur, placé à la position donnée, touche cette cible.
     *
     * @param position position courante du centre du joueur
     * @return {@code true} si les cercles du joueur et de la cible se touchent
     *         ou se chevauchent, {@code false} sinon
     */
    private boolean isInCountdown(Point position) {
  		return Math.hypot(position.x - center.x, position.y - center.y) <= COUNTDOWN_RADIUS + PLAYER_RADIUS;
  	}
  }
  
  /**
   * Touches contrôlant le déplacement du joueur dans les quatre directions.
   *
   * @param up    touche permettant de se déplacer vers le haut
   * @param down  touche permettant de se déplacer vers le bas
   * @param left  touche permettant de se déplacer vers la gauche
   * @param right touche permettant de se déplacer vers la droite
   */
  public record Keys(Key up, Key down, Key left, Key right) {

    /**
     * Valide les touches associées au mini-jeu.
     *
     * @throws NullPointerException     si l'une des touches est {@code null}
     * @throws IllegalArgumentException si au moins deux touches sont identiques
     */
    public Keys {
  		Objects.requireNonNull(up);
  		Objects.requireNonNull(down);
  		Objects.requireNonNull(left);
  		Objects.requireNonNull(right);
  		
  		if (EnumSet.of(up, down, left, right).size() != 4) {
  			throw new IllegalArgumentException("Touch's controls must be different.");
  		}
  	}
  }
  
  /** Touches configurées pour contrôler le déplacement du joueur. */
  private final Keys keys;
  
  /** Position courante du joueur dans l'aire de jeu. */
  private Point position;
  
  /** Comptes à rebours présents dans l'aire de jeu. */
  private final List<Countdown> countdowns;
  
  /** Temps restant avant la prochaine apparition d'un compte à rebours, en secondes. */
  private double spawnTimer;
  /**
   * Générateur utilisé pour choisir aléatoirement les coordonnées des comptes à rebours
   */
  private final Random random;
  
  /**
   * Crée le mini-jeu avec le joueur au centre de la zone et initialise le
   * délai avant la première apparition de cible.
   *
   * @param keys touches configurées pour déplacer le joueur
   * @throws NullPointerException si {@code keys} est {@code null}
   */
  public Touch(Keys keys) {
  	Objects.requireNonNull(keys);
  	this.keys = keys;
  	
  	position = new Point(WIDTH / 2, HEIGHT / 2);
  	countdowns = new ArrayList<>();
  	spawnTimer = 1.5;
  	random = new Random();
  	super();
  }
  
  /**
   * Déplace le joueur selon les touches maintenues, met à jour leurs comptes à rebours,
   * fait apparaître de nouvelles cibles, puis vérifie les collisions et expirations.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté global
   * @return {@code true} si aucun compte à rebours n'a expiré, {@code false}
   *         sinon
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(dt, input);
    countdowns.replaceAll(c -> new Countdown(c.center(), Math.max(0, c.time - dt)));
    spawnCountdown(dt, difficulty);
  
    return checkCountdowns();
  }
  
  /**
   * Déplace le joueur selon les touches directionnelles maintenues, avec une
   * vitesse constante y compris en diagonale, tout en le maintenant entièrement
   * à l'intérieur de l'aire de jeu.
   *
   * @param dt    durée du pas de simulation, en secondes
   * @param input état des entrées clavier
   */
  private void readInput(double dt, Input input) {
  	var dirX = (input.isKeyDown(keys.right) ? 1 : 0) + (input.isKeyDown(keys.left) ? -1 : 0);
    var dirY = (input.isKeyDown(keys.up) ? -1 : 0) + (input.isKeyDown(keys.down) ? 1 : 0);
    if (dirX != 0 || dirY != 0) {
      var norm = Math.hypot(dirX, dirY);
      var positionX = Math.clamp(position.x + (dirX / norm) * PLAYER_SPEED * dt, PLAYER_RADIUS, WIDTH - PLAYER_RADIUS);
      var positionY = Math.clamp(position.y + (dirY / norm) * PLAYER_SPEED * dt, PLAYER_RADIUS, HEIGHT - PLAYER_RADIUS);
      position = new Point(positionX, positionY);
    }
  }
  
  /**
   * Diminue le délai d'attente et fait apparaître une nouvelle cible à une
   * position aléatoire dans l'aire de jeu lorsque ce délai devient strictement
   * négatif. L'intervalle d'apparition et la durée initiale du compte à rebours
   * diminuent linéairement avec la difficulté jusqu'à {@link #MAX_DIFFICULTY}.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté global
   */
  private void spawnCountdown(double dt, double difficulty) {
    var spawnInterval = Game.interpolate(BASE_SPAWN_INTERVAL, MIN_SPAWN_INTERVAL, difficulty, MAX_DIFFICULTY);
    spawnTimer -= dt;
    if (spawnTimer < 0) {
    	var time = Game.interpolate(BASE_DURATION_COUNTDOWN, MIN_DURATION_COUNTDOWN, difficulty, MAX_DIFFICULTY);
    	var x = random.nextDouble(COUNTDOWN_RADIUS, WIDTH - COUNTDOWN_RADIUS);
    	var y = random.nextDouble(COUNTDOWN_RADIUS, HEIGHT - COUNTDOWN_RADIUS);
      countdowns.add(new Countdown(new Point(x, y), time));
      spawnTimer = spawnInterval;
    }
  }
  
  /**
   * Retire les cibles touchées par le joueur puis vérifie s'il reste un compte
   * à rebours arrivé à expiration.
   *
   * @return {@code false} si au moins une cible restante a atteint zéro,
   *         {@code true} sinon
   */
  private boolean checkCountdowns() {
  	countdowns.removeIf(c -> c.isInCountdown(position));
  	
    if (countdowns.stream().anyMatch(c -> c.time <= 0)) {
      return false;
    }
    
    return true;
  }
  
  /**
   * {@inheritDoc}
   */
  @Override
  public Set<Key> keysUsed() {
  	return Set.of(keys.up, keys.down, keys.left, keys.right);
  }
  
  /**
   * Retourne la position courante du joueur.
   *
   * @return position du centre du joueur dans les coordonnées du modèle
   */
  public Point position() {
  	return position;
  }
  
  /**
   * Retourne les cibles à compte à rebours actuellement présentes.
   *
   * <p>
   * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
   * modifications effectuées lors des mises à jour suivantes du jeu.
   * </p>
   *
   * @return vue non modifiable de la liste des cibles actives
   */
  public List<Countdown> countdowns() {
    return Collections.unmodifiableList(countdowns);
  }
}
