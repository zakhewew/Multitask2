package multitask2.model.games;

import multitask2.controller.Input;
import multitask2.model.Game;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import com.github.forax.zen.KeyboardEvent.Key;

/**
 * Mini-jeu d'esquive : le joueur se déplace verticalement sur un rail central
 * pour éviter des missiles arrivant depuis les bords gauche et droit.
 *
 * <p>
 * La cadence d'apparition et la vitesse des missiles augmentent avec la
 * difficulté. Une collision avec un missile atteignant le centre sur la rangée
 * du joueur met fin à la partie.
 * </p>
 */
public final class Avoid implements Game {

  /** Abscisse du bord droit de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 100;
  /** Nombre de rangées disponibles pour le joueur et les missiles. */
  public static final int ROWS = 5;

  /** Vitesse de déplacement initiale d'un missile, en unités par seconde. */
  private static final double BASE_MISSILE_SPEED = WIDTH / 5;
  /** Vitesse de déplacement maximale qu'un missile peut atteindre, en unités par seconde. */
  private static final double MAX_MISSILE_SPEED = WIDTH / 1;
  /** Intervalle initial entre deux apparitions de missiles, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 2;
  /** Intervalle minimal entre deux apparitions de missiles, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 0.50;
  
  /** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;

  /**
   * Missile se déplaçant horizontalement sur une rangée fixe à une vitesse
   * propre et dans un sens donné.
   *
   * @param x                position horizontale du missile dans les coordonnées
   *                         du modèle
   * @param row              indice de la rangée occupée par le missile
   * @param speedFactor      facteur multiplicatif appliqué à la vitesse de base
   *                         du missile
   * @param directionIsRight {@code true} si le missile se déplace de gauche à
   *                         droite, {@code false} s'il se déplace de droite à
   *                         gauche
   * @throws IllegalArgumentException si {@code x} est strictement négatif, si
   *                                  {@code row} est hors de {@code [0, ROWS - 1]}
   *                                  ou si {@code speedFactor} n'est pas fini ou
   *                                  est inférieur ou égal à zéro
   */
  public record Missile(double x, int row, double speedFactor, boolean directionIsRight) {
  	
  	public Missile {
  		if(!Double.isFinite(speedFactor) || speedFactor <= 0 ||x < 0 || row < 0 || row >= ROWS) {
  			throw new IllegalArgumentException("Illegal Missile");
  		}
  	}
    
  	/**
     * Crée un missile déplacé horizontalement selon son sens de déplacement, en
     * conservant sa rangée, son facteur de vitesse et sa direction.
     *
     * @param dx distance horizontale du déplacement
     * @return nouvelle valeur immuable représentant le missile déplacé
     */
    private Missile move(double dx) {
    	if(directionIsRight) {
    		return new Missile(x + dx, row, speedFactor,directionIsRight);
    	}
    	return new Missile(x - dx, row, speedFactor,directionIsRight);
    }
  }
  

  /**
   * Touches contrôlant le changement de rangée du joueur.
   *
   * @param up   touche permettant de monter d'une rangée
   * @param down touche permettant de descendre d'une rangée
   */
  public record Keys(Key up, Key down) {
  	
  	/**
     * Valide les touches associées au mini-jeu.
     *
     * @throws NullPointerException     si {@code up} ou {@code down} est
     *                                  {@code null}
     * @throws IllegalArgumentException si {@code up} et {@code down} sont
     *                                  identiques
     */
  	public Keys {
  		Objects.requireNonNull(up);
  		Objects.requireNonNull(down);
  		
  		if (up.equals(down)) {
  			throw new IllegalArgumentException("Avoid's controls must be different.");
  		}
  	}
  }
  
  /** Touches configurées pour contrôler le déplacement du joueur. */
  private final Keys keys;

  /** Rangée actuellement occupée par le joueur. */
  private int row;
  /** Missiles présents dans l'aire de jeu. */
  private final List<Missile> missiles;
  /** Temps restant avant la prochaine apparition d'un missile, en secondes. */
  private double spawnTimer;
  /**
   * Générateur utilisé pour choisir aléatoirement la rangée et le facteur de
   * vitesse des missiles.
   */
  private final Random random;

  /**
   * Crée le jeu avec le joueur sur la rangée centrale et initialise le compte à
   * rebours.
   *
   * @param keys touches configurées pour déplacer le joueur
   * @throws NullPointerException si {@code keys} est {@code null}
   */
  public Avoid(Keys keys) {
  	Objects.requireNonNull(keys);
  	this.keys = keys;
  	
    row = ROWS / 2;
    missiles = new ArrayList<>();
    spawnTimer = 1;
    random = new Random();
    super();
  }

