package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.entity.Card;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** Holds the search results and status displayed by the catalog. */
public final class SearchViewModel {
  private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
  private volatile State state = new State(List.of(), "Enter a card name or select a filter to search.");

  void publish(State next) {
    State previous = state;
    state = next;
    changes.firePropertyChange("searchResult", previous, next);
  }

  /** Returns the latest catalog results and message. */
  public State state() {
    return state;
  }

  /** Subscribes a listener to changes in the catalog results. */
  public void addListener(PropertyChangeListener listener) {
    changes.addPropertyChangeListener("searchResult", listener);
  }

  /** Stores the cards and message displayed after one search. */
  public static final class State {
    private final List<Card> cards;
    private final String status;

    State(List<Card> cards, String status) {
      this.cards = List.copyOf(cards);
      this.status = status;
    }

    /** Returns the ordered result list. */
    public List<Card> cards() {
      return cards;
    }

    /** Returns the message shown below the result list. */
    public String status() {
      return status;
    }
  }
}
