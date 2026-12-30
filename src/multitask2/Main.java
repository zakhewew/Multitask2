package multitask2;

import java.nio.file.Path;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;

import multitask2.controller.Controller;
import multitask2.controller.screen.MenuScreen;
import multitask2.controller.screen.Screen;
import multitask2.model.HighScores;
import multitask2.view.GeneralView;

/**
 * Point d'entrée de l'application de mini-jeux multitâches.
 *
 * <p>
 * Cette classe initialise la fenêtre graphique via Zen, instancie l'écran
 * initial et lance la boucle du contrôleur principal.
 * </p>
 */
public final class Main {
	
	/** Chemin du fichier de sauvegarde des meilleurs scores. */
	private static final Path SCORES_PATH = Path.of("highscores.txt");
	
  /**
   * Constructeur privé afin d'empêcher l'instanciation de cette classe
   * utilitaire.
   */
  private Main() {
    super();
  }

  /**
   * Lance la boucle de l'application graphique.
   *
   * @param args arguments de la ligne de commande ; ils ne sont pas utilisés
   *             actuellement
   */
  public static void main(String[] args) {
    Application.run(GeneralView.BACKGROUND, Main::game);
  }
  
  /**
   * Charge les meilleurs scores, construit les composants initiaux et exécute
   * le contrôleur jusqu'à la fin du jeu. <br>
   * Le contexte graphique est libéré même si l'exécution du contrôleur se termine
   * à la suite d'une exception.
   *
   * @param context contexte graphique fourni par la bibliothèque Zen
   */
  private static void game(ApplicationContext context) {
  	HighScores highScores = new HighScores(SCORES_PATH);
  	highScores.load();
	  Screen screen = MenuScreen.create(context, highScores);
	  var controller = new Controller(screen, context);
	  try {
	   controller.run();
	  }
	  finally {
	  	context.dispose();
	  }
  }

}
