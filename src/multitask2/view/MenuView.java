package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

import multitask2.model.Model;

public class MenuView {
	/** Couleur de fond de la fenêtre. */
  public static final Color BACKGROUND = new Color(24, 26, 32);
  /** Hauteur réservée à la zone supérieure de l'interface, en pixels. */
  private static final int HUD_HEIGHT = 50;
  /** Espacement utilisé entre les zones dessinées, en pixels. */
  private static final int SPACE = 20;
  /** Marge autour de la grille et de la zone d'informations, en pixels. */
  private static final int BUTTON_WIDTH = 70;
  private static final int BUTTON_HEIGHT = 30;

  /**
   * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
   * images.
   */
  private final ApplicationContext context;
  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  private final List<Button> buttons;
  
  public MenuView(ApplicationContext context) {
  	this.context = Objects.requireNonNull(context);
    var screeninfo = context.getScreenInfo();
    this.width = screeninfo.width();
    this.height = screeninfo.height();
    this.buttons = Button.centeredButtons(List.of("Jouer", "Quitter"), screeninfo.width()/2, screeninfo.height()/2 - HUD_HEIGHT, BUTTON_WIDTH, BUTTON_HEIGHT, SPACE);
    super();
  }
  
  public void render() {
  	context.renderFrame(graphics -> drawMenu(graphics));
  }
  
  private void drawMenu(Graphics2D graphics) {
    graphics.setColor(BACKGROUND);
    graphics.fillRect(0, 0, width, height);
    graphics.setColor(Color.WHITE);
    buttons.forEach(button -> {
    	graphics.draw(button.rectangle());
    	centerText(graphics, button.label(), button.rectangle());
    });
  }
  
  /**
   * Dessine un texte horizontalement centré dans un rectangle, à mi-hauteur de
   * celui-ci.
   *
   * @param graphics surface graphique utilisée pour le dessin
   * @param text     texte à afficher
   * @param bounds   rectangle dans lequel centrer le texte
   */
  private static void centerText(Graphics2D graphics, String text, Rectangle bounds) {
    var fm = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
    var y = bounds.y + bounds.height / 2;
    graphics.setColor(Color.WHITE);
    graphics.drawString(text, x, y);
  }
}
