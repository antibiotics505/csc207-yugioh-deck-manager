package ca.utoronto.csc207.ygo.view;

import ca.utoronto.csc207.ygo.entity.Deck;
import ca.utoronto.csc207.ygo.entity.DeckEntry;
import ca.utoronto.csc207.ygo.entity.Quantity;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckController;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckViewModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

/** Displays and edits one named deck draft at a time. */
public final class DeckPanel extends JPanel {
  private final DeckViewModel viewModel;
  private final DeckController controller;

  private final JComboBox<DeckOption> savedDecks = new JComboBox<>();
  private final JButton deleteDeck = new JButton("Delete Deck");
  private final JTextField deckName = new JTextField(18);
  private final JSpinner quantity =
      new JSpinner(new SpinnerNumberModel(1, Quantity.MIN, Quantity.MAX, 1));
  private final JLabel status = new JLabel("No deck open");
  private final DeckTableModel tableModel = new DeckTableModel();
  private final JTable entries = new JTable(tableModel);
  private Deck displayedDraft;
  private boolean updatingSavedDecks;

  public DeckPanel(DeckViewModel viewModel, DeckController controller) {
    super(new BorderLayout(8, 8));
    this.viewModel = viewModel;
    this.controller = controller;

    JPanel deckControls = new JPanel(new FlowLayout(FlowLayout.LEADING));
    deckControls.add(new JLabel("Saved decks"));
    deckControls.add(savedDecks);
    deleteDeck.setEnabled(false);
    deckControls.add(deleteDeck);
    deleteDeck.addActionListener(event -> deleteOpenDeck());

    JButton newDeck = new JButton("New");
    deckControls.add(newDeck);

    deckControls.add(new JLabel("Deck name"));
    deckControls.add(deckName);

    JButton save = new JButton("Save");
    deckControls.add(save);
    JPanel controls = new JPanel(new GridLayout(0, 1));
    controls.add(deckControls);

    JPanel entryControls = new JPanel(new FlowLayout(FlowLayout.LEADING));
    JLabel quantityLabel = new JLabel("Quantity");
    quantityLabel.setLabelFor(quantity);
    entryControls.add(quantityLabel);
    entryControls.add(quantity);
    JFormattedTextField quantityField =
        ((JSpinner.DefaultEditor) quantity.getEditor()).getTextField();
    quantityField.setFocusLostBehavior(JFormattedTextField.PERSIST);

    JButton set = new JButton("Set");
    JButton remove = new JButton("Remove");
    set.setEnabled(false);
    remove.setEnabled(false);
    entries.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    entries.getSelectionModel().addListSelectionListener(
        event -> {
          boolean hasSelection = entries.getSelectedRow() >= 0;
          set.setEnabled(hasSelection);
          remove.setEnabled(hasSelection);
        });

    entryControls.add(set);
    entryControls.add(remove);
    controls.add(entryControls);

    add(controls, BorderLayout.NORTH);
    add(new JScrollPane(entries), BorderLayout.CENTER);
    add(status, BorderLayout.SOUTH);

    newDeck.addActionListener(
        event -> {
          if (confirmDiscard()) {
            controller.createDeck();
            renderSavedDecks();
          }
        });

    savedDecks.addActionListener(
        event -> {
          DeckOption option = (DeckOption) savedDecks.getSelectedItem();
          if (!updatingSavedDecks && option != null) {
            if (confirmDiscard()) {
              controller.openDeck(option.id());
            } else {
              renderSavedDecks();
            }
          }
        });

    save.addActionListener(
        event ->
            viewModel
                .currentDraft()
                .ifPresent(draft -> controller.saveDeck(draft, deckName.getText())));

    set.addActionListener(
        event -> {
          int row = entries.getSelectedRow();
          if (row < 0) {
            return;
          }

          try {
            quantity.commitEdit();
          } catch (ParseException exception) {
            status.setText(
                "Enter a whole number between " + Quantity.MIN + " and " + Quantity.MAX + ".");
            quantityField.requestFocusInWindow();
            return;
          }

          viewModel
              .currentDraft()
              .ifPresent(
                  draft -> {
                    DeckEntry entry = tableModel.entryAt(row);
                    controller.setCardQuantity(
                        draft, entry.card().id(), (Integer) quantity.getValue());
                  });
        });

    remove.addActionListener(
        event -> {
          int row = entries.getSelectedRow();
          if (row < 0) {
            return;
          }

          viewModel
              .currentDraft()
              .ifPresent(
                  draft -> {
                    DeckEntry entry = tableModel.entryAt(row);
                    controller.removeCard(draft, entry.card().id());
                  });
        });

    viewModel.addPropertyChangeListener(this::viewModelChanged);

    // 启动时读取已保存卡组。
    controller.listDecks();
  }

