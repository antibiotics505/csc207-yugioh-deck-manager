package ca.utoronto.csc207.ygo.usecase.search;

/** Raw input. The search interactor owns trimming and validation. */
public final class SearchRequest {
  private final String query;
  private final String attribute;
  private final String race;

  /** Stores the unprocessed name field with no attribute or monster type filter. */
  public SearchRequest(String query) {
    this(query, "", "");
  }

  /** Stores the unprocessed name field and the attribute and monster type (race) filters. */
  public SearchRequest(String query, String attribute, String race) {
    this.query = query;
    this.attribute = attribute;
    this.race = race;
  }

  /** Returns the name entered by the user. */
  public String query() {
    return query;
  }

  /** Returns the selected attribute, or blank for any attribute. */
  public String attribute() {
    return attribute;
  }

  /** Returns the selected monster type (API race), or blank for any type. */
  public String race() {
    return race;
  }
}
