package ca.utoronto.csc207.ygo.entity;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityValidationTest {
    private final Card card = new Card(1, "Sample", "Monster", "", null, null, null);

    @Test
    void cardRejectsInvalidIdentity() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(0, "Sample", "Monster", "", null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Card(1, " ", "Monster", "", null, null, null));
        assertEquals("", card.imageUrl());
    }

    @Test
    void deckRejectsBlankNamesAndMismatchedKeys() {
        UUID id = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new Deck(id, " ", Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Deck(id, "Deck", Map.of(2L, new DeckEntry(card, 1))));
    }

    @Test
    void ownedCopiesPreserveTheCardAndEnforceBounds() {
        CollectionEntry entry = new CollectionEntry(card, Quantity.MIN);
        assertSame(card, entry.withQuantity(Quantity.MAX).card());
        assertThrows(IllegalArgumentException.class, () -> entry.withQuantity(Quantity.MAX + 1));
    }
}
