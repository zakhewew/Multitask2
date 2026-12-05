package multitask2.view;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Représente un bouton d'interface graphique défini par un libellé et une zone
 * rectangulaire cliquable.
 *
 * @param label     texte affiché à l'intérieur du bouton
 * @param rectangle zone rectangulaire délimitant le bouton, en pixels
 * @throws NullPointerException si {@code label} ou {@code rectangle} est
 *                              {@code null}
 */
public record Button(String label, Rectangle rectangle) {
	
	/**
   * Valide les attributs du bouton et effectue une copie défensive de sa zone
   * rectangulaire.
   *
   * @throws NullPointerException si {@code label} ou {@code rectangle} est
   *                              {@code null}
   */
	public Button {
		Objects.requireNonNull(label);
		Objects.requireNonNull(rectangle);
		rectangle = new Rectangle(rectangle);
	}
	
	/**
   * Retourne une copie de la zone rectangulaire délimitant le bouton.
   *
   * @return copie du rectangle du bouton, en pixels
   */
	@Override
	public Rectangle rectangle() {
		return new Rectangle(rectangle);
	}
	
	/**
   * Indique si le point de coordonnées données se situe à l'intérieur de la zone
   * du bouton.
   *
   * @param x abscisse du point à tester, en pixels
   * @param y ordonnée du point à tester, en pixels
   * @return {@code true} si le point est contenu dans le rectangle du bouton,
   *         {@code false} sinon
   */
	public boolean contains(int x, int y) {
		return rectangle.contains(x, y);
	}
	
	/**
   * Construit une colonne verticale de boutons centrés autour d'un point donné.
   *
   * @param labels  liste des libellés des boutons, dans l'ordre d'affichage de
   *                haut en bas
   * @param centerX abscisse du centre horizontal de la colonne, en pixels
   * @param centerY ordonnée du centre vertical de la colonne, en pixels
   * @param width   largeur de chaque bouton, en pixels
   * @param height  hauteur de chaque bouton, en pixels
   * @param space   espacement vertical entre deux boutons consécutifs, en pixels
   * @return liste non modifiable des boutons positionnés
   * @throws NullPointerException     si {@code labels} ou l'un de ses éléments
   *                                  est {@code null}
   * @throws IllegalArgumentException si l'un des paramètres numériques est
   *                                  strictement négatif
   */
	public static List<Button> centeredButtons(List<String> labels, int centerX, int centerY, int width, int height, int space) {
		Objects.requireNonNull(labels);
		if (centerX < 0 || centerY < 0 || height <= 0 || width <= 0 || space <= 0) {
			throw new IllegalArgumentException("Number parameters must be positive.");
		}
		ArrayList<Button> listButton = new ArrayList<>();
		int size = labels.size();
		int y = centerY - (size * height + (size - 1) * space) / 2;
		for(String label : labels) {
			listButton.add(new Button(label, new Rectangle(centerX - (width / 2), y, width, height)));
			y += height + space;
		}
		return List.copyOf(listButton);
	}
	
	/**
   * Construit une rangée horizontale de boutons de même taille alignés sur la
   * droite d'un bandeau supérieur et centrés verticalement dans celui-ci.
   *
   * @param labels    liste des libellés des boutons, de gauche à droite
   * @param width     largeur de chaque bouton, en pixels
   * @param height    hauteur de chaque bouton, en pixels
   * @param space     espacement horizontal entre deux boutons consécutifs et
   *                  avec le bord droit, en pixels
   * @param hudWidth  largeur totale du bandeau contenant les boutons, en pixels
   * @param hudHeight hauteur totale du bandeau contenant les boutons, en pixels
   * @return liste non modifiable des boutons positionnés
   * @throws NullPointerException     si {@code labels} ou l'un de ses éléments
   *                                  est {@code null}
   * @throws IllegalArgumentException si l'un des paramètres numériques est
   *                                  négatif ou nul
   */
  public static List<Button> alignedButtonsRight(List<String> labels, int width, int height, int space, int hudWidth, int hudHeight) {
		Objects.requireNonNull(labels);
		if (height <= 0 || width <= 0 || hudHeight <= 0 || hudWidth <= 0 || space <= 0) {
			throw new IllegalArgumentException("Number parameters must be positive.");
		}
		ArrayList<Button> listButton = new ArrayList<>();
		int size = labels.size();
		int x = hudWidth - (space * size + width * size);
		int y = hudHeight / 2 - height / 2;
		for (String label : labels) {
			listButton.add(new Button(label, new Rectangle(x, y, width, height)));
			x += width + space;
		}
		return List.copyOf(listButton);
	}
	
}
