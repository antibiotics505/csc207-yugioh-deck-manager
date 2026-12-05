package ca.utoronto.csc207.ygo.usecase.search;

/** Raw input. The search interactor owns trimming and validation. */
public final class SearchRequest {
  private final String query;

  /** Stores the unprocessed name field. */
  public SearchRequest(String query) {
    this.query = query;
  }

  /** Returns the name entered by the user. */
  public String query() {
    return query;
  }
}
