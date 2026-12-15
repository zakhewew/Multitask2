package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

/**
 * Vue du menu principal : dessine l'arrière-plan, le titre de l'application et
 * les boutons de navigation avec mise en évidence de la sélection courante.
 */
public final class MenuView {
  /** Hauteur réservée au titre, en pixels. */
  private static final int TITLE_HEIGHT = 120;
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
  /** Liste non modifiable des boutons affichés dans le menu. */
  private final List<Button> buttons;
  
  /**
   * Crée la vue du menu principal et calcule la disposition des boutons à
   * partir des dimensions de l'écran.
   *
   * @param context contexte graphique utilisé pour le rendu et la mesure de
   *                l'écran
   * @throws NullPointerException si {@code context} est {@code null}
   */
  public MenuView(ApplicationContext context) {
  	this.context = Objects.requireNonNull(context);
    var screeninfo = context.getScreenInfo();
    this.width = screeninfo.width();
    this.height = screeninfo.height();
    this.buttons = Button.centeredButtons(
    		List.of("Jouer", "Quitter"), screeninfo.width()/2, screeninfo.height()/2 + TITLE_HEIGHT, screeninfo.width()/6, screeninfo.height()/8, SPACE);
    super();
  }
  
  /**
   * Retourne la liste des boutons affichés par cette vue.
   *
   * @return liste non modifiable des boutons du menu
   */
  public List<Button> buttons() { 
  	return buttons; 
  }
  
  /**
   * Demande au contexte graphique de dessiner le menu en mettant en évidence le
   * bouton sélectionné.
   *
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  public void render(int selectedIndex) {
  	context.renderFrame(graphics -> drawMenu(graphics, selectedIndex));
  }
  
  /**
   * Dessine l'ensemble des boutons du menu et met en valeur celui correspondant
   * à l'indice sélectionné.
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
    	ViewUtils.centerText(graphics, button.label(), rect, Color.BLACK, 0.35f);
  	}
  	
  }
  
  /**
   * Dessine l'arrière-plan, le titre principal puis les boutons du menu.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  private void drawMenu(Graphics2D graphics, int selectedIndex) {
    graphics.setColor(GeneralView.BACKGROUND);
    graphics.fillRect(0, 0, width, height);
    ViewUtils.centerText(graphics, "MULTITASK 2", new Rectangle(0, 0, width, TITLE_HEIGHT*3), Color.RED, 0.35f);
    drawButtons(graphics, selectedIndex);
  }
}
