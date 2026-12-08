package ca.utoronto.csc207.ygo.usecase.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.entity.DeckEntry;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeckInteractorTest {
  private static final Card CARD =
      new Card(123L, "Test Dragon", "Monster", "A test card", 1000, 800, 4);

  @Test
  void createReturnsAnEmptyDraftWithFreshId() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.create());

    Deck draft = fixture.output.result.draft().orElseThrow();
    assertNotNull(draft.id());
    assertEquals("Untitled Deck", draft.name());
    assertTrue(draft.entries().isEmpty());
    assertFalse(fixture.output.error != null);
  }

  @Test
  void addIncrementsQuantityForAnExistingCard() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 2);

    fixture.interactor.execute(DeckRequest.add(draft, CARD, 3));

    Deck updated = fixture.output.result.draft().orElseThrow();
    assertEquals(5, updated.entries().get(CARD.id()).quantity());
    assertEquals(5, updated.totalCopies());
  }

  @Test
  void saveStoresNamedDeckAndOpenReturnsIt() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 2);

    fixture.interactor.execute(DeckRequest.save(draft, "  My Deck  "));
    fixture.interactor.execute(DeckRequest.open(draft.id()));

    Deck reopened = fixture.output.result.draft().orElseThrow();
    assertEquals("My Deck", reopened.name());
    assertEquals(2, reopened.entries().get(CARD.id()).quantity());
  }

  @Test
  void blankSaveNameReportsErrorAndDoesNotSave() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 1);

    fixture.interactor.execute(DeckRequest.save(draft, "  "));

    assertNotNull(fixture.output.error);
    assertTrue(fixture.store.decks.isEmpty());
  }

  @Test
  void setReplacesExistingCardQuantity() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 2);

    fixture.interactor.execute(DeckRequest.set(draft, CARD.id(), 4));

    Deck updated = fixture.output.result.draft().orElseThrow();
    assertEquals(4, updated.entries().get(CARD.id()).quantity());
  }

  @Test
  void removeDeletesExistingCard() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 2);

    fixture.interactor.execute(DeckRequest.remove(draft, CARD.id()));

    Deck updated = fixture.output.result.draft().orElseThrow();
    assertTrue(updated.entries().isEmpty());
    assertEquals(0, updated.totalCopies());
  }

  @Test
  void addRejectsQuantityAboveLimit() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.add(deckWith(CARD, 1), CARD, 1000));

    assertNotNull(fixture.output.error);
    assertTrue(fixture.store.decks.isEmpty());
  }

  @Test
  void openMissingDeckReportsError() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.open(UUID.randomUUID()));

    assertNotNull(fixture.output.error);
    assertTrue(fixture.output.result == null);
  }

  @Test
  void saveFailureReportsErrorAndKeepsStoreUnchanged() {
    Fixture fixture = new Fixture();
    fixture.store.failOnSave = true;

    fixture.interactor.execute(DeckRequest.save(deckWith(CARD, 1), "My Deck"));

    assertNotNull(fixture.output.error);
    assertTrue(fixture.store.decks.isEmpty());
  }

  @Test
  void listReportsSavedDecksWithoutChangingTheDraft() {
    Fixture fixture = new Fixture();
    Deck deck = deckWith(CARD, 2);
    fixture.store.decks.put(deck.id(), deck);

    fixture.interactor.execute(DeckRequest.list());

    assertEquals(DeckRequest.Action.LIST, fixture.output.result.action());
    assertTrue(fixture.output.result.draft().isEmpty());
    assertEquals(Map.of(deck.id(), deck), fixture.output.result.savedDecks().orElseThrow());
  }

  @Test
  void rejectsKeepingMoreThan999Copies() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 999);
    fixture.interactor.execute(DeckRequest.add(draft, CARD, 1));
    assertEquals("A card cannot have more than 999 copies.", fixture.output.error);
    assertEquals(999, draft.totalCopies());
  }

  @Test
  void reportsMissingInputs() {
    Fixture fixture = new Fixture();
    fixture.interactor.execute(null);
    assertEquals("Request is missing.", fixture.output.error);
    fixture.interactor.execute(DeckRequest.open(null));
    assertEquals("Choose a deck to open.", fixture.output.error);
    fixture.interactor.execute(DeckRequest.add(deckWith(CARD, 1), null, 1));
    assertEquals("Choose a card to add.", fixture.output.error);
    fixture.interactor.execute(DeckRequest.add(null, CARD, 1));
    assertEquals("No deck is currently open.", fixture.output.error);
  }

  @Test
  void rejectsInvalidEdits() {
    Fixture fixture = new Fixture();
    Deck draft = deckWith(CARD, 2);
    fixture.interactor.execute(DeckRequest.set(draft, 999, 1));
    assertEquals("That card is not in the deck.", fixture.output.error);
    fixture.interactor.execute(DeckRequest.set(draft, CARD.id(), 0));
    assertEquals("Quantity must be between 1 and 999.", fixture.output.error);
    fixture.interactor.execute(DeckRequest.remove(draft, 999));
    assertEquals("That card is not in the deck.", fixture.output.error);
    assertEquals(2, draft.totalCopies());
  }

  @Test
  void addToSavedIncrementsTheLatestStoredQuantityAndKeepsOtherDecks() {
    Fixture fixture = new Fixture();
    Deck target = deckWith(CARD, 2);
    Deck other =
        new Deck(UUID.randomUUID(), "Other", Map.of(CARD.id(), new DeckEntry(CARD, 4)));
    fixture.store.decks.put(target.id(), target);
    fixture.store.decks.put(other.id(), other);

    fixture.interactor.execute(DeckRequest.addToSaved(CARD, target.id()));
    fixture.interactor.execute(DeckRequest.addToSaved(CARD, target.id()));

    assertEquals(4, fixture.store.decks.get(target.id()).entries().get(CARD.id()).quantity());
    assertEquals(other, fixture.store.decks.get(other.id()));
    assertEquals(DeckRequest.Action.ADD_TO_SAVED, fixture.output.result.action());
    assertEquals(fixture.store.decks, fixture.output.result.savedDecks().orElseThrow());
  }

  @Test
  void addToNewSavesOneCopyUnderTheTrimmedName() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.addToNew(CARD, "  Collection Deck  "));

    assertEquals(1, fixture.store.decks.size());
    Deck saved = fixture.store.decks.values().iterator().next();
    assertEquals("Collection Deck", saved.name());
    assertEquals(1, saved.entries().get(CARD.id()).quantity());
  }

  @Test
  void addToNewRejectsBlankName() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.addToNew(CARD, "  "));

    assertEquals("Deck name cannot be empty.", fixture.output.error);
    assertTrue(fixture.store.decks.isEmpty());
  }

  @Test
  void addToSavedRejectsMissingDeck() {
    Fixture fixture = new Fixture();

    fixture.interactor.execute(DeckRequest.addToSaved(CARD, UUID.randomUUID()));

    assertEquals("The selected deck was not found.", fixture.output.error);
    assertTrue(fixture.store.decks.isEmpty());
  }

  @Test
  void addToSavedKeepsTheLastSavedDeckWhenWritingFails() {
    Fixture fixture = new Fixture();
    Deck target = deckWith(CARD, 2);
    fixture.store.decks.put(target.id(), target);
    fixture.store.failOnSave = true;

    fixture.interactor.execute(DeckRequest.addToSaved(CARD, target.id()));

    assertEquals("Simulated storage failure.", fixture.output.error);
    assertEquals(Map.of(target.id(), target), fixture.store.decks);
  }

  @Test
  void addToSavedRejectsACardAtTheQuantityLimit() {
    Fixture fixture = new Fixture();
    Deck target = deckWith(CARD, 999);
    fixture.store.decks.put(target.id(), target);

    fixture.interactor.execute(DeckRequest.addToSaved(CARD, target.id()));

    assertEquals("A card cannot have more than 999 copies.", fixture.output.error);
    assertEquals(Map.of(target.id(), target), fixture.store.decks);
  }

  @Test
  void deleteMissingDeckReportsErrorWithoutChangingOtherDecks() {
    Fixture fixture = new Fixture();
    Deck other = deckWith(CARD, 1);
    fixture.store.decks.put(other.id(), other);

    fixture.interactor.execute(DeckRequest.delete(UUID.randomUUID()));

    assertEquals("The selected deck was not found.", fixture.output.error);
    assertEquals(Map.of(other.id(), other), fixture.store.decks);
  }

  @Test
  void deleteWriteFailureReportsErrorAndKeepsTheSavedDeck() {
    Fixture fixture = new Fixture();
    Deck deck = deckWith(CARD, 2);
    fixture.store.decks.put(deck.id(), deck);
    fixture.store.failOnSave = true;

    fixture.interactor.execute(DeckRequest.delete(deck.id()));

    assertEquals("Simulated storage failure.", fixture.output.error);
    assertEquals(Map.of(deck.id(), deck), fixture.store.decks);
  }

  private static Deck deckWith(Card card, int quantity) {
    Map<Long, DeckEntry> entries = new LinkedHashMap<>();
    entries.put(card.id(), new DeckEntry(card, quantity));
    return new Deck(UUID.randomUUID(), "Draft", entries);
  }

  private static final class Fixture {
    private final FakeStore store = new FakeStore();
    private final RecordingOutput output = new RecordingOutput();
    private final DeckInteractor interactor = new DeckInteractor(store, output);
  }

  private static final class FakeStore implements DeckStore {
    private Map<UUID, Deck> decks = new LinkedHashMap<>();
    private boolean failOnSave;

    @Override
    public Map<UUID, Deck> loadAll() {
      return new LinkedHashMap<>(decks);
    }

    @Override
    public void saveAll(Map<UUID, Deck> decks) throws DataAccessException {
      if (failOnSave) {
        throw new DataAccessException("Simulated storage failure.");
      }
      this.decks = new LinkedHashMap<>(decks);
    }
  }

  private static final class RecordingOutput implements DeckOutputBoundary {
    private DeckResult result;
    private String error;

    @Override
    public void present(DeckResult result) {
      this.result = result;
      this.error = null;
    }

    @Override
    public void presentError(String message) {
      this.error = message;
      this.result = null;
    }
  }
}
