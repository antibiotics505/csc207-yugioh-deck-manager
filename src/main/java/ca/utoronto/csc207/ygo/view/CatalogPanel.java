package ca.utoronto.csc207.ygo.view;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.interfaceadapter.CardImageLoader;
import ca.utoronto.csc207.ygo.interfaceadapter.SearchController;
import ca.utoronto.csc207.ygo.interfaceadapter.SearchViewModel;
import ca.utoronto.csc207.ygo.interfaceadapter.SelectedCardModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Displays card searches, details and shortcuts to the other tabs. */
public final class CatalogPanel extends JPanel {
  private static final String ANY = "Any";
  private static final String[] ATTRIBUTES = {
    ANY, "Dark", "Divine", "Earth", "Fire", "Light", "Water", "Wind"
  };
  private static final String[] MONSTER_TYPES = {
    ANY,
    "Aqua",
    "Beast",
    "Beast-Warrior",
    "Creator-God",
    "Cyberse",
    "Dinosaur",
    "Divine-Beast",
    "Dragon",
    "Fairy",
    "Fiend",
    "Fish",
    "Insect",
    "Machine",
    "Plant",
    "Psychic",
    "Pyro",
    "Reptile",
    "Rock",
    "Sea Serpent",
    "Spellcaster",
    "Thunder",
    "Warrior",
    "Winged Beast",
    "Wyrm",
    "Zombie"
  };

  private final JTextField query = new JTextField();
  private final JComboBox<String> attributeFilter = new JComboBox<>(ATTRIBUTES);
  private final JComboBox<String> monsterTypeFilter = new JComboBox<>(MONSTER_TYPES);
  private final JButton search = new JButton("Search");
  private final JButton addToCollection = new JButton("Add to Collection");
  private final JButton addToDeck = new JButton("Add to Deck");
  private final DefaultListModel<Card> cards = new DefaultListModel<>();
  private final JLabel image = new JLabel("", JLabel.CENTER);
  private final JTextArea details = new JTextArea();
  private final JLabel status = new JLabel();

  private final CardImageLoader images;
  private final SelectedCardModel selection;
  private SwingWorker<BufferedImage, Void> imageRequest;
  private BufferedImage currentImage;

