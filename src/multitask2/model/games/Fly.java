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
 * Mini-jeu d'esquive verticale : le joueur contrôle un engin qui monte
 * lorsqu'une touche est maintenue et redescend dès qu'elle est relâchée,
 * afin d'éviter des obstacles arrivant depuis la droite.
 *
 * <p>
 * Une touche configurable commande l'ascension du joueur. La vitesse de
 * défilement et la fréquence d'apparition des obstacles augmentent avec la
 * difficulté. La partie se termine dès qu'un obstacle entre en collision
 * avec le joueur.
 * </p>
 */
public final class Fly implements Game {
	
	/** Largeur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 200;
  /** Hauteur de l'aire de jeu dans les coordonnées du modèle. */
  public static final double HEIGHT = 100;
	
  /** Largeur d'un obstacle rectangulaire, en unités du modèle. */
  public static final double RECTANGLE_WIDTH = 3;
  /** Hauteur d'un obstacle rectangulaire, en unités du modèle. */
  public static final double RECTANGLE_HEIGHT = 18;
  /** Vitesse de déplacement vertical du joueur, en unités par seconde. */
  private static final double PLAYER_SPEED = 28;
  /** Accélération gravitationnelle de base utilisée par la simulation. */
  private static final double GRAVITY = 35;
  /** Abscisse fixe du centre du joueur, en unités du modèle. */
  public static final double PLAYER_X = 8;
  /** Demi-hauteur de la zone de collision du joueur, en unités du modèle. */
  public static final double PLAYER_HALF_HEIGHT = 3;
  /** Demi-largeur de la zone de collision du joueur, en unités du modèle. */
  public static final double PLAYER_HALF_WIDTH = 4;
  /** Vitesse de déplacement initiale d'un obstacle, en unités par seconde. */
  private static final double BASE_OBSTACLE_SPEED = WIDTH / 8;
  /** Vitesse de déplacement maximale d'un obstacle, en unités par seconde. */
  private static final double MAX_OBSTACLE_SPEED = WIDTH / 2.5;
  /** Intervalle initial entre deux apparitions d'obstacles, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 2.8;
  /** Intervalle minimal entre deux apparitions d'obstacles, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 1.0;
	
	/** Difficulté maximale autorisée. */
  private static final double MAX_DIFFICULTY = 20;
  
  /**
   * Obstacle rectangulaire se déplaçant horizontalement de droite à gauche.
   *
   * @param x abscisse du bord gauche de l'obstacle dans les coordonnées du modèle
   * @param y ordonnée du bord supérieur de l'obstacle dans les coordonnées du modèle
   */
  public record Obstacle(double x, double y) {
  	
  	/**
     * Valide les coordonnées de l'obstacle.
     *
     * @throws IllegalArgumentException si {@code x} ou {@code y} n'est pas fini
     *                                  ou sort des limites autorisées
     */
  	public Obstacle {
  		if(!Double.isFinite(x) || !Double.isFinite(y)) {
  			throw new IllegalArgumentException("Obstacles attributes must be finite.");
  		}
  		if (x < -4 * RECTANGLE_WIDTH || x > WIDTH - RECTANGLE_WIDTH || y < 0 || y > HEIGHT - RECTANGLE_HEIGHT) {
  			throw new IllegalArgumentException("Illegal obstacles attributes.");
  		}
  	}
    
  	/**
     * Retourne un nouvel obstacle décalé vers la gauche de la distance donnée.
     *
     * @param dx distance horizontale à parcourir vers la gauche, en unités du modèle
     * @return nouvel obstacle mis à jour à sa nouvelle abscisse
     */
    private Obstacle moveLeft(double dx) {
    	return new Obstacle(x - dx, y);
    }
    
    /**
     * Indique si cet obstacle entre en collision avec le joueur placé à
     * l'ordonnée donnée.
     *
     * @param playerY ordonnée courante du centre du joueur
     * @return {@code true} si les boîtes englobantes du joueur et de
     *         l'obstacle se chevauchent, {@code false} sinon
     */
    private boolean collidesWith(double playerY) {
      var overlapX = x <= PLAYER_X + PLAYER_HALF_WIDTH && x + RECTANGLE_WIDTH >= PLAYER_X - PLAYER_HALF_WIDTH;
      var overlapY = y <= playerY + PLAYER_HALF_HEIGHT && y + RECTANGLE_HEIGHT >= playerY - PLAYER_HALF_HEIGHT;
      return overlapX && overlapY;
    }
  }
  
  /**
   * Touche contrôlant l'ascension du joueur.
   *
   * @param up touche permettant de faire monter le joueur
   */
  public record Keys(Key up) {

    /**
     * Valide les touches associées au mini-jeu.
     *
     * @throws NullPointerException     si la touche est {@code null}
     */
    public Keys {
  		Objects.requireNonNull(up);
  	}
  }
  
  /** Touches configurées pour contrôler le déplacement du joueur. */
  private final Keys keys;
  
