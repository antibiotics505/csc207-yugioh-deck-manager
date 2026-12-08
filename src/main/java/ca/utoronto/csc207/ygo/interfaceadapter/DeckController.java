package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.usecase.deck.DeckInputBoundary;
import ca.utoronto.csc207.ygo.usecase.deck.DeckRequest;
import java.util.UUID;

/** Dispatches deck requests from the editor. */
public final class DeckController {
  private final DeckInputBoundary interactor;

  public DeckController(DeckInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Requests the saved deck list. */
  public void listDecks() {
    interactor.execute(DeckRequest.list());
  }

  /** Opens the saved deck with the given ID. */
  public void openDeck(UUID deckId) {
    interactor.execute(DeckRequest.open(deckId));
  }

  /** Deletes the saved deck with the given ID. */
  public void deleteDeck(UUID deckId) {
    interactor.execute(DeckRequest.delete(deckId));
  }

  /** Starts an empty deck draft. */
  public void createDeck() {
    interactor.execute(DeckRequest.create());
  }

  /** Adds copies of a card to the draft. */
  public void addCard(
      ca.utoronto.csc207.ygo.entity.Deck draft,
      ca.utoronto.csc207.ygo.entity.Card card,
      int quantity) {
    interactor.execute(DeckRequest.add(draft, card, quantity));
  }

  public void addToSavedDeck(Card card, UUID deckId) {
    interactor.execute(DeckRequest.addToSaved(card, deckId));
  }

  public void addToNewDeck(Card card, String name) {
    interactor.execute(DeckRequest.addToNew(card, name));
  }

  /** Replaces the planned copy count for the card. */
  public void setCardQuantity(ca.utoronto.csc207.ygo.entity.Deck draft, long cardId, int quantity) {
    interactor.execute(DeckRequest.set(draft, cardId, quantity));
  }

  /** Removes the card from the draft. */
  public void removeCard(ca.utoronto.csc207.ygo.entity.Deck draft, long cardId) {
    interactor.execute(DeckRequest.remove(draft, cardId));
  }

  /** Saves the draft using the current name field. */
  public void saveDeck(ca.utoronto.csc207.ygo.entity.Deck draft, String name) {
    interactor.execute(DeckRequest.save(draft, name));
  }
}
