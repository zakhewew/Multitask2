package multitask2.model.games;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

/**
 * Mini-jeu d'équilibre : le joueur incline une planche et doit empêcher une
 * bille de sortir de ses limites.
 *
 * <p>
 * Deux touches configurables (gauche et droite) règlent l'inclinaison. La
 * gravité fait accélérer la bille dans le sens de l'inclinaison, tandis qu'un
 * facteur de friction atténue sa vitesse.
 * </p>
 */
public final class Balance implements Game {

  /** Demi-longueur de la piste, en unités du modèle. */
  public static final double TRACK_HALF_LENGTH = 50;
  /** Valeur absolue maximale de l'inclinaison de la planche, en degrés. */
  public static final double MAX_TILT_DEGREES = 45;

  /** Vitesse initiale à laquelle le poids de la bille fait pencher la planche, 
   * en degrés par seconde. */
  private static final double BASE_WEIGHT_TILT_SPEED = 8.5;
  /** Vitesse maximale à laquelle le poids de la bille peut faire pencher la planche, 
   * en degrés par seconde. */
  private static final double MAX_WEIGHT_TILT_SPEED = 20;
  /** Vitesse de variation de l'inclinaison, en degrés par seconde. */
  private static final double TILT_SPEED_DEG_PER_SEC = 55;
  /** Accélération initiale gravitationnelle de base utilisée par la simulation. */
  private static final double BASE_GRAVITY = 55;
  /** Accélération maximale gravitationnelle de base utilisée par la simulation. */
  private static final double MAX_GRAVITY = 140;
  /** Coefficient de réduction de la vitesse appliqué à chaque mise à jour. */
  private static final double FRICTION = 0.980; 
  
  /** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;
  
  /**
   * Touches contrôlant l'inclinaison de la planche.
   *
   * @param left  touche permettant d'incliner la planche vers la gauche
   * @param right touche permettant d'incliner la planche vers la droite
   */
  public record Keys(Key left, Key right) {
  	
  	/**
     * Valide les touches associées au mini-jeu.
     *
     * @throws NullPointerException     si {@code left} ou {@code right} est
     *                                  {@code null}
     * @throws IllegalArgumentException si {@code left} et {@code right} sont
     *                                  identiques
     */
  	public Keys {
  		Objects.requireNonNull(left);
  		Objects.requireNonNull(right);
  		
  		if (left.equals(right)) {
  			throw new IllegalArgumentException("Balance's controls must be different.");
  		}
  	}
  }
  
  /** Touches configurées pour contrôler l'inclinaison de la planche. */
  private final Keys keys;

  /** Position longitudinale de la bille sur la piste, centrée en zéro. */
  private double position;
  /** Vitesse longitudinale de la bille. */
  private double speed;
  /** Inclinaison actuelle de la planche, en degrés. */
  private double tilt;
  
  /**
   * Crée un jeu avec la bille au centre, une vitesse initiale de 1 ou -1, et une
   * planche horizontale.
   *
   * @param keys touches configurées pour contrôler la planche
   * @throws NullPointerException si {@code keys} est {@code null}
   */
  public Balance(Keys keys) {
  	Objects.requireNonNull(keys);
  	this.keys = keys;
  	
    position = 0;
    tilt = 0;
    speed = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
    
    super(); 
  }

  /**
   * Met à jour les commandes d'inclinaison, la dynamique de la bille et vérifie
   * les limites.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté global
   * @return {@code true} tant que la bille reste dans les limites de la piste ;
   *         {@code false} si elle dépasse l'une de ces limites
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(dt, input);
    positionAndSpeed(dt, difficulty);
    return checkBorder();
  }

  /**
   * Modifie l'inclinaison selon les touches gauche et droite maintenues, sans
   * dépasser les angles autorisés. En l'absence de ces touches, l'inclinaison
   * reste inchangée.
   *
   * @param dt    durée du pas de simulation, en secondes
   * @param input état des entrées clavier
   */
  private void readInput(double dt, Input input) {
    var dir = (input.isKeyDown(keys.left) ? -1 : 0) + (input.isKeyDown(keys.right) ? 1 : 0);
    if (dir != 0) {
      tilt = Game.dontExceed(tilt + dir * TILT_SPEED_DEG_PER_SEC * dt, MAX_TILT_DEGREES);
    }
  }

  /**
   * Applique l'effet du poids de la bille sur l'inclinaison de la planche, calcule
   * l'accélération liée à cette inclinaison, puis intègre la vitesse et la
   * position de la bille. La vitesse de basculement due au poids et la gravité
   * augmentent linéairement avec la difficulté jusqu'à {@link #MAX_DIFFICULTY}.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté global
   */
  private void positionAndSpeed(double dt, double difficulty) {
  	var weightTiltSpeed = Game.interpolate(BASE_WEIGHT_TILT_SPEED, MAX_WEIGHT_TILT_SPEED, 
  			difficulty, MAX_DIFFICULTY);
  	tilt = Game.dontExceed(tilt + (position / TRACK_HALF_LENGTH) * weightTiltSpeed * dt, MAX_TILT_DEGREES);
  	var gravity = Game.interpolate(BASE_GRAVITY, MAX_GRAVITY, difficulty, MAX_DIFFICULTY);
    var acceleration = gravity * Math.sin(Math.toRadians(tilt));
    speed += acceleration * dt;
    speed *= FRICTION;
    position += speed * dt;
  }

  /**
   * Limite la position de la bille aux bords de la piste et détermine si elle les
   * a franchis.
   *
   * @return {@code true} si la position n'a pas été corrigée par la limitation,
   *         {@code false} si la bille a dépassé un bord
   */
  private boolean checkBorder() {
    var old = position;
    position = Game.dontExceed(position, TRACK_HALF_LENGTH);
    return old == position;
  }
  
  /**
   * {@inheritDoc}
   */
  @Override
  public List<Key> controls() {
  	return List.of(keys.left, keys.right);
  }

  /**
   * Retourne la position longitudinale courante de la bille.
   *
   * @return position de la bille, comprise entre les limites de la piste après
   *         une mise à jour
   */
  public double position() {
    return position;
  }

  /**
   * Retourne l'inclinaison courante de la planche.
   *
   * @return inclinaison en degrés
   */
  public double tilt() {
    return tilt;
  }
}