package ca.utoronto.csc207.ygo.app;

import ca.utoronto.csc207.ygo.dataaccess.CardImages;
import ca.utoronto.csc207.ygo.dataaccess.JsonCollectionStore;
import ca.utoronto.csc207.ygo.dataaccess.JsonDeckStore;
import ca.utoronto.csc207.ygo.dataaccess.YgoProDeckCatalog;
import ca.utoronto.csc207.ygo.interfaceadapter.CollectionPresenter;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckController;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckPresenter;
import ca.utoronto.csc207.ygo.interfaceadapter.DeckViewModel;
import ca.utoronto.csc207.ygo.interfaceadapter.SearchController;
import ca.utoronto.csc207.ygo.interfaceadapter.SearchPresenter;
import ca.utoronto.csc207.ygo.interfaceadapter.SearchViewModel;
import ca.utoronto.csc207.ygo.interfaceadapter.SelectedCardModel;
import ca.utoronto.csc207.ygo.usecase.collection.CollectionInteractor;
import ca.utoronto.csc207.ygo.usecase.deck.DeckInteractor;
import ca.utoronto.csc207.ygo.usecase.deck.DeckStore;
import ca.utoronto.csc207.ygo.usecase.search.SearchInteractor;
import ca.utoronto.csc207.ygo.view.AddToDeckDialog;
import ca.utoronto.csc207.ygo.view.CatalogPanel;
import ca.utoronto.csc207.ygo.view.CollectionPanel;
import ca.utoronto.csc207.ygo.view.DeckPanel;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Connects the stores, use cases and Swing tabs. */
public final class Main {
  private Main() {}

  /** Opens the deck manager on the Swing event dispatch thread. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame window = new JFrame("Yu-Gi-Oh! Collection and Deck Manager");
          window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
          JTabbedPane tabs = createTabs();
          window.setContentPane(tabs);
          DeckPanel decks = (DeckPanel) tabs.getComponentAt(tabs.indexOfTab("Decks"));
          window.addWindowListener(
              new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                  if (decks.confirmDiscard()) {
                    window.dispose();
                  }
                }
              });
          window.setPreferredSize(new Dimension(820, 480));
          window.pack();
          window.setLocationRelativeTo(null);
          window.setVisible(true);
        });
  }

  static JTabbedPane createTabs() {
    SelectedCardModel selection = new SelectedCardModel();

    DeckViewModel deckViewModel = new DeckViewModel();
    DeckPresenter deckPresenter = new DeckPresenter(deckViewModel);

    DeckStore deckStore = new JsonDeckStore();

    DeckInteractor deckInteractor = new DeckInteractor(deckStore, deckPresenter);
    DeckController deckController = new DeckController(deckInteractor);

    JTabbedPane tabs = new JTabbedPane();
    tabs.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    Path dataDirectory = Path.of(System.getProperty("user.home"), ".csc207-ygo");
    SearchViewModel searchViewModel = new SearchViewModel();
    SearchPresenter searchPresenter = new SearchPresenter(searchViewModel);
    SearchController searchController =
        new SearchController(new SearchInteractor(new YgoProDeckCatalog(), searchPresenter));
    CatalogPanel catalog =
        new CatalogPanel(
            selection,
            new CardImages(dataDirectory.resolve("card-images")),
            searchController,
            searchViewModel);
    CollectionPresenter collectionPresenter = new CollectionPresenter();
    DeckPanel decks = new DeckPanel(selection, deckViewModel, deckController);
    CollectionPanel collection =
        new CollectionPanel(
            selection,
            new CollectionInteractor(
                new JsonCollectionStore(dataDirectory.resolve("collection.json")),
                collectionPresenter),
            collectionPresenter,
            new AddToDeckDialog(deckController, deckViewModel, decks));
    catalog.connectCardActions(
        card -> {
          collection.addFromCatalog(card);
          tabs.setSelectedComponent(collection);
        },
        card -> {
          tabs.setSelectedComponent(decks);
          decks.addFromCatalog(card);
        });
    tabs.addTab("Catalog", catalog);
    tabs.addTab("Collection", collection);
    tabs.addTab("Decks", decks);

    return tabs;
  }
}
