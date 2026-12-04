package ca.utoronto.csc207.ygo.entity;

import java.util.Objects;
import java.util.OptionalInt;

/** An immutable snapshot of a catalog card. Missing combat stats are valid. */
public final class Card {
  private final long id;
  private final String name;
  private final String type;
  private final String description;
  private final Integer attack;
  private final Integer defense;
  private final Integer level;
  private final String imageUrl;

  /** Creates a card with no artwork URL. */
  public Card(
      long id,
      String name,
      String type,
      String description,
      Integer attack,
      Integer defense,
      Integer level) {
    this(id, name, type, description, attack, defense, level, "");
  }

  /** Creates a card with optional combat stats and an artwork URL. */
  public Card(
      long id,
      String name,
      String type,
      String description,
      Integer attack,
      Integer defense,
      Integer level,
      String imageUrl) {
    if (id <= 0) {
      throw new IllegalArgumentException("Card ID must be positive.");
    }
    this.id = id;
    this.name = requiredText(name, "Card name");
    this.type = requiredText(type, "Card type");
    this.description = Objects.requireNonNull(description, "description");
    this.attack = attack;
    this.defense = defense;
    this.level = level;
    this.imageUrl = Objects.requireNonNull(imageUrl, "imageUrl");
  }

  /** Returns the provider ID used to identify the card. */
  public long id() {
    return id;
  }

  /** Returns the display name. */
  public String name() {
    return name;
  }

  /** Returns the provider card type. */
  public String type() {
    return type;
  }

  /** Returns the card text. */
  public String description() {
    return description;
  }

  /** Returns the attack value when available. */
  public OptionalInt attack() {
    return optional(attack);
  }

  /** Returns the defense value when available. */
  public OptionalInt defense() {
    return optional(defense);
  }

  /** Returns the level when available. */
  public OptionalInt level() {
    return optional(level);
  }

  /** Returns the artwork URL, or an empty string when unavailable. */
  public String imageUrl() {
    return imageUrl;
  }

  private static String requiredText(String value, String field) {
    String text = Objects.requireNonNull(value, field).strip();
    if (text.isEmpty()) {
      throw new IllegalArgumentException(field + " must not be blank.");
    }
    return text;
  }

  private static OptionalInt optional(Integer value) {
    return value == null ? OptionalInt.empty() : OptionalInt.of(value);
  }
}
