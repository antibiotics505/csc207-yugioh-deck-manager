package ca.utoronto.csc207.ygo.usecase.search;

/** The interactor reports exactly one success or failure for each request. */
public interface SearchOutputBoundary {
  /** Presents the result returned by the catalog. */
  void present(SearchResult result);

  /** Presents a search failure. */
  void presentError(String message);
}
