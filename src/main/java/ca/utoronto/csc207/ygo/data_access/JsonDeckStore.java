package ca.utoronto.csc207.ygo.data_access;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.entity.DeckEntry;
import ca.utoronto.csc207.ygo.use_case.DataAccessException;
import ca.utoronto.csc207.ygo.use_case.deck.DeckStore;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Stores deck snapshots as UTF-8 JSON. */
public final class JsonDeckStore implements DeckStore {
    private final Path file;

    public JsonDeckStore() {
        this(Path.of(System.getProperty("user.home"), ".csc207-ygo", "decks.json"));
    }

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
            JSONObject data = entry.getJSONObject("card");
            Card card = new Card(data.getLong("id"), data.getString("name"),
                    data.getString("type"), data.getString("description"),
                    optionalInt(data, "atk"), optionalInt(data, "def"), optionalInt(data, "level"));
            if (entries.put(card.id(), new DeckEntry(card, entry.getInt("quantity"))) != null) {
                throw new IllegalArgumentException("Duplicate card in deck.");
            }
        }
        return entries;
    }

    private static Integer optionalInt(JSONObject card, String key) {
        return card.isNull(key) ? null : card.getInt(key);
    }

    @Override
    public void saveAll(Map<UUID, Deck> decks) throws DataAccessException {
        JSONArray savedDecks = new JSONArray();
        for (Deck deck : decks.values()) {
            JSONArray entries = new JSONArray();
            for (DeckEntry entry : deck.entries().values()) {
                Card card = entry.card();
                JSONObject data = new JSONObject()
                        .put("id", card.id())
                        .put("name", card.name())
                        .put("type", card.type())
                        .put("description", card.description())
                        .put("atk", card.attack().isPresent() ? card.attack().getAsInt() : null)
                        .put("def", card.defense().isPresent() ? card.defense().getAsInt() : null)
                        .put("level", card.level().isPresent() ? card.level().getAsInt() : null);
                entries.put(new JSONObject().put("quantity", entry.quantity()).put("card", data));
            }
            savedDecks.put(new JSONObject().put("id", deck.id().toString())
                    .put("name", deck.name()).put("entries", entries));
        }
        JSONObject saved = new JSONObject().put("schemaVersion", 1).put("decks", savedDecks);

        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "decks-", ".tmp");
            Files.writeString(temporary, saved.toString(2), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not save decks.", e);
        } finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* Best-effort temporary-file cleanup. */ }
            }
        }
    }
}
