package org.zaproxy.zap.view;

import java.awt.Component;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;

@SuppressWarnings("serial")
public class OverlayIcon extends ImageIcon {
    private static final long serialVersionUID = 1L;
    private ImageIcon base;
    private List<ImageIcon> overlays;

    public OverlayIcon(ImageIcon base) {
        super(base.getImage());
        this.base = base;
        this.overlays = new ArrayList<>();
    }

    public void add(ImageIcon overlay) {
        overlays.add(overlay);
    }

    public OverlayIcon getScaledInstance(int width, int height, int hints) {
        if (base.getIconWidth() >= width && base.getIconHeight() >= height) {
            return this;
        }
        OverlayIcon scaledIcon = new OverlayIcon(getScaledIcon(base, width, height, hints));
        overlays.forEach(o -> scaledIcon.add(getScaledIcon(o, width, height, hints)));
        return scaledIcon;
    }

    private static ImageIcon getScaledIcon(ImageIcon icon, int width, int height, int hints) {
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, hints));
    }

    @Override
    public synchronized void paintIcon(Component c, Graphics g, int x, int y) {
        base.paintIcon(c, g, x, y);
        for (ImageIcon icon : overlays) {
            icon.paintIcon(c, g, x, y);
        }
    }
}
