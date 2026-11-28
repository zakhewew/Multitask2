package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

import multitask2.model.games.Avoid;

/**
 * Vue graphique du mini-jeu {@link Avoid} : dessine le fond, 
 * dessine le rail central, la plateforme du joueur et les missiles.
 */
public final class AvoidView implements GameView {

  /** État du mini-jeu d'esquive lu pour produire le dessin. */
  private final Avoid avoider;
  
  /** Couleur de fond de la zone de jeu. */
  private static final Color BACKGROUND_COLOR = new Color(215, 220, 255);
  /** Couleur du rail central. */
  private static final Color RAIL_COLOR = new Color(120, 120, 140);
  /** Couleur de la plateforme contrôlée par le joueur. */
  private static final Color PLATFORM_COLOR = new Color(90, 200, 220);
  /** Couleur des missiles. */
  private static final Color MISSILE_COLOR = new Color(230, 90, 90);

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param avoider mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code avoider} est {@code null}
   */
  public AvoidView(Avoid avoider) {
    Objects.requireNonNull(avoider);
    this.avoider = avoider;
    super();
  }

  /**
   * Dessine le fond, le rail central, la position du joueur et tous les
   * missiles présents. Les coordonnées du modèle sont mises à l'échelle pour
   * tenir dans le rectangle fourni.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, avoider, area);
    
    graphics.setColor(BACKGROUND_COLOR);
    graphics.fillRect(area.x, area.y, area.width, area.height);

    var scaleX = area.width / Avoid.WIDTH;
    var scaleY = area.height / (2.0 * Avoid.ROWS);
    IntUnaryOperator rowToY = row -> area.y + (int) ((2 * Avoid.ROWS - 2 * row - 1) * scaleY);

    drawRail(graphics, area);
    drawPlatform(graphics, area, scaleY, rowToY);
    drawMissiles(graphics, area, scaleX, rowToY);
  }
  
  /**
   * Dessine le rail vertical au centre de la zone de jeu.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   */
  private static void drawRail(Graphics2D graphics, Rectangle area) {
  	var centerX = area.x + area.width / 2;
    var railWidth = 8;
    graphics.setColor(RAIL_COLOR);
    graphics.fillRect(centerX - railWidth /2, area.y, railWidth, area.height);
  }
  
  /**
   * Dessine la plateforme du joueur sur sa rangée courante.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @param scaleY   demi-hauteur d'une rangée, en pixels
   * @param rowToY   fonction convertissant un indice de rangée en ordonnée
   */
  private void drawPlatform(Graphics2D graphics, Rectangle area, double scaleY, IntUnaryOperator rowToY) {
  	var centerX = area.x + area.width / 2;
  	var platformCenterY = rowToY.applyAsInt(avoider.row());
    var platformHalf = (int) scaleY;
    var platformWidth = 14;
    graphics.setColor(PLATFORM_COLOR);
    graphics.fillRect(centerX - platformWidth / 2, platformCenterY - platformHalf, platformWidth, platformHalf * 2);
  }
  
  /**
   * Dessine un missile triangulaire centré aux coordonnées indiquées et orienté
   * dans son sens de déplacement.
   *
   * @param graphics         contexte graphique à utiliser
   * @param mx               abscisse du centre du missile, en pixels
   * @param my               ordonnée du centre du missile, en pixels
   * @param directionIsRight {@code true} si le missile se déplace vers la droite,
   *                         {@code false} s'il se déplace vers la gauche
   */
  private static void drawMissile(Graphics2D graphics, int mx, int my, boolean directionIsRight) {
    var halfWidth = 9;
    var halfHeight = 6;
    var tipX = directionIsRight ? mx + halfWidth : mx - halfWidth;
    var baseX = directionIsRight ? mx - halfWidth : mx + halfWidth;
    int[] xs = { tipX, baseX, baseX };
    int[] ys = { my, my - halfHeight, my + halfHeight };
    graphics.fillPolygon(xs, ys, 3);
  }
  
  /**
   * Dessine tous les missiles actuellement présents dans le mini-jeu.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @param scaleX   facteur de conversion horizontal vers les pixels
   * @param rowToY   fonction convertissant un indice de rangée en ordonnée
   */
  private void drawMissiles(Graphics2D graphics, Rectangle area, double scaleX, IntUnaryOperator rowToY) {
  	graphics.setColor(MISSILE_COLOR);
    for (Avoid.Missile m : avoider.missiles()) {
      int mx = area.x + (int) (m.x() * scaleX);
      int my = rowToY.applyAsInt(m.row());
      drawMissile(graphics, mx, my, m.directionIsRight());
    }
  }
}