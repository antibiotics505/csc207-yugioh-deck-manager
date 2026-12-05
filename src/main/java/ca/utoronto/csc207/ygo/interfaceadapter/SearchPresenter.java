package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.usecase.search.SearchOutputBoundary;
import ca.utoronto.csc207.ygo.usecase.search.SearchResult;
import java.util.List;

/** Converts search outcomes into catalog view state. */
public final class SearchPresenter implements SearchOutputBoundary {
  private final SearchViewModel viewModel;

  /** Uses the view model shared with the catalog panel. */
  public SearchPresenter(SearchViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void present(SearchResult result) {
    String message =
        result.cards().isEmpty()
            ? "No matching cards."
            : result.cards().size() + " match(es). Select a card.";
    viewModel.publish(new SearchViewModel.State(result.cards(), message));
  }

  @Override
  public void presentError(String message) {
    viewModel.publish(new SearchViewModel.State(List.of(), message));
  }
}
