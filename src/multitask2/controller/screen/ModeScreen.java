package multitask2.controller.screen;

import java.util.Objects;
import java.util.Optional;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.controller.Input.Click;
import multitask2.model.GameMode;
import multitask2.model.HighScores;
import multitask2.view.ModeView;

/**
 * Écran du menu principal : gère la navigation au clavier et à la souris entre
 * les boutons et déclenche le lancement d'une partie ou la fermeture de
 * l'application.
 */
public final class ModeScreen implements Screen {

	/** Indice du bouton actuellement sélectionné dans le menu. */
	private int selectedIndex; // 0 par défaut

	/** Vue chargée d'afficher le menu principal et ses boutons. */
	private final ModeView view;
	
	/** Gestionnaire des meilleurs scores transmis aux écrans suivants. */
	private final HighScores highScores;

	/** Contexte graphique utilisé pour créer les écrans suivants. */
	private final ApplicationContext context;

	/**
	 * Crée un écran de menu principal associant une vue, un contexte graphique et
	 * le gestionnaire des meilleurs scores.
	 *
	 * @param view       vue chargée du rendu du menu
	 * @param context    contexte graphique de l'application
	 * @param highScores gestionnaire des meilleurs scores de l'application
	 * @throws NullPointerException si l'un des arguments est {@code null}
	 */
	public ModeScreen(ModeView view, ApplicationContext context, HighScores highScores) {
		this.view = Objects.requireNonNull(view);
		this.context = Objects.requireNonNull(context);
		this.highScores = Objects.requireNonNull(highScores);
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
		case 0 -> GameScreen.create(context, highScores, GameMode.STANDARD); 
		case 1 -> GameScreen.create(context, highScores, GameMode.CHALLENGE); 
		case 2 -> GameScreen.create(context, highScores, GameMode.SWITCH); 
		case 3 -> MenuScreen.create(context, highScores);
		default -> this;
		};
	}

	/**
	 * Met à jour l'indice du bouton sélectionné selon les touches directionnelles
	 * nouvellement pressées.
	 *
	 * @param input état courant des entrées clavier et souris
	 * @param size  nombre total de boutons dans le menu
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
	 * Vérifie si un clic de souris a eu lieu sur l'un des boutons du menu et met à
	 * jour la sélection le cas échéant.
	 *
	 * @param input état courant des entrées clavier et souris
	 * @param size  nombre total de boutons dans le menu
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
		view.render(selectedIndex);
	}

	/**
	 * Construit et initialise un écran de menu principal prêt à être affiché.
	 *
	 * @param context    contexte graphique fourni par la bibliothèque Zen
	 * @param highScores gestionnaire des meilleurs scores de l'application
	 * @return une nouvelle instance de {@link MenuScreen}
	 * @throws NullPointerException si l'un des arguments est {@code null}
	 */
	public static ModeScreen create(ApplicationContext context, HighScores highScores) {
		Objects.requireNonNull(context);
		Objects.requireNonNull(highScores);
		var view = new ModeView(context);
		return new ModeScreen(view, context, highScores);
	}

}
