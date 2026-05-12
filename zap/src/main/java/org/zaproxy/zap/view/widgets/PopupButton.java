package org.zaproxy.zap.view.widgets;

import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

@SuppressWarnings("serial")
public abstract class PopupButton extends JButton {
    private static final long serialVersionUID = 1L;
    private ActionListener actionListener;

    public PopupButton() {
        super();
        addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mousePressed(MouseEvent e) {
                        getPopupMenu().show(PopupButton.this, 0, getHeight());
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        repaint();
                    }
                });
    }

    private ActionListener getActionListener() {
        if (actionListener == null) {
            actionListener =
                    e -> {
                        Object o = e.getSource();
                        if (o instanceof JMenuItem) {
                            menuItemSelected(((JMenuItem) o).getText());
                        }
                    };
        }
        return actionListener;
    }

    private JPopupMenu getPopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        String selected = this.getSelectedMenuItem();
        for (String option : getMenuItemNames()) {
            JMenuItem item = new JMenuItem(option);
            item.addActionListener(getActionListener());
            if (option.equals(selected)) {
                item.setSelected(true);
                item.setEnabled(false);
                item.setIcon(
                        new ImageIcon(this.getClass().getResource("/resource/icon/105_gray.png")));
            }
            popupMenu.add(item);
        }
        return popupMenu;
    }

    public abstract List<String> getMenuItemNames();

    public abstract void menuItemSelected(String menuItemName);

    public abstract String getSelectedMenuItem();
}
