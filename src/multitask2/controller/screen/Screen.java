package multitask2.controller.screen;

import multitask2.controller.Input;

/**
 * Représente un écran actif de l'application (menu, partie en cours, écran de
 * fin) piloté par le contrôleur.
 */
public interface Screen {
	
	/**
   * Met à jour l'état de l'écran pour un pas de simulation donné et détermine
   * l'écran à afficher à l'image suivante.
   *
   * @param dt    durée écoulée depuis l'image précédente, en secondes
   * @param input état courant des entrées clavier et souris
   * @return l'écran actif pour la prochaine image ({@code this} pour rester sur
   *         cet écran, une nouvelle instance pour changer d'écran, ou
   *         {@code null} pour quitter l'application)
   */
	Screen update(double dt, Input input);
	
	/**
   * Dessine le contenu visuel de l'écran courant.
   */
	void render();
}