  private void deleteOpenDeck() {
    Deck saved =
        viewModel.currentDraft().map(Deck::id).map(viewModel.savedDecks()::get).orElse(null);
    if (saved == null) {
      return;
    }

    String warning = "Permanently delete the saved deck \"" + saved.name() + "\"?";
    if (hasUnsavedChanges()) {
      warning += "\nUnsaved changes to this deck will also be discarded.";
    }
    Object[] options = {"Delete Deck", "Cancel"};
    int response =
        JOptionPane.showOptionDialog(
            this,
            warning,
            "Delete Saved Deck",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[1]);
    if (response == 0) {
      controller.deleteDeck(saved.id());
    }
  }

  private void updateDeleteButton() {
    deleteDeck.setEnabled(
        viewModel
            .currentDraft()
            .map(Deck::id)
            .filter(viewModel.savedDecks()::containsKey)
            .isPresent());
  }

  /** Asks whether unsaved changes may be discarded. */
  public boolean confirmDiscard() {
    if (!hasUnsavedChanges()) {
      return true;
    }
    return JOptionPane.showConfirmDialog(
            this, "Discard unsaved deck changes?", "Unsaved Deck", JOptionPane.YES_NO_OPTION)
        == JOptionPane.YES_OPTION;
  }

  public boolean hasUnsavedChangesFor(UUID deckId) {
    Deck draft = viewModel.currentDraft().orElse(null);
    return draft != null && draft.id().equals(deckId) && hasUnsavedChanges();
  }

  private boolean hasUnsavedChanges() {
    Deck draft = viewModel.currentDraft().orElse(null);
    if (draft == null) {
      return false;
    }
    Deck saved = viewModel.savedDecks().get(draft.id());
    String name = deckName.getText().strip();
    if (saved == null) {
      return !draft.entries().isEmpty() || !name.equals(draft.name());
    }
    if (!name.equals(saved.name()) || !draft.entries().keySet().equals(saved.entries().keySet())) {
      return true;
    }
    for (DeckEntry entry : draft.entries().values()) {
      if (entry.quantity() != saved.entries().get(entry.card().id()).quantity()) {
        return true;
      }
    }
    return false;
  }

  private void viewModelChanged(PropertyChangeEvent event) {
    Runnable update =
        () -> {
          switch (event.getPropertyName()) {
            case "currentDraft":
              renderDraft();
              break;
            case "savedDecks":
              renderSavedDecks();
              break;
            case "errorMessage":
              if (isShowing() || !isDisplayable()) {
                viewModel.errorMessage().ifPresent(this::showError);
              }
              break;
            default:
              break;
          }
        };

    if (SwingUtilities.isEventDispatchThread()) {
      update.run();
    } else {
      SwingUtilities.invokeLater(update);
    }
  }

  private void renderDraft() {
    Deck draft = viewModel.currentDraft().orElse(null);
    final Deck previous = displayedDraft;
    displayedDraft = draft;
    updateDeleteButton();
    if (draft == null) {
      deckName.setText("");
      tableModel.setEntries(List.of());
      status.setText("Create or open a deck first.");
      return;
    }

    if (previous == null
        || !previous.id().equals(draft.id())
        || !previous.name().equals(draft.name())) {
      deckName.setText(draft.name());
    }
    tableModel.setEntries(new ArrayList<>(draft.entries().values()));
    status.setText("Total copies: " + draft.totalCopies());
  }

  private void renderSavedDecks() {
    updateDeleteButton();
    UUID previouslySelected = null;
    DeckOption selected = (DeckOption) savedDecks.getSelectedItem();
    if (selected != null) {
      previouslySelected = selected.id();
    }

    UUID draftId = viewModel.currentDraft().map(Deck::id).orElse(previouslySelected);
    updatingSavedDecks = true;
    try {
      savedDecks.removeAllItems();
      DeckOption selectedOption = null;
      for (Map.Entry<UUID, Deck> entry : viewModel.savedDecks().entrySet()) {
        DeckOption option = new DeckOption(entry.getKey(), entry.getValue().name());
        savedDecks.addItem(option);
        if (entry.getKey().equals(draftId)) {
          selectedOption = option;
        }
      }
      savedDecks.setSelectedItem(selectedOption);
    } finally {
      updatingSavedDecks = false;
    }
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Deck Manager", JOptionPane.ERROR_MESSAGE);
  }

  private static final class DeckOption {
    private final UUID id;
    private final String name;

    private DeckOption(UUID id, String name) {
      this.id = id;
      this.name = name;
    }

    private UUID id() {
      return id;
    }

    @Override
    public String toString() {
      return name;
    }
  }

  private static final class DeckTableModel extends AbstractTableModel {
    private final String[] columns = {"Card", "Planned copies"};
    private List<DeckEntry> rows = new ArrayList<>();

    private void setEntries(List<DeckEntry> entries) {
      rows = new ArrayList<>(entries);
      fireTableDataChanged();
    }

    private DeckEntry entryAt(int row) {
      return rows.get(row);
    }

    @Override
    public int getRowCount() {
      return rows.size();
    }

    @Override
    public int getColumnCount() {
      return columns.length;
    }

    @Override
    public String getColumnName(int column) {
      return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
      DeckEntry entry = rows.get(row);
      if (column == 0) {
        return entry.card().name();
      }
      return entry.quantity();
    }
  }
}
