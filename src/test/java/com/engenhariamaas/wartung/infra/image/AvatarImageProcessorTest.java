package com.engenhariamaas.wartung.infra.image;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class AvatarImageProcessorTest {

    private final AvatarImageProcessor processor = new AvatarImageProcessor();

    @Test
    void shouldResizeLargeImageDownToMaxDimension() throws IOException {
        byte[] large = imageBytes(1600, 1200, "jpg");

        AvatarImageProcessor.ProcessedImage result = processor.process(large, "image/jpeg");

        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(result.content()));
        assertThat(Math.max(resized.getWidth(), resized.getHeight())).isEqualTo(256);
        assertThat(result.content().length).isLessThan(large.length);
    }

    @Test
    void shouldPreserveAspectRatio() throws IOException {
        byte[] wide = imageBytes(1600, 800, "jpg");

        AvatarImageProcessor.ProcessedImage result = processor.process(wide, "image/jpeg");

        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(result.content()));
        assertThat(resized.getWidth()).isEqualTo(256);
        assertThat(resized.getHeight()).isEqualTo(128);
    }

    @Test
    void shouldKeepSmallImageUntouched() throws IOException {
        byte[] small = imageBytes(100, 100, "jpg");

        AvatarImageProcessor.ProcessedImage result = processor.process(small, "image/jpeg");

        // Reprocessar uma imagem que já cabe só perderia qualidade.
        assertThat(result.content()).isSameAs(small);
        assertThat(result.contentType()).isEqualTo("image/jpeg");
    }

    @Test
    void shouldKeepPngAsPngToPreserveTransparency() throws IOException {
        byte[] png = imageBytes(600, 600, "png");

        AvatarImageProcessor.ProcessedImage result = processor.process(png, "image/png");

        assertThat(result.contentType()).isEqualTo("image/png");
        assertThat(ImageIO.read(new ByteArrayInputStream(result.content()))).isNotNull();
    }

    @Test
    void shouldReturnOriginalWhenContentIsNotAReadableImage() {
        byte[] garbage = "isto não é uma imagem".getBytes();

        AvatarImageProcessor.ProcessedImage result = processor.process(garbage, "image/jpeg");

        // A foto de perfil nunca deve impedir o usuário de salvar seu cadastro.
        assertThat(result.content()).isSameAs(garbage);
    }

    private static byte[] imageBytes(int width, int height, String format) throws IOException {
        BufferedImage image = new BufferedImage(
                width, height,
                "png".equals(format) ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);

        Graphics2D g = image.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.ORANGE);
        g.fillOval(0, 0, width / 2, height / 2);
        g.dispose();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }
}
