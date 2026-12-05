package ca.utoronto.csc207.ygo.usecase;

/** An expected API or storage failure translated by an outer adapter. */
public final class DataAccessException extends Exception {
  private static final long serialVersionUID = 1L;

  /** Creates a storage or network failure with a readable explanation. */
  public DataAccessException(String message) {
    super(message);
  }

  /** Creates a failure that retains the original cause. */
  public DataAccessException(String message, Throwable cause) {
    super(message, cause);
  }
}
