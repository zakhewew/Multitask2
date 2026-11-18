package multitask2;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Controller;
import multitask2.controller.Input;
import multitask2.controller.screen.Screen;
import multitask2.view.GeneralView;
import multitask2.view.MenuView;

/**
 * Point d'entrée de l'application de mini-jeux multitâches.
 *
 * <p>
 * Cette classe initialise la fenêtre graphique via Zen, instancie l'écran
 * initial et lance la boucle du contrôleur principal.
 * </p>
 */
public final class Main {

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
   * Construit les composants de la partie et exécute le contrôleur jusqu'à la fin
   * du jeu. <br>
   * Le contexte graphique est libéré même si l'exécution du contrôleur se termine
   * à la suite d'une exception.
   *
   * @param context contexte graphique fourni par la bibliothèque Zen
   */
  private static void game(ApplicationContext context) {
   //Screen screen = GameScreen.create(context);
  	
  	//test des boutons (interface seulement)
  	var view = new MenuView(context);
  	var screen = new Screen() {
  	  @Override
  	  public Screen update(double dt, Input input) {
  	    return input.isKeyJustPressed(Key.ESCAPE) ? null : this;
  	  }

  	  @Override
  	  public void render() {
  	    view.render();
  	  }
  	};
   var controller = new Controller(screen, context);
   try {
  	 controller.run();
   }
   finally {
  	 context.dispose();
   }
  }

}
