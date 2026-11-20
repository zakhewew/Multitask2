package multitask2.controller;

import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.KeyboardEvent.Action;
import com.github.forax.zen.PointerEvent;
import multitask2.controller.screen.Screen;

/**
 * Contrôleur principal : collecte les événements clavier et souris, met à jour
 * l'écran actif et demande son rendu à chaque itération de la boucle de jeu.
 */
public final class Controller {

	/** Durée cible d'une image, en secondes (environ 60 images par seconde). */
	private static final double TARGET_DT = 1.0 / 60;
	/**
	 * Durée maximale d'un pas de simulation, en secondes, pour limiter les grands
	 * sauts temporels.
	 */
	private static final double MAX_DT = 0.05;

	/** Écran actuellement actif dans l'application. */
	private Screen currentScreen;
	
	/** État des touches et des clics de souris pour l'image courante. */
	private final Input input;
	/** Contexte graphique utilisé pour récupérer les événements clavier et souris. */
	private final ApplicationContext context;
	/** Indique si la boucle principale doit continuer. */
	private boolean running;

	/**
   * Crée un contrôleur initialisé avec un écran de départ et un contexte
   * graphique.
   *
   * @param screen  écran initial à exécuter
   * @param context contexte dans lequel les événements sont récupérés
   * @throws NullPointerException si {@code screen} ou {@code context} est
   *                              {@code null}
   */
	public Controller(Screen screen, ApplicationContext context) {
		Objects.requireNonNull(screen);
		Objects.requireNonNull(context);
		
		this.currentScreen = screen;
		this.context = context;
		input = new Input();
		running = false;
		super();
	}

	/**
   * Exécute la boucle principale jusqu'à ce que l'écran actif renvoie
   * {@code null} ou que l'attente entre deux images soit interrompue.
   *
   * <p>
   * À chaque itération, cette méthode calcule le temps écoulé depuis l'image
   * précédente, plafonne ce pas à {@link #MAX_DT}, traite les événements, met à
   * jour l'écran courant, avance l'état temporel de l'entrée, dessine l'image
   * puis attend si nécessaire pour approcher la fréquence cible définie par
   * {@link #TARGET_DT}.
   * </p>
   */
	public void run() {
		running = true;
		var lastTime = System.nanoTime();
		while (running) {
			var now = System.nanoTime();
			var dt = Math.min((now - lastTime) / 1_000_000_000.0, MAX_DT);
			lastTime = now;

			pollInput();
			currentScreen = currentScreen.update(dt, input);
			running = currentScreen != null;
			if(running) {
				input.nextFrame();
				currentScreen.render();
			}
		
			sleepUntilNextFrame(now);
		}
	}

	/**
	 * Vide la file des événements disponibles et transmet les événements clavier et
	 * souris à leur traitement. Les événements d'autres types sont consommés sans
	 * action particulière.
	 */
	private void pollInput() {
		for (var b = true; b;) {
			b = switch (context.pollEvent()) {
			case null -> false;
			case KeyboardEvent ke -> {
				handleKey(ke);
				yield true;
			}
			case PointerEvent pe -> {
				handlePointer(pe);
				yield true;
			}
			default -> true;
			};
		}
	}

	/**
	 * Convertit un événement clavier en mise à jour de l'état des touches.
	 *
	 * @param event événement clavier à interpréter
	 */
	private void handleKey(KeyboardEvent event) {
		var gameKey = event.key();
		switch (event.action()) {
		case Action.KEY_PRESSED -> input.keyDown(gameKey);
		case Action.KEY_RELEASED -> input.keyUp(gameKey);
		}
	}
	
	/**
	 * Traite un événement de pointeur et enregistre un clic lors d'un appui
	 * souris.
	 *
	 * @param event événement de pointeur à interpréter
	 */
	private void handlePointer(PointerEvent event) {
		if (event.action() == PointerEvent.Action.POINTER_DOWN) {
			var loc = event.location();
			input.mouseDown(loc.x(), loc.y());
		}
	}

	/**
	 * Attend la fin de l'intervalle cible d'une image si le traitement courant
	 * s'est terminé assez tôt.
	 *
	 * @param lastTime instant de référence de l'image courante, mesuré par
	 *                 {@link System#nanoTime()}
	 */
	private void sleepUntilNextFrame(long lastTime) {
		var elapsedTime = (System.nanoTime() - lastTime) / 1_000_000;
		var sleepTime = (long) (TARGET_DT * 1000) - elapsedTime;
		if (sleepTime > 0) {
			try {
				Thread.sleep(sleepTime);
			} catch (InterruptedException e) {
				running = false;
			}
		}
	}
}