  /** Uses the shared selection, image loader and search adapters. */
  public CatalogPanel(
      SelectedCardModel selection,
      CardImageLoader images,
      SearchController controller,
      SearchViewModel viewModel) {
    super(new BorderLayout(8, 8));
    this.images = images;
    this.selection = selection;
    JPanel searchBar = new JPanel(new BorderLayout(8, 0));
    JLabel queryLabel = new JLabel("Card name");
    queryLabel.setLabelFor(query);
    searchBar.add(queryLabel, BorderLayout.WEST);
    searchBar.add(query, BorderLayout.CENTER);
    JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
    JLabel attributeLabel = new JLabel("Attribute");
    attributeLabel.setLabelFor(attributeFilter);
    filters.add(attributeLabel);
    filters.add(attributeFilter);
    JLabel monsterTypeLabel = new JLabel("Monster type");
    monsterTypeLabel.setLabelFor(monsterTypeFilter);
    filters.add(monsterTypeLabel);
    filters.add(monsterTypeFilter);
    filters.add(search);
    searchBar.add(filters, BorderLayout.EAST);
    add(searchBar, BorderLayout.NORTH);

    JList<Card> results = new JList<>(cards);
    results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    DefaultListCellRenderer renderer = new DefaultListCellRenderer();
    results.setCellRenderer(
        (list, card, index, selected, focused) ->
            renderer.getListCellRendererComponent(list, card.name(), index, selected, focused));
    results.addListSelectionListener(
        event -> {
          if (!event.getValueIsAdjusting()) {
            Card card = results.getSelectedValue();
            selection.setSelectedCard(card);
            addToCollection.setEnabled(card != null);
            addToDeck.setEnabled(card != null);
            details.setText(card == null ? "" : cardDetails(card));
            details.setCaretPosition(0);
            showImage(card);
          }
        });
    details.setEditable(false);
    details.setLineWrap(true);
    details.setWrapStyleWord(true);
    image.setPreferredSize(new Dimension(184, 0));
    image.addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(ComponentEvent event) {
            resizeImage();
          }
        });
    JPanel preview = new JPanel(new BorderLayout(8, 0));
    preview.add(image, BorderLayout.WEST);
    preview.add(new JScrollPane(details), BorderLayout.CENTER);
    JSplitPane split =
        new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(results), preview);
    split.setResizeWeight(0.35);
    add(split, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 6, 0));
    addToCollection.setEnabled(false);
    addToDeck.setEnabled(false);
    actions.add(addToCollection);
    actions.add(addToDeck);
    JPanel footer = new JPanel(new BorderLayout(8, 0));
    footer.add(status, BorderLayout.CENTER);
    footer.add(actions, BorderLayout.EAST);
    add(footer, BorderLayout.SOUTH);
    connectSearch(controller);
    SearchViewModel.State initial = viewModel.state();
    render(initial.cards(), initial.status());
    viewModel.addListener(
        event -> {
          SearchViewModel.State state = (SearchViewModel.State) event.getNewValue();
          onEdt(() -> render(state.cards(), state.status()));
        });
  }

  /** Connects shortcuts for the currently selected catalog card. */
  public void connectCardActions(Consumer<Card> collectionAction, Consumer<Card> deckAction) {
    addToCollection.addActionListener(
        event -> selection.selectedCard().ifPresent(collectionAction));
    addToDeck.addActionListener(event -> selection.selectedCard().ifPresent(deckAction));
  }

  private void connectSearch(SearchController controller) {
    search.addActionListener(
        event -> {
          String rawQuery = query.getText();
          String attribute = selectedFilter(attributeFilter).toUpperCase(Locale.ROOT);
          String race = selectedFilter(monsterTypeFilter);
          search.setEnabled(false);
          status.setText("Searching YGOPRODeck…");
          new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
              controller.search(rawQuery, attribute, race);
              return null;
            }

            @Override
            protected void done() {
              try {
                get();
              } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                render(List.of(), "Card search was interrupted.");
              } catch (ExecutionException exception) {
                render(List.of(), "Could not complete the card search.");
              } finally {
                search.setEnabled(true);
              }
            }
          }.execute();
        });
    query.addActionListener(event -> search.doClick());
  }

  private static String selectedFilter(JComboBox<String> filter) {
    Object selected = filter.getSelectedItem();
    return selected == null || ANY.equals(selected) ? "" : selected.toString();
  }

  private void render(List<Card> result, String message) {
    cards.clear();
    result.forEach(cards::addElement);
    status.setText(message);
  }

  private void showImage(Card card) {
    SwingWorker<BufferedImage, Void> previous = imageRequest;
    imageRequest = null;
    if (previous != null) {
      previous.cancel(false);
    }
    currentImage = null;
    image.setIcon(null);
    image.setText("");
    if (card == null) {
      return;
    }
    if (card.imageUrl().isEmpty()) {
      image.setText("Image unavailable");
      return;
    }

    image.setText("Loading image…");
    imageRequest =
        new SwingWorker<BufferedImage, Void>() {
          @Override
          protected BufferedImage doInBackground() throws Exception {
            return images.load(card);
          }

          @Override
          protected void done() {
            if (imageRequest != this) {
              return;
            }
            try {
              currentImage = get();
              image.setText("");
              resizeImage();
            } catch (InterruptedException exception) {
              Thread.currentThread().interrupt();
              image.setText("Image unavailable");
            } catch (ExecutionException exception) {
              image.setText("Image unavailable");
            }
          }
        };
    imageRequest.execute();
  }

  private void resizeImage() {
    if (currentImage == null || image.getWidth() <= 8 || image.getHeight() <= 8) {
      image.setIcon(null);
      return;
    }
    double scale =
        Math.min(
            (image.getWidth() - 8.0) / currentImage.getWidth(),
            (image.getHeight() - 8.0) / currentImage.getHeight());
    scale = Math.min(1, scale);
    int width = Math.max(1, (int) (currentImage.getWidth() * scale));
    int height = Math.max(1, (int) (currentImage.getHeight() * scale));
    image.setIcon(new ImageIcon(currentImage.getScaledInstance(width, height, Image.SCALE_SMOOTH)));
  }

  private static void onEdt(Runnable update) {
    if (SwingUtilities.isEventDispatchThread()) {
      update.run();
    } else {
      SwingUtilities.invokeLater(update);
    }
  }

  private static String cardDetails(Card card) {
    return card.name()
        + "\n"
        + card.type()
        + "\nATK "
        + displayStat(card.attack())
        + "   DEF "
        + displayStat(card.defense())
        + "   Level "
        + displayStat(card.level())
        + "\n\n"
        + card.description();
  }

  private static String displayStat(OptionalInt value) {
    return value.isPresent() ? Integer.toString(value.getAsInt()) : "—";
  }
}
