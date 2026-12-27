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

public final class Circle implements Game{
  /** Rayon du cercle représentant le joueur, en unités du modèle. */
  public static final double PLAYER_RADIUS = 15;
  /** Vitesse de déplacement du joueur, en unités par seconde. */
  private static final double PLAYER_ROTATION_SPEED = 220;
  
  public static final double SPAWN_DISTANCE = 44;
  
  public static final double GAP_HALF_ANGLE = 35;
  

  /** Vitesse de déplacement initiale d'un missile, en unités par seconde. */
  private static final double BASE_MISSILE_SPEED = 25;
  /** Vitesse de déplacement maximale qu'un missile peut atteindre, en unités par seconde. */
  private static final double MAX_MISSILE_SPEED = 65;
  
  /** Intervalle initial entre deux apparitions de cibles, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 3;
  /** Intervalle minimal entre deux apparitions de cibles, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 1.5;
  /** Durée initiale d'un compte à rebours à difficulté nulle, en secondes. */
  private static final double BASE_LAUNCH_COUNTDOWN = 3;
  /** Durée minimale d'un compte à rebours à difficulté maximale, en secondes. */
  private static final double MIN_LAUNCH_COUNTDOWN = 1.5;
  /** Largeur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 100;
  /** Hauteur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double HEIGHT = 100;
	
	/** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;
    
  public final record Missile(double angle, double distance, double launchCountdown, double speedFactor) {
  	
  	public Missile {
      if (!Double.isFinite(angle) || !Double.isFinite(distance) || distance < 0
          || !Double.isFinite(launchCountdown) || launchCountdown < 0
          || !Double.isFinite(speedFactor) || speedFactor <= 0) {
        throw new IllegalArgumentException("Illegal Missile");
      }
    }
    
  	private Missile move(double dt, double baseSpeed) {
      if (launchCountdown > 0) {
        return new Missile(angle, distance, Math.max(0, launchCountdown - dt), speedFactor);
      }
      var nextDistance = Math.max(0, distance - baseSpeed * speedFactor * dt);
      return new Missile(angle, nextDistance, 0, speedFactor);
    }
  }
  

  /**
   * Touches contrôlant le changement de rangée du joueur.
   *
   * @param up   touche permettant de monter d'une rangée
   * @param down touche permettant de descendre d'une rangée
   */
  public record Keys(Key left, Key right) {
  	
  	/**
     * Valide les touches 
     *
     * @throws NullPointerException     si {@code up} ou {@code down} est
     *                                  {@code null}
     * @throws IllegalArgumentException si {@code up} et {@code down} sont
     *                                  identiques
     */
  	public Keys {
  		Objects.requireNonNull(left);
  		Objects.requireNonNull(right);
  		
  		if (right.equals(left)) {
  			throw new IllegalArgumentException("Circle's controls must be different.");
  		}
  	}
  }
  
  /** Touches configurées pour contrôler le déplacement du joueur. */
  private final Keys keys;
  
  private final List<Missile> missiles;
  
  private double angle;
  
  /** Temps restant avant la prochaine apparition d'un compte à rebours, en secondes. */
  private double spawnTimer;
  /** Générateur utilisé pour choisir aléatoirement les coordonnées des comptes à rebours. */
  private final Random random;
  
  public Circle(Keys keys) {
	  Objects.requireNonNull(keys);
  	this.keys = keys;
  	missiles = new ArrayList<Missile>();
  	angle = 90;
  	spawnTimer = BASE_SPAWN_INTERVAL;
  	random = new Random();
  }
  
  
  private void readInput(double dt, Input input) {
  	var dir = (input.isKeyDown(keys.left) ? 1 : 0) + (input.isKeyDown(keys.right) ? -1 : 0);
  	if(dir != 0) {
  		angle = ((angle + dir * PLAYER_ROTATION_SPEED * dt) % 360 + 360) % 360;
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
  private Missile initMissile(double difficulty) {
  	var launcheCountdown = Game.interpolate(BASE_LAUNCH_COUNTDOWN, MIN_LAUNCH_COUNTDOWN, difficulty, MAX_DIFFICULTY);
  	var angle = random.nextDouble(0, 360);
  	var speedFactor = random.nextDouble(0.75, 1.35);
		return new Missile(angle, SPAWN_DISTANCE, launcheCountdown, speedFactor);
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
    	missiles.add(initMissile(difficulty));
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
    var speed = Game.interpolate(BASE_MISSILE_SPEED, MAX_MISSILE_SPEED, difficulty, MAX_DIFFICULTY);
    missiles.replaceAll(m -> m.move(dt,speed));
  }
  
  private static double angularDistance(double a, double b) {
    var diff = Math.abs((a - b) % 360);
    return diff > 180 ? 360 - diff : diff;
  }

  private boolean checkMissiles() {
    if (missiles.stream().anyMatch(m -> m.distance <= PLAYER_RADIUS && angularDistance(m.angle, angle) > GAP_HALF_ANGLE)) {
      return false;
    }
    missiles.removeIf(m -> m.distance <= PLAYER_RADIUS);
    return true;
  }

  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    readInput(dt, input);
    spawnMissiles(dt, difficulty);
    moveMissiles(dt, difficulty);
    return checkMissiles();
  }

  public double angle() {
    return angle;
  }

  public List<Missile> missiles() {
    return Collections.unmodifiableList(missiles);
  }


  @Override
  public List<Key> controls() {
	return List.of(keys.left, keys.right);
  }
  
}
