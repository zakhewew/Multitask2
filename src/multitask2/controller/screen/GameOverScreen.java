package multitask2.controller.screen;

import java.util.Objects;
import java.util.Optional;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.controller.Input.Click;
import multitask2.model.GameMode;
import multitask2.model.HighScores;
import multitask2.model.HighScores.ScoreEntry;
import multitask2.view.GameOverView;

/**
 * Écran affiché à la fin d'une partie : gère la saisie et la sauvegarde du
 * pseudo en cas de nouveau record, puis la navigation entre les boutons
 * (rejouer ou quitter), en déléguant le rendu à {@link GameOverView}.
 */
public final class GameOverScreen implements Screen {

  /** Indice du bouton actuellement sélectionné sur l'écran de fin de partie. */
  private int selectedIndex; // 0 par défaut
  /** Vue chargée d'afficher l'écran de fin de partie et ses boutons. */
  private final GameOverView view;
  /** Contexte graphique utilisé pour créer les écrans suivants. */
  private final ApplicationContext context;
  /** Score final de la partie terminée (temps survécu, en secondes). */
  private final int score;
  /** Mode de jeu correspondant à la partie terminée. */
  private final GameMode mode;
  /** Gestionnaire utilisé pour consulter et sauvegarder les meilleurs scores. */
  private final HighScores highScores;
  /** Indique si l'écran est en phase de saisie du pseudo pour un nouveau record. */
  private boolean enteringName;
  /** Lettres majuscules composant le pseudo en cours de saisie. */
  private final char[] initials = {'A', 'A', 'A'};
  /** Indice de la lettre du pseudo actuellement sélectionnée. */
  private int letterIndex = 0;

  /**
   * Crée un écran de fin de partie associant une vue, un contexte graphique, le
   * score final, le mode joué et le gestionnaire des meilleurs scores. Si le
   * score entre dans le classement, l'écran démarre en mode saisie du pseudo.
   *
   * @param view       vue chargée du rendu de l'écran de fin de partie
   * @param context    contexte graphique de l'application
   * @param score      score final de la partie, qui doit être positif ou nul
   * @param mode       mode de jeu de la partie terminée
   * @param highScores gestionnaire des meilleurs scores de l'application
   * @throws NullPointerException     si {@code view}, {@code context},
   *                                  {@code mode} ou {@code highScores} est
   *                                  {@code null}
   * @throws IllegalArgumentException si {@code score} est strictement négatif
   */
  public GameOverScreen(GameOverView view, ApplicationContext context, int score, GameMode mode,
      HighScores highScores) {
    if (score < 0) {
      throw new IllegalArgumentException("Score can't be negative.");
    }
    Objects.requireNonNull(mode);
    Objects.requireNonNull(highScores);
    this.score = score;
    this.view = Objects.requireNonNull(view);
    this.context = Objects.requireNonNull(context);
    this.mode = mode;
    this.highScores = highScores;
    this.enteringName = highScores.inTopFive(mode, score);
  }

  /**
   * Exécute l'action associée au bouton d'indice donné.
   *
   * @param index indice du bouton activé
   * @return le prochain écran à afficher, ou {@code null} pour quitter
   *         l'application
   */
  private Screen activate(int index) {
    return switch (index) {
      case 0 -> GameScreen.create(context, highScores, mode); // Rejouer
      case 1 -> null; // Quitter
      default -> this;
    };
  }

  /**
   * Met à jour l'indice du bouton sélectionné selon les touches directionnelles
   * nouvellement pressées.
   *
   * @param input état courant des entrées clavier et souris
   * @param size  nombre total de boutons sur l'écran de fin de partie
   */
  private void handleKey(Input input, int size) {
    if (input.isKeyJustPressed(Key.DOWN)) {
      selectedIndex = (selectedIndex + 1 + size) % size;
    }
    if (input.isKeyJustPressed(Key.UP)) {
      selectedIndex = (selectedIndex - 1 + size) % size;
    }
  }

  /**
   * Vérifie si un clic de souris a eu lieu sur l'un des boutons de l'écran de
   * fin de partie et met à jour la sélection le cas échéant.
   *
   * @param input état courant des entrées clavier et souris
   * @param size  nombre total de boutons sur l'écran de fin de partie
   * @return {@code true} si un bouton a été cliqué, {@code false} sinon
   */
  private boolean handleClick(Input input, int size) {
    Optional<Click> click = input.click();
    if (click.isPresent()) {
      var pos = click.get();
      for (int i = 0; i < size; i++) {
        if (view.buttons().get(i).contains(pos.x(), pos.y())) {
          selectedIndex = i;
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Gère les entrées clavier pendant la saisie du pseudo (déplacement du curseur
   * avec gauche/droite, changement de lettre avec haut/bas et validation avec
   * espace).
   *
   * @param input état courant des entrées clavier et souris
   * @return {@code this} afin de rester sur cet écran
   */
  private Screen updateNameEntry(Input input) {
    int size = initials.length;
    if (input.isKeyJustPressed(Key.LEFT)) {
      letterIndex = (letterIndex - 1 + size) % size;
    }
    if (input.isKeyJustPressed(Key.RIGHT)) {
      letterIndex = (letterIndex + 1) % size;
    }
    if (input.isKeyJustPressed(Key.UP)) {
      initials[letterIndex] = moveLetter(initials[letterIndex], 1);
    }
    if (input.isKeyJustPressed(Key.DOWN)) {
      initials[letterIndex] = moveLetter(initials[letterIndex], -1);
    }
    if (input.isKeyJustPressed(Key.SPACE)) {
      confirmName();
    }
    return this;
  }

  /**
   * Enregistre le pseudo courant et le score dans {@link #highScores}, sauvegarde
   * le fichier sur disque puis bascule vers l'affichage des boutons.
   */
  private void confirmName() {
    String username = String.valueOf(initials);
    ScoreEntry entry = new ScoreEntry(username, score);
    highScores.add(mode, entry);
    highScores.save();
    enteringName = false;
  }

  /**
   * Décale une lettre majuscule de l'alphabet latin de façon cyclique.
   *
   * @param current lettre majuscule comprise entre {@code 'A'} et {@code 'Z'}
   * @param delta   décalage appliqué (attendu supérieur ou égal à {@code -26})
   * @return nouvelle lettre comprise entre {@code 'A'} et {@code 'Z'}
   */
  private static char moveLetter(char current, int delta) {
    return (char) ('A' + (current - 'A' + delta + 26) % 26);
  }

  /**
   * {@inheritDoc}
   *
   * @throws NullPointerException     si {@code input} est {@code null}
   * @throws IllegalArgumentException si {@code dt} est strictement négatif
   */
  @Override
  public Screen update(double dt, Input input) {
    Objects.requireNonNull(input);
    if (dt < 0) {
      throw new IllegalArgumentException("Illegal time");
    }
    return enteringName ? updateNameEntry(input) : updateButtons(input);
  }

  /**
   * Gère la navigation entre les boutons de fin de partie au clavier et à la
   * souris, ainsi que la sortie via la touche Échap.
   *
   * @param input état courant des entrées clavier et souris
   * @return le prochain écran à afficher, {@code this} pour rester ici, ou
   *         {@code null} pour quitter l'application
   */
  private Screen updateButtons(Input input) {
    var size = view.buttons().size();
    handleKey(input, size);
    if (input.isKeyJustPressed(Key.SPACE) || handleClick(input, size)) {
      return activate(selectedIndex);
    }
    if (input.isKeyJustPressed(Key.ESCAPE)) {
      return null;
    }
    return this;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void render() {
    if (enteringName) {
      view.renderNameEntry(score, String.valueOf(initials), letterIndex);
    } else {
      view.render(selectedIndex, score);
    }
  }

  /**
   * Construit et initialise un écran de fin de partie prêt à être affiché pour
   * le mode donné.
   *
   * @param context    contexte graphique fourni par la bibliothèque Zen
   * @param score      score final de la partie, qui doit être positif ou nul
   * @param highScores gestionnaire des meilleurs scores de l'application
   * @param mode       mode de jeu de la partie terminée
   * @return une nouvelle instance de {@link GameOverScreen}
   * @throws NullPointerException     si {@code context}, {@code highScores} ou
   *                                  {@code mode} est {@code null}
   * @throws IllegalArgumentException si {@code score} est strictement négatif
   */
  public static GameOverScreen create(ApplicationContext context, int score, HighScores highScores,
      GameMode mode) {
    if (score < 0) {
      throw new IllegalArgumentException("Score can't be negative.");
    }
    Objects.requireNonNull(context);
    Objects.requireNonNull(highScores);
    Objects.requireNonNull(mode);
    var view = new GameOverView(context);
    return new GameOverScreen(view, context, score, mode, highScores);
  }
}