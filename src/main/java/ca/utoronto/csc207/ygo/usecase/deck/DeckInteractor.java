package ca.utoronto.csc207.ygo.usecase.deck;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.entity.DeckEntry;
import ca.utoronto.csc207.ygo.entity.Quantity;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Edits deck drafts and saves named deck snapshots. */
public final class DeckInteractor implements DeckInputBoundary {
  private final DeckStore store;
  private final DeckOutputBoundary presenter;

  public DeckInteractor(DeckStore store, DeckOutputBoundary presenter) {
    this.store = store;
    this.presenter = presenter;
  }

  @Override
  public void execute(DeckRequest request) {
    if (request == null) {
      presenter.presentError("Request is missing.");
      return;
    }

    try {
      switch (request.action()) {
        case LIST:
          {
            Map<UUID, Deck> savedDecks = store.loadAll();
            presenter.present(new DeckResult(DeckRequest.Action.LIST, null, savedDecks));
            break;
          }

        case OPEN:
          {
            if (request.deckId() == null) {
              presenter.presentError("Choose a deck to open.");
              break;
            }

            Map<UUID, Deck> savedDecks = store.loadAll();
            Deck deck = savedDecks.get(request.deckId());

            if (deck == null) {
              presenter.presentError("The selected deck was not found.");
              break;
            }

            presenter.present(new DeckResult(DeckRequest.Action.OPEN, deck, null));
            break;
          }

        case CREATE:
          {
            Deck draft = new Deck(UUID.randomUUID(), "Untitled Deck", new LinkedHashMap<>());

            presenter.present(new DeckResult(DeckRequest.Action.CREATE, draft, null));
            break;
          }

        case ADD:
          {
            Deck draft = requireDraft(request.draft());
            Card card = request.card();

            if (card == null) {
              presenter.presentError("Choose a card to add.");
              break;
            }

            int quantity = request.quantity();
            if (quantity <= 0 || quantity > Quantity.MAX) {
              presenter.presentError("Quantity must be between 1 and 999.");
              break;
            }

            Deck updated = addCopies(draft, card, quantity);

            presenter.present(new DeckResult(DeckRequest.Action.ADD, updated, null));
            break;
          }

        case ADD_TO_SAVED:
          addToSavedDeck(request);
          break;
        case SET:
          {
            Deck draft = requireDraft(request.draft());
            DeckEntry existing = draft.entries().get(request.cardId());

            if (existing == null) {
              presenter.presentError("That card is not in the deck.");
              break;
            }

            int quantity = request.quantity();
            if (quantity <= 0 || quantity > Quantity.MAX) {
              presenter.presentError("Quantity must be between 1 and 999.");
              break;
            }

            Deck updated = draft.withEntry(existing.withQuantity(quantity));

            presenter.present(new DeckResult(DeckRequest.Action.SET, updated, null));
            break;
          }

        case REMOVE:
          {
            Deck draft = requireDraft(request.draft());

            if (!draft.entries().containsKey(request.cardId())) {
              presenter.presentError("That card is not in the deck.");
              break;
            }

            Deck updated = draft.withoutEntry(request.cardId());

            presenter.present(new DeckResult(DeckRequest.Action.REMOVE, updated, null));
            break;
          }

        case DELETE:
          deleteDeck(request.deckId());
          break;

        case SAVE:
          {
            Deck draft = requireDraft(request.draft());
            String name = request.name();

            if (name == null || name.strip().isEmpty()) {
              presenter.presentError("Deck name cannot be empty.");
              break;
            }

            Deck namedDeck = draft.withName(name.strip());

            Map<UUID, Deck> savedDecks = new LinkedHashMap<>(store.loadAll());
            savedDecks.put(namedDeck.id(), namedDeck);
            store.saveAll(savedDecks);

            presenter.present(new DeckResult(DeckRequest.Action.SAVE, namedDeck, savedDecks));
            break;
          }
        default:
          // All current deck actions are handled above.
      }
    } catch (DataAccessException e) {
      presenter.presentError(
          e.getMessage() == null ? "Could not access saved decks." : e.getMessage());
    } catch (IllegalArgumentException e) {
      presenter.presentError(e.getMessage() == null ? "Invalid deck request." : e.getMessage());
    }
  }

  private void addToSavedDeck(DeckRequest request) throws DataAccessException {
    if (request.card() == null) {
      throw new IllegalArgumentException("Choose a card to add.");
    }

    UUID deckId = request.deckId();
    if (deckId == null && (request.name() == null || request.name().isBlank())) {
      throw new IllegalArgumentException("Deck name cannot be empty.");
    }

    Map<UUID, Deck> savedDecks = new LinkedHashMap<>(store.loadAll());
    Deck target;
    if (deckId == null) {
      target = new Deck(UUID.randomUUID(), request.name(), Map.of());
    } else {
      target = savedDecks.get(deckId);
      if (target == null) {
        throw new IllegalArgumentException("The selected deck was not found.");
      }
    }

    Deck updated = addCopies(target, request.card(), 1);
    savedDecks.put(updated.id(), updated);
    store.saveAll(savedDecks);
    presenter.present(new DeckResult(DeckRequest.Action.ADD_TO_SAVED, updated, savedDecks));
  }

  private Deck addCopies(Deck deck, Card card, int copies) {
    DeckEntry existing = deck.entries().get(card.id());
    int quantity = copies;
    if (existing != null) {
      quantity += existing.quantity();
    }
    if (quantity > Quantity.MAX) {
      throw new IllegalArgumentException("A card cannot have more than 999 copies.");
    }
    return deck.withEntry(new DeckEntry(card, quantity));
  }

  private void deleteDeck(UUID deckId) throws DataAccessException {
    if (deckId == null) {
      presenter.presentError("Choose a saved deck to delete.");
      return;
    }

    Map<UUID, Deck> savedDecks = new LinkedHashMap<>(store.loadAll());
    if (savedDecks.remove(deckId) == null) {
      presenter.presentError("The selected deck was not found.");
      return;
    }

    store.saveAll(savedDecks);
    presenter.present(DeckResult.deleted(deckId, savedDecks));
  }

  private Deck requireDraft(Deck draft) {
    if (draft == null) {
      throw new IllegalArgumentException("No deck is currently open.");
    }
    return draft;
  }
}
