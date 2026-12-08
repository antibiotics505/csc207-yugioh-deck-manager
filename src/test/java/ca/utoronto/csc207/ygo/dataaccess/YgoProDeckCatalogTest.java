package ca.utoronto.csc207.ygo.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class YgoProDeckCatalogTest {
  private static final String ENDPOINT = "https://db.ygoprodeck.com/api/v7/cardinfo.php";

  @Test
  void nameOnlySearchKeepsTheOriginalQuery() {
    assertEquals(
        ENDPOINT + "?fname=Dark+Magician&num=25&offset=0",
        YgoProDeckCatalog.searchUri("Dark Magician", "", "", 25).toString());
  }

  @Test
  void attributeOnlySearchOmitsNameAndRace() {
    assertEquals(
        ENDPOINT + "?attribute=DARK&num=25&offset=0",
        YgoProDeckCatalog.searchUri("", "DARK", "", 25).toString());
  }

  @Test
  void monsterTypeOnlySearchIsEncodedAsRace() {
    assertEquals(
        ENDPOINT + "?race=Winged+Beast&num=25&offset=0",
        YgoProDeckCatalog.searchUri("", "", "Winged Beast", 25).toString());
  }

  @Test
  void combinedSearchEncodesEveryParameter() {
    assertEquals(
        ENDPOINT + "?fname=Blue-Eyes+%26+R%C3%A9d&attribute=LIGHT&race=Sea+Serpent&num=25&offset=0",
        YgoProDeckCatalog.searchUri("Blue-Eyes & Réd", "LIGHT", "Sea Serpent", 25).toString());
  }

  @Test
  void blankAndNullCriteriaAreOmitted() {
    assertEquals(
        ENDPOINT + "?race=Dragon&num=25&offset=0",
        YgoProDeckCatalog.searchUri(null, "  ", "Dragon", 25).toString());
  }
}
