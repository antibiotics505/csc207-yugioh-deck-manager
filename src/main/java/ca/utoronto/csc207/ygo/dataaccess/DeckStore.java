package ca.utoronto.csc207.ygo.dataaccess;

import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps deck snapshots in memory for the current session. */
public final class DeckStore implements ca.utoronto.csc207.ygo.usecase.deck.DeckStore {

  private Map<UUID, Deck> decks = new LinkedHashMap<>();

  @Override
  public Map<UUID, Deck> loadAll() throws DataAccessException {
    return new LinkedHashMap<>(decks);
  }

  @Override
  public void saveAll(Map<UUID, Deck> decks) throws DataAccessException {
    this.decks = new LinkedHashMap<>(decks);
  }
}
