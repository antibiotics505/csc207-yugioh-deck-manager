# Yu-Gi-Oh! Collection and Deck Manager

CSC207 Fall 2026, Group 17. This Java Swing app lets you look up cards, track the copies you own, and save named decks. Deck quantities are independent of your collection.

## Run

Use JDK 11 or later, Maven, and a desktop session.

```sh
mvn clean verify
java -jar target/yugioh-deck-manager-0.1.0-SNAPSHOT.jar
```

`mvn verify` runs the tests and Checkstyle. The build can run without opening the app.

## MVP

| Use case | Lead | User story |
| --- | --- | --- |
| Search and inspect cards | Isaac Xu | I want to find a card by name and check its details. |
| Track owned copies | Jett Pei | I want to record how many copies of each card I own. |
| Save and reopen decks | Xinchen Wei | I want to save a named deck and reopen it later. |

- **Catalog.** Enter a card name and click **Search**. Select a result to see its details and image. An empty query shows a prompt, a query with no matches shows an empty list, and a network failure shows an error.
- **Collection.** Select a catalog card and click **Add to Collection**. In **Collection**, use **Set** or **Remove** to change the owned count. The change appears after it saves. If saving fails, the previous count is kept.
- **Decks.** To add a card, select it in **Collection** and click **Add to Deck…**. Choose a saved deck or create and name a new one in the dialog. In **Decks**, open a deck from **Saved decks**, select a row, and use **Set** or **Remove** to edit its planned copies. Click **Save** to keep your edits. If saving fails, the draft stays open.

## Data model

| Entity | Fields | Key methods |
| --- | --- | --- |
| `Card` | Provider ID, name, type, description, optional ATK, DEF and level, and image URL | `id()`, `name()`, `attack()`, `defense()`, `level()`, `imageUrl()` |
| `CollectionEntry` | Card and owned quantity | `card()`, `quantity()`, `withQuantity()` |
| `Deck` | UUID, name, and entries keyed by card ID | `withEntry()`, `withoutEntry()`, `withName()`, `totalCopies()` |
| `DeckEntry` | Card and planned quantity | `card()`, `quantity()`, `withQuantity()` |

## API and storage

The app uses the [YGOPRODeck API](https://ygoprodeck.com/api-guide/) for card details and image URLs. Live card-name searches were verified from the Java app. Search requires an internet connection.

The app stores owned copies in `~/.csc207-ygo/collection.json`, saved decks in `~/.csc207-ygo/decks.json`, and downloaded card images in `~/.csc207-ygo/card-images/`.
