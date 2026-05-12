package org.parosproxy.paros.view;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowStateListener;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.JFrame;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.DisplayUtils;

@SuppressWarnings("serial")
public class AbstractFrame extends JFrame {

    private static final long serialVersionUID = 6751593232255236597L;

    private static final String PREF_WINDOW_STATE = "window.state";
    private static final String PREF_WINDOW_SIZE = "window.size";
    private static final String PREF_WINDOW_POSITION = "window.position";

    private static final int WINDOW_DEFAULT_WIDTH = 800;
    private static final int WINDOW_DEFAULT_HEIGHT = 600;

    private final Preferences preferences;

    private final String prefnzPrefix;
    private static final Logger LOGGER = LogManager.getLogger(AbstractFrame.class);

    public AbstractFrame() {
        this(null);
    }

    protected AbstractFrame(String prefnzPrefix) {
        super();
        this.preferences = Preferences.userNodeForPackage(getClass());
        this.prefnzPrefix =
                prefnzPrefix == null
                        ? this.getClass().getSimpleName() + "."
                        : StringUtils.left(prefnzPrefix, Preferences.MAX_KEY_LENGTH);
        initialize();
    }

    private void initialize() {

        this.setIconImages(DisplayUtils.getZapIconImages());

        this.setVisible(false);
        this.setTitle(Constant.PROGRAM_NAME);

        final Dimension dim = restoreWindowSize();
        if (dim == null) {
            this.setSize(WINDOW_DEFAULT_WIDTH, WINDOW_DEFAULT_HEIGHT);
        }
        final Point point = restoreWindowLocation();
        if (point == null) {
            centerFrame();
        }
        restoreWindowState();
        this.addWindowStateListener(new FrameWindowStateListener());
        this.addComponentListener(new FrameResizedListener());
    }

    public void centerFrame() {
        final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        final Dimension frameSize = this.getSize();
        if (frameSize.height > screenSize.height) {
            frameSize.height = screenSize.height;
        }
        if (frameSize.width > screenSize.width) {
            frameSize.width = screenSize.width;
        }
        this.setLocation(
                (screenSize.width - frameSize.width) / 2,
                (screenSize.height - frameSize.height) / 2);
    }

    private void saveWindowState(int windowstate) {
        if ((windowstate & Frame.ICONIFIED) == Frame.ICONIFIED) {
            preferences.put(
                    prefnzPrefix + PREF_WINDOW_STATE, SimpleWindowState.ICONIFIED.toString());
            LOGGER.debug("Saving preference {}={}", PREF_WINDOW_STATE, SimpleWindowState.ICONIFIED);
        }
        if ((windowstate & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH) {
            preferences.put(
                    prefnzPrefix + PREF_WINDOW_STATE, SimpleWindowState.MAXIMIZED.toString());
            LOGGER.debug("Saving preference {}={}", PREF_WINDOW_STATE, SimpleWindowState.MAXIMIZED);
        }
        if (windowstate == Frame.NORMAL) { 
            preferences.put(prefnzPrefix + PREF_WINDOW_STATE, SimpleWindowState.NORMAL.toString());
            LOGGER.debug("Saving preference {}={}", PREF_WINDOW_STATE, SimpleWindowState.NORMAL);
        }
    }

    private SimpleWindowState restoreWindowState() {
        SimpleWindowState laststate = null;
        final String statestr = preferences.get(prefnzPrefix + PREF_WINDOW_STATE, null);
        LOGGER.debug("Restoring preference {}={}", PREF_WINDOW_STATE, statestr);
        if (statestr != null) {
            SimpleWindowState state = null;
            try {
                state = SimpleWindowState.valueOf(statestr);
            } catch (final IllegalArgumentException e) {
                state = null;
            }
            if (state != null) {
                switch (state) {
                    case ICONIFIED:
                        this.setExtendedState(Frame.ICONIFIED);
                        break;
                    case NORMAL:
                        this.setExtendedState(Frame.NORMAL);
                        break;
                    case MAXIMIZED:
                        this.setExtendedState(Frame.MAXIMIZED_BOTH);
                        break;
                    default:
                        LOGGER.error(
                                "Invalid window state (nothing will be changed): {}", statestr);
                }
            }
            laststate = state;
        }
        return laststate;
    }

    private void saveWindowSize(Dimension size) {
        if (size != null) {
            LOGGER.debug("Saving preference {}={},{}", PREF_WINDOW_SIZE, size.width, size.height);
            this.preferences.put(prefnzPrefix + PREF_WINDOW_SIZE, size.width + "," + size.height);
        }
    }

    private Dimension restoreWindowSize() {
        Dimension result = null;
        final String sizestr = preferences.get(prefnzPrefix + PREF_WINDOW_SIZE, null);
        if (sizestr != null) {
            int width = 0;
            int height = 0;
            final String[] sizes = sizestr.split("[,]");
            try {
                width = Integer.parseInt(sizes[0].trim());
                height = Integer.parseInt(sizes[1].trim());
            } catch (final Exception e) {

            }
            if (width > 0 && height > 0) {
                result = new Dimension(width, height);
                LOGGER.debug(
                        "Restoring preference {}={},{}",
                        PREF_WINDOW_SIZE,
                        result.width,
                        result.height);
                this.setSize(result);
            }
        }
        return result;
    }

    private void saveWindowLocation(Point point) {
        if (point != null) {
            if (getExtendedState() == Frame.NORMAL) {
                LOGGER.debug("Saving preference {}={},{}", PREF_WINDOW_POSITION, point.x, point.y);
                this.preferences.put(prefnzPrefix + PREF_WINDOW_POSITION, point.x + "," + point.y);
            } else {
                LOGGER.debug(
                        "Preference {} not saved, cause window state is not 'normal'.",
                        PREF_WINDOW_POSITION);
            }
        }
    }

    private Point restoreWindowLocation() {
        Point result = null;
        final String sizestr = preferences.get(prefnzPrefix + PREF_WINDOW_POSITION, null);
        if (sizestr != null) {
            int x = 0;
            int y = 0;
            final String[] sizes = sizestr.split("[,]");
            try {
                x = Integer.parseInt(sizes[0].trim());
                y = Integer.parseInt(sizes[1].trim());
            } catch (final Exception e) {

            }
            if (x > 0 && y > 0) {
                result = new Point(x, y);
                LOGGER.debug(
                        "Restoring preference {}={},{}", PREF_WINDOW_POSITION, result.x, result.y);
                this.setLocation(result);
            }
        }
        return result;
    }

    @Override
    public void dispose() {
        super.dispose();
        try {
            this.preferences.flush();
        } catch (final BackingStoreException e) {
            LOGGER.error("Error while saving the preferences", e);
        }
    }

    private final class FrameWindowStateListener implements WindowStateListener {
        @Override
        public void windowStateChanged(WindowEvent e) {
            saveWindowState(e.getNewState());
        }
    }

    private final class FrameResizedListener extends ComponentAdapter {

        @Override
        public void componentResized(ComponentEvent e) {
            if (e.getComponent() != null) {
                saveWindowSize(e.getComponent().getSize());
            }
        }

        @Override
        public void componentMoved(ComponentEvent e) {
            if (e.getComponent() != null) {
                saveWindowLocation(e.getComponent().getLocation());
            }
        }
    }

    private enum SimpleWindowState {
        ICONIFIED,
        NORMAL,
        MAXIMIZED;
    }
}
