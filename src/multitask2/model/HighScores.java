package multitask2.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Gère la persistance et le classement des cinq meilleurs scores pour chaque
 * mode de jeu, ainsi que le déblocage progressif des modes.
 */
public final class HighScores {

  /** Nombre maximal de meilleurs scores conservés par mode de jeu. */
  private static final int MAX_SCORES = 5;
  /** Score minimal requis dans le mode précédent pour débloquer le suivant. */
  private static final int UNLOCK_SCORE = 50;

  /** Chemin du fichier utilisé pour sauvegarder les scores. */
  private final Path path;
  /** Classements triés par ordre décroissant pour chaque mode de jeu. */
  private final Map<GameMode, List<ScoreEntry>> scores;

  /**
   * Entrée du tableau des meilleurs scores associant un pseudo de trois lettres
   * à un score.
   *
   * @param name  pseudo du joueur composé de trois lettres majuscules
   * @param score score obtenu, en secondes
   */
  public record ScoreEntry(String name, int score) {

    /**
     * Valide le format du pseudo et la positivité du score.
     *
     * @throws NullPointerException     si {@code name} est {@code null}
     * @throws IllegalArgumentException si {@code name} ne contient pas
     *                                  exactement trois lettres majuscules ou si
     *                                  {@code score} est négatif
     */
    public ScoreEntry {
      Objects.requireNonNull(name);
      if (name.length() != 3 || !name.chars().allMatch(c -> c >= 'A' && c <= 'Z')) {
        throw new IllegalArgumentException("Name must be 3 uppercase letters.");
      }
      if (score < 0) {
        throw new IllegalArgumentException("Score cannot be negative.");
      }
    }
  }

  /**
   * Initialise un gestionnaire de scores vide associé au chemin fourni.
   *
   * @param path chemin du fichier de sauvegarde
   */
  private HighScores(Path path) {
    this.path = Objects.requireNonNull(path);
    this.scores = new EnumMap<>(GameMode.class);
    for (var mode : GameMode.values()) {
      scores.put(mode, new ArrayList<>());
    }
  }
  
  
  
  
  
  
}