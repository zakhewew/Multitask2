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
    
    private String toText(GameMode mode) {
    	return mode.name() + ";" + name + ";" + score;
    }
  }

  /**
   * Initialise un gestionnaire de scores vide associé au chemin fourni.
   *
   * @param path chemin du fichier de sauvegarde
   */
  public HighScores(Path path) {
    this.path = Objects.requireNonNull(path);
    this.scores = new EnumMap<>(GameMode.class);
  }
  
  private void addFromText(String text) {
  	Objects.requireNonNull(text);
  	
  	var infos = text.split(";", -1);
  	if (infos.length != 3) {
      return;
    }
  	
  	try {
      var mode = GameMode.valueOf(infos[0]);
      var score = Integer.parseInt(infos[2]);
      add(mode, new ScoreEntry(infos[1], score));
    } catch (IllegalArgumentException _) {
      // Ligne invalide ignorée
    }
  }
  
  public void save(Path path) throws IOException {
  	Objects.requireNonNull(path);
  	
  	try (var writer =  Files.newBufferedWriter(path)) {
  		for (var entry: scores.entrySet()) {
  			for (var score: entry.getValue()) {
  				writer.write(score.toText(entry.getKey()));
  				writer.newLine();
  			}
  		}
  	}
  }
  
  public void load(Path path) throws IOException {
  	Objects.requireNonNull(path);
  	scores.clear();
  	if (Files.notExists(path)) {
  		return;
  	}
  	
  	try (var reader = Files.newBufferedReader(path)) {
  		String line;
  		while ((line = reader.readLine()) != null) {
  			addFromText(line);
  		}
  	}
  }
  
  public void add(GameMode mode, ScoreEntry score) {
  	Objects.requireNonNull(mode);
  	Objects.requireNonNull(score);
  	
  	var list = scores.computeIfAbsent(mode, _ -> new ArrayList<>());
  	list.add(score);
  	// On trie par ordre décroissant
  	list.sort(Comparator.comparingInt(ScoreEntry::score).reversed());
  	// S'il y a plus de 5 scores, on enlève le dernier
  	if (list.size() > MAX_SCORES) {
  		list.removeLast();
  	}
  }
  
  
  
  
  
  
}