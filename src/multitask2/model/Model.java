package multitask2.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import multitask2.controller.Input;

/**
 * Modèle central de la partie : conserve les mini-jeux, les active à leur
 * échéance et fait évoluer ceux qui sont contrôlés.
 *
 * <p>
 * Le temps de partie augmente à chaque appel réussi à
 * {@link #update(double, Input)}. Le niveau de difficulté propre à chaque
 * mini-jeu augmente linéairement depuis son instant d'activation, à raison
 * d'une unité toutes les 5 secondes. En mode contrôle unique, un seul mini-jeu
 * actif évolue à la fois et le contrôle bascule toutes les
 * {@link #SWITCH_INTERVAL} secondes ; les autres mini-jeux restent en pause.
 * </p>
 */
public final class Model {

  /** Durée entre deux changements de mini-jeu contrôlé, en secondes. */
  private static final double SWITCH_INTERVAL = 5.0;

  /** Mini-jeux enregistrés, dans leur ordre d'ajout. */
  private final List<Slot> slots;
  /** Temps cumulé depuis le début du modèle, en secondes. */
  private double elapsedTime;

  /** Indique si un seul mini-jeu actif est contrôlé à la fois. */
  private final boolean singleControl;
  /** Temps écoulé depuis la dernière bascule de contrôle, en secondes. */
  private double switchTimer;
  /** Emplacement actuellement contrôlé en mode contrôle unique, ou {@code null}. */
  private Slot controlledSlot;
  /** Générateur utilisé pour choisir le prochain mini-jeu contrôlé. */
  private final Random random;

  /**
   * Crée un modèle vide dont le temps écoulé est nul et où tous les mini-jeux
   * actifs sont contrôlés simultanément.
   */
  public Model() {
    this(false);
  }

  /**
   * Crée un modèle vide dont le temps écoulé est nul.
   *
   * @param singleControl {@code true} pour activer le mode contrôle unique (un
   *                      seul mini-jeu actif évolue à la fois, les autres
   *                      restent en pause), {@code false} pour contrôler tous
   *                      les mini-jeux actifs simultanément
   */
  public Model(boolean singleControl) {
    slots = new ArrayList<>();
    this.singleControl = singleControl;
    this.random = new Random();
    super();
  }

  /**
   * Ajoute un mini-jeu et son instant d'activation au modèle.
   *
   * @param game           mini-jeu à enregistrer
   * @param activationTime instant d'activation depuis le début de la partie, en
   *                       secondes
   * @throws NullPointerException     si {@code game} est {@code null}
   * @throws IllegalArgumentException si {@code activationTime} est négatif
   */
  public void addGame(Game game, int activationTime) {
    Objects.requireNonNull(game);
    if (activationTime < 0) {
      throw new IllegalArgumentException("Activation time cannot be negative.");
    }
    slots.add(new Slot(game, activationTime));
  }

