package ca.utoronto.csc207.ygo.usecase.search;

import ca.utoronto.csc207.ygo.usecase.DataAccessException;

/** Validates search criteria and retrieves catalog results. */
public final class SearchInteractor implements SearchInputBoundary {
  private static final int RESULT_LIMIT = 25;

  private final CardCatalog catalog;
  private final SearchOutputBoundary output;

  /** Uses the given catalog and reports outcomes to the output boundary. */
  public SearchInteractor(CardCatalog catalog, SearchOutputBoundary output) {
    this.catalog = catalog;
    this.output = output;
  }

  @Override
  public void execute(SearchRequest request) {
    String query = clean(request.query());
    String attribute = clean(request.attribute());
    String race = clean(request.race());
    if (query.isEmpty() && attribute.isEmpty() && race.isEmpty()) {
      output.presentError("Enter a card name.");
      return;
    }

    SearchResult result;
    try {
      result = catalog.search(query, attribute, race, RESULT_LIMIT);
    } catch (DataAccessException exception) {
      output.presentError("Could not search the card catalog.");
      return;
    }
    output.present(result);
  }

  private static String clean(String value) {
    return value == null ? "" : value.strip();
  }
}
