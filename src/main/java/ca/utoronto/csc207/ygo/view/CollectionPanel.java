package ca.utoronto.csc207.ygo.view;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.entity.CollectionEntry;
import ca.utoronto.csc207.ygo.entity.Quantity;
import ca.utoronto.csc207.ygo.interfaceadapter.CollectionPresenter;
import ca.utoronto.csc207.ygo.interfaceadapter.SelectedCardModel;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionInputBoundary;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionRequest;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionResult;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.IntFunction;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Displays owned cards and routes edits to the collection use case. */
public final class CollectionPanel extends JPanel {
  private final SelectedCardModel selection;
  private final CollectionInputBoundary input;
  private final JButton add = new JButton("Add");
  private final JButton set = new JButton("Set");
  private final JButton remove = new JButton("Remove");
  private final JLabel status = new JLabel(" ");
  private final List<CollectionEntry> rows = new ArrayList<>();
  private final DefaultTableModel tableModel =
      new DefaultTableModel(new String[] {"Card", "Owned copies"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };
  private final JTable entries = new JTable(tableModel);
  private boolean busy;

  /** Connects the collection view to the shared selection and use case. */
  public CollectionPanel(
      SelectedCardModel selection, CollectionInputBoundary input, CollectionPresenter presenter) {
    super(new BorderLayout(8, 8));
    this.selection = selection;
    this.input = input;
    JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING));
    JLabel selected = new JLabel(selectionText());
    selection.addSelectionListener(
        event -> {
          selected.setText(selectionText());
          updateButtons();
        });
    controls.add(selected);
    JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, Quantity.MIN, Quantity.MAX, 1));
    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) quantity.getEditor();
    editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);
    JLabel quantityLabel = new JLabel("Quantity");
    quantityLabel.setLabelFor(quantity);
    controls.add(quantityLabel);
    controls.add(quantity);
    controls.add(add);
    controls.add(set);
    controls.add(remove);
    entries.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    entries.getSelectionModel().addListSelectionListener(event -> updateButtons());

    add.addActionListener(
        event ->
            selection
                .selectedCard()
                .ifPresent(
                    card ->
                        runWithQuantity(quantity, amount -> CollectionRequest.add(card, amount))));
    set.addActionListener(
        event ->
            runWithQuantity(quantity, amount -> CollectionRequest.set(selectedRowId(), amount)));
    remove.addActionListener(event -> run(CollectionRequest.remove(selectedRowId())));
    presenter.addListener(
        event ->
            SwingUtilities.invokeLater(
                () -> {
                  if ("entries".equals(event.getPropertyName())) {
                    showEntries((CollectionResult) event.getNewValue());
                  } else {
                    status.setText((String) event.getNewValue());
                  }
                }));

    add(controls, BorderLayout.NORTH);
    add(new JScrollPane(entries), BorderLayout.CENTER);
    add(status, BorderLayout.SOUTH);
    run(CollectionRequest.load());
  }

  /** Adds one copy of a card selected in the catalog. */
  public void addFromCatalog(Card card) {
    run(CollectionRequest.add(card, 1));
  }

  private void runWithQuantity(JSpinner quantity, IntFunction<CollectionRequest> request) {
    try {
      quantity.commitEdit();
      run(request.apply((Integer) quantity.getValue()));
    } catch (ParseException exception) {
      status.setText("Enter a whole-number quantity between 1 and 999.");
    }
  }

  private void run(CollectionRequest request) {
    if (busy) {
      status.setText("Please wait until the collection finishes updating.");
      return;
    }
    busy = true;
    updateButtons();
    status.setText("Updating collection…");
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        input.execute(request);
        return null;
      }

      @Override
      protected void done() {
        try {
          get();
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
          status.setText("Collection update interrupted.");
        } catch (ExecutionException exception) {
          status.setText("Could not update the collection.");
        } finally {
          busy = false;
          updateButtons();
        }
      }
    }.execute();
  }

  private void showEntries(CollectionResult result) {
    rows.clear();
    rows.addAll(result.entries().values());
    tableModel.setRowCount(0);
    for (CollectionEntry entry : rows) {
      tableModel.addRow(new Object[] {entry.card().name(), entry.quantity()});
    }
    status.setText(rows.isEmpty() ? "Collection is empty." : rows.size() + " distinct card(s).");
  }

  private void updateButtons() {
    add.setEnabled(!busy && selection.selectedCard().isPresent());
    set.setEnabled(!busy && entries.getSelectedRow() >= 0);
    remove.setEnabled(!busy && entries.getSelectedRow() >= 0);
  }

  private long selectedRowId() {
    return rows.get(entries.getSelectedRow()).card().id();
  }

  private String selectionText() {
    return selection.selectedCard().map(Card::name).orElse("No catalog card selected");
  }
}
