package ca.utoronto.csc207.ygo.usecase.search;

import ca.utoronto.csc207.ygo.usecase.DataAccessException;

/** Catalog data access boundary used by the search interactor. */
public interface CardCatalog {
  /** Returns at most limit cards. An empty live result means a confirmed no-match. */
  SearchResult search(String query, int limit) throws DataAccessException;
}
