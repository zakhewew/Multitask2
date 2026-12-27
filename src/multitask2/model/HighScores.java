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

  /** Chemin du fichier utilisé pour lire et sauvegarder les scores. */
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
    
    /**
     * Sérialise cette entrée au format texte {@code MODE;NOM;SCORE}.
     *
     * @param mode mode de jeu associé à l'entrée
     * @return ligne prête à être écrite dans le fichier de sauvegarde
     */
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
  
  /**
   * Analyse une ligne au format {@code MODE;NOM;SCORE} et insère l'entrée si
   * elle est valide. Les lignes mal formées ou contenant des valeurs invalides
   * sont ignorées.
   *
   * @param text ligne brute lue depuis le fichier de sauvegarde
   * @throws NullPointerException si {@code text} est {@code null}
   */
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
  
  /**
   * Enregistre l'ensemble des classements dans le fichier associé à
   * {@link #path}, à raison d'une entrée par ligne au format
   * {@code MODE;NOM;SCORE}. En cas d'erreur d'écriture, un message est affiché
   * sur la sortie d'erreur sans interrompre le programme.
   */
  public void save() {  	
  	try (var writer =  Files.newBufferedWriter(path)) {
  		for (var entry: scores.entrySet()) {
  			for (var score: entry.getValue()) {
  				writer.write(score.toText(entry.getKey()));
  				writer.newLine();
  			}
  		}
  	}
  	catch (IOException e) {
    	System.err.println(e.getMessage()); // Affiche l'erreur à l'utilisateur
    }
  }
  
  /**
   * Réinitialise les classements en mémoire puis charge les entrées valides
   * depuis le fichier associé à {@link #path}. Ne fait rien si le fichier
   * n'existe pas ou n'est pas un fichier régulier. En cas d'erreur de lecture,
   * un message est affiché sur la sortie d'erreur sans interrompre le
   * programme.
   */
  public void load() {
  	scores.clear();
  	if (!Files.isRegularFile(path)) {
  		return;
  	}
  	
  	try (var reader = Files.newBufferedReader(path)) {
  		String line;
  		while ((line = reader.readLine()) != null) {
  			addFromText(line);
  		}
  	}
  	catch (IOException e) {
    	System.err.println(e.getMessage()); // Affiche l'erreur à l'utilisateur
    }
  }
  
  /**
   * Ajoute une entrée au classement du mode donné, trie le classement par
   * ordre décroissant et ne conserve que les {@link #MAX_SCORES} meilleurs
   * scores. Ne déclenche pas automatiquement la sauvegarde sur disque.
   *
   * @param mode  mode de jeu concerné
   * @param score entrée de score à insérer
   * @throws NullPointerException si {@code mode} ou {@code score} est
   *                              {@code null}
   */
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
  
  /**
   * Retourne le meilleur score actuellement enregistré pour le mode donné, ou
   * {@code 0} si aucun score n'est présent.
   *
   * @param mode mode de jeu recherché
   * @return meilleur score du mode, en secondes
   * @throws NullPointerException si {@code mode} est {@code null}
   */
  private int modeHighScore(GameMode mode) {
  	Objects.requireNonNull(mode);
  	
  	var list = scores.getOrDefault(mode, List.of());
  	return !list.isEmpty() ? list.getFirst().score() : 0;
  }
  
  /**
   * Indique si le mode de jeu fourni est débloqué d'après les meilleurs scores
   * enregistrés : {@link GameMode#STANDARD} est toujours accessible,
   * {@link GameMode#CHALLENGE} requiert au moins {@link #UNLOCK_SCORE} en
   * mode standard, et {@link GameMode#SWITCH} requiert au moins
   * {@link #UNLOCK_SCORE} en mode challenge.
   *
   * @param mode mode de jeu à vérifier
   * @return {@code true} si le mode est débloqué, {@code false} sinon
   * @throws NullPointerException si {@code mode} est {@code null}
   */
  public boolean isUnlocked(GameMode mode) {
  	Objects.requireNonNull(mode);
  	
  	return switch(mode) {
  	case STANDARD -> true;
  	case CHALLENGE -> modeHighScore(GameMode.STANDARD) >= UNLOCK_SCORE;
  	case SWITCH -> modeHighScore(GameMode.CHALLENGE) >= UNLOCK_SCORE;
  	};
  }
  
  /**
   * Retourne la liste des meilleurs scores enregistrés pour un mode de jeu
   * donné, triée du meilleur au moins bon score.
   *
   * @param mode mode de jeu recherché
   * @return copie non modifiable du classement, éventuellement vide
   * @throws NullPointerException si {@code mode} est {@code null}
   */
  public List<ScoreEntry> scores(GameMode mode) {
  	Objects.requireNonNull(mode);
  	return List.copyOf(scores.getOrDefault(mode, List.of()));
  }
  
  /**
   * Indique si le score donné est éligible au classement des
   * {@link #MAX_SCORES} meilleurs scores du mode précisé. Un score nul est
   * refusé.
   *
   * @param mode     mode de jeu joué
   * @param newScore score obtenu en fin de partie, en secondes
   * @return {@code true} si le score est strictement positif et intègre le top
   *         {@link #MAX_SCORES}, {@code false} sinon
   * @throws NullPointerException     si {@code mode} est {@code null}
   * @throws IllegalArgumentException si {@code newScore} est négatif
   */
  public boolean inTopFive(GameMode mode, int newScore) {
  	Objects.requireNonNull(mode);
  	if (newScore < 0) {
  		throw new IllegalArgumentException("Score can't be negative.");
  	}
  	
  	var list = scores.getOrDefault(mode, List.of());
  	return newScore > 0 && (list.size() < MAX_SCORES || list.getLast().score() < newScore);
  }
  
  
  
  
  
  
}