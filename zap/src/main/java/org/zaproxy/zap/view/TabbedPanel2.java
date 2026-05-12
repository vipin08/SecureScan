package org.zaproxy.zap.view;

import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.AbstractFrame;
import org.parosproxy.paros.view.TabbedPanel;
import org.zaproxy.zap.utils.DisplayUtils;

@SuppressWarnings("serial")
public class TabbedPanel2 extends TabbedPanel {

    private static final long serialVersionUID = 1L;
    private static final Comparator<Component> NAME_COMPARATOR =
            (c1, c2) -> c1.getName().compareTo(c2.getName());

    private List<Component> fullTabList = new ArrayList<>();
    private List<Component> hiddenTabs = new ArrayList<>();
    private Map<Component, DetachedTabFrame> detachedTabs = new HashMap<>();

    private final List<DetachedTabListener> detachedTabListeners = new ArrayList<>();

    private static final Icon PLUS_ICON = getImageIcon("/resource/icon/fugue/plus.png");
    private static final Icon UI_TAB_EXCLAMATION_ICON =
            getImageIcon("/resource/icon/fugue/ui-tab-exclamation.png");

    private Component hiddenComponent = new JLabel();

    private static final Logger LOGGER = LogManager.getLogger(TabbedPanel2.class);

    private int prevTabIndex = -1;

