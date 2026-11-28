package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Balance;

/**
 * Vue graphique du mini-jeu {@link Balance} : dessine le fond, 
 * dessine la planche inclinée et la bille.
 */
public final class BalanceView implements GameView {

  /** État de jeu lu pour produire le dessin. */
  private final Balance balance;
  
  /** Demi-longueur de la planche en proportion de la zone de dessin. */
  private static final double HALF_PLANK_RATIO = 0.33;
  /** Épaisseur de la planche en proportion de la zone de dessin. */
  private static final double PLANK_THICKNESS_RATIO = 0.03;
  /** Diamètre de la bille en proportion de la zone de dessin. */
  private static final double BALL_DIAMETER_RATIO = 0.06;
  
  /** Couleur de fond de la zone de jeu. */
  private static final Color BACKGROUND_COLOR = new Color(255, 195, 195);
  /** Couleur de la bille. */
  private static final Color BALL_COLOR = Color.RED;
  /** Couleur de la planche. */
  private static final Color PLANK_COLOR = Color.BLACK;

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param balance mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code balance} est {@code null}
   */
  public BalanceView(Balance balance) {
    Objects.requireNonNull(balance);
    this.balance = balance;
    super();
  }

  /**
   * Dessine le fond, la planche à son angle courant et la bille positionnée
   * proportionnellement à son abscisse sur la piste.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, balance, area);
    
    graphics.setColor(BACKGROUND_COLOR);
    graphics.fillRect(area.x, area.y, area.width, area.height);

    var size = Math.min(area.width, area.height);
    var halfPlank = (int) (size * HALF_PLANK_RATIO);
    var plankThickness = Math.max(1f, (float) (size * PLANK_THICKNESS_RATIO));
    var tiltRad = Math.toRadians(balance.tilt());
    var dx = (int) (halfPlank * Math.cos(tiltRad));
    var dy = (int) (halfPlank * Math.sin(tiltRad));

    drawPlank(graphics, area, dx, dy, plankThickness);
    drawBall(graphics, area, dx, dy, tiltRad, plankThickness, size);
  }
  
  /**
   * Dessine la planche centrée dans la zone de jeu selon son inclinaison.
   *
   * @param graphics       contexte graphique à utiliser
   * @param area           zone disponible pour le dessin
   * @param dx             demi-projection horizontale de la planche, en pixels
   * @param dy             demi-projection verticale de la planche, en pixels
   * @param plankThickness épaisseur du trait représentant la planche, en pixels
   */
  private static void drawPlank(Graphics2D graphics, Rectangle area, int dx, int dy, float plankThickness) {
    var centerX = area.x + area.width / 2;
    var centerY = area.y + area.height / 2;

    graphics.setColor(PLANK_COLOR);
    graphics.setStroke(new BasicStroke(plankThickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
    graphics.drawLine(centerX - dx, centerY - dy, centerX + dx, centerY + dy);
  }
  
  /**
   * Dessine la bille posée sur la planche à sa position courante.
   *
   * @param graphics       contexte graphique à utiliser
   * @param area           zone disponible pour le dessin
   * @param dx             demi-projection horizontale de la planche, en pixels
   * @param dy             demi-projection verticale de la planche, en pixels
   * @param tiltRad        inclinaison de la planche, en radians
   * @param plankThickness épaisseur de la planche, en pixels
   * @param size           plus petite dimension de la zone de jeu, en pixels
   */
  private void drawBall(Graphics2D graphics, Rectangle area, int dx, int dy, double tiltRad, float plankThickness,
      int size) {
    var leftX = area.x + area.width / 2 - dx;
    var leftY = area.y + area.height / 2 - dy;
    var ballDiameter = Math.max(2, (int) (size * BALL_DIAMETER_RATIO));
    var radius = ballDiameter / 2;
    var offset = radius + plankThickness / 2.0;
    var t = balance.position() / Balance.TRACK_HALF_LENGTH + 1;
    var ballX = (int) (leftX + t * dx + offset * Math.sin(tiltRad));
    var ballY = (int) (leftY + t * dy - offset * Math.cos(tiltRad));

    graphics.setColor(BALL_COLOR);
    graphics.fillOval(ballX - radius, ballY - radius, ballDiameter, ballDiameter);
  }
}
