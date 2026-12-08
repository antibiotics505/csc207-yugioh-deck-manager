package ca.utoronto.csc207.ygo.usecase.deck;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import java.util.UUID;

/** Carries a draft snapshot for edits. SAVE also carries the current name field. */
public final class DeckRequest {
  /** Operations supported by the deck editor. */
  public enum Action {
    LIST,
    OPEN,
    CREATE,
    ADD,
    ADD_TO_SAVED,
    SET,
    REMOVE,
    DELETE,
    SAVE
  }

  private final Action action;
  private final Deck draft;
  private final UUID deckId;
  private final Card card;
  private final long cardId;
  private final int quantity;
  private final String name;

  private DeckRequest(
      Action action, Deck draft, UUID deckId, Card card, long cardId, int quantity, String name) {
    this.action = action;
    this.draft = draft;
    this.deckId = deckId;
    this.card = card;
    this.cardId = cardId;
    this.quantity = quantity;
    this.name = name;
  }

  /** Requests a list of saved decks. */
  public static DeckRequest list() {
    return new DeckRequest(Action.LIST, null, null, null, 0, 0, null);
  }

  /** Requests a saved deck by ID. */
  public static DeckRequest open(UUID deckId) {
    return new DeckRequest(Action.OPEN, null, deckId, null, 0, 0, null);
  }

  /** Requests deletion of a saved deck by ID. */
  public static DeckRequest delete(UUID deckId) {
    return new DeckRequest(Action.DELETE, null, deckId, null, 0, 0, null);
  }

  /** Requests a new empty draft. */
  public static DeckRequest create() {
    return new DeckRequest(Action.CREATE, null, null, null, 0, 0, null);
  }

  /** Requests adding copies of a card to the draft. */
  public static DeckRequest add(Deck draft, Card card, int quantity) {
    return new DeckRequest(Action.ADD, draft, null, card, 0, quantity, null);
  }

  public static DeckRequest addToSaved(Card card, UUID deckId) {
    return new DeckRequest(Action.ADD_TO_SAVED, null, deckId, card, 0, 0, null);
  }

  public static DeckRequest addToNew(Card card, String name) {
    return new DeckRequest(Action.ADD_TO_SAVED, null, null, card, 0, 0, name);
  }

  /** Requests replacing the planned quantity of a card. */
  public static DeckRequest set(Deck draft, long cardId, int quantity) {
    return new DeckRequest(Action.SET, draft, null, null, cardId, quantity, null);
  }

  /** Requests removing a card from the draft. */
  public static DeckRequest remove(Deck draft, long cardId) {
    return new DeckRequest(Action.REMOVE, draft, null, null, cardId, 0, null);
  }

  /** Requests saving a draft under the supplied name. */
  public static DeckRequest save(Deck draft, String name) {
    return new DeckRequest(Action.SAVE, draft, null, null, 0, 0, name);
  }

  public Action action() {
    return action;
  }

  /** Returns the draft being edited or saved. */
  public Deck draft() {
    return draft;
  }

  /** Returns the saved deck ID for an open or delete request. */
  public UUID deckId() {
    return deckId;
  }

  /** Returns the catalog card for an add request. */
  public Card card() {
    return card;
  }

  /** Returns the entry ID for a set or remove request. */
  public long cardId() {
    return cardId;
  }

  /** Returns the number of copies passed to an add or set request. */
  public int quantity() {
    return quantity;
  }

  /** Returns the proposed name for a save request. */
  public String name() {
    return name;
  }
}
