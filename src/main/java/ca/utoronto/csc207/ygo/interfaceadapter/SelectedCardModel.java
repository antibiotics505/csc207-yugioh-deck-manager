package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.entity.Card;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Optional;

/** The catalog publishes and the other panels read on the Swing event dispatch thread. */
public final class SelectedCardModel {
  private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
  private Card selectedCard;

  /** Returns the current selection, if any. */
  public Optional<Card> selectedCard() {
    return Optional.ofNullable(selectedCard);
  }

  /** Pass null to clear an obsolete selection. */
  public void setSelectedCard(Card card) {
    Card previous = selectedCard;
    selectedCard = card;
    changes.firePropertyChange("selectedCard", previous, card);
  }

  /** Subscribes a listener to selection changes. */
  public void addSelectionListener(PropertyChangeListener listener) {
    changes.addPropertyChangeListener("selectedCard", listener);
  }
}
