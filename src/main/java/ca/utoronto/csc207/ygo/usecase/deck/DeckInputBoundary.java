package ca.utoronto.csc207.ygo.usecase.deck;

/** Entry point for editing and saving decks. */
public interface DeckInputBoundary {
  /** Runs the requested deck operation. */
  void execute(DeckRequest request);
}
