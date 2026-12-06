package multitask2.view;

import multitask2.model.Model;

/** Interface de la vue générale chargée de représenter visuellement le modèle de la partie. */
public interface View {

  /**
   * Dessine une image correspondant à l'état courant du modèle.
   *
   * @param model modèle dont l'état doit être affiché
   */
  void render(Model model);
  
  /**
   * Traite un clic de souris aux coordonnées données dans la vue.
   *
   * @param x abscisse du clic, en pixels
   * @param y ordonnée du clic, en pixels
   */
  void handleClick(int x, int y);
}