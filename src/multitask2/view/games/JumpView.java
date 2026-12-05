package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import multitask2.model.games.Jump;

/**
 * Vue graphique du mini-jeu {@link Jump} : dessine le fond, le sol troué et
 * le demi-cercle contrôlé par le joueur.
 */
public final class JumpView implements GameView {

  /** Couleur de fond de la zone de jeu et des trous dans le sol. */
  private static final Color BACKGROUND_COLOR = new Color(216, 185, 245);
  /** Couleur de la barre horizontale représentant le sol. */
  private static final Color GROUND_COLOR = Color.BLACK;
  /** Couleur de remplissage du demi-cercle représentant le joueur. */
  private static final Color PLAYER_COLOR = new Color(105, 25, 155);
  /** Épaisseur de la ligne de sol dans les coordonnées du modèle. */
  private static final double GROUND_THICKNESS = 5;

  /** État du mini-jeu lu pour produire le dessin. */
  private final Jump jump;

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param jump mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code jump} est {@code null}
   */
  public JumpView(Jump jump) {
    Objects.requireNonNull(jump);
    this.jump = jump;
    super();
  }

  /**
   * Dessine le fond, le sol avec ses trous et la position courante du joueur
   * dans toute la zone fournie.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, jump, area);

    graphics.setColor(BACKGROUND_COLOR);
    graphics.fill(area);

    var scaleX = area.width / Jump.WIDTH;
    var scaleY = area.height / Jump.HEIGHT;
    var radiusScale = Math.min(scaleX, scaleY);

    drawGround(graphics, area, scaleX, scaleY);
    drawPlayer(graphics, area, scaleX, scaleY, radiusScale);
  }

  /**
   * Dessine la barre horizontale du sol puis masque chaque trou avec la couleur
   * de fond.
   *
   * @param graphics surface graphique de l'image en cours
   * @param area     zone disponible pour le dessin
   * @param scaleX   facteur de conversion horizontal vers les pixels
   * @param scaleY   facteur de conversion vertical vers les pixels
   */
  private void drawGround(Graphics2D graphics, Rectangle area, double scaleX, double scaleY) {
    var groundY = area.y + Jump.GROUND_Y * scaleY;
    var thickness = Math.max(3.0, GROUND_THICKNESS * scaleY);

    graphics.setColor(GROUND_COLOR);
    graphics.fill(new Rectangle2D.Double(area.x, groundY, area.width, thickness));

    graphics.setColor(BACKGROUND_COLOR);
    for (var hole : jump.holes()) {
      var hx = area.x + hole.x() * scaleX;
      var hw = hole.width() * scaleX;
      graphics.fill(new Rectangle2D.Double(hx, groundY, hw, thickness));
    }
  }

  /**
   * Dessine le demi-cercle représentant le joueur à sa position courante.
   *
   * @param graphics    surface graphique de l'image en cours
   * @param area        zone disponible pour le dessin
   * @param scaleX      facteur de conversion horizontal vers les pixels
   * @param scaleY      facteur de conversion vertical vers les pixels
   * @param radiusScale facteur de conversion utilisé pour conserver un
   *                    demi-cercle bien rond
   */
  private void drawPlayer(Graphics2D graphics, Rectangle area, double scaleX, double scaleY, double radiusScale) {
    var radius = Math.max(2.0, Jump.PLAYER_RADIUS * radiusScale);
    var diameter = radius * 2;
    var centerX = area.x + Jump.PLAYER_X * scaleX;
    var baseY = area.y + jump.playerY() * scaleY;

    graphics.setColor(PLAYER_COLOR);
    graphics.fill(new Arc2D.Double(centerX - radius, baseY - radius, diameter, diameter, 0, 180, Arc2D.CHORD));
  }
}