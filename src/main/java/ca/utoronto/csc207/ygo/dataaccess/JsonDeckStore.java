package ca.utoronto.csc207.ygo.dataaccess;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.entity.DeckEntry;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import ca.utoronto.csc207.ygo.usecase.deck.DeckStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

/** Stores deck snapshots as UTF-8 JSON. */
public final class JsonDeckStore implements DeckStore {
  private final Path file;

  /** Stores deck snapshots under the user data directory. */
  public JsonDeckStore() {
    this(Path.of(System.getProperty("user.home"), ".csc207-ygo", "decks.json"));
  }

  /** Uses a specific file for deck snapshots. */
  public JsonDeckStore(Path file) {
    this.file = file.toAbsolutePath();
  }

  @Override
  public Map<UUID, Deck> loadAll() throws DataAccessException {
    if (!Files.exists(file)) {
      return new LinkedHashMap<>();
    }

    try {
      JSONObject saved = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
      if (saved.getInt("schemaVersion") != 1) {
        throw new IllegalArgumentException("Unsupported deck file version.");
      }
      JSONArray decks = saved.getJSONArray("decks");
      Map<UUID, Deck> result = new LinkedHashMap<>();
      for (int i = 0; i < decks.length(); i++) {
        JSONObject data = decks.getJSONObject(i);
        UUID id = UUID.fromString(data.getString("id"));
        Deck deck = new Deck(id, data.getString("name"), readEntries(data.getJSONArray("entries")));
        if (result.put(id, deck) != null) {
          throw new IllegalArgumentException("Duplicate deck ID.");
        }
      }
      return result;
    } catch (IOException | RuntimeException e) {
      throw new DataAccessException("Could not read saved decks.", e);
    }
  }

  private static Map<Long, DeckEntry> readEntries(JSONArray savedEntries) {
    Map<Long, DeckEntry> entries = new LinkedHashMap<>();
    for (int i = 0; i < savedEntries.length(); i++) {
      JSONObject entry = savedEntries.getJSONObject(i);
      Card card = JsonFiles.readCard(entry.getJSONObject("card"));
      if (entries.put(card.id(), new DeckEntry(card, entry.getInt("quantity"))) != null) {
        throw new IllegalArgumentException("Duplicate card in deck.");
      }
    }
    return entries;
  }

  @Override
  public void saveAll(Map<UUID, Deck> decks) throws DataAccessException {
    JSONArray savedDecks = new JSONArray();
    for (Deck deck : decks.values()) {
      JSONArray entries = new JSONArray();
      for (DeckEntry entry : deck.entries().values()) {
        entries.put(
            new JSONObject()
                .put("quantity", entry.quantity())
                .put("card", JsonFiles.writeCard(entry.card())));
      }
      savedDecks.put(
          new JSONObject()
              .put("id", deck.id().toString())
              .put("name", deck.name())
              .put("entries", entries));
    }
    JSONObject saved = new JSONObject().put("schemaVersion", 1).put("decks", savedDecks);

    try {
      JsonFiles.write(file, saved);
    } catch (IOException e) {
      throw new DataAccessException("Could not save decks.", e);
    }
  }
}
