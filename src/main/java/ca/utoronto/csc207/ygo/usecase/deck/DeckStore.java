package ca.utoronto.csc207.ygo.usecase.deck;

import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.util.Map;
import java.util.UUID;

/** Persistence boundary for named deck snapshots. */
public interface DeckStore {
  /** Returns a detached snapshot by deck UUID. A missing file is an empty library. */
  Map<UUID, Deck> loadAll() throws DataAccessException;

  /** Replaces the saved library. On failure the last committed data remains intact. */
  void saveAll(Map<UUID, Deck> decks) throws DataAccessException;
}
