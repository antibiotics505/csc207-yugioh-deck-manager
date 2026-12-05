package ca.utoronto.csc207.ygo.usecase.collection;

/** Entry point for owned-card operations. */
public interface CollectionInputBoundary {
  /** Runs the requested collection operation. */
  void execute(CollectionRequest request);
}
