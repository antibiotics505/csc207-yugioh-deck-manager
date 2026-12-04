package ca.utoronto.csc207.ygo.entity;

import java.util.Objects;

/** A card snapshot and its planned copy count. */
public final class DeckEntry {
  private final Card card;
  private final int quantity;

  /** Creates an entry for the number of copies planned for a deck. */
  public DeckEntry(Card card, int quantity) {
    this.card = Objects.requireNonNull(card, "card");
    this.quantity = Quantity.requireValid(quantity);
  }

  /** Returns the card in the entry. */
  public Card card() {
    return card;
  }

  /** Returns the planned number of copies. */
  public int quantity() {
    return quantity;
  }

  /** Creates a replacement entry with the new planned quantity. */
  public DeckEntry withQuantity(int quantity) {
    return new DeckEntry(card, quantity);
  }
}
