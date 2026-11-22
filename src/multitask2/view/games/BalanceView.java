package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Balance;

/**
 * Vue graphique du mini-jeu {@link Balance} : dessine la planche inclinée et la
 * bille.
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
   * Dessine la planche à son angle courant et positionne la bille
   * proportionnellement à sa position sur la piste.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, balance, area);

    var size = Math.min(area.width, area.height);
    var centerX = area.x + area.width / 2;
    var centerY = area.y + area.height / 2;
    var halfPlank = (int) (size * HALF_PLANK_RATIO);
    var plankThickness = Math.max(1f, (float) (size * PLANK_THICKNESS_RATIO));
    var ballDiameter = Math.max(2, (int) (size * BALL_DIAMETER_RATIO));    

    var tiltRad = Math.toRadians(balance.tilt());
    var dx = (int) (halfPlank * Math.cos(tiltRad));
    var dy = (int) (halfPlank * Math.sin(tiltRad));

    var leftX = centerX - dx;
    var leftY = centerY - dy;
    var rightX = centerX + dx;
    var rightY = centerY + dy;

    graphics.setColor(Color.PINK);
    graphics.setStroke(new BasicStroke(plankThickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
    graphics.drawLine(leftX, leftY, rightX, rightY);

    var radius = ballDiameter / 2;
    var offset = radius + plankThickness / 2.0;
    var t = balance.position() / Balance.TRACK_HALF_LENGTH + 1;
    var ballX = (int) (leftX + t * dx + offset * Math.sin(tiltRad));
    var ballY = (int) (leftY + t * dy - offset * Math.cos(tiltRad));
    
    graphics.setColor(Color.WHITE);
    graphics.fillOval(ballX - radius, ballY - radius, ballDiameter, ballDiameter);
  }
}