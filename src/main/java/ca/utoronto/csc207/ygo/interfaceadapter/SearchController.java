package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.usecase.search.SearchInputBoundary;
import ca.utoronto.csc207.ygo.usecase.search.SearchRequest;

/** Handles Catalog search actions. */
public final class SearchController {
  private final SearchInputBoundary input;

  /** Uses the given search use case. */
  public SearchController(SearchInputBoundary input) {
    this.input = input;
  }

  /** Searches by name. */
  public void search(String query) {
    input.execute(new SearchRequest(query));
  }

  /** Searches with optional filters. */
  public void search(String query, String attribute, String race) {
    input.execute(new SearchRequest(query, attribute, race));
  }
}
