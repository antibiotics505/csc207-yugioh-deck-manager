package ca.utoronto.csc207.ygo.usecase.search;

import ca.utoronto.csc207.ygo.usecase.DataAccessException;

/** Catalog data access boundary used by the search interactor. */
public interface CardCatalog {
  /**
   * Returns at most limit cards matching every non-blank criterion. The name is a partial match;
   * blank criteria are ignored. An empty live result means a confirmed no-match.
   */
  SearchResult search(String name, String attribute, String race, int limit)
      throws DataAccessException;
}
