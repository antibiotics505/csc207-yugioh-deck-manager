package ca.utoronto.csc207.ygo.entity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** A deck snapshot. Each map key must equal the corresponding card ID. */
public final class Deck {
  private final UUID id;
  private final String name;
  private final Map<Long, DeckEntry> entries;

  /** Creates a named deck snapshot with entries keyed by card ID. */
  public Deck(UUID id, String name, Map<Long, DeckEntry> entries) {
    this.id = Objects.requireNonNull(id, "id");
    this.name = Objects.requireNonNull(name, "name").strip();
    if (this.name.isEmpty()) {
      throw new IllegalArgumentException("Deck name must not be blank.");
    }
    Map<Long, DeckEntry> copy = new LinkedHashMap<>(entries);
    for (Map.Entry<Long, DeckEntry> entry : copy.entrySet()) {
      long cardId = Objects.requireNonNull(entry.getKey(), "card ID");
      if (cardId != entry.getValue().card().id()) {
        throw new IllegalArgumentException("Entry key must match the card ID.");
      }
    }
    this.entries = Collections.unmodifiableMap(copy);
  }

  /** Returns the stable deck ID. */
  public UUID id() {
    return id;
  }

  /** Returns the display name of the deck. */
  public String name() {
    return name;
  }

  /** Returns an immutable map of the planned cards. */
  public Map<Long, DeckEntry> entries() {
    return entries;
  }

  /** Returns a deck snapshot with the supplied entry added or replaced. */
  public Deck withEntry(DeckEntry entry) {
    Map<Long, DeckEntry> updated = new LinkedHashMap<>(entries);
    updated.put(entry.card().id(), entry);
    return new Deck(id, name, updated);
  }

  /** Returns a deck snapshot with the indicated card removed. */
  public Deck withoutEntry(long cardId) {
    Map<Long, DeckEntry> updated = new LinkedHashMap<>(entries);
    updated.remove(cardId);
    return new Deck(id, name, updated);
  }

  /** Returns a deck snapshot with the supplied name. */
  public Deck withName(String name) {
    return new Deck(id, name, entries);
  }

  /** Returns the sum of the planned quantities. */
  public int totalCopies() {
    return entries.values().stream().mapToInt(DeckEntry::quantity).sum();
  }
}
