package com.engenhariamaas.wartung.infra.image;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Reduz a foto de perfil antes de guardá-la no banco.
 *
 * <p>Sem isso, a imagem é armazenada exatamente como enviada: uma foto de celular
 * (tipicamente de 3 a 8 MB) seria gravada inteira e trafegada inteira a cada
 * carregamento de tela, para ser exibida num círculo de poucas dezenas de pixels.
 * O limite de upload da aplicação é de dezenas de MB, então o cenário é real.
 *
 * <p>Imagens que já cabem no limite não são reprocessadas, para não perder qualidade
 * à toa. Formatos que o {@link ImageIO} não souber ler são mantidos como vieram —
 * a foto de perfil nunca deve impedir o usuário de salvar o próprio cadastro.
 */
@Slf4j
@Component
public class AvatarImageProcessor {

    /** Lado máximo, em pixels. O avatar é exibido pequeno, em miniatura. */
    private static final int MAX_DIMENSION = 256;

    private static final String PNG_CONTENT_TYPE = "image/png";
    private static final float JPEG_QUALITY_FORMAT_FALLBACK = 0.85f;

    public ProcessedImage process(byte[] original, String contentType) {
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(original));

            if (source == null) {
                log.warn("Formato de imagem não reconhecido ({}); avatar mantido sem redimensionar",
                        contentType);
                return new ProcessedImage(original, contentType);
            }

            if (source.getWidth() <= MAX_DIMENSION && source.getHeight() <= MAX_DIMENSION) {
                return new ProcessedImage(original, contentType);
            }

            boolean keepAlpha = PNG_CONTENT_TYPE.equalsIgnoreCase(contentType);
            BufferedImage resized = scale(source, keepAlpha);

            String outputFormat = keepAlpha ? "png" : "jpg";
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (!ImageIO.write(resized, outputFormat, out)) {
                log.warn("Não foi possível reescrever o avatar como {}; mantido o original", outputFormat);
                return new ProcessedImage(original, contentType);
            }

            byte[] result = out.toByteArray();
            log.info("Avatar redimensionado de {}x{} para {}x{} ({} KB -> {} KB)",
                    source.getWidth(), source.getHeight(), resized.getWidth(), resized.getHeight(),
                    original.length / 1024, result.length / 1024);

            return new ProcessedImage(result, keepAlpha ? PNG_CONTENT_TYPE : "image/jpeg");

        } catch (IOException e) {
            // Falhar aqui impediria o usuário de trocar a própria foto; preferimos
            // gravar o original a interromper a operação.
            log.warn("Falha ao redimensionar avatar; mantido o arquivo original", e);
            return new ProcessedImage(original, contentType);
        }
    }

    private BufferedImage scale(BufferedImage source, boolean keepAlpha) {
        double factor = (double) MAX_DIMENSION / Math.max(source.getWidth(), source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * factor));
        int height = Math.max(1, (int) Math.round(source.getHeight() * factor));

        int imageType = keepAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage target = new BufferedImage(width, height, imageType);

        Graphics2D graphics = target.createGraphics();
        try {
            if (!keepAlpha) {
                // JPEG não tem canal alfa: sem um fundo, áreas transparentes virariam pretas.
                graphics.setColor(java.awt.Color.WHITE);
                graphics.fillRect(0, 0, width, height);
            }
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }

        return target;
    }

    /** Resultado do processamento: o conteúdo final e o tipo correspondente. */
    public record ProcessedImage(byte[] content, String contentType) {
    }
}
