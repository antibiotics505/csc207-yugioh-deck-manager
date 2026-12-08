package ca.utoronto.csc207.ygo.dataaccess;

import ca.utoronto.csc207.ygo.entity.Card;
import ca.utoronto.csc207.ygo.usecase.DataAccessException;
import ca.utoronto.csc207.ygo.usecase.search.CardCatalog;
import ca.utoronto.csc207.ygo.usecase.search.SearchResult;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Searches the YGOPRODeck card catalog. */
public final class YgoProDeckCatalog implements CardCatalog {
  private static final String ENDPOINT = "https://db.ygoprodeck.com/api/v7/cardinfo.php";
  private static final String NO_MATCH = "No card matching your query was found in the database.";
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  @Override
  public SearchResult search(String name, String attribute, String race, int limit)
      throws DataAccessException {
    HttpRequest request =
        HttpRequest.newBuilder(searchUri(name, attribute, race, limit))
            .timeout(Duration.ofSeconds(10))
            .header("Accept", "application/json")
            .GET()
            .build();
    try {
      return parse(client.send(request, HttpResponse.BodyHandlers.ofString()), limit);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new DataAccessException("Card search was interrupted.", exception);
    } catch (IOException | JSONException | IllegalArgumentException exception) {
      throw new DataAccessException("Could not read the catalog response.", exception);
    }
  }

  /** Builds the request URI, omitting blank criteria and encoding the rest. */
  static URI searchUri(String name, String attribute, String race, int limit) {
    StringBuilder uri = new StringBuilder(ENDPOINT).append('?');
    appendParameter(uri, "fname", name);
    appendParameter(uri, "attribute", attribute);
    appendParameter(uri, "race", race);
    uri.append("num=").append(limit).append("&offset=0");
    return URI.create(uri.toString());
  }

  private static void appendParameter(StringBuilder uri, String key, String value) {
    if (value != null && !value.isBlank()) {
      uri.append(key)
          .append('=')
          .append(URLEncoder.encode(value, StandardCharsets.UTF_8))
          .append('&');
    }
  }

  private static SearchResult parse(HttpResponse<String> response, int limit)
      throws DataAccessException {
    int status = response.statusCode();
    if (status == 400 && new JSONObject(response.body()).optString("error").startsWith(NO_MATCH)) {
      return new SearchResult(List.of(), false);
    }
    if (status != 200) {
      throw new DataAccessException("YGOPRODeck returned HTTP " + status + ".");
    }
    JSONArray data = new JSONObject(response.body()).getJSONArray("data");
    List<Card> cards = new ArrayList<>();
    for (int index = 0; index < Math.min(data.length(), limit); index++) {
      JSONObject item = data.getJSONObject(index);
      cards.add(
          new Card(
              item.getLong("id"),
              item.getString("name"),
              item.getString("type"),
              item.getString("desc"),
              optionalInt(item, "atk"),
              optionalInt(item, "def"),
              optionalInt(item, "level"),
              thumbnailUrl(item)));
    }
    return new SearchResult(cards, false);
  }

  private static String thumbnailUrl(JSONObject item) {
    JSONArray images = item.optJSONArray("card_images");
    JSONObject first = images == null ? null : images.optJSONObject(0);
    return first == null ? "" : first.optString("image_url_small");
  }

  private static Integer optionalInt(JSONObject item, String key) {
    return item.isNull(key) ? null : item.getInt(key);
  }
}
