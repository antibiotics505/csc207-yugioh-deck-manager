package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.entity.Deck;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Holds the active draft, saved decks and editor error. */
public final class DeckViewModel {
  private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

  private Deck currentDraft;
  private Map<UUID, Deck> savedDecks = new LinkedHashMap<>();
  private String errorMessage;

  /** Returns the active draft, if a deck is open. */
  public Optional<Deck> currentDraft() {
    return Optional.ofNullable(currentDraft);
  }

  /** Returns the current list of saved decks. */
  public Map<UUID, Deck> savedDecks() {
    return new LinkedHashMap<>(savedDecks);
  }

  /** Returns the current error, if any. */
  public Optional<String> errorMessage() {
    return Optional.ofNullable(errorMessage);
  }

  /** Replaces the draft and notifies the editor. */
  public void setCurrentDraft(Deck draft) {
    Deck previous = currentDraft;
    currentDraft = draft;
    changes.firePropertyChange("currentDraft", previous, draft);
  }

  /** Replaces the saved deck list and notifies the editor. */
  public void setSavedDecks(Map<UUID, Deck> decks) {
    Map<UUID, Deck> previous = savedDecks;
    savedDecks = new LinkedHashMap<>(decks);
    changes.firePropertyChange("savedDecks", previous, savedDecks());
  }

  /** Updates or clears the current error. */
  public void setErrorMessage(String message) {
    String previous = errorMessage;
    errorMessage = message;
    changes.firePropertyChange("errorMessage", previous, message);
  }

  /** Subscribes a listener to editor state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    changes.addPropertyChangeListener(listener);
  }
}
