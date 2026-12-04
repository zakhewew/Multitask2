package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Fly;

/**
 * Vue graphique du mini-jeu {@link Fly} : dessine le fond, les obstacles
 * rectangulaires et le triangle contrôlé par le joueur.
 */
public final class FlyView implements GameView {

	/** État du mini-jeu lu pour produire le dessin. */
  private final Fly fly;

  /** Couleur de fond de la zone de jeu. */
  private static final Color BACKGROUND_COLOR = new Color(255, 209, 220);
  /** Couleur de remplissage des obstacles. */
  private static final Color OBSTACLE_COLOR = Color.BLACK;
  /** Couleur de remplissage du triangle représentant le joueur. */
  private static final Color PLAYER_COLOR = new Color(215, 25, 125);

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param fly mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code fly} est {@code null}
   */
  public FlyView(Fly fly) {
    Objects.requireNonNull(fly);
    this.fly = fly;
    super();
  }

  /**
   * Dessine le fond, les obstacles actifs et la position courante du joueur
   * dans toute la zone fournie.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, fly, area);

    graphics.setColor(BACKGROUND_COLOR);
    graphics.fillRect(area.x, area.y, area.width, area.height);

    var scaleX = area.width / Fly.WIDTH;
    var scaleY = area.height / Fly.HEIGHT;

    drawObstacles(graphics, area, scaleX, scaleY);
    drawPlayer(graphics, area, scaleX, scaleY);
  }
  
  /**
   * Dessine tous les obstacles rectangulaires actuellement présents dans la
   * zone de jeu.
   *
   * @param graphics   contexte graphique à utiliser
   * @param area       zone disponible pour le dessin
   * @param scaleX     facteur de conversion horizontal vers les pixels
   * @param scaleY     facteur de conversion vertical vers les pixels
   */
  private void drawObstacles(Graphics2D graphics, Rectangle area, double scaleX, double scaleY) {
    var width = Math.max(2, (int) (Fly.RECTANGLE_WIDTH * scaleX));
    var height = Math.max(2, (int) (Fly.RECTANGLE_HEIGHT * scaleY));

    graphics.setColor(OBSTACLE_COLOR);
    for (var obs : fly.obstacles()) {
      var x = area.x + (int) (obs.x() * scaleX);
      var y = area.y + (int) (obs.y() * scaleY);
      graphics.fillRect(x, y, width, height);
    }
  }

  /**
   * Dessine le triangle représentant le joueur, orienté vers la droite à sa
   * hauteur courante.
   *
   * @param graphics   contexte graphique à utiliser
   * @param area       zone disponible pour le dessin
   * @param scaleX     facteur de conversion horizontal vers les pixels
   * @param scaleY     facteur de conversion vertical vers les pixels
   */
  private void drawPlayer(Graphics2D graphics, Rectangle area, double scaleX, double scaleY) {
    var centerX = area.x + (int) (Fly.PLAYER_X * scaleX);
    var centerY = area.y + (int) (fly.playerY() * scaleY);
    var halfWidth = Math.max(2, (int) (Fly.PLAYER_HALF_WIDTH * scaleX));
    var halfHeight = Math.max(2, (int) (Fly.PLAYER_HALF_HEIGHT * scaleY));

    int[] xs = { centerX + halfWidth, centerX - halfWidth, centerX - halfWidth };
    int[] ys = { centerY, centerY - halfHeight, centerY + halfHeight };

    graphics.setColor(PLAYER_COLOR);
    graphics.fillPolygon(xs, ys, 3);
  }
}