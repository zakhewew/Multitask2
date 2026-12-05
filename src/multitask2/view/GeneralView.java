package multitask2.view;

import com.github.forax.zen.ApplicationContext;

import multitask2.model.Model;
import multitask2.model.Slot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

/**
 * Vue générale de la partie : dessine l'arrière-plan, le temps écoulé et une
 * grille contenant les vues de chaque mini-jeu.
 */
public final class GeneralView implements View {

	/** Couleur de fond par défaut de la fenêtre. */
  public static final Color BACKGROUND = new Color(24, 26, 32);
  /** Couleur du bandeau supérieur réservé au score et aux futurs boutons. */
  private static final Color HUD_BACKGROUND = Color.BLACK;
  /** Couleur de la bordure séparant deux mini-jeux adjacents. */
  private static final Color SEPARATOR_COLOR = new Color(60, 60, 70);
  /** Hauteur réservée au bandeau supérieur de l'interface, en pixels. */
  private static final int HUD_HEIGHT = 44;
  /** Marge horizontale interne du bandeau supérieur, en pixels. */
  private static final int HUD_PADDING = 16;
  /** Espacement utilisé entre les boutons dessinés, en pixels. */
  private static final int SPACE = 8;

  /**
   * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
   * images.
   */
  private final ApplicationContext context;
  /** Registre des vues spécialisées des mini-jeux. */
  private final Viewers viewers;
  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  /** Liste non modifiable des boutons affichés dans le bandeau. */
  private final List<Button> buttons;

  /**
   * Crée la vue et mémorise les dimensions de l'écran courant.
   *
   * @param context contexte graphique utilisé pour le rendu
   * @param viewers registre permettant de retrouver la vue de chaque mini-jeu
   * @throws NullPointerException si {@code context} ou {@code viewers} est
   *                              {@code null}
   */
  public GeneralView(ApplicationContext context, Viewers viewers) {
    this.context = Objects.requireNonNull(context);
    this.viewers = Objects.requireNonNull(viewers);
    var screen = context.getScreenInfo();
    this.width = screen.width();
    this.height = screen.height();
    this.buttons = Button.alignedButtonsRight(
    		List.of("Controls"), screen.width()/10, HUD_HEIGHT, SPACE, screen.width(), HUD_HEIGHT);
    super();
  }

  /**
   * Demande au contexte graphique de dessiner une image représentant l'état
   * actuel du modèle.
   *
   * @param model modèle contenant le temps de partie et les mini-jeux à afficher
   * @throws NullPointerException si {@code model} est {@code null}
   */
  public void render(Model model) {
    Objects.requireNonNull(model);
    context.renderFrame(graphics -> draw(graphics, model));
  }

  /**
   * Dessine le fond, l'affichage du temps puis la grille des mini-jeux. Les
   * cellules sont réparties sur un nombre de colonnes et de lignes visant une
   * grille approximativement carrée.
   *
   * @param graphics surface graphique de l'image en cours
   * @param model    modèle contenant l'état à dessiner
   */
  private void draw(Graphics2D graphics, Model model) {
    graphics.setColor(BACKGROUND); // Fond sombre par défaut
    graphics.fillRect(0, 0, width, height);

    var activeSlots = model.slots().stream().filter(Slot::active).toList();
    var n = activeSlots.size(); // Nombre de mini-jeux déjà activés
    if (n > 0) {
    	// On choisit le nombre de colonnes et de lignes pour une grille la plus équilibrée possible
      var cols = (int) Math.ceil(Math.sqrt(n));
      var rows = (int) Math.ceil((double) n / cols);
      var areaHeight = height - HUD_HEIGHT;

      for (var i = 0; i < n; i++) {
        var col = i % cols; // Colonne du mini-jeu i dans la grille
        var row = i / cols; // Ligne du mini-jeu i dans la grille
        // On divise la largeur uniquement par le nombre réel de jeux sur cette ligne pour éviter un trou vide
        var colsInRow = (row == rows - 1) ? n - row * cols : cols;

        // Calcul des bords de la case
        var left = col * width / colsInRow; 
        var right = (col + 1) * width / colsInRow; 
        var top = HUD_HEIGHT + row * areaHeight / rows; 
        var bottom = HUD_HEIGHT + (row + 1) * areaHeight / rows; 

        var bounds = new Rectangle(left, top, right - left, bottom - top);
        drawSlot(graphics, activeSlots.get(i), bounds);
      }
    }
    
    drawHud(graphics, model); // On dessine le bandeau
  }

  /**
   * Dessine le bandeau supérieur contenant le temps écoulé à gauche et laissant
   * la partie droite libre pour de futurs boutons.
   *
   * @param graphics surface graphique de l'image en cours
   * @param model    modèle fournissant le temps écoulé
   */
  private void drawHud(Graphics2D graphics, Model model) {
    graphics.setColor(HUD_BACKGROUND);
    graphics.fillRect(0, 0, width, HUD_HEIGHT);

    graphics.setColor(Color.WHITE);
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 20f));
    var fm = graphics.getFontMetrics();
    var text = String.valueOf(model.time());
    var y = (HUD_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();
    graphics.drawString(text, HUD_PADDING, y);
    drawButtons(graphics);
  }

  /**
   * Délègue le rendu d'un mini-jeu actif à sa vue spécialisée dans sa zone
   * dédiée, puis trace une fine bordure de séparation.
   *
   * @param graphics surface graphique de l'image en cours
   * @param slot     emplacement actif contenant le mini-jeu
   * @param bounds   rectangle complet attribué à ce mini-jeu
   */
  private void drawSlot(Graphics2D graphics, Slot slot, Rectangle bounds) {
    graphics.setClip(bounds); // setClip limite la zone de dessin au rectangle 'bounds'
    viewers.view(slot.game()).render(graphics, bounds);
    // On retire la limite pour pouvoir redessiner partout (le prochain jeu et le bandeau)
    graphics.setClip(null); 

    graphics.setColor(SEPARATOR_COLOR);
    graphics.setStroke(new BasicStroke(1));
    graphics.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
  }
  
  private void drawButtons(Graphics2D graphics) { 
  	for(int i = 0 ; i < buttons.size() ; i++) {
  		var button = buttons.get(i);
  		var rect = button.rectangle();
  		graphics.setColor(Color.BLACK);
    	graphics.fill(rect);
    	graphics.draw(rect);
    	centerText(graphics, button.label(), rect, Color.WHITE);
  	}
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