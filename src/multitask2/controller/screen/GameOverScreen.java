package multitask2.controller.screen;

import java.util.Objects;
import java.util.Optional;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.controller.Input.Click;
import multitask2.view.GameOverView;

/**
 * Écran affiché à la fin d'une partie : gère la navigation entre les boutons
 * (rejouer ou quitter) et délègue le rendu à {@link GameOverView}.
 */
public final class GameOverScreen implements Screen {
	
	/** Indice du bouton actuellement sélectionné sur l'écran de fin de partie. */
  private int selectedIndex; // 0 par défaut
	
	/** Vue chargée d'afficher l'écran de fin de partie et ses boutons. */
	private final GameOverView view;
	
	/** Contexte graphique utilisé pour créer les écrans suivants. */
	private final ApplicationContext context;
	
	/** Score final de la partie terminée (temps survécu, en secondes). */
  private final double score;
	
  /**
   * Crée un écran de fin de partie associant une vue, un contexte graphique et
   * le score final obtenu.
   *
   * @param view    vue chargée du rendu de l'écran de fin de partie
   * @param context contexte graphique de l'application
   * @param score   score final de la partie, qui doit être positif ou nul
   * @throws NullPointerException     si {@code view} ou {@code context} est
   *                                  {@code null}
   * @throws IllegalArgumentException si {@code score} est strictement négatif
   */
	public GameOverScreen(GameOverView view, ApplicationContext context, double score) {
		if (score < 0) {
			throw new IllegalArgumentException("Score can't be negative.");
		}
		this.score = score;
		this.view = Objects.requireNonNull(view);
		this.context = Objects.requireNonNull(context);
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
	    case 0 -> GameScreen.create(context); // Rejouer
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
		if(input.isKeyJustPressed(Key.DOWN)) {
			selectedIndex = (selectedIndex + 1 + size) % size;
		}
		if(input.isKeyJustPressed(Key.UP)) {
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
		if(click.isPresent()) {
			var pos = click.get();
			for(int i = 0 ; i < size; i++) {
	  		if(view.buttons().get(i).contains(pos.x(), pos.y())) {
	  			selectedIndex = i;
	  			return true;
	  		}
	  	}
		}
		return false;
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
		if(dt < 0) {
			throw new IllegalArgumentException("Illegal time");
		}
		var size = view.buttons().size();
		handleKey(input, size);
		if (input.isKeyJustPressed(Key.SPACE) || handleClick(input, size)) {
		  return activate(selectedIndex);
		}
		if(input.isKeyJustPressed(Key.ESCAPE)) {
			return null;
		}
		return this;
	}
	
	/**
   * {@inheritDoc}
   */
	@Override
	public void render() {
		view.render(selectedIndex, score);
	}
	
	/**
   * Construit et initialise un écran de fin de partie prêt à être affiché.
   *
   * @param context contexte graphique fourni par la bibliothèque Zen
   * @param score   score final de la partie, qui doit être positif ou nul
   * @return une nouvelle instance de {@link GameOverScreen}
   * @throws NullPointerException     si {@code context} est {@code null}
   * @throws IllegalArgumentException si {@code score} est strictement négatif
   */
	public static GameOverScreen create(ApplicationContext context, double score) {
		if (score < 0) {
			throw new IllegalArgumentException("Score can't be negative.");
		}
		Objects.requireNonNull(context);
		
    var view = new GameOverView(context);
    return new GameOverScreen(view, context, score);
  }
}
