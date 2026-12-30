package multitask2.controller.screen;

import java.util.EnumSet;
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
 * des mini-jeux et le rendu de la vue générale associée.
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
	
  /**
   * Crée un écran de jeu associant un modèle, une vue, un contexte graphique et
   * le gestionnaire des meilleurs scores.
   *
   * @param model      modèle de la partie à faire évoluer
   * @param view       vue chargée du rendu de la partie
   * @param context    contexte graphique de l'application
   * @param highScores gestionnaire des meilleurs scores de l'application
   * @throws NullPointerException si l'un des arguments est {@code null}
   */
	public GameScreen(Model model, View view, ApplicationContext context, HighScores highScores) {
		Objects.requireNonNull(highScores);
		
		this.model = Objects.requireNonNull(model);
		this.view = Objects.requireNonNull(view);
		this.context = Objects.requireNonNull(context);
		this.highScores = highScores;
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
		if(dt < 0) throw new IllegalArgumentException("Illegal time");
		
		// Si on clique, on vérifie si on a appuyé sur "Controls"
		input.click().ifPresent(c -> view.handleClick(c.x(), c.y()));
		
		if(model.update(dt, input)) {
			return this;
		}
		
		return GameOverScreen.create(context, model.time(), highScores);
	}
	
	/**
   * {@inheritDoc}
   */
	@Override
	public void render() {
			view.render(model);
	}
	
	/**
	 * Construit et initialise une nouvelle partie prête à être lancée avec les
	 * mini-jeux configurés et leurs vues associées.
	 *
	 * @param context    contexte graphique fourni par la bibliothèque Zen
	 * @param highScores gestionnaire des meilleurs scores de l'application
	 * @return une nouvelle instance de {@link GameScreen}
	 * @throws NullPointerException si l'un des arguments est {@code null}
	 */
	public static GameScreen create(ApplicationContext context, HighScores highScores) {
		Objects.requireNonNull(context);
		Objects.requireNonNull(highScores);
		
		var model = new Model();
    var viewers = new Viewers();
    EnumSet<Key> keysUsed = EnumSet.noneOf(Key.class);
    // Ajout des mini-jeux
    addGame(model, viewers, new Balance(new Balance.Keys(Key.LEFT, Key.RIGHT)), 0, BalanceView::new, keysUsed);
    addGame(model, viewers, new Avoid(new Avoid.Keys(Key.UP, Key.DOWN)), 10, AvoidView::new, keysUsed);
    addGame(model, viewers, new Touch(new Touch.Keys(Key.Z, Key.S, Key.Q, Key.D)), 20, TouchView::new, keysUsed);
    addGame(model, viewers, new Fly(new Fly.Keys(Key.SPACE)), 30, FlyView::new, keysUsed);
    addGame(model, viewers, new Jump(new Jump.Keys(Key.SHIFT)), 40, JumpView::new, keysUsed);
    addGame(model, viewers, new Circle(new Circle.Keys(Key.A, Key.E)), 50, CircleView::new, keysUsed);

    var view = new GeneralView(context, viewers);

    return new GameScreen(model, view, context, highScores);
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