  /**
   * Avance le temps de la partie, active les mini-jeux arrivés à échéance et
   * met à jour les mini-jeux contrôlés.
   *
   * <p>
   * Lorsque {@link #singleControl()} vaut {@code true}, la main passe d'un
   * mini-jeu actif à un autre toutes les {@link #SWITCH_INTERVAL} secondes et
   * les autres mini-jeux restent en pause. La difficulté transmise à chaque jeu
   * vaut le temps écoulé depuis son activation divisé par 5. Dès qu'un mini-jeu
   * renvoie {@code false}, la mise à jour s'arrête et la méthode signale la fin
   * de la partie.
   * </p>
   *
   * @param dt    durée à ajouter au temps de partie, en secondes
   * @param input état courant des entrées clavier
   * @return {@code true} si tous les mini-jeux mis à jour autorisent la
   *         poursuite de la partie, {@code false} dès qu'un mini-jeu signale un
   *         échec
   * @throws IllegalArgumentException si {@code dt} est négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  public boolean update(double dt, Input input) {
    if (dt < 0) {
      throw new IllegalArgumentException("Time difference cannot be negative.");
    }
    Objects.requireNonNull(input);
    elapsedTime += dt;
    activateSlots();
    if (singleControl) {
      updateSwitch(dt);
    }
    return updateControlledSlots(dt, input);
  }

  /**
   * Met à jour les emplacements actuellement contrôlés et s'arrête au premier
   * mini-jeu signalant une défaite.
   *
   * @param dt    durée du pas de simulation, en secondes
   * @param input état courant des entrées clavier
   * @return {@code true} si tous les mini-jeux mis à jour autorisent la
   *         poursuite de la partie, {@code false} sinon
   */
  private boolean updateControlledSlots(double dt, Input input) {
    for (var slot : slots) {
      if (!isControlled(slot)) {
        continue;
      }
      var difficulty = (elapsedTime - slot.activationTime()) / 5;
      if (!slot.game().update(dt, input, difficulty)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Indique si l'emplacement fourni est actuellement contrôlé et mis à jour.
   *
   * @param slot emplacement de mini-jeu à tester
   * @return {@code false} si l'emplacement n'est pas actif ; sinon {@code true}
   *         en mode simultané, ou s'il s'agit de l'emplacement sélectionné en
   *         mode contrôle unique
   * @throws NullPointerException si {@code slot} est {@code null}
   */
  public boolean isControlled(Slot slot) {
    Objects.requireNonNull(slot);
    if (!slot.active()) {
      return false;
    }
    if (!singleControl) {
      return true;
    }
    return slot == controlledSlot;
  }

  /**
   * Active tous les emplacements inactifs dont l'instant d'activation est
   * atteint.
   */
  private void activateSlots() {
    for (var slot : slots) {
      if (!slot.active() && elapsedTime >= slot.activationTime()) {
        slot.start();
      }
    }
  }

  /**
   * Initialise ou transfère le contrôle vers un autre mini-jeu actif dès que
   * {@link #SWITCH_INTERVAL} secondes se sont écoulées.
   *
   * @param dt durée du pas de simulation, en secondes
   */
  private void updateSwitch(double dt) {
    var candidates = slots.stream().filter(Slot::active).filter(s -> s != controlledSlot).toList();
    if (candidates.isEmpty()) {
      return;
    }
    if (controlledSlot == null) {
      controlledSlot = candidates.getFirst();
      return;
    }
    switchTimer += dt;
    if (switchTimer >= SWITCH_INTERVAL) {
      var index = random.nextInt(candidates.size());
      controlledSlot = candidates.get(index);
      switchTimer -= SWITCH_INTERVAL;
    }
  }

  /**
   * Retourne la liste des emplacements de mini-jeux dans l'ordre de leur
   * enregistrement.
   *
   * <p>
   * La liste retournée ne peut pas être modifiée par l'appelant, mais elle
   * reflète les modifications ultérieures de la liste interne du modèle.
   * </p>
   *
   * @return vue non modifiable de la liste des emplacements
   */
  public List<Slot> slots() {
    return Collections.unmodifiableList(slots);
  }

  /**
   * Retourne le temps de partie écoulé, tronqué à la seconde entière inférieure.
   *
   * @return nombre de secondes entières écoulées depuis le début de la partie
   */
  public int time() {
    return (int) elapsedTime;
  }

  /**
   * Indique si le modèle fonctionne en mode contrôle unique.
   *
   * @return {@code true} si un seul mini-jeu actif est contrôlé à la fois,
   *         {@code false} sinon
   */
  public boolean singleControl() {
    return singleControl;
  }

  /**
   * Retourne le temps restant avant le prochain changement de mini-jeu
   * contrôlé. Cette valeur n'est pertinente que lorsque
   * {@link #singleControl()} vaut {@code true}.
   *
   * @return durée restante en secondes, bornée à {@code 0} au minimum
   */
  public double timeUntilSwitch() {
    return Math.max(0, SWITCH_INTERVAL - switchTimer);
  }
}