package multitask2.model;

/**
 * Définit les différents modes de jeu disponibles et les paramètres qui
 * pilotent l'apparition et le contrôle des mini-jeux.
 *
 * <p>
 * Chaque mode configure le nombre maximal de mini-jeux lancés, le mélange
 * éventuel de leur ordre, l'intervalle d'activation entre deux mini-jeux ainsi
 * que le fonctionnement en contrôle unique ou simultané.
 * </p>
 */
public enum GameMode {

  /**
   * Mode standard : les mini-jeux sont lancés dans leur ordre fixe, en
   * commençant par un seul jeu puis en en ajoutant un nouveau toutes les 10
   * secondes jusqu'à ce que tous soient actifs.
   */
  STANDARD(Integer.MAX_VALUE, false, 10, false),

  /**
   * Mode challenge : trois mini-jeux distincts, tirés au hasard, sont actifs
   * dès le début de la partie.
   */
  CHALLENGE(3, true, 0, false),

  /**
   * Mode switch : tous les mini-jeux sont actifs dès le début de la partie,
   * mais le joueur n'en contrôle qu'un seul à la fois et le contrôle bascule
   * régulièrement.
   */
  SWITCH(Integer.MAX_VALUE, false, 0, true);

  /**
   * Nombre maximal de mini-jeux utilisés dans ce mode
   * ({@link Integer#MAX_VALUE} pour tous les mini-jeux disponibles).
   */
  private final int maxGames;
  /** Indique si l'ordre des mini-jeux est mélangé au début de la partie. */
  private final boolean shuffle;
  /** Intervalle de temps entre l'activation de deux mini-jeux, en secondes. */
  private final int activationInterval;
  /** Indique si un seul mini-jeu actif est contrôlé à la fois. */
  private final boolean singleControl;

  /**
   * Initialise un mode de jeu avec ses paramètres de configuration.
   *
   * @param maxGames           nombre maximal de mini-jeux utilisés (strictement
   *                           positif)
   * @param shuffle            {@code true} pour mélanger l'ordre des mini-jeux,
   *                           {@code false} pour conserver l'ordre défini
   * @param activationInterval délai entre deux activations successives, en
   *                           secondes (positif ou nul)
   * @param singleControl      {@code true} pour ne contrôler qu'un seul
   *                           mini-jeu à la fois, {@code false} pour les
   *                           contrôler tous simultanément
   * @throws IllegalArgumentException si {@code maxGames} est inférieur ou égal
   *                                  à {@code 0}, ou si
   *                                  {@code activationInterval} est négatif
   */
  private GameMode(int maxGames, boolean shuffle, int activationInterval, boolean singleControl) {
    if (maxGames <= 0 || activationInterval < 0) {
      throw new IllegalArgumentException("maxGames <= 0 or activationInterval < 0");
    }
    this.maxGames = maxGames;
    this.activationInterval = activationInterval;
    this.shuffle = shuffle;
    this.singleControl = singleControl;
  }

  /**
   * Retourne le nombre maximal de mini-jeux inclus dans une partie de ce mode.
   *
   * @return nombre maximal de mini-jeux ({@link Integer#MAX_VALUE} si aucune
   *         limite n'est fixée)
   */
  public int maxGames() {
    return this.maxGames;
  }

  /**
   * Indique si la liste des mini-jeux doit être mélangée avant le lancement de
   * la partie.
   *
   * @return {@code true} si les mini-jeux sont tirés dans un ordre aléatoire,
   *         {@code false} sinon
   */
  public boolean shuffle() {
    return this.shuffle;
  }

  /**
   * Retourne l'intervalle d'activation séparant deux mini-jeux consécutifs.
   *
   * @return durée en secondes entre deux activations ({@code 0} si tous les
   *         mini-jeux démarrent immédiatement)
   */
  public int activationInterval() {
    return this.activationInterval;
  }

  /**
   * Indique si le mode fonctionne en contrôle unique.
   *
   * @return {@code true} si un seul mini-jeu actif est contrôlé à la fois,
   *         {@code false} si tous sont contrôlés simultanément
   */
  public boolean singleControl() {
    return this.singleControl;
  }
}