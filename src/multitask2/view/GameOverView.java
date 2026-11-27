package multitask2.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

/**
 * Vue de l'écran de fin de partie : dessine l'arrière-plan, le titre
 * « GAME OVER », le score final et les boutons de navigation avec mise en
 * évidence de la sélection courante.
 */
public final class GameOverView {
  /** Hauteur réservée au titre, en pixels. */
  private static final int TITLE_HEIGHT = 120;
  /** Hauteur réservée au score, en pixels. */
  private static final int SCORE_HEIGHT = 50;
  /** Espacement utilisé entre les boutons dessinés, en pixels. */
  private static final int SPACE = 50;

  /**
   * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
   * images.
   */
  private final ApplicationContext context;
  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  /** Liste non modifiable des boutons affichés sur l'écran de fin de partie. */
  private final List<Button> buttons;
  
  /**
   * Crée la vue de l'écran de fin de partie et calcule la disposition des
   * boutons à partir des dimensions de l'écran.
   *
   * @param context contexte graphique utilisé pour le rendu et la mesure de
   *                l'écran
   * @throws NullPointerException si {@code context} est {@code null}
   */
  public GameOverView(ApplicationContext context) {
  	this.context = Objects.requireNonNull(context);
    var screeninfo = context.getScreenInfo();
    this.width = screeninfo.width();
    this.height = screeninfo.height();
    this.buttons = Button.centeredButtons(
    		List.of("Rejouer", "Quitter"), screeninfo.width()/2, screeninfo.height()/2 + TITLE_HEIGHT, screeninfo.width()/6, screeninfo.height()/8, SPACE);
    super();
  }
  
  /**
   * Retourne la liste des boutons affichés par cette vue.
   *
   * @return liste non modifiable des boutons de l'écran de fin de partie
   */
  public List<Button> buttons() { 
  	return buttons; 
  }
  
  /**
   * Demande au contexte graphique de dessiner l'écran de fin de partie avec le
   * score final en mettant en évidence le bouton sélectionné.
   *
   * @param selectedIndex indice du bouton actuellement sélectionné
   * @param score         score final de la partie à afficher
   */
  public void render(int selectedIndex, double score) {
  	context.renderFrame(graphics -> drawGameOver(graphics, selectedIndex, score));
  }
  
  /**
   * Dessine l'ensemble des boutons de l'écran de fin de partie et met en valeur
   * celui correspondant à l'indice sélectionné.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  private void drawButtons(Graphics2D graphics, int selectedIndex) { 
  	
  	for(int i = 0 ; i < buttons.size() ; i++) {
  		var button = buttons.get(i);
  		var rect = button.rectangle();
    	Color color = i == selectedIndex ? Color.GREEN : Color.GRAY;
    	graphics.setColor(color);
    	graphics.fill(rect);
    	graphics.setColor(Color.WHITE);
    	graphics.draw(rect);
    	centerText(graphics, button.label(), rect, Color.BLACK);
  	}
  	
  }
  
  /**
   * Dessine l'arrière-plan, le titre de fin de partie, le score final puis les
   * boutons.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   * @param score         score final de la partie à afficher
   */
  private void drawGameOver(Graphics2D graphics, int selectedIndex, double score) {
    graphics.setColor(GeneralView.BACKGROUND);
    graphics.fillRect(0, 0, width, height);
    centerText(graphics, "GAME OVER", new Rectangle(0, 0, width, TITLE_HEIGHT*3), Color.RED);
    centerText(graphics, String.format("Score : %.0f", score), new Rectangle(0, TITLE_HEIGHT * 2, width, SCORE_HEIGHT*2), Color.WHITE);
    drawButtons(graphics, selectedIndex);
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
  	var fontSize = bounds.height * 0.35f;
  	graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, fontSize));
    var fm = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
    graphics.setColor(color);
    graphics.drawString(text, x, y);
  }
}
