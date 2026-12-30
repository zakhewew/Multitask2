package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

/**
 * Vue de l'écran de fin de partie : dessine l'arrière-plan, le titre
 * « GAME OVER », le score final, puis soit la saisie du pseudo en cas de
 * nouveau record, soit les boutons de navigation.
 */
public final class GameOverView {
  /** Hauteur réservée au titre, en pixels. */
  private static final int TITLE_HEIGHT = 120;
  /** Hauteur réservée au score, en pixels. */
  private static final int SCORE_HEIGHT = 50;
  /** Espacement utilisé entre les boutons dessinés, en pixels. */
  private static final int SPACE = 50;
  /** Espacement horizontal entre les cases du pseudo, en pixels. */
  private static final int BOX_GAP = 24;
  /** Hauteur des bandeaux de consigne pour la saisie du pseudo, en pixels. */
  private static final int HINT_HEIGHT = 40;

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
        List.of("Rejouer", "Quitter"),
        screeninfo.width() / 2, screeninfo.height() / 2 + TITLE_HEIGHT,
        screeninfo.width() / 6, screeninfo.height() / 8, SPACE);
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
   * Vérifie que le score fourni est positif ou nul.
   *
   * @param score score à valider
   * @throws IllegalArgumentException si {@code score} est strictement négatif
   */
  private static void checkScore(int score) {
    if (score < 0) {
      throw new IllegalArgumentException("Score can't be negative.");
    }
  }

  /**
   * Demande au contexte graphique de dessiner l'écran de fin de partie avec le
   * score final en mettant en évidence le bouton sélectionné.
   *
   * @param selectedIndex indice du bouton actuellement sélectionné
   * @param score         score final de la partie à afficher
   * @throws IllegalArgumentException si {@code score} est négatif ou si
   *                                  {@code selectedIndex} est hors bornes
   */
  public void render(int selectedIndex, int score) {
    checkScore(score);
    if (selectedIndex < 0 || selectedIndex >= buttons.size()) {
      throw new IllegalArgumentException("Invalid selected index.");
    }
    context.renderFrame(graphics -> drawGameOver(graphics, selectedIndex, score));
  }

  /**
   * Demande au contexte graphique de dessiner l'interface de saisie du pseudo
   * avec la lettre courante mise en évidence.
   *
   * @param score       score final de la partie à afficher
   * @param initials    chaîne non vide représentant les lettres courantes
   * @param letterIndex indice de la lettre actuellement sélectionnée
   * @throws NullPointerException     si {@code initials} est {@code null}
   * @throws IllegalArgumentException si {@code score} est négatif, si
   *                                  {@code initials} est vide ou si
   *                                  {@code letterIndex} est hors bornes
   */
  public void renderNameEntry(int score, String initials, int letterIndex) {
    checkScore(score);
    Objects.requireNonNull(initials);
    if (initials.isEmpty() || letterIndex < 0 || letterIndex >= initials.length()) {
      throw new IllegalArgumentException("Invalid initials or letter index.");
    }
    context.renderFrame(graphics -> drawNameEntryScreen(graphics, score, initials, letterIndex));
  }

  /**
   * Dessine l'ensemble des boutons de l'écran de fin de partie et met en valeur
   * celui correspondant à l'indice sélectionné.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   */
  private void drawButtons(Graphics2D graphics, int selectedIndex) {
    for (int i = 0; i < buttons.size(); i++) {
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
   * Dessine l'arrière-plan, le titre « GAME OVER » et le score final.
   *
   * @param graphics surface graphique de l'image en cours
   * @param score    score final de la partie à afficher
   */
  private void drawHeader(Graphics2D graphics, int score) {
    graphics.setColor(GeneralView.BACKGROUND);
    graphics.fillRect(0, 0, width, height);
    ViewUtils.centerText(graphics, "GAME OVER", new Rectangle(0, 0, width, TITLE_HEIGHT * 3), Color.RED, 0.35f);
    ViewUtils.centerText(graphics, String.format("Score : %d", score), new Rectangle(0, TITLE_HEIGHT * 2, width, SCORE_HEIGHT * 2), Color.WHITE, 0.35f);
  }

  /**
   * Dessine l'en-tête de fin de partie puis les boutons.
   *
   * @param graphics      surface graphique de l'image en cours
   * @param selectedIndex indice du bouton actuellement sélectionné
   * @param score         score final de la partie à afficher
   */
  private void drawGameOver(Graphics2D graphics, int selectedIndex, int score) {
    drawHeader(graphics, score);
    drawButtons(graphics, selectedIndex);
  }

  /**
   * Dessine l'en-tête de fin de partie, le bandeau de nouveau record, les cases
   * de saisie du pseudo et les consignes de contrôle.
   *
   * @param graphics    surface graphique de l'image en cours
   * @param score       score final de la partie à afficher
   * @param initials    chaîne représentant les lettres courantes
   * @param letterIndex indice de la lettre actuellement sélectionnée
   */
  private void drawNameEntryScreen(Graphics2D graphics, int score, String initials, int letterIndex) {
    drawHeader(graphics, score);
    int boxSize = Math.max(50, Math.min(width, height) / 8);
    int boxY = height / 2 + TITLE_HEIGHT / 2 - boxSize / 2;
    var promptBounds = new Rectangle(0, boxY - HINT_HEIGHT - 20, width, HINT_HEIGHT);
    ViewUtils.centerText(graphics, "NOUVEAU RECORD !", promptBounds, Color.YELLOW, 0.55f);
    drawInitials(graphics, initials, letterIndex, boxSize, boxY);
    var hintBounds = new Rectangle(0, boxY + boxSize + 30, width, HINT_HEIGHT);
    ViewUtils.centerText(graphics, "← → : déplacer   ↑ ↓ : changer   SPACE : valider", hintBounds, Color.WHITE, 0.5f);
  }

  /**
   * Dessine les cases centrées contenant chaque lettre du pseudo et met en
   * évidence la case sélectionnée.
   *
   * @param graphics    surface graphique de l'image en cours
   * @param initials    chaîne représentant les lettres courantes
   * @param letterIndex indice de la lettre actuellement sélectionnée
   * @param boxSize     côté d'une case, en pixels
   * @param y           ordonnée supérieure des cases, en pixels
   */
  private void drawInitials(Graphics2D graphics, String initials, int letterIndex, int boxSize, int y) {
    int count = initials.length();
    int totalWidth = count * boxSize + (count - 1) * BOX_GAP;
    int startX = (width - totalWidth) / 2;
    for (int i = 0; i < count; i++) {
      var rect = new Rectangle(startX + i * (boxSize + BOX_GAP), y, boxSize, boxSize);
      Color color = i == letterIndex ? Color.GREEN : Color.GRAY;
      graphics.setColor(color);
      graphics.fill(rect);
      graphics.setColor(Color.WHITE);
      graphics.draw(rect);
      ViewUtils.centerText(graphics, String.valueOf(initials.charAt(i)), rect, Color.BLACK, 0.55f);
    }
  }
}