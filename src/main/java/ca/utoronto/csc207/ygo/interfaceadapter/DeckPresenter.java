package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.usecase.deck.DeckOutputBoundary;
import ca.utoronto.csc207.ygo.usecase.deck.DeckRequest;
import ca.utoronto.csc207.ygo.usecase.deck.DeckResult;

/** Applies deck use case results to the editor view model. */
public final class DeckPresenter implements DeckOutputBoundary {
  private final DeckViewModel viewModel;

  /** Uses the view model shared with the deck editor. */
  public DeckPresenter(DeckViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void present(DeckResult result) {
    if (result.action() == DeckRequest.Action.ADD_TO_SAVED) {
      result.draft()
          .filter(deck -> viewModel.currentDraft().map(draft -> draft.id().equals(deck.id()))
              .orElse(false))
          .ifPresent(viewModel::setCurrentDraft);
    } else {
      result.draft().ifPresent(viewModel::setCurrentDraft);
    }
    result.savedDecks().ifPresent(viewModel::setSavedDecks);
    viewModel.setErrorMessage(null);
  }

  @Override
  public void presentError(String message) {
    viewModel.setErrorMessage(message);
  }
}
