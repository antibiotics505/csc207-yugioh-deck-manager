package ca.utoronto.csc207.ygo.usecase.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchInteractorTest {
  private final SearchOutput output = new SearchOutput();

  @Test
  void passesTrimmedNameAndMatchingCards() {
    Card card =
        new Card(
            1,
            "Sample",
            "Monster",
            "",
            null,
            null,
            null,
            "https://images.ygoprodeck.com/images/cards_small/1.jpg");
    SearchResult matches = new SearchResult(List.of(card), false);
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              assertEquals("Sample", name);
              assertEquals("", attribute);
              assertEquals("", race);
              assertEquals(25, limit);
              return matches;
            },
            output);

    interactor.execute(new SearchRequest(" Sample "));

    assertSame(matches, output.result);
    assertEquals(List.of(card), output.result.cards());
    assertFalse(output.result.cached());
    assertEquals(card.imageUrl(), output.result.cards().get(0).imageUrl());
    assertNull(output.error);
  }

  @Test
  void reportsAnEmptyResultWhenNoCardsMatch() {
    SearchResult empty = new SearchResult(List.of(), false);
    SearchInteractor interactor =
        new SearchInteractor((name, attribute, race, limit) -> empty, output);

    interactor.execute(new SearchRequest("Missing"));

    assertSame(empty, output.result);
    assertNull(output.error);
  }

  @Test
  void rejectsBlankNamesBeforeSearching() {
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> fail("Blank names should not reach the catalog"),
            output);

    interactor.execute(new SearchRequest("  "));

    assertEquals("Enter a card name.", output.error);
    assertNull(output.result);
  }

  @Test
  void rejectsBlankNameAndBlankFiltersBeforeSearching() {
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> fail("Empty criteria should not reach the catalog"),
            output);

    interactor.execute(new SearchRequest(" ", "  ", ""));
    interactor.execute(new SearchRequest(null, null, null));

    assertEquals("Enter a card name.", output.error);
    assertNull(output.result);
  }

  @Test
  void searchesByAttributeAloneWithoutAName() {
    List<String> calls = new ArrayList<>();
    SearchResult empty = new SearchResult(List.of(), false);
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              calls.add(name + "|" + attribute + "|" + race + "|" + limit);
              return empty;
            },
            output);

    interactor.execute(new SearchRequest("", " DARK ", ""));

    assertEquals(List.of("|DARK||25"), calls);
    assertSame(empty, output.result);
    assertNull(output.error);
  }

  @Test
  void searchesByMonsterTypeAloneWithoutAName() {
    List<String> calls = new ArrayList<>();
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              calls.add(name + "|" + attribute + "|" + race + "|" + limit);
              return new SearchResult(List.of(), false);
            },
            output);

    interactor.execute(new SearchRequest("  ", "", "Winged Beast"));

    assertEquals(List.of("||Winged Beast|25"), calls);
    assertNull(output.error);
  }

  @Test
  void combinesNameAttributeAndMonsterType() {
    List<String> calls = new ArrayList<>();
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              calls.add(name + "|" + attribute + "|" + race + "|" + limit);
              return new SearchResult(List.of(), false);
            },
            output);

    interactor.execute(new SearchRequest(" Blue-Eyes ", "LIGHT", "Dragon"));

    assertEquals(List.of("Blue-Eyes|LIGHT|Dragon|25"), calls);
    assertNull(output.error);
  }

  @Test
  void reportsCatalogFailure() {
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              throw new DataAccessException("Offline.");
            },
            output);

    interactor.execute(new SearchRequest("Sample"));

    assertEquals("Could not search the card catalog.", output.error);
    assertNull(output.result);
  }

  @Test
  void reportsCatalogFailureForFilterOnlySearch() {
    SearchInteractor interactor =
        new SearchInteractor(
            (name, attribute, race, limit) -> {
              throw new DataAccessException("Offline.");
            },
            output);

    interactor.execute(new SearchRequest("", "FIRE", "Pyro"));

    assertEquals("Could not search the card catalog.", output.error);
    assertNull(output.result);
  }

  private static class SearchOutput implements SearchOutputBoundary {
    private SearchResult result;
    private String error;

    @Override
    public void present(SearchResult result) {
      this.result = result;
    }

    @Override
    public void presentError(String message) {
      error = message;
    }
  }
}
