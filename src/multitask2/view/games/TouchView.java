package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Touch;

/**
 * Vue graphique du mini-jeu {@link Touch} : dessine le fond, les cibles avec
 * leur compte à rebours et le cercle contrôlé par le joueur sur toute la zone
 * du jeu.
 */
public final class TouchView implements GameView {
	
	/** État du mini-jeu lu pour produire le dessin. */
  private final Touch touch;

  /** Couleur de fond de la zone de jeu. */
  private static final Color BACKGROUND_COLOR = new Color(205, 245, 215);
  /** Couleur de remplissage des cibles à compte à rebours. */
  private static final Color COUNTDOWN_COLOR = new Color(255, 222, 33);
  /** Couleur de remplissage du joueur. */
  private static final Color PLAYER_COLOR = new Color(100, 235, 130);

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param touch mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code touch} est {@code null}
   */
  public TouchView(Touch touch) {
    Objects.requireNonNull(touch);
    this.touch = touch;
    super();
  }

  /**
   * Dessine le fond, les cibles actives avec leur temps restant et la position
   * courante du joueur dans toute la zone fournie.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
  	GameView.checkInput(graphics, touch, area);
  	
  	graphics.setColor(BACKGROUND_COLOR);
  	graphics.fillRect(area.x, area.y, area.width, area.height);

    var scaleX = area.width / Touch.WIDTH;
    var scaleY = area.height / Touch.HEIGHT;
    var radiusScale = Math.min(scaleX, scaleY);

    graphics.setStroke(new BasicStroke(2));
    drawCountdowns(graphics, area, scaleX, scaleY, radiusScale);
    drawPlayer(graphics, area, scaleX, scaleY, radiusScale);
  }

  /**
   * Dessine toutes les cibles actives ainsi que le nombre entier de secondes
   * restantes centré dans chacune d'elles.
   *
   * @param graphics    surface graphique de l'image en cours
   * @param area        zone disponible pour le dessin
   * @param scaleX      facteur de conversion horizontal vers les pixels
   * @param scaleY      facteur de conversion vertical vers les pixels
   * @param radiusScale facteur de conversion utilisé pour conserver des cercles
   *                    ronds
   */
  private void drawCountdowns(Graphics2D graphics, Rectangle area, double scaleX, double scaleY, double radiusScale) {
    var radius = Math.max(2, (int) (Touch.COUNTDOWN_RADIUS * radiusScale));
    var diameter = radius * 2;

    for (var countdown : touch.countdowns()) {
      var cx = area.x + (int) (countdown.center().x() * scaleX);
      var cy = area.y + (int) (countdown.center().y() * scaleY);

      drawCircle(graphics, cx, cy, radius, COUNTDOWN_COLOR);

      var label = String.valueOf((int) Math.ceil(countdown.time()));
      var bounds = new Rectangle(cx - radius, cy - radius, diameter, diameter);
      centerText(graphics, label, bounds, Color.WHITE);
    }
  }

  /**
   * Dessine le cercle représentant le joueur à sa position courante.
   *
   * @param graphics    surface graphique de l'image en cours
   * @param area        zone disponible pour le dessin
   * @param scaleX      facteur de conversion horizontal vers les pixels
   * @param scaleY      facteur de conversion vertical vers les pixels
   * @param radiusScale facteur de conversion utilisé pour conserver un cercle
   *                    rond
   */
  private void drawPlayer(Graphics2D graphics, Rectangle area, double scaleX, double scaleY, double radiusScale) {
    var radius = Math.max(2, (int) (Touch.PLAYER_RADIUS * radiusScale));
    var px = area.x + (int) (touch.position().x() * scaleX);
    var py = area.y + (int) (touch.position().y() * scaleY);

    drawCircle(graphics, px, py, radius, PLAYER_COLOR);
  }

  /**
   * Dessine un cercle plein entouré d'un contour blanc.
   *
   * @param graphics  surface graphique de l'image en cours
   * @param cx        abscisse du centre du cercle, en pixels
   * @param cy        ordonnée du centre du cercle, en pixels
   * @param radius    rayon du cercle, en pixels
   * @param fillColor couleur de remplissage du cercle
   */
  private static void drawCircle(Graphics2D graphics, int cx, int cy, int radius, Color fillColor) {
    var diameter = radius * 2;
    graphics.setColor(fillColor);
    graphics.fillOval(cx - radius, cy - radius, diameter, diameter);
    graphics.setColor(Color.WHITE);
    graphics.drawOval(cx - radius, cy - radius, diameter, diameter);
  }

  /**
   * Dessine un texte centré horizontalement et verticalement dans un rectangle,
   * avec une taille de police proportionnelle à la hauteur de celui-ci.
   *
   * @param graphics surface graphique utilisée pour le dessin
   * @param text     texte à afficher
   * @param bounds   rectangle dans lequel centrer le texte
   * @param color    couleur utilisée pour dessiner le texte
   */
  private static void centerText(Graphics2D graphics, String text, Rectangle bounds, Color color) {
    var fontSize = bounds.height * 0.5f;
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, fontSize));
    var fm = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
    graphics.setColor(color);
    graphics.drawString(text, x, y);
  }
}