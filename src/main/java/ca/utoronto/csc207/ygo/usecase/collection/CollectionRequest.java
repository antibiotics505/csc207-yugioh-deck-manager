package ca.utoronto.csc207.ygo.usecase.collection;

import ca.utoronto.csc207.ygo.entity.Card;

/** ADD carries a selected Card. SET and REMOVE identify an existing row by ID. */
public final class CollectionRequest {
  /** Operations supported by the collection. */
  public enum Action {
    LOAD,
    ADD,
    SET,
    REMOVE
  }

  private final Action action;
  private final Card card;
  private final long cardId;
  private final int quantity;

  private CollectionRequest(Action action, Card card, long cardId, int quantity) {
    this.action = action;
    this.card = card;
    this.cardId = cardId;
    this.quantity = quantity;
  }

  /** Requests the saved collection. */
  public static CollectionRequest load() {
    return new CollectionRequest(Action.LOAD, null, 0, 0);
  }

  /** Requests an increase in owned copies. */
  public static CollectionRequest add(Card card, int quantity) {
    return new CollectionRequest(Action.ADD, card, 0, quantity);
  }

  /** Requests a replacement owned quantity for a saved card. */
  public static CollectionRequest set(long cardId, int quantity) {
    return new CollectionRequest(Action.SET, null, cardId, quantity);
  }

  /** Requests removal of the saved card. */
  public static CollectionRequest remove(long cardId) {
    return new CollectionRequest(Action.REMOVE, null, cardId, 0);
  }

  /** Returns the requested operation. */
  public Action action() {
    return action;
  }

  /** Returns the selected catalog card for an add request. */
  public Card card() {
    return card;
  }

  /** Returns the ID targeted by a set or remove request. */
  public long cardId() {
    return cardId;
  }

  /** Returns the quantity passed to add or set. */
  public int quantity() {
    return quantity;
  }
}
