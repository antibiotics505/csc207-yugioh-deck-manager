package ca.utoronto.csc207.ygo.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.CollectionEntry;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonCollectionStoreTest {
  @TempDir Path directory;

  @Test
  void reloadsCardAndQuantityFromDisk() throws Exception {
    Path file = directory.resolve("collection.json");
    JsonCollectionStore store = new JsonCollectionStore(file);
    Card card = new Card(1, "Test Dragon", "Monster", "Test", 1000, null, 4);
    assertTrue(store.load().isEmpty());

    store.save(Map.of(card.id(), new CollectionEntry(card, 2)));

    CollectionEntry saved = new JsonCollectionStore(file).load().get(1L);
    assertEquals("Test Dragon", saved.card().name());
    assertEquals("Test", saved.card().description());
    assertEquals(1000, saved.card().attack().orElseThrow());
    assertTrue(saved.card().defense().isEmpty());
    assertEquals(2, saved.quantity());
  }

  @Test
  void rejectsMalformedSavedData() throws Exception {
    Path file = directory.resolve("collection.json");
    Files.writeString(file, "{\"schemaVersion\":1}");
    assertThrows(DataAccessException.class, () -> new JsonCollectionStore(file).load());
  }
}
