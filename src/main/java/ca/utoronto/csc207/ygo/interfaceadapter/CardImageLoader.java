package ca.utoronto.csc207.ygo.interfaceadapter;

import ca.utoronto.csc207.ygo.entity.Card;
import java.awt.image.BufferedImage;
import java.io.IOException;

/** Loads artwork for the selected catalog card. */
public interface CardImageLoader {
  /** Reads the thumbnail for a card from the configured source. */
  BufferedImage load(Card card) throws IOException, InterruptedException;
}
