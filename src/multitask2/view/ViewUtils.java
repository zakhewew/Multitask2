package multitask2.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import com.github.forax.zen.KeyboardEvent.Key;

/**
 * Méthodes utilitaires partagées par les différentes vues de l'application.
 */
public final class ViewUtils {

  private ViewUtils() {
  }

  /**
   * Dessine un texte centré horizontalement et verticalement dans un rectangle,
   * avec une taille de police proportionnelle à la hauteur de celui-ci.
   *
   * @param graphics    surface graphique utilisée pour le dessin
   * @param text        texte à afficher
   * @param bounds      rectangle dans lequel centrer le texte
   * @param color       couleur utilisée pour dessiner le texte
   * @param heightRatio proportion de la hauteur du rectangle utilisée comme
   *                    taille de police
   */
  public static void centerText(Graphics2D graphics, String text, Rectangle bounds, Color color, float heightRatio) {
    Objects.requireNonNull(graphics);
    Objects.requireNonNull(text);
    Objects.requireNonNull(bounds);
    Objects.requireNonNull(color);

    var fontSize = bounds.height * heightRatio;
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, fontSize));
    var fm = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
    graphics.setColor(color);
    graphics.drawString(text, x, y);
  }
  
  /**
   * Convertit une touche clavier en un libellé court adapté à l'affichage
   * dans l'interface graphique.
   *
   * @param key touche clavier à représenter
   * @return symbole ou nom court associé à la touche
   * @throws NullPointerException si {@code key} est {@code null}
   */
  public static String keyLabel(Key key) {
  	Objects.requireNonNull(key);
  	return switch (key) {
  	case LEFT -> "←";
  	case RIGHT -> "→";
  	case UP -> "↑";
  	case DOWN -> "↓";
  	case SPACE -> "SPACE";
  	case SHIFT -> "SHIFT";
		default -> key.name();
  	};
  }
}