package ca.utoronto.csc207.ygo.entity;

import java.util.Objects;

/** A card snapshot and its owned copy count. */
public final class CollectionEntry {
  private final Card card;
  private final int quantity;

  /** Creates an entry for the number of copies owned. */
  public CollectionEntry(Card card, int quantity) {
    this.card = Objects.requireNonNull(card, "card");
    this.quantity = Quantity.requireValid(quantity);
  }

  /** Returns the owned card. */
  public Card card() {
    return card;
  }

  /** Returns the number of copies owned. */
  public int quantity() {
    return quantity;
  }

  /** Creates a replacement entry with the new owned quantity. */
  public CollectionEntry withQuantity(int quantity) {
    return new CollectionEntry(card, quantity);
  }
}
