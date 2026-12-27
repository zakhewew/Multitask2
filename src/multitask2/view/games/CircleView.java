package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.util.Objects;

import multitask2.model.games.Circle;

/**
 * Vue graphique du mini-jeu {@link Circle} : dessine l'anneau ouvert contrôlé
 * par le joueur au centre de l'aire de jeu et les missiles triangulaires qui
 * convergent vers le centre.
 */
public final class CircleView implements GameView {

  /** Couleur de l'anneau ouvert contrôlé par le joueur. */
  private static final Color PLAYER_COLOR = new Color(90, 200, 220);
  /** Couleur des missiles en phase d'attente avant leur lancement. */
  private static final Color CHARGING_MISSILE_COLOR = new Color(245, 175, 65);
  /** Couleur des missiles lancés en direction du centre. */
  private static final Color ACTIVE_MISSILE_COLOR = new Color(230, 90, 90);

  /** État du mini-jeu lu pour produire le dessin. */
  private final Circle circle;

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param circle mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code circle} est {@code null}
   */
  public CircleView(Circle circle) {
    Objects.requireNonNull(circle);
    this.circle = circle;
    super();
  }

  /**
   * Dessine l'anneau ouvert du joueur au centre de la zone et l'ensemble des
   * missiles actifs ou en attente de lancement.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, circle, area);

    var scale = Math.min(area.width / Circle.WIDTH, area.height / Circle.HEIGHT);
    var centerX = area.x + area.width / 2.0;
    var centerY = area.y + area.height / 2.0;

    drawPlayerRing(graphics, centerX, centerY, scale);
    drawMissiles(graphics, centerX, centerY, scale);
  }

  /**
   * Dessine l'anneau circulaire du joueur muni d'une ouverture centrée sur son
   * angle courant.
   *
   * @param graphics surface graphique de l'image en cours
   * @param centerX  abscisse du centre de l'arène, en pixels
   * @param centerY  ordonnée du centre de l'arène, en pixels
   * @param scale    facteur de conversion uniforme vers les pixels
   */
  private void drawPlayerRing(Graphics2D graphics, double centerX, double centerY, double scale) {
    var radius = Math.max(4.0, Circle.PLAYER_RADIUS * scale);
    var diameter = radius * 2.0;
    var startAngle = circle.angle() + Circle.GAP_HALF_ANGLE;
    var arcExtent = 360.0 - 2.0 * Circle.GAP_HALF_ANGLE;
    var strokeWidth = (float) Math.max(2.0, 2.0 * scale);

    graphics.setColor(PLAYER_COLOR);
    graphics.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    graphics.draw(new Arc2D.Double(centerX - radius, centerY - radius, diameter, diameter, startAngle, arcExtent, Arc2D.OPEN));
  }

  /**
   * Dessine tous les missiles sous forme de triangles pointant vers le centre de
   * l'arène, avec une couleur distincte tant que leur compte à rebours n'est
   * pas écoulé.
   *
   * @param graphics surface graphique de l'image en cours
   * @param centerX  abscisse du centre de l'arène, en pixels
   * @param centerY  ordonnée du centre de l'arène, en pixels
   * @param scale    facteur de conversion uniforme vers les pixels
   */
  private void drawMissiles(Graphics2D graphics, double centerX, double centerY, double scale) {
    var length = Math.max(6.0, 4.5 * scale);
    var halfWidth = Math.max(3.5, 2.5 * scale);

    for (var missile : circle.missiles()) {
      var rad = Math.toRadians(missile.angle());
      var ux = Math.cos(rad);
      var uy = -Math.sin(rad);

      var tipX = centerX + missile.distance() * scale * ux;
      var tipY = centerY + missile.distance() * scale * uy;
      var baseX = tipX + ux * length;
      var baseY = tipY + uy * length;

      var triangle = new Path2D.Double();
      triangle.moveTo(tipX, tipY);
      triangle.lineTo(baseX - uy * halfWidth, baseY + ux * halfWidth);
      triangle.lineTo(baseX + uy * halfWidth, baseY - ux * halfWidth);
      triangle.closePath();

      graphics.setColor(missile.launchCountdown() > 0 ? CHARGING_MISSILE_COLOR : ACTIVE_MISSILE_COLOR);
      graphics.fill(triangle);
    }
  }
}