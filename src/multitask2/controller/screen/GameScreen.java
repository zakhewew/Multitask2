package multitask2.controller.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;
import multitask2.model.GameMode;
import multitask2.model.HighScores;
import multitask2.model.Model;
import multitask2.model.games.Avoid;
import multitask2.model.games.Balance;
import multitask2.model.games.Circle;
import multitask2.model.games.Fly;
import multitask2.model.games.Jump;
import multitask2.model.games.Touch;
import multitask2.view.GeneralView;
import multitask2.view.View;
import multitask2.view.Viewers;
import multitask2.view.games.AvoidView;
import multitask2.view.games.BalanceView;
import multitask2.view.games.CircleView;
import multitask2.view.games.FlyView;
import multitask2.view.games.GameView;
import multitask2.view.games.JumpView;
import multitask2.view.games.TouchView;

/**
 * Écran représentant une partie en cours : coordonne la mise à jour du modèle
 * des mini-jeux et le rendu de la vue générale associée selon le mode de jeu
 * sélectionné.
 */
public final class GameScreen implements Screen {

  /** Gestionnaire des meilleurs scores transmis à l'écran de fin de partie. */
  private final HighScores highScores;
  /** Modèle contenant l'état des mini-jeux de la partie. */
  private final Model model;
  /** Vue générale chargée d'afficher l'état courant du modèle. */
  private final View view;
  /** Contexte graphique de l'application. */
  private final ApplicationContext context;
  /** Mode de jeu sélectionné pour la partie en cours. */
  private final GameMode mode;

  /**
   * Associe une instance de mini-jeu à la fabrique chargée de construire sa
   * vue graphique.
   *
   * @param <G>     type concret du mini-jeu
   * @param game    instance du mini-jeu à enregistrer
   * @param factory fonction construisant la vue associée au mini-jeu
   */
  private record GameEntry<G extends Game>(G game, Function<G, GameView> factory) {

    /**
     * Valide que le mini-jeu et sa fabrique de vue ne sont pas {@code null}.
     *
     * @throws NullPointerException si {@code game} ou {@code factory} est
     *                              {@code null}
     */
    private GameEntry {
      Objects.requireNonNull(game);
      Objects.requireNonNull(factory);
    }

    /**
     * Enregistre ce mini-jeu dans le modèle et associe sa vue dans le registre
     * en vérifiant l'unicité de ses touches.
     *
     * @param model    modèle auquel ajouter le mini-jeu
     * @param viewers  registre des vues des mini-jeux
     * @param time     instant d'activation depuis le début de la partie, en
     *                 secondes
     * @param keysUsed ensemble des touches déjà réservées par les autres
     *                 mini-jeux
     */
    private void register(Model model, Viewers viewers, int time, Set<Key> keysUsed) {
      addGame(model, viewers, game, time, factory, keysUsed);
    }
  }

  /**
   * Crée un écran de jeu associant un modèle, une vue, un contexte graphique,
   * le gestionnaire des meilleurs scores et le mode de jeu.
   *
   * @param model      modèle de la partie à faire évoluer
   * @param view       vue chargée du rendu de la partie
   * @param context    contexte graphique de l'application
   * @param highScores gestionnaire des meilleurs scores de l'application
   * @param mode       mode de jeu de la partie
   * @throws NullPointerException si l'un des arguments est {@code null}
   */
  public GameScreen(Model model, View view, ApplicationContext context, HighScores highScores, GameMode mode) {
    this.model = Objects.requireNonNull(model);
    this.view = Objects.requireNonNull(view);
    this.context = Objects.requireNonNull(context);
    this.highScores = Objects.requireNonNull(highScores);
    this.mode = Objects.requireNonNull(mode);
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
    // Si on clique, on vérifie si on a appuyé sur "Controls"
    input.click().ifPresent(c -> view.handleClick(c.x(), c.y()));
    if (model.update(dt, input)) {
      return this;
    }
    return GameOverScreen.create(context, model.time(), highScores, mode);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void render() {
    view.render(model);
  }

  /**
   * Construit et initialise une nouvelle partie prête à être lancée en
   * configurant les mini-jeux et leurs vues d'après le mode fourni.
   *
   * @param context    contexte graphique fourni par la bibliothèque Zen
   * @param highScores gestionnaire des meilleurs scores de l'application
   * @param mode       mode de jeu de la partie
   * @return une nouvelle instance de {@link GameScreen}
   * @throws NullPointerException si l'un des arguments est {@code null}
   */
  public static GameScreen create(ApplicationContext context, HighScores highScores, GameMode mode) {
    Objects.requireNonNull(context);
    Objects.requireNonNull(highScores);
    Objects.requireNonNull(mode);
    var model = new Model(mode.singleControl());
    var viewers = new Viewers();
    var keysUsed = EnumSet.noneOf(Key.class);
    var entries = defaultGames();
    if (mode.shuffle()) {
      Collections.shuffle(entries);
    }
    var count = Math.min(mode.maxGames(), entries.size());
    // Ajout des mini-jeux
    for (var i = 0; i < count; i++) {
      entries.get(i).register(model, viewers, i * mode.activationInterval(), keysUsed);
    }
    var view = new GeneralView(context, viewers);
    return new GameScreen(model, view, context, highScores, mode);
  }

  /**
   * Construit la liste modifiable des mini-jeux disponibles par défaut,
   * chacun associé à la fabrique permettant de créer sa vue.
   *
   * @return liste des entrées de mini-jeux dans leur ordre d'apparition par
   *         défaut
   */
  private static List<GameEntry<?>> defaultGames() {
    var games = new ArrayList<GameEntry<?>>();
    games.add(new GameEntry<>(new Balance(new Balance.Keys(Key.LEFT, Key.RIGHT)), BalanceView::new));
    games.add(new GameEntry<>(new Avoid(new Avoid.Keys(Key.UP, Key.DOWN)), AvoidView::new));
    games.add(new GameEntry<>(new Touch(new Touch.Keys(Key.Z, Key.S, Key.Q, Key.D)), TouchView::new));
    games.add(new GameEntry<>(new Fly(new Fly.Keys(Key.SPACE)), FlyView::new));
    games.add(new GameEntry<>(new Jump(new Jump.Keys(Key.SHIFT)), JumpView::new));
    games.add(new GameEntry<>(new Circle(new Circle.Keys(Key.A, Key.E)), CircleView::new));
    return games;
  }

  /**
   * Enregistre un mini-jeu dans le modèle, vérifie qu'aucune de ses touches n'est
   * déjà utilisée par un autre mini-jeu, puis associe à cette instance sa vue
   * graphique.
   *
   * @param <G>      type concret du mini-jeu
   * @param model    modèle auquel ajouter le mini-jeu
   * @param viewers  registre dans lequel enregistrer sa vue
   * @param game     instance du mini-jeu à enregistrer
   * @param time     temps, en secondes depuis le début de la partie, auquel
   *                 activer le mini-jeu
   * @param factory  fonction construisant une vue à partir de l'instance du
   *                 mini-jeu
   * @param keysUsed ensemble des touches déjà réservées par les mini-jeux
   *                 enregistrés, complété avec celles de {@code game}
   * @throws IllegalArgumentException si au moins une touche de {@code game} est
   *                                  déjà présente dans {@code keysUsed}
   */
  private static <G extends Game> void addGame(Model model, Viewers viewers, G game, int time,
      Function<G, GameView> factory, Set<Key> keysUsed) {
    game.controls().forEach(key -> {
      if (!keysUsed.add(key)) {
        throw new IllegalArgumentException("The game controls must be different (" + key + ")");
      }
    });
    model.addGame(game, time);
    viewers.addGame(game, factory.apply(game));
  }
}