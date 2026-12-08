package ca.utoronto.csc207.ygo.usecase.deck;

/** The interactor reports exactly one success or failure for each request. */
public interface DeckOutputBoundary {
  /** Presents the outcome of a deck operation. */
  void present(DeckResult result);

  /** Presents a deck error while retaining the existing draft. */
  void presentError(String message);
}
