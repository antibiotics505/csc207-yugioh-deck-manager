package ca.utoronto.csc207.ygo.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.CollectionEntry;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionInteractor;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionOutputBoundary;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionRequest;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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
  void reloadsCollectionAfterAddingAndChangingOwnedCopies() {
    Path file = directory.resolve("collection.json");
    Card card = new Card(1, "Test Dragon", "Monster", "Test", 1000, null, 4);
    List<CollectionResult> snapshots = new ArrayList<>();
    CollectionOutputBoundary output =
        new CollectionOutputBoundary() {
          @Override
          public void present(CollectionResult result) {
            snapshots.add(result);
          }

          @Override
          public void presentError(String message) {
            fail(message);
          }
        };
    CollectionInteractor collection =
        new CollectionInteractor(new JsonCollectionStore(file), output);
    collection.execute(CollectionRequest.add(card, 1));
    collection.execute(CollectionRequest.add(card, 1));
    assertEquals(1, snapshots.get(1).entries().size());
    assertEquals(2, snapshots.get(1).entries().get(card.id()).quantity());

    collection.execute(CollectionRequest.set(card.id(), 4));
    CollectionInteractor reopened = new CollectionInteractor(new JsonCollectionStore(file), output);
    reopened.execute(CollectionRequest.load());

    Map<Long, CollectionEntry> restored = snapshots.get(3).entries();
    assertEquals(1, restored.size());
    assertEquals(card.name(), restored.get(card.id()).card().name());
    assertEquals(4, restored.get(card.id()).quantity());
  }

  @Test
  void rejectsMalformedSavedData() throws Exception {
    Path file = directory.resolve("collection.json");
    Files.writeString(file, "{\"schemaVersion\":1}");
    assertThrows(DataAccessException.class, () -> new JsonCollectionStore(file).load());
  }
}
