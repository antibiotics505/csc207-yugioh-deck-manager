package ca.utoronto.csc207.ygo.usecase.search;

/** Entry point for card name searches. */
public interface SearchInputBoundary {
  /** Executes one search request. */
  void execute(SearchRequest request);
}
