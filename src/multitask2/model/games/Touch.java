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

public class Touch implements Game {
	public static final double COUNTDOWN_RADIUS = 10;
	public static final double PLAYER_RADIUS = 1;
	private static final double PLAYER_SPEED = 20;
	private static final double BASE_SPAWN_INTERVAL = 3.0;
	private static final double MIN_SPAWN_INTERVAL = 1.5;
	private static final int BASE_DURATION_COUNTDOWN = 10;
	private static final int MIN_DURATION_COUNTDOWN = 6;
	private static final double WIDTH = 100;
	private static final double HEIGHT = 100;
	
	
	/** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 10;
  
  public record Point(double x, double y) {
  	
  	public Point {
  		if (x < 0 || y < 0) {
  			throw new IllegalArgumentException("Coordinates must be positive.");
  		}
  	}  	
  }
  
  public record Countdown(Point center, double time) {
  	
  	public Countdown {
  		if (!Double.isFinite(time) || time <= 0) {
  			throw new IllegalArgumentException("Time has to be strictly positive.");
  		}
  	}
  	
  	private boolean isInCountdown(Point centerCountdown, Point position, double countdownRadius, double playerRadius) {
  		var dis = (position.x - centerCountdown.x) * (position.x - centerCountdown.x) + (position.y - centerCountdown.y) * (position.y - centerCountdown.y);
  		return dis-playerRadius <= countdownRadius;
  	}
  }
  
  /**
   * Touches contrôlant le changement de rangée du joueur.
   *
   * @param up   touche permettant de monter d'une rangée
   * @param down touche permettant de descendre d'une rangée
   * @param left  touche permettant d'incliner la planche vers la gauche
   * @param right touche permettant d'incliner la planche vers la droite
   */
  public record Keys(Key up, Key down, Key left, Key right) {
  	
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
  		Objects.requireNonNull(left);
  		Objects.requireNonNull(right);
  		
  		if (up.equals(down) || up.equals(left) || up.equals(right) || 
  				down.equals(right) || down.equals(left) || left.equals(right)) {
  			throw new IllegalArgumentException("Touch's controls must be different.");
  		}
  	}
  }
  
  /** Touches configurées pour contrôler le déplacement du joueur. */
  private final Keys keys;
  
  private Point position;
  
  /** Comptes à rebours présents dans l'aire de jeu. */
  private final List<Countdown> countdowns;
  /** Temps restant avant la prochaine apparition d'un compte à rebours, en secondes. */
  private double spawnTimer;
  /**
   * Générateur utilisé pour choisir aléatoirement les coordonnées des comptes à rebours
   */
  private final Random random;
  
  public Touch(Keys keys) {
  	Objects.requireNonNull(keys);
  	this.keys = keys;
  	
  	position = new Point(WIDTH / 2, HEIGHT / 2);
  	countdowns = new ArrayList<>();
  	spawnTimer = 1.5;
  	random = new Random();
  	super();
  }
  
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(dt, input);
    spawnCountdown(dt, difficulty);
  
    return checkBorder();
  }
  
  private void readInput(double dt, Input input) {
  	var dir_x = (input.isKeyDown(keys.right) ? 1 : 0) + (input.isKeyDown(keys.left) ? -1 : 0);
    var dir_y = (input.isKeyDown(keys.up) ? 1 : 0) + (input.isKeyDown(keys.down) ? -1 : 0);
    if (dir_x != 0 && dir_y != 0) {
      var positionX = Game.dontExceed(position.x + dir_x * PLAYER_SPEED * dt, WIDTH);
      var positionY = Game.dontExceed(position.y + dir_y * PLAYER_SPEED * dt, HEIGHT);
      position = new Point(positionX, positionY);
    }
  }
  
  private void spawnCountdown(double dt, double difficulty) {
    var spawnInterval = Game.interpolate(BASE_SPAWN_INTERVAL, MIN_SPAWN_INTERVAL, difficulty, MAX_DIFFICULTY);
    spawnTimer -= dt;
    if (spawnTimer < 0) {
    	var time = Game.interpolate(BASE_DURATION_COUNTDOWN, MIN_DURATION_COUNTDOWN, difficulty, MAX_DIFFICULTY);
      countdowns.add(new Countdown(new Point(random.nextDouble(WIDTH), random.nextDouble(HEIGHT)), time));
      spawnTimer = spawnInterval;
    }
  }
  
  // check si on a touché un compte à rebours
  private boolean checkBorder() {
    if (countdowns.stream().anyMatch(c -> c.time <= 0)) {
      return false;
    }
    countdowns.removeIf(c -> c.isInCountdown(c.center, position, COUNTDOWN_RADIUS, PLAYER_RADIUS));
    return true;
  }
  
  /**
   * {@inheritDoc}
   */
  @Override
  public Set<Key> keysUsed() {
  	return Set.of(keys.left, keys.right);
  }
  
  public Point position() {
  	return position;
  }
  
  public List<Countdown> countdowns() {
    return Collections.unmodifiableList(countdowns);
  }
}
