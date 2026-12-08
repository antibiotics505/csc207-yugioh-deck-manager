package ca.utoronto.csc207.ygo.view;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckController;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckViewModel;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.UUID;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class AddToDeckDialog {
  private static final String TITLE = "Add to Deck";
  private final DeckController controller;
  private final DeckViewModel viewModel;
  private final DeckPanel deckPanel;

  public AddToDeckDialog(DeckController controller, DeckViewModel viewModel, DeckPanel deckPanel) {
    this.controller = controller;
    this.viewModel = viewModel;
    this.deckPanel = deckPanel;
  }

  public boolean show(Component parent, Card card) {
    controller.listDecks();
    if (viewModel.errorMessage().isPresent()) {
      showError(parent, viewModel.errorMessage().orElseThrow());
      return false;
    }

    JComboBox<DeckOption> destinations = new JComboBox<>();
    for (Deck deck : viewModel.savedDecks().values()) {
      destinations.addItem(new DeckOption(deck.id(), deck.name()));
    }
    destinations.addItem(new DeckOption(null, "Create a new deck"));
    JTextField name = new JTextField(20);
    JLabel nameLabel = new JLabel("New deck name");
    nameLabel.setLabelFor(name);
    destinations.addActionListener(event -> updateNameField(destinations, nameLabel, name));
    updateNameField(destinations, nameLabel, name);

    JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
    form.add(new JLabel("Add one copy of " + card.name()));
    JLabel destinationLabel = new JLabel("Destination");
    destinationLabel.setLabelFor(destinations);
    form.add(destinationLabel);
    form.add(destinations);
    form.add(nameLabel);
    form.add(name);

    Object[] buttons = {"Add", "Cancel"};
    while (JOptionPane.showOptionDialog(
            parent, form, TITLE, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, buttons, buttons[0])
        == JOptionPane.OK_OPTION) {
      DeckOption target = (DeckOption) destinations.getSelectedItem();
      if (target.id == null) {
        controller.addToNewDeck(card, name.getText());
      } else if (deckPanel.hasUnsavedChangesFor(target.id)) {
        showError(parent, "Save your changes in the Decks tab before adding to this deck.");
        continue;
      } else {
        controller.addToSavedDeck(card, target.id);
      }

      if (viewModel.errorMessage().isEmpty()) {
        return true;
      }
      showError(parent, viewModel.errorMessage().orElseThrow());
    }
    return false;
  }

  private static void updateNameField(
      JComboBox<DeckOption> destinations, JLabel label, JTextField name) {
    DeckOption selected = (DeckOption) destinations.getSelectedItem();
    boolean creating = selected.id == null;
    label.setEnabled(creating);
    name.setEnabled(creating);
  }

  private static void showError(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.ERROR_MESSAGE);
  }

  private static final class DeckOption {
    private final UUID id;
    private final String name;

    private DeckOption(UUID id, String name) {
      this.id = id;
      this.name = name;
    }

    @Override
    public String toString() {
      return name;
    }
  }
}
