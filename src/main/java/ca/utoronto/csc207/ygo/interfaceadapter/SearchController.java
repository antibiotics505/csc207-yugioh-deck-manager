package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.usecase.search.SearchInputBoundary;
import ca.utoronto.csc207.ygo.usecase.search.SearchRequest;

/** Starts a card search from the raw catalog input. */
public final class SearchController {
  private final SearchInputBoundary input;

  /** Receives the input boundary for card search. */
  public SearchController(SearchInputBoundary input) {
    this.input = input;
  }

  /** Passes the current name field to the search use case. */
  public void search(String query) {
    input.execute(new SearchRequest(query));
  }

  /** Passes the name field and the attribute and monster type filters to the search use case. */
  public void search(String query, String attribute, String race) {
    input.execute(new SearchRequest(query, attribute, race));
  }
}
