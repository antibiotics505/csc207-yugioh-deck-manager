package ca.utoronto.csc207.ygo.usecase.deck;

import ca.utoronto.csc207.ygo.entity.Deck;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Carries the changes to editor state produced by a deck operation. */
public final class DeckResult {
  private final DeckRequest.Action action;
  private final Deck draft;
  private final Map<UUID, Deck> savedDecks;
  private final UUID deletedDeckId;

  /** Carries the updated draft and saved list when supplied by the operation. */
  public DeckResult(DeckRequest.Action action, Deck draft, Map<UUID, Deck> savedDecks) {
    this(action, draft, savedDecks, null);
  }

  private DeckResult(
      DeckRequest.Action action, Deck draft, Map<UUID, Deck> savedDecks, UUID deletedDeckId) {
    this.action = Objects.requireNonNull(action, "action");
    this.deletedDeckId = deletedDeckId;
    this.draft = draft;
    this.savedDecks =
        savedDecks == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(savedDecks));
  }

  /** Carries a successful deletion and the updated saved deck list. */
  public static DeckResult deleted(UUID deckId, Map<UUID, Deck> savedDecks) {
    return new DeckResult(
        DeckRequest.Action.DELETE, null, savedDecks, Objects.requireNonNull(deckId, "deckId"));
  }

  /** Returns the ID of the saved deck that was deleted, if any. */
  public Optional<UUID> deletedDeckId() {
    return Optional.ofNullable(deletedDeckId);
  }

  /** Returns the operation that produced this result. */
  public DeckRequest.Action action() {
    return action;
  }

  /** Returns the updated draft, when the operation produced one. */
  public Optional<Deck> draft() {
    return Optional.ofNullable(draft);
  }

  /** Absent means keep the prior list. An empty map clears it. */
  public Optional<Map<UUID, Deck>> savedDecks() {
    return Optional.ofNullable(savedDecks);
  }
}
