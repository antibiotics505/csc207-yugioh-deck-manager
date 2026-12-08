package ca.utoronto.csc207.ygo.usecase.search;

/** Raw input. The search interactor owns trimming and validation. */
public final class SearchRequest {
  private final String query;
  private final String attribute;
  private final String race;

  /** Creates a name-only search. */
  public SearchRequest(String query) {
    this(query, "", "");
  }

  /** Creates a search with optional filters. */
  public SearchRequest(String query, String attribute, String race) {
    this.query = query;
    this.attribute = attribute;
    this.race = race;
  }

  /** Returns the search text. */
  public String query() {
    return query;
  }

  /** Blank means any attribute. */
  public String attribute() {
    return attribute;
  }

  /** Blank means any monster type (API race). */
  public String race() {
    return race;
  }
}
