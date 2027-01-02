package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

/**
 * Vue du menu de sélection du mode de jeu : dessine l'arrière-plan, le titre
 * de l'écran et les boutons des différents modes ainsi que le retour au menu
 * principal, avec mise en évidence de la sélection courante.
 */
public final class ModeView {
  /** Titre affiché en haut de l'écran de sélection des modes. */
  private static final String TITLE = "MODES DE JEU";
  /** Hauteur de référence réservée au titre, en pixels. */
  private static final int TITLE_HEIGHT = 120;
  /** Espacement vertical entre les boutons dessinés, en pixels. */
  private static final int SPACE = 24;
  /** Couleur du titre de l'écran. */
  private static final Color TITLE_COLOR = Color.RED;
  /** Couleur du bouton actuellement sélectionné. */
  private static final Color SELECTED_COLOR = Color.GREEN;
  /** Couleur des boutons non sélectionnés. */
  private static final Color DEFAULT_COLOR = Color.GRAY;
  /** Ratio de hauteur utilisé pour le texte centré. */
  private static final float TEXT_RATIO = 0.35f;

  /**
   * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
   * images.
   */
  private final ApplicationContext context;
  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  /** Liste non modifiable des boutons affichés dans la sélection des modes. */
  private final List<Button> buttons;

  /**
   * Crée la vue de sélection du mode de jeu et calcule la disposition des
   * boutons à partir des dimensions de l'écran.
   *
   * @param context contexte graphique utilisé pour le rendu et la mesure de
   *                l'écran
   * @throws NullPointerException si {@code context} est {@code null}
   */
  public ModeView(ApplicationContext context) {
    this.context = Objects.requireNonNull(context);
    var screenInfo = context.getScreenInfo();
    this.width = screenInfo.width();
    this.height = screenInfo.height();
    this.buttons = Button.centeredButtons(
        List.of("STANDARD", "CHALLENGE", "SWITCH", "Retour au Menu"),
        screenInfo.width() / 2,
        screenInfo.height() / 2 + 40,
        screenInfo.width() / 4,
        screenInfo.height() / 12,
        SPACE);
    super();
  }

  /**
   * Retourne la liste des boutons affichés par cette vue.
   *
   * @return liste non modifiable des boutons de sélection du mode
   */
  public List<Button> buttons() {
    return buttons;
  }

  /**
   * Demande au contexte graphique de dessiner l'écran de sélection des modes en
   * mettant en évidence le bouton sélectionné.
   *
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  public void render(int selectedIndex) {
    context.renderFrame(graphics -> drawModeMenu(graphics, selectedIndex));
  }

  /**
   * Dessine l'ensemble des boutons de l'écran et met en valeur celui
   * correspondant à l'indice sélectionné.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  private void drawButtons(Graphics2D graphics, int selectedIndex) {
    for (int i = 0; i < buttons.size(); i++) {
      var button = buttons.get(i);
      var rect = button.rectangle();
      Color color = i == selectedIndex ? SELECTED_COLOR : DEFAULT_COLOR;
      graphics.setColor(color);
      graphics.fill(rect);
      graphics.setColor(Color.WHITE);
      graphics.draw(rect);
      ViewUtils.centerText(graphics, button.label(), rect, Color.BLACK, TEXT_RATIO);
    }
  }

  /**
   * Dessine l'arrière-plan, le titre de l'écran puis les boutons de sélection.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  private void drawModeMenu(Graphics2D graphics, int selectedIndex) {
    graphics.setColor(GeneralView.BACKGROUND);
    graphics.fillRect(0, 0, width, height);
    ViewUtils.centerText(
        graphics, TITLE, new Rectangle(0, 0, width, TITLE_HEIGHT * 2), TITLE_COLOR, TEXT_RATIO);
    drawButtons(graphics, selectedIndex);
  }
}