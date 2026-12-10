package ec.edu.espe.tecnizoneapp.utils;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Company logo shown on the splash screen: the image /images/logo.png
 * when it exists, otherwise the wrench and computer figures.
 *
 * @author CodeX3Team, @ESPE
 */
public final class BrandLogo {

    private static final String LOGO_RESOURCE = "/images/logo.png";
    private static final String FALLBACK_FIGURES = "🔧💻";
    private static final String EMOJI_FONT = "Segoe UI Emoji";
    private static final int FALLBACK_FONT_SIZE = 96;

    private BrandLogo() {
    }

    public static BufferedImage createImage() {

        BufferedImage logo = loadLogoResource();

        return logo != null ? logo : drawFallbackFigures();
    }

    private static BufferedImage loadLogoResource() {

        try (InputStream input =
                BrandLogo.class.getResourceAsStream(LOGO_RESOURCE)) {

            return input == null ? null : ImageIO.read(input);

        } catch (IOException ex) {

            return null;
        }
    }

    private static BufferedImage drawFallbackFigures() {

        Font font = new Font(EMOJI_FONT, Font.PLAIN, FALLBACK_FONT_SIZE);

        FontMetrics metrics = measure(font);

        BufferedImage image = new BufferedImage(
                metrics.stringWidth(FALLBACK_FIGURES),
                metrics.getHeight(),
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D graphics = image.createGraphics();

        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        graphics.setColor(Color.BLACK);
        graphics.setFont(font);
        graphics.drawString(FALLBACK_FIGURES, 0, metrics.getAscent());
        graphics.dispose();

        return image;
    }

    private static FontMetrics measure(Font font) {

        Graphics2D graphics =
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
                        .createGraphics();

        try {

            return graphics.getFontMetrics(font);

        } finally {

            graphics.dispose();
        }
    }
}
