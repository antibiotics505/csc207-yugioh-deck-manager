package ca.utoronto.csc207.ygo.dataaccess;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.CollectionEntry;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** Saves owned card quantities as JSON. */
public final class JsonCollectionStore implements CollectionStore {
  private final Path file;

  /** Uses a specific file for collection snapshots. */
  public JsonCollectionStore(Path file) {
    this.file = file.toAbsolutePath();
  }

  @Override
  public Map<Long, CollectionEntry> load() throws DataAccessException {
    Map<Long, CollectionEntry> entries = new LinkedHashMap<>();
    if (Files.notExists(file)) {
      return entries;
    }
    try {
      JSONObject saved = new JSONObject(Files.readString(file));
      if (saved.getInt("schemaVersion") != 1) {
        throw new IllegalArgumentException("Unsupported collection file version.");
      }
      JSONArray rows = saved.getJSONArray("entries");
      for (int index = 0; index < rows.length(); index++) {
        JSONObject row = rows.getJSONObject(index);
        Card card = JsonFiles.readCard(row.getJSONObject("card"));
        CollectionEntry entry = new CollectionEntry(card, row.getInt("quantity"));
        if (entries.put(card.id(), entry) != null) {
          throw new IllegalArgumentException("Duplicate card in collection.");
        }
      }
      return entries;
    } catch (IOException | RuntimeException exception) {
      throw new DataAccessException("Could not read saved collection.", exception);
    }
  }

  @Override
  public void save(Map<Long, CollectionEntry> entries) throws DataAccessException {
    JSONArray rows = new JSONArray();
    for (CollectionEntry entry : entries.values()) {
      rows.put(
          new JSONObject()
              .put("card", JsonFiles.writeCard(entry.card()))
              .put("quantity", entry.quantity()));
    }
    JSONObject saved = new JSONObject().put("schemaVersion", 1).put("entries", rows);
    try {
      JsonFiles.write(file, saved);
    } catch (IOException exception) {
      throw new DataAccessException("Could not save collection.", exception);
    }
  }
}
