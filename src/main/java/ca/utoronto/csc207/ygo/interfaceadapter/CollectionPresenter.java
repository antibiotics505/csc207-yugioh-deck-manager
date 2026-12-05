package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.usecase.collection.CollectionOutputBoundary;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionResult;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Publishes collection snapshots and errors to the collection panel. */
public final class CollectionPresenter implements CollectionOutputBoundary {
  private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

  @Override
  public void present(CollectionResult result) {
    changes.firePropertyChange("entries", null, result);
  }

  @Override
  public void presentError(String message) {
    changes.firePropertyChange("error", null, message);
  }

  /** Subscribes a listener to collection outcomes. */
  public void addListener(PropertyChangeListener listener) {
    changes.addPropertyChangeListener(listener);
  }
}
