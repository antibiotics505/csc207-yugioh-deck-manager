package ca.utoronto.csc207.ygo.usecase.search;

import ca.utoronto.csc207.ygo.entity.Card;
import java.util.List;

/** Carries catalog search results to the presenter. */
public final class SearchResult {
  private final List<Card> cards;
  private final boolean cached;

  /** Copies the matching cards and records their source. */
  public SearchResult(List<Card> cards, boolean cached) {
    this.cards = List.copyOf(cards);
    this.cached = cached;
  }

  /** Returns the matching cards in result order. */
  public List<Card> cards() {
    return cards;
  }

  /** Indicates whether the results came from a cache. */
  public boolean cached() {
    return cached;
  }
}
