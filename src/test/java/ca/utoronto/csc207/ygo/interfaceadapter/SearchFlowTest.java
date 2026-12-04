package ca.utoronto.csc207.ygo.interfaceadapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import ca.utoronto.csc207.ygo.usecase.search.SearchInteractor;
import ca.utoronto.csc207.ygo.usecase.search.SearchResult;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchFlowTest {
  @Test
  void publishesMatchesAndClearsThemOnFailure() {
    Card card = new Card(1, "Sample", "Monster", "", null, null, null);
    SearchViewModel model = new SearchViewModel();
    List<SearchViewModel.State> updates = new ArrayList<>();
    model.addListener(event -> updates.add((SearchViewModel.State) event.getNewValue()));
    SearchPresenter presenter = new SearchPresenter(model);
    SearchController controller =
        new SearchController(
            new SearchInteractor(
                (query, limit) -> {
                  if ("Sample".equals(query)) {
                    return new SearchResult(List.of(card), false);
                  }
                  throw new DataAccessException("Catalog offline.");
                },
                presenter));

    controller.search("  Sample  ");
    controller.search("Missing");

    assertEquals(2, updates.size());
    assertEquals(List.of(card), updates.get(0).cards());
    assertEquals("1 match(es). Select a card.", updates.get(0).status());
    assertTrue(model.state().cards().isEmpty());
    assertEquals("Could not search the card catalog.", model.state().status());
  }

  @Test
  void publishesEmptyMatchesWithTheEmptyResultMessage() {
    SearchViewModel model = new SearchViewModel();
    SearchController controller =
        new SearchController(
            new SearchInteractor(
                (query, limit) -> new SearchResult(List.of(), false), new SearchPresenter(model)));

    controller.search("Unknown");

    assertTrue(model.state().cards().isEmpty());
    assertEquals("No matching cards.", model.state().status());
  }
}
