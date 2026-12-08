package ca.utoronto.csc207.ygo.usecase.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.utoronto.csc207.ygo.dataaccess.JsonDeckStore;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckController;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckPresenter;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckViewModel;
import ca.utoronto.csc207.ygo.view.DeckPanel;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DeleteDeckFlowTest {
  @TempDir Path tempDirectory;

  @Test
  void deletingOpenDeckClearsDraftAndPersistsOnlyTheIntendedDeletion() throws Exception {
    Path file = tempDirectory.resolve("decks.json");
    DeckViewModel model = new DeckViewModel();
    DeckController controller = controller(file, model);
    Deck keep = createAndSave(controller, model);
    Deck remove = createAndSave(controller, model); // Deliberately uses the same name.

    controller.deleteDeck(remove.id());

    assertTrue(model.currentDraft().isEmpty());
    assertEquals(Set.of(keep.id()), model.savedDecks().keySet());
    assertEquals(Set.of(keep.id()), new JsonDeckStore(file).loadAll().keySet());
    assertTrue(model.errorMessage().isEmpty());
    controller.openDeck(remove.id());
    assertEquals("The selected deck was not found.", model.errorMessage().orElseThrow());

    controller.openDeck(keep.id());
    controller.deleteDeck(keep.id());
    assertTrue(model.currentDraft().isEmpty());
    assertTrue(model.savedDecks().isEmpty());
    assertTrue(new JsonDeckStore(file).loadAll().isEmpty());
  }

  @Test
  void deletingAnotherSavedDeckDoesNotDiscardAnUnrelatedDraft() {
    Path file = tempDirectory.resolve("decks.json");
    DeckViewModel model = new DeckViewModel();
    DeckController controller = controller(file, model);
    Deck saved = createAndSave(controller, model);
    controller.createDeck();
    Deck draft = model.currentDraft().orElseThrow();

    controller.deleteDeck(saved.id());

    assertEquals(draft.id(), model.currentDraft().orElseThrow().id());
    assertFalse(model.savedDecks().containsKey(saved.id()));
  }

  @Test
  void deleteButtonIsEnabledOnlyWhileASavedDeckIsOpen() throws Exception {
    Path file = tempDirectory.resolve("decks.json");
    SwingUtilities.invokeAndWait(
        () -> {
          DeckViewModel model = new DeckViewModel();
          DeckController controller = controller(file, model);
          DeckPanel panel = new DeckPanel(model, controller);
          JButton delete = findDeleteButton(panel);

          assertFalse(delete.isEnabled());
          controller.createDeck();
          assertFalse(delete.isEnabled());
          Deck saved = createAndSave(controller, model);
          assertTrue(delete.isEnabled());
          controller.createDeck();
          assertFalse(delete.isEnabled());
          controller.openDeck(saved.id());
          assertTrue(delete.isEnabled());
          controller.deleteDeck(saved.id());
          assertFalse(delete.isEnabled());
        });
  }

  private static JButton findDeleteButton(Container parent) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JButton && "Delete Deck".equals(((JButton) component).getText())) {
        return (JButton) component;
      }
      if (component instanceof Container) {
        JButton match = findDeleteButton((Container) component);
        if (match != null) {
          return match;
        }
      }
    }
    return null;
  }

  private static DeckController controller(Path file, DeckViewModel model) {
    return new DeckController(new DeckInteractor(new JsonDeckStore(file), new DeckPresenter(model)));
  }

  private static Deck createAndSave(DeckController controller, DeckViewModel model) {
    controller.createDeck();
    controller.saveDeck(model.currentDraft().orElseThrow(), "Demo");
    return model.currentDraft().orElseThrow();
  }
}
