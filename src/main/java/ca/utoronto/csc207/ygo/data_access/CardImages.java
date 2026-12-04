package ca.utoronto.csc207.ygo.data_access;

import ca.utoronto.csc207.ygo.entity.Card;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public final class CardImages {
    private final Path directory;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public CardImages(Path directory) {
        this.directory = directory;
    }

    public synchronized BufferedImage load(Card card) throws IOException, InterruptedException {
        Path file = directory.resolve(card.id() + ".jpg");
        if (Files.exists(file)) {
            BufferedImage cached = ImageIO.read(file.toFile());
            if (cached != null) {
                return cached;
            }
        }

        URI source = URI.create(card.imageUrl());
        if (!"https".equals(source.getScheme()) || !"images.ygoprodeck.com".equals(source.getHost())) {
            throw new IOException("Invalid card image URL.");
        }
        HttpRequest request = HttpRequest.newBuilder(source).timeout(Duration.ofSeconds(10)).build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IOException("Card image returned HTTP " + response.statusCode() + ".");
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(response.body()));
        if (image == null) {
            throw new IOException("Could not read card image.");
        }

        Files.createDirectories(directory);
        Files.write(file, response.body());
        return image;
    }
}