    public TabbedPanel2() {
        super();

        var noVisibleTabsMsgPanel = new AbstractPanel();
        noVisibleTabsMsgPanel.setName(Constant.messages.getString("tab.noVisibleTabs.title"));
        noVisibleTabsMsgPanel.setIcon(UI_TAB_EXCLAMATION_ICON);
        noVisibleTabsMsgPanel.setHideable(false);
        noVisibleTabsMsgPanel.setLayout(new GridBagLayout());
        var msgPanelTextArea = new JTextArea(2, 20);
        msgPanelTextArea.setWrapStyleWord(true);
        msgPanelTextArea.setLineWrap(true);
        msgPanelTextArea.setEditable(false);
        noVisibleTabsMsgPanel.add(msgPanelTextArea);

        addChangeListener(e -> toggleNoVisibleTabsMessage(noVisibleTabsMsgPanel, msgPanelTextArea));

        this.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        setCloseButtonStates();
                        if (getSelectedComponent() != null
                                && getSelectedComponent().equals(hiddenComponent)) {

                            if (prevTabIndex == indexOfComponent(hiddenComponent)) {

                                setSelectedIndex(prevTabIndex - 1);
                            }
                        } else {
                            prevTabIndex = getSelectedIndex();
                        }
                    }
                });

        addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (hiddenComponent.equals(getSelectedComponent())) {
                            setSelectedIndex(prevTabIndex);
                            showHiddenTabPopup();
                        }
                        int tabIndex = indexAtLocation(e.getX(), e.getY());
                        if (tabIndex != -1 && SwingUtilities.isRightMouseButton(e)) {
                            var tab = getTabComponentAt(tabIndex);
                            if (tab instanceof TabbedPanelTab) {
                                var contextMenu = ((TabbedPanelTab) tab).getContextMenu();
                                contextMenu.show(e.getComponent(), e.getX(), e.getY());
                            }
                        }
                    }
                });
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (hiddenTabs != null) {
            hiddenTabs.forEach(tab -> SwingUtilities.updateComponentTreeUI(tab));
        }
    }

    private void toggleNoVisibleTabsMessage(AbstractPanel panel, JTextArea textArea) {
        SwingUtilities.invokeLater(
                () -> {
                    if (getTabCount() == 0) {

                        textArea.setText(
                                Constant.messages.getString("tab.noVisibleTabs.allDetachedMsg"));
                        insertTab(panel.getName(), panel.getIcon(), panel, null, 0);
                        setSelectedIndex(0);
                    } else if (indexOfComponent(hiddenComponent) == 0) {

                        textArea.setText(
                                Constant.messages.getString(
                                        "tab.noVisibleTabs.detachedOrHiddenMsg"));
                        insertTab(panel.getName(), panel.getIcon(), panel, null, 0);
                        setSelectedIndex(0);
                    } else if (!getVisiblePanels().isEmpty() && indexOfComponent(panel) != -1) {

                        removeTab(panel);
                    }
                });
    }

    private void showHiddenTabPopup() {
        JPopupMenu menu = new JPopupMenu();
        if (getMousePosition() == null) {

            return;
        }
        Collections.sort(this.hiddenTabs, NAME_COMPARATOR);

        for (Component c : this.hiddenTabs) {
            if (c instanceof AbstractPanel) {
                final AbstractPanel ap = (AbstractPanel) c;
                JMenuItem mi = new JMenuItem(ap.getName());
                mi.setIcon(ap.getIcon());
                mi.addActionListener(
                        new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                setVisible(ap, true);
                                ap.setTabFocus();
                            }
                        });
                menu.add(mi);
            }
        }
        menu.show(this, this.getMousePosition().x, this.getMousePosition().y);
    }

    private void setCloseButtonStates() {

        for (int i = 0; i < this.getTabCount(); i++) {
            Component tabCom = this.getTabComponentAt(i);
            if (tabCom != null && tabCom instanceof TabbedPanelTab) {
                TabbedPanelTab jp = (TabbedPanelTab) tabCom;
                jp.setEnabled(i == getSelectedIndex());
            }
        }
    }

    public void pinVisibleTabs() {
        for (int i = 0; i < this.getTabCount(); i++) {
            Component tabCom = this.getTabComponentAt(i);
            if (tabCom != null && tabCom instanceof TabbedPanelTab && tabCom.isVisible()) {
                TabbedPanelTab jp = (TabbedPanelTab) tabCom;
                jp.setPinned(true);
                this.saveTabState(jp.getAbstractPanel());
            }
        }
    }

    public void unpinTabs() {
        for (int i = 0; i < this.getTabCount(); i++) {
            Component tabCom = this.getTabComponentAt(i);
            if (tabCom != null && tabCom instanceof TabbedPanelTab && tabCom.isVisible()) {
                TabbedPanelTab jp = (TabbedPanelTab) tabCom;
                jp.setPinned(false);
                this.saveTabState(jp.getAbstractPanel());
            }
        }
    }

    private String safeName(String str) {
        return str.replaceAll("[^A-Za-z0-9]", "");
    }

    private boolean isTabPinned(Component c) {
        boolean showByDefault = false;
        if (c instanceof AbstractPanel) {
            showByDefault = ((AbstractPanel) c).isShowByDefault();
        }
        return Model.getSingleton()
                .getOptionsParam()
                .getConfig()
                .getBoolean(
                        OptionsParamView.TAB_PIN_OPTION + "." + safeName(c.getName()),
                        showByDefault);
    }

    protected void saveTabState(AbstractPanel ap) {
        if (ap == null) {
            return;
        }
        Model.getSingleton()
                .getOptionsParam()
                .getConfig()
                .setProperty(
                        OptionsParamView.TAB_PIN_OPTION + "." + safeName(ap.getName()),
                        ap.isPinned());
        try {
            Model.getSingleton().getOptionsParam().getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public boolean isTabVisible(Component c) {
        if (!this.fullTabList.contains(c)) {

            return false;
        }
        return !this.hiddenTabs.contains(c);
    }

    public void setVisible(Component c, boolean visible) {
        if (visible) {
            if (this.hiddenTabs.contains(c)) {

                if (c instanceof AbstractPanel) {

                    AbstractPanel panel = (AbstractPanel) c;
                    this.addTab(
                            c.getName(),
                            panel.getIcon(),
                            panel,
                            panel.isHideable(),
                            true,
                            panel.getTabIndex());
                } else {

                    int index = this.fullTabList.indexOf(c);
                    while (index >= 0) {
                        if (index > 0
                                && !this.hiddenTabs.contains(this.fullTabList.get(index - 1))) {

                            break;
                        }
                        index--;
                    }

                    this.addTab(c.getName(), null, c, true, true, index);
                }
                this.hiddenTabs.remove(c);
                handleHiddenTabListTab();
            }
            return;
        }

        hideTab(c);
    }

    private void hideTab(Component component) {
        if (hiddenTabs.contains(component)) {
            return;
        }
        hiddenTabs.add(component);

        int index = indexOfComponent(component);
        if (index != -1) {
            super.removeTabAt(index);
        }

        handleHiddenTabListTab();
    }

    void detachTab(Component component) {
        if (detachedTabs.containsKey(component) || !(component instanceof AbstractPanel)) {
            return;
        }

        var frame = new DetachedTabFrame((AbstractPanel) component, this);
        detachedTabListeners.forEach(listener -> listener.tabDetached(component));
        detachedTabs.put(component, frame);
        frame.addWindowListener(
                new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                        var parent = frame.getDetachedTabParent();
                        if (parent == null) {
                            return;
                        }
                        var panel = frame.getPanel();

                        parent.addTab(
                                panel.getName(),
                                panel.getIcon(),
                                panel,
                                panel.isHideable(),
                                true,
                                frame.getLastIndex());
                        panel.setTabFocus();
                        parent.detachedTabs.remove(panel);
                        parent.detachedTabListeners.forEach(
                                listener -> listener.tabReattached(panel));

                        if (TabbedPanel2.this != parent) {
                            fullTabList.add(panel);
                            detachedTabs.remove(panel);
                            detachedTabListeners.forEach(listener -> listener.tabReattached(panel));
                        }
                    }
                });
    }

    @Override
    public void addTab(String title, Icon icon, final Component c) {
        if (c instanceof AbstractPanel) {
            this.addTab((AbstractPanel) c);
        } else {
            this.addTab(title, icon, c, false, true, this.getTabCount());
        }
    }

    public void addTab(AbstractPanel panel) {
        addTab(panel, panel.getTabIndex());
    }

    public void addTabHidden(AbstractPanel panel) {
        this.addTab(
                panel.getName(),
                panel.getIcon(),
                panel,
                panel.isHideable(),
                false,
                panel.getTabIndex(),
                false);
    }

    public void addTab(AbstractPanel panel, int index) {
        boolean visible = !panel.isHideable() || this.isTabPinned(panel);
        this.addTab(panel.getName(), panel.getIcon(), panel, panel.isHideable(), visible, index);
    }

    public void addTab(
            String title,
            Icon icon,
            final Component c,
            boolean hideable,
            boolean visible,
            int index) {
        addTab(title, icon, c, hideable, visible, index, true);
    }

    @Override
    public void insertTab(String title, Icon icon, Component component, String tip, int index) {
        super.insertTab(title, icon, component, tip, index);
        if (!isPlusTab(icon)
                && !isNoVisibleTabsMessageTab(icon)
                && !this.fullTabList.contains(component)) {
            this.fullTabList.add(component);
        }
    }

    private boolean isPlusTab(Icon icon) {
        return icon == PLUS_ICON;
    }

    private boolean isNoVisibleTabsMessageTab(Icon icon) {
        return icon == UI_TAB_EXCLAMATION_ICON;
    }

    private void addTab(
            String title,
            Icon icon,
            final Component c,
            boolean hideable,
            boolean visible,
            int index,
            boolean reparent) {
        if (!this.fullTabList.contains(c)) {
            this.fullTabList.add(c);
        }

        if (c instanceof AbstractPanel) {
            if (reparent) {
                ((AbstractPanel) c).setParent(this);
            }
            ((AbstractPanel) c).setTabIndex(index);
            ((AbstractPanel) c).setHideable(hideable);
        }

        if (!visible) {
            hideTab(c);
            return;
        }

        this.hiddenTabs.remove(c);

        if (index == -1 || index > this.getTabCount()) {
            index = this.getTabCount();
        }
        if (icon instanceof ImageIcon) {
            icon = DisplayUtils.getScaledIcon((ImageIcon) icon);
        }

        super.insertTab(title, icon, c, c.getName(), index);

        int pos = this.indexOfComponent(c);

        this.setTabComponentAt(
                pos, new TabbedPanelTab(this, title, icon, c, hideable, this.isTabPinned(c)));

        handleHiddenTabListTab();

        if ((index == 0 || getTabCount() == 1) && indexOfComponent(c) != -1) {

            setSelectedComponent(c);
        }
    }

    private void handleHiddenTabListTab() {
        if (indexOfComponent(hiddenComponent) >= 0) {

            super.remove(hiddenComponent);
        }
        if (this.hiddenTabs.size() > 0) {

            super.addTab("", PLUS_ICON, hiddenComponent);
        }
    }

    public boolean hasDetachedTabs() {
        return !detachedTabs.isEmpty();
    }

    public void closeAllDetachedTabs() {
        for (var frame : detachedTabs.values()) {
            frame.reattach();
        }
    }

    public Map<Component, DetachedTabFrame> getDetachedTabs() {
        return detachedTabs;
    }

    public void setDetachedTabs(Set<DetachedTabFrame> detachedTabs) {
        fullTabList.addAll(this.detachedTabs.keySet());
        this.detachedTabs.clear();
        for (var frame : detachedTabs) {
            this.detachedTabs.put(frame.getPanel(), frame);
            removeFromInternalState(frame.getPanel());
            frame.setDetachedTabParent(this);
        }
    }

    public void setTabLocked(AbstractPanel panel, boolean lock) {
        for (int i = 0; i < this.getTabCount(); i++) {
            Component tabCom = this.getTabComponentAt(i);
            if (tabCom != null && tabCom instanceof TabbedPanelTab && tabCom.isVisible()) {
                TabbedPanelTab jp = (TabbedPanelTab) tabCom;
                if (panel.equals(jp.getAbstractPanel())) {
                    jp.setLocked(!lock);
                }
            }
        }
    }

    @Override
    public void setIconAt(int index, Icon icon) {
        Component tabCom = this.getTabComponentAt(index);
        if (tabCom != null && tabCom instanceof JPanel) {
            Component c = ((JPanel) tabCom).getComponent(0);
            if (c != null && c instanceof JLabel) {
                ((JLabel) c).setIcon(icon);
            }
        }
    }

    @Override
    public void setTitleAt(int index, String title) {
        Component tabCom = this.getTabComponentAt(index);
        if (tabCom != null && tabCom instanceof JPanel) {
            Component c = ((JPanel) tabCom).getComponent(0);
            if (c != null && c instanceof JLabel) {
                ((JLabel) c).setText(title);
            }
        } else {
            super.setTitleAt(index, title);
        }
    }

    public List<Component> getTabList() {
        return Collections.unmodifiableList(this.fullTabList);
    }

    public List<Component> getSortedTabList() {
        List<Component> copy = new ArrayList<>(this.fullTabList);
        Collections.sort(copy, NAME_COMPARATOR);
        return copy;
    }

    public void removeTab(AbstractPanel panel) {
        if (this.detachedTabs.containsKey(panel)) {
            detachedTabs.get(panel).reattach();
        }
        this.remove(panel);

        removeFromInternalState(panel);
    }

    @Override
    public void removeTabAt(int index) {
        if (index < 0 || index >= getTabCount()) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", Tab count: " + getTabCount());
        }

        Component component = getComponentAt(index);
        super.removeTabAt(index);

        if (!(component instanceof AbstractPanel)) {
            return;
        }

        removeFromInternalState(component);
    }

    private void removeFromInternalState(Component panel) {
        this.fullTabList.remove(panel);
        if (this.hiddenTabs.remove(panel)) {
            handleHiddenTabListTab();
        }
    }

    @Override
    public void removeAll() {
        fullTabList.clear();
        hiddenTabs.clear();
        detachedTabs.clear();

        removeAllTabs();
        closeAllDetachedTabs();
    }

    private void removeAllTabs() {
        setSelectedIndex(-1);
        int tabCount = getTabCount();
        while (tabCount-- > 0) {
            super.removeTabAt(tabCount);
        }

        handleHiddenTabListTab();
    }

    public void hideAllTabs() {
        hiddenTabs.clear();
        hiddenTabs.addAll(fullTabList);

        removeAllTabs();
    }

    public void setShowTabNames(boolean showTabNames) {
        for (int i = 0; i < getTabCount(); i++) {
            String title = showTabNames ? getComponentAt(i).getName() : "";
            setTitleAt(i, title);
        }
    }

    @Override
    protected void fireStateChanged() {
        super.fireStateChanged();

        Component comp = getSelectedComponent();
        if (comp instanceof AbstractPanel) {
            ((AbstractPanel) comp).tabSelected();
        }
    }

    public boolean isActive() {
        return false;
    }

    public List<AbstractPanel> getPanels() {
        List<AbstractPanel> panels = new ArrayList<>();
        for (Component component : fullTabList) {
            if (component instanceof AbstractPanel) {
                panels.add((AbstractPanel) component);
            }
        }
        return panels;
    }

    public List<AbstractPanel> getVisiblePanels() {
        return fullTabList.stream()
                .filter(AbstractPanel.class::isInstance)
                .map(AbstractPanel.class::cast)
                .filter(Predicate.not(hiddenTabs::contains))
                .collect(Collectors.toList());
    }

    public void setVisiblePanels(List<AbstractPanel> panels) {
        hideAllTabs();

        for (Component component : fullTabList) {
            if (panels.contains(component)) {
                setVisible(component, true);
            } else if (component instanceof AbstractPanel) {
                AbstractPanel ap = (AbstractPanel) component;
                if (!canHidePanel(ap)) {
                    setVisible(component, true);
                } else {
                    ap.setParent(this);
                }
            }
        }

        if (getSelectedComponent() == null && getTabCount() > 0) {
            setSelectedIndex(0);
        }
    }

    public void setPanelsVisible(boolean visible) {
        for (Component component : fullTabList) {
            if (component instanceof AbstractPanel) {
                AbstractPanel ap = (AbstractPanel) component;
                boolean canChangeVisibility = true;
                if (!visible) {
                    canChangeVisibility = canHidePanel(ap);
                }

                if (canChangeVisibility) {
                    setVisible(component, visible);
                }
            }
        }
    }

    public void addDetachedTabListener(DetachedTabListener listener) {
        detachedTabListeners.add(listener);
    }

    public void removeDetachedTabListener(DetachedTabListener listener) {
        detachedTabListeners.remove(listener);
    }

    private static boolean canHidePanel(AbstractPanel panel) {
        return panel.isHideable() && !panel.isPinned();
    }

    private static ImageIcon getImageIcon(String resourceName) {
        return DisplayUtils.getScaledIcon(
                new ImageIcon(TabbedPanel2.class.getResource(resourceName)));
    }

    public static class DetachedTabFrame extends AbstractFrame {
        TabbedPanel2 detachedTabParent;
        AbstractPanel panel;
        int lastIndex;

        public DetachedTabFrame(AbstractPanel panel, TabbedPanel2 detachedTabParent) {
            super(getPrefnzPrefix(panel.getName()));
            this.panel = panel;
            this.detachedTabParent = detachedTabParent;
            lastIndex = detachedTabParent.indexOfComponent(panel);

            setTitle(panel.getName());
            getContentPane().add(panel);
            setVisible(true);
        }

        public void reattach() {
            for (var listener : getWindowListeners()) {
                listener.windowClosing(null);
            }
            dispose();
        }

        public int getLastIndex() {
            return lastIndex;
        }

        public AbstractPanel getPanel() {
            return panel;
        }

        public TabbedPanel2 getDetachedTabParent() {
            return detachedTabParent;
        }

        public void setDetachedTabParent(TabbedPanel2 detachedTabParent) {
            this.detachedTabParent = detachedTabParent;
        }

        private static String getPrefnzPrefix(String title) {
            return DetachedTabFrame.class.getSimpleName()
                    + "."
                    + title.toLowerCase(Locale.ROOT).replaceAll("[^a-zA-Z0-9]+", "_")
                    + ".";
        }
    }

    public interface DetachedTabListener {
        void tabDetached(Component c);

        void tabReattached(Component c);
    }
}
