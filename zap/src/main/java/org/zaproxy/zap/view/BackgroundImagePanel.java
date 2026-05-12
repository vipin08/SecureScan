package org.zaproxy.zap.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import org.zaproxy.zap.utils.DisplayUtils;

@SuppressWarnings("serial")
public class BackgroundImagePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private BufferedImage img;
    private double scale = 1;

    public BackgroundImagePanel() {
        img = null;
    }

    public BackgroundImagePanel(URL imageUrl) {
        setBackgroundImage(imageUrl);
    }

    public final void setBackgroundImage(URL imageUrl) {
        if (imageUrl != null) {
            try {
                img = ImageIO.read(imageUrl);

            } catch (IOException ioe) {

            }
        }
    }

    public final void setBackgroundImage(URL imageUrl, double scale) {
        this.setBackgroundImage(imageUrl);
        this.scale = scale;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (img != null) {
            setOpaque(false);
            Map<RenderingHints.Key, Object> hints = new HashMap<>();
            hints.put(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            hints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            hints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ((Graphics2D) g).addRenderingHints(hints);
            g.drawImage(
                    img,
                    0,
                    0,
                    (int) (DisplayUtils.getScaledSize(img.getWidth()) * scale),
                    (int) (DisplayUtils.getScaledSize(img.getHeight()) * scale),
                    null);
        }

        super.paintComponent(g);
    }
}
