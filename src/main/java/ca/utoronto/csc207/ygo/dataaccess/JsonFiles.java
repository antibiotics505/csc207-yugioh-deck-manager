package ca.utoronto.csc207.ygo.dataaccess;

import ca.utoronto.csc207.ygo.entity.Card;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.json.JSONObject;

final class JsonFiles {
  private JsonFiles() {}

  static Card readCard(JSONObject data) {
    return new Card(
        data.getLong("id"),
        data.getString("name"),
        data.getString("type"),
        data.getString("description"),
        optionalInt(data, "atk"),
        optionalInt(data, "def"),
        optionalInt(data, "level"));
  }

  static JSONObject writeCard(Card card) {
    return new JSONObject()
        .put("id", card.id())
        .put("name", card.name())
        .put("type", card.type())
        .put("description", card.description())
        .put("atk", card.attack().isPresent() ? card.attack().getAsInt() : null)
        .put("def", card.defense().isPresent() ? card.defense().getAsInt() : null)
        .put("level", card.level().isPresent() ? card.level().getAsInt() : null);
  }

  private static Integer optionalInt(JSONObject card, String key) {
    return card.isNull(key) ? null : card.getInt(key);
  }

  static void write(Path file, JSONObject saved) throws IOException {
    Files.createDirectories(file.getParent());
    Path temporary = Files.createTempFile(file.getParent(), "cards-", ".tmp");
    try {
      Files.writeString(temporary, saved.toString(2));
      try {
        Files.move(
            temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException exception) {
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      try {
        Files.deleteIfExists(temporary);
      } catch (IOException ignored) {
        // A cleanup failure must not mask the save result.
      }
    }
  }
}