  /** Position verticale du joueur dans les coordonnées du modèle. */
  private double playerY;
  /** Obstacles présents dans l'aire de jeu. */
  private final List<Obstacle> obstacles;
  /** Temps restant avant la prochaine apparition d'un obstacle, en secondes. */
  private double spawnTimer;
  /**
   * Générateur utilisé pour choisir aléatoirement le placement d'un obstacle
   * et quand il apparaît
   */
  private final Random random;
  
  /**
   * Crée le mini-jeu avec le joueur placé au centre vertical de l'aire de jeu
   * et initialise le délai avant la première apparition d'obstacle.
   *
   * @param keys touche configurée pour contrôler le joueur
   * @throws NullPointerException si {@code keys} est {@code null}
   */
  public Fly(Keys keys) {
  	this.keys = Objects.requireNonNull(keys);
  	
  	playerY = HEIGHT - PLAYER_HALF_HEIGHT;
  	obstacles = new ArrayList<Obstacle>();
  	spawnTimer = 1;
  	random = new Random();
  	super();
  }
  
  /**
   * Met à jour la position du joueur, fait apparaître et avancer les
   * obstacles, puis vérifie les collisions et les sorties d'écran.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté du mini-jeu
   * @return {@code true} si aucun obstacle n'est entré en collision avec le
   *         joueur, {@code false} sinon
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(dt, input);
    spawnObstacles(dt, difficulty);
    moveObstacles(dt, difficulty);
    
    return checkBorder();
  }

  /**
   * Fait monter le joueur tant que la touche configurée est maintenue et le
   * fait descendre sinon, tout en le maintenant entièrement à l'intérieur de
   * l'aire de jeu.
   *
   * @param dt    durée du pas de simulation, en secondes
   * @param input état des entrées clavier
   */
  private void readInput(double dt, Input input) {
  	var dy = input.isKeyDown(keys.up) ? -1 : 1;
  	if (dy == 1) {
  		playerY = Math.clamp(playerY + dy * GRAVITY * dt, PLAYER_HALF_HEIGHT, HEIGHT - PLAYER_HALF_HEIGHT);  
  	}
  	else {
  		playerY = Math.clamp(playerY + dy * PLAYER_SPEED * dt, PLAYER_HALF_HEIGHT, HEIGHT - PLAYER_HALF_HEIGHT);  	
  	}
  }
  
  /**
   * Diminue le délai d'attente et fait apparaître un nouvel obstacle sur le
   * bord droit à une hauteur aléatoire lorsque ce délai devient strictement
   * négatif. L'intervalle d'apparition diminue avec la difficulté jusqu'à
   * {@link #MAX_DIFFICULTY}.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté du mini-jeu
   */
  private void spawnObstacles(double dt, double difficulty) {
  	var spawnInterval = Game.interpolate(BASE_SPAWN_INTERVAL, MIN_SPAWN_INTERVAL, difficulty, MAX_DIFFICULTY);
  	spawnTimer -= dt;
  	if (spawnTimer < 0) {
      obstacles.add(new Obstacle(WIDTH - RECTANGLE_WIDTH, random.nextDouble(0, HEIGHT - RECTANGLE_HEIGHT)));
      spawnTimer = spawnInterval * random.nextDouble(0.75, 1.25);
  	}
  }
  
  /**
   * Déplace tous les obstacles actifs vers la gauche à une vitesse qui
   * augmente linéairement avec la difficulté jusqu'à {@link #MAX_DIFFICULTY}.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté du mini-jeu
   */
  private void moveObstacles(double dt, double difficulty) {
    var obstacleSpeed = Game.interpolate(BASE_OBSTACLE_SPEED, MAX_OBSTACLE_SPEED, difficulty, MAX_DIFFICULTY);
    obstacles.replaceAll(o -> o.moveLeft(dt * obstacleSpeed));
  }
  
  /**
   * Vérifie si un obstacle touche le joueur et retire ceux qui sont
   * complètement sortis par le bord gauche de l'aire de jeu.
   *
   * @return {@code false} en cas de collision avec le joueur, {@code true}
   *         sinon
   */
  private boolean checkBorder() {
    if (obstacles.stream().anyMatch(o -> o.collidesWith(playerY))) {
    	return false;
    }
    obstacles.removeIf(o -> o.x + RECTANGLE_WIDTH <= 0);
    return true;
  }
  
  /**
   * {@inheritDoc}
   */
  @Override
  public Set<Key> keysUsed() {
  	return Set.of(keys.up);
  }
  
  /**
   * Retourne l'ordonnée courante du centre du joueur.
   *
   * @return position verticale du joueur dans les coordonnées du modèle
   */
  public double playerY() {
    return playerY;
  }

  /**
   * Retourne les obstacles actuellement présents.
   *
   * <p>
   * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
   * modifications effectuées lors des mises à jour suivantes du jeu.
   * </p>
   *
   * @return vue non modifiable de la liste des obstacles actifs
   */
  public List<Obstacle> obstacles() {
    return Collections.unmodifiableList(obstacles);
  }
}
