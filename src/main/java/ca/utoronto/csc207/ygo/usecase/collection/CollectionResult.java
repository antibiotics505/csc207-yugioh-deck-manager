package ca.utoronto.csc207.ygo.usecase.collection;

import ca.utoronto.csc207.ygo.entity.CollectionEntry;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Carries a committed collection snapshot to the presenter. */
public final class CollectionResult {
  private final Map<Long, CollectionEntry> entries;

  /** Copies the saved entries in display order. */
  public CollectionResult(Map<Long, CollectionEntry> entries) {
    this.entries = Collections.unmodifiableMap(new LinkedHashMap<>(entries));
  }

  /** Returns the immutable snapshot keyed by card ID. */
  public Map<Long, CollectionEntry> entries() {
    return entries;
  }
}