  /**
   * Traite les changements de rangée, fait apparaître et avance les missiles,
   * puis vérifie si l'un d'eux a atteint le joueur au centre.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté global
   * @return {@code true} si aucun missile n'a atteint le centre sur la rangée du
   *         joueur, {@code false} en cas de collision
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(input);
    spawnMissiles(dt, difficulty);
    moveMissiles(dt, difficulty);
    return checkBorder();
  }

  /**
   * Déplace le joueur d'au plus une rangée en réponse à un nouvel appui sur les
   * touches haut ou bas configurées. Le déplacement est limité à l'intervalle des
   * rangées disponibles.
   *
   * @param input état des entrées clavier
   */
  private void readInput(Input input) {
    var dir = (input.isKeyJustPressed(keys.up) ? 1 : 0) + (input.isKeyJustPressed(keys.down) ? -1 : 0);
    if (dir != 0) {
      row = Game.withinBounds(row + dir, 0, ROWS - 1);
    }
  }
  
  /**
   * Crée un nouveau missile positionné sur le bord correspondant à son sens de
   * déplacement et sur une rangée tirée aléatoirement.
   *
   * @param speedFactor      facteur multiplicatif appliqué à la vitesse de base
   *                         du missile
   * @param directionIsRight {@code true} pour un départ depuis le bord gauche
   *                         ({@code 0.0}), {@code false} pour un départ depuis le
   *                         bord droit ({@code WIDTH})
   * @return une nouvelle instance de {@link Missile} prête à entrer en jeu
   */
  private Missile initMissile(double speedFactor, boolean directionIsRight) {
  	double x = 0.0;
		if(!directionIsRight) {
			x = WIDTH;
		}
		return new Missile(x, random.nextInt(ROWS), speedFactor, directionIsRight);
	}

  /**
   * Diminue le compte à rebours et fait apparaître un missile sur une rangée
   * aléatoire lorsque celui-ci devient strictement négatif. L'intervalle
   * d'apparition diminue progressivement de {@link #BASE_SPAWN_INTERVAL} jusqu'à
   * {@link #MIN_SPAWN_INTERVAL}.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté global
   */	
  private void spawnMissiles(double dt, double difficulty) {
    var spawnInterval = Game.interpolate(BASE_SPAWN_INTERVAL, MIN_SPAWN_INTERVAL, difficulty, MAX_DIFFICULTY);
    spawnTimer -= dt;
    if (spawnTimer < 0) {
    	double speedFactor = random.nextDouble(0.75, 1.36);
    	boolean directionIsRight = random.nextBoolean();
      missiles.add(initMissile(speedFactor, directionIsRight));
      spawnTimer = spawnInterval;
    }
  }

  /**
   * Déplace chaque missile vers le centre à une vitesse de base interpolée entre
   * {@link #BASE_MISSILE_SPEED} et {@link #MAX_MISSILE_SPEED} selon la
   * difficulté, pondérée par le facteur de vitesse propre à chaque missile.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté global
   */
  private void moveMissiles(double dt, double difficulty) {
    var missileSpeed = Game.interpolate(BASE_MISSILE_SPEED, MAX_MISSILE_SPEED, difficulty, MAX_DIFFICULTY);
    missiles.replaceAll(m -> m.move(dt * missileSpeed * m.speedFactor()));
  }

  /**
   * Détecte si un missile a atteint ou franchi le centre de l'aire de jeu sur la
   * rangée du joueur, puis retire les missiles ayant atteint le centre lorsque
   * cela ne met pas fin à la partie.
   *
   * @return {@code false} si un missile a atteint le joueur ; {@code true} sinon
   */
  private boolean checkBorder() {
    if (missiles
    		.stream()
    		.anyMatch(m -> ((m.directionIsRight &&  m.x >= WIDTH / 2) || (!m.directionIsRight && m.x <= WIDTH / 2)) && m.row == row)) {
      return false;
    }
    missiles
    .removeIf(m -> (m.directionIsRight && m.x >= WIDTH / 2) || (!m.directionIsRight && m.x <= WIDTH / 2));
    return true;
  }
  
  /**
   * {@inheritDoc}
   */
  @Override
  public Set<Key> keysUsed() {
  	return Set.of(keys.up, keys.down);
  }
  
  /**
   * Retourne la rangée actuellement occupée par le joueur.
   *
   * @return indice de rangée, compris entre {@code 0} et {@code ROWS - 1}
   */
  public int row() {
    return row;
  }

  /**
   * Retourne les missiles actuellement présents.
   *
   * <p>
   * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
   * modifications effectuées lors des mises à jour suivantes du jeu.
   * </p>
   *
   * @return vue non modifiable de la liste des missiles
   */
  public List<Missile> missiles() {
    return Collections.unmodifiableList(missiles);
  }
}