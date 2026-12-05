package ca.utoronto.csc207.ygo.usecase.collection;

/** The interactor reports exactly one success or failure for each request. */
public interface CollectionOutputBoundary {
  /** Presents the committed collection snapshot. */
  void present(CollectionResult result);

  /** Presents a collection error without replacing the displayed snapshot. */
  void presentError(String message);
}
