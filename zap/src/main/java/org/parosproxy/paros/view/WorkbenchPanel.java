package org.parosproxy.paros.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.view.ComponentMaximiser;
import org.zaproxy.zap.view.ComponentMaximiserMouseListener;
import org.zaproxy.zap.view.TabbedPanel2;

@SuppressWarnings("serial")
public class WorkbenchPanel extends JPanel {

    public enum Layout {

        EXPAND_SELECT(0),

        EXPAND_STATUS(1),

        FULL(2);

        private final int id;

        private Layout(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public static Layout getLayout(int id) {
            if (id == Layout.EXPAND_SELECT.getId()) {
                return Layout.EXPAND_SELECT;
            }
            if (id == Layout.EXPAND_STATUS.getId()) {
                return Layout.EXPAND_STATUS;
            }
            if (id == Layout.FULL.getId()) {
                return Layout.FULL;
            }
            return Layout.EXPAND_STATUS;
        }
    }

    public enum ResponsePanelPosition {

        TABS_SIDE_BY_SIDE,

        PANEL_ABOVE,

        PANELS_SIDE_BY_SIDE,

        TAB_SIDE_BY_SIDE
    }

    public enum PanelType {

        STATUS,

        SELECT,

        WORK
    }

    private static final long serialVersionUID = -4610792807151921550L;

    private static final Logger LOGGER = LogManager.getLogger(WorkbenchPanel.class);

    private static final String PREF_DIVIDER_LOCATION = "divider.location";
    private static final String DIVIDER_VERTICAL = "vertical";
    private static final String DIVIDER_HORIZONTAL = "horizontal";

    private final Preferences preferences;
    private final String prefnzPrefix = this.getClass().getSimpleName() + ".";

    private final AbstractPanel requestPanel;

    private final AbstractPanel responsePanel;

    private final TabbedPanel2 responseTabbedPanel;

    private int requestTabIndex;

    private JSplitPane splitRequestAndResponse;

    private AbstractPanel splitRequestAndResponsePanel;

    private final ComponentMaximiser componentMaximiser;

    private Layout layout;

    private ResponsePanelPosition responsePanelPosition;

    private TabbedPanel2 tabbedStatus;

    private JPanel paneStatus;

    private TabbedPanel2 tabbedSelect;

    private JPanel paneSelect;

    private TabbedPanel2 tabbedWork;

    private JPanel paneWork;

    private TabbedPanel2 tabbedFull;

    private JPanel fullLayoutPanel;

    private boolean showTabNames;

    private final Map<PanelType, Set<AbstractPanel>> layoutPanels =
            Map.of(
                    PanelType.SELECT, new HashSet<>(),
                    PanelType.STATUS, new HashSet<>(),
                    PanelType.WORK, new HashSet<>());

    public WorkbenchPanel(
            OptionsParamView viewOptions, AbstractPanel requestPanel, AbstractPanel responsePanel) {
        super(new BorderLayout());

        validateNotNull(viewOptions, "viewOptions");
        validateNotNull(requestPanel, "requestPanel");
        validateNotNull(responsePanel, "responsePanel");

        this.requestPanel = requestPanel;
        this.responsePanel = responsePanel;
        layoutPanels.get(PanelType.WORK).add(requestPanel);
        layoutPanels.get(PanelType.WORK).add(responsePanel);

        this.componentMaximiser = new ComponentMaximiser(this);
        this.showTabNames = true;

        ComponentMaximiserMouseListener maximiseMouseListener =
                new ComponentMaximiserMouseListener(viewOptions, componentMaximiser);

        responseTabbedPanel = new TabbedPanel2();
        responseTabbedPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        responseTabbedPanel.addMouseListener(maximiseMouseListener);
        responseTabbedPanel.addDetachedTabListener(
                new TabbedPanel2.DetachedTabListener() {
                    @Override
                    public void tabDetached(Component c) {
                        getPaneWork().removeAll();
                        getPaneWork().add(getTabbedWork());
                        getPaneWork().validate();
                    }

                    @Override
                    public void tabReattached(Component c) {
                        setResponsePanelPosition(responsePanelPosition);
                    }
                });

        getTabbedWork().addMouseListener(maximiseMouseListener);
        getTabbedStatus().addMouseListener(maximiseMouseListener);
        getTabbedSelect().addMouseListener(maximiseMouseListener);

        addPanel(requestPanel, PanelType.WORK);
        addPanel(responsePanel, PanelType.WORK);

        this.preferences = Preferences.userNodeForPackage(getClass());

        requestTabIndex = -1;
        setResponsePanelPosition(ResponsePanelPosition.TABS_SIDE_BY_SIDE);
        setWorkbenchLayout(Layout.EXPAND_STATUS);
    }

    private static void validateNotNull(Object parameter, String parameterName) {
        if (parameter == null) {
            throw new IllegalArgumentException("Parameter " + parameterName + " must not be null");
        }
    }

    public Layout getWorkbenchLayout() {
        return layout;
    }

    void setWorkbenchLayout(Layout layout) {
        validateNotNull(layout, "layout");

        if (this.layout == layout) {
            return;
        }

        requestTabIndex = getCurrentRequestTabIndex();

        Layout previousLayout = this.layout;
        this.layout = layout;

        componentMaximiser.unmaximiseComponent();
        removeAll();

        List<AbstractPanel> visiblePanels;
        Set<TabbedPanel2.DetachedTabFrame> detachedTabs = new HashSet<>();
        switch (layout) {
            case FULL:
                visiblePanels = getTabbedStatus().getVisiblePanels();
                detachedTabs.addAll(getTabbedStatus().getDetachedTabs().values());
                getTabbedStatus().hideAllTabs();

                visiblePanels.addAll(getTabbedWork().getVisiblePanels());
                detachedTabs.addAll(getTabbedWork().getDetachedTabs().values());
                getTabbedWork().hideAllTabs();

                visiblePanels.addAll(getTabbedSelect().getVisiblePanels());
                detachedTabs.addAll(getTabbedSelect().getDetachedTabs().values());
                getTabbedSelect().hideAllTabs();

                detachedTabs.addAll(responseTabbedPanel.getDetachedTabs().values());
                responseTabbedPanel.hideAllTabs();

                getTabbedFull().setDetachedTabs(detachedTabs);
                getTabbedFull().setVisiblePanels(visiblePanels);

                updateFullLayout();
                this.add(getFullLayoutPanel());
                break;
            case EXPAND_SELECT:
            case EXPAND_STATUS:
            default:
                this.add(
                        layout == Layout.EXPAND_STATUS
                                ? createStatusPanelsSplit()
                                : createSelectPanelsSplit());

                if (previousLayout == Layout.FULL) {
                    visiblePanels = getTabbedFull().getVisiblePanels();
                    detachedTabs = Set.copyOf(getTabbedFull().getDetachedTabs().values());
                    getTabbedFull().hideAllTabs();

                    getTabbedStatus()
                            .setDetachedTabs(
                                    detachedTabs.stream()
                                            .filter(
                                                    t ->
                                                            layoutPanels
                                                                    .get(PanelType.STATUS)
                                                                    .contains(t.getPanel()))
                                            .collect(Collectors.toUnmodifiableSet()));
                    getTabbedStatus().setVisiblePanels(visiblePanels);

                    getTabbedWork()
                            .setDetachedTabs(
                                    detachedTabs.stream()
                                            .filter(
                                                    t ->
                                                            layoutPanels
                                                                    .get(PanelType.WORK)
                                                                    .contains(t.getPanel()))
                                            .collect(Collectors.toUnmodifiableSet()));
                    getTabbedWork().setVisiblePanels(visiblePanels);

                    getTabbedSelect()
                            .setDetachedTabs(
                                    detachedTabs.stream()
                                            .filter(
                                                    t ->
                                                            layoutPanels
                                                                    .get(PanelType.SELECT)
                                                                    .contains(t.getPanel()))
                                            .collect(Collectors.toUnmodifiableSet()));
                    getTabbedSelect().setVisiblePanels(visiblePanels);

                    if (responsePanelPosition == ResponsePanelPosition.PANELS_SIDE_BY_SIDE
                            || responsePanelPosition == ResponsePanelPosition.PANEL_ABOVE) {
                        var detachedtab = getTabbedWork().getDetachedTabs().remove(responsePanel);
                        if (detachedtab != null) {
                            responseTabbedPanel.setDetachedTabs(Set.of(detachedtab));
                        }
                    }

                    setResponsePanelPosition(responsePanelPosition);
                }
                break;
        }

        this.validate();
        this.repaint();
    }

    private int getCurrentRequestTabIndex() {
        if (layout == Layout.FULL) {
            if (responsePanelPosition == ResponsePanelPosition.TAB_SIDE_BY_SIDE) {
                return getTabbedFull().indexOfComponent(splitRequestAndResponsePanel);
            }
            return getTabbedFull().indexOfComponent(requestPanel);
        }

        if (responsePanelPosition == ResponsePanelPosition.TAB_SIDE_BY_SIDE) {
            int idx = getTabbedWork().indexOfComponent(splitRequestAndResponsePanel);
            if (idx != -1) {
                return idx;
            }
        }
        int idx = getTabbedWork().indexOfComponent(requestPanel);
        if (idx != -1) {
            return idx;
        }

        return requestTabIndex;
    }

    private JSplitPane createStatusPanelsSplit() {
        JSplitPane splitVert = new JSplitPane();

        splitVert.setDividerLocation(restoreDividerLocation(DIVIDER_VERTICAL, 300));
        splitVert.addPropertyChangeListener(
                JSplitPane.DIVIDER_LOCATION_PROPERTY, new DividerResizedListener(DIVIDER_VERTICAL));

        splitVert.setDividerSize(DisplayUtils.getScaledSize(8));
        splitVert.setOrientation(JSplitPane.VERTICAL_SPLIT);
        splitVert.setResizeWeight(0.5D);

        switch (layout) {
            case EXPAND_SELECT:
                splitVert.setTopComponent(getPaneWork());
                break;
            case EXPAND_STATUS:
            default:
                splitVert.setTopComponent(createSelectPanelsSplit());
                break;
        }
        splitVert.setBottomComponent(getPaneStatus());
        splitVert.setContinuousLayout(false);
        splitVert.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        return splitVert;
    }

    private JSplitPane createSelectPanelsSplit() {
        JSplitPane splitHoriz = new JSplitPane();
        splitHoriz.setOneTouchExpandable(true);
        splitHoriz.setLeftComponent(getPaneSelect());
        switch (layout) {
            case EXPAND_SELECT:
                splitHoriz.setRightComponent(createStatusPanelsSplit());
                break;
            case EXPAND_STATUS:
            default:
                splitHoriz.setRightComponent(getPaneWork());
                break;
        }

        splitHoriz.setDividerLocation(restoreDividerLocation(DIVIDER_HORIZONTAL, 300));
        splitHoriz.addPropertyChangeListener(
                JSplitPane.DIVIDER_LOCATION_PROPERTY,
                new DividerResizedListener(DIVIDER_HORIZONTAL));

        splitHoriz.setResizeWeight(0.3D);
        splitHoriz.setContinuousLayout(false);
        splitHoriz.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        return splitHoriz;
    }

    private JPanel getPaneStatus() {
        if (paneStatus == null) {
            paneStatus = new JPanel();
            paneStatus.setLayout(new BorderLayout(0, 0));
            paneStatus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            paneStatus.add(getTabbedStatus());
        }
        return paneStatus;
    }

    private JPanel getPaneSelect() {
        if (paneSelect == null) {
            paneSelect = new JPanel();
            paneSelect.setLayout(new BorderLayout(0, 0));
            paneSelect.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            paneSelect.add(getTabbedSelect());
        }
        return paneSelect;
    }

    private JPanel getPaneWork() {
        if (paneWork == null) {
            paneWork = new JPanel();
            paneWork.setLayout(new BorderLayout(0, 0));
            paneWork.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            paneWork.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            paneWork.add(getTabbedWork());
        }
        return paneWork;
    }

    private JPanel getFullLayoutPanel() {
        if (fullLayoutPanel == null) {
            fullLayoutPanel = new JPanel();
            fullLayoutPanel.setLayout(new BorderLayout(0, 0));
            fullLayoutPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            fullLayoutPanel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            fullLayoutPanel.add(getTabbedFull());
        }
        return fullLayoutPanel;
    }

    public TabbedPanel2 getTabbedFull() {
        if (tabbedFull == null) {
            tabbedFull = new TabbedPanel2();
            tabbedFull.setName("tabbedFull");
            tabbedFull.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }
        return tabbedFull;
    }

    public TabbedPanel2 getTabbedStatus() {
        if (tabbedStatus == null) {
            tabbedStatus = new TabbedPanel2();
            tabbedStatus.setPreferredSize(new Dimension(800, 200));

            tabbedStatus.setTabPlacement(JTabbedPane.TOP);
            tabbedStatus.setName("tabbedStatus");
            tabbedStatus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }
        return tabbedStatus;
    }

    public TabbedPanel2 getTabbedWork() {
        if (tabbedWork == null) {
            tabbedWork = new TabbedPanel2();
            tabbedWork.setPreferredSize(new Dimension(600, 400));
            tabbedWork.setName("tabbedWork");
            tabbedWork.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }
        return tabbedWork;
    }

    public void toggleTabNames(boolean showTabNames) {
        if (this.showTabNames == showTabNames) {
            return;
        }

        this.showTabNames = showTabNames;

        responseTabbedPanel.setShowTabNames(showTabNames);

        if (layout != Layout.FULL) {
            getTabbedStatus().setShowTabNames(showTabNames);
            getTabbedSelect().setShowTabNames(showTabNames);
            getTabbedWork().setShowTabNames(showTabNames);
        } else {
            getTabbedFull().setShowTabNames(showTabNames);
        }
    }

    public TabbedPanel2 getTabbedSelect() {
        if (tabbedSelect == null) {
            tabbedSelect = new TabbedPanel2();
            tabbedSelect.setPreferredSize(new Dimension(200, 400));
            tabbedSelect.setName("tabbedSelect");
            tabbedSelect.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }

        return tabbedSelect;
    }

    public void addPanels(List<AbstractPanel> panels, PanelType panelType) {
        validateNotNull(panels, "panels");
        validateNotNull(panelType, "panelType");

        boolean fullLayout = layout == Layout.FULL;

        addPanels(getTabbedFull(), panels, fullLayout);
        layoutPanels.get(panelType).addAll(panels);

        switch (panelType) {
            case SELECT:
                addPanels(getTabbedSelect(), panels, !fullLayout);
                break;
            case STATUS:
                addPanels(getTabbedStatus(), panels, !fullLayout);
                break;
            case WORK:
                addPanels(getTabbedWork(), panels, !fullLayout);
                break;
            default:
                break;
        }
    }

    private static void addPanels(
            TabbedPanel2 tabbedPanel, List<AbstractPanel> panels, boolean visible) {
        for (AbstractPanel panel : panels) {
            addPanel(tabbedPanel, panel, visible);
        }
        tabbedPanel.revalidate();
    }

    private static void addPanel(TabbedPanel2 tabbedPanel, AbstractPanel panel, boolean visible) {
        if (visible) {
            tabbedPanel.addTab(panel);
        } else {
            tabbedPanel.addTabHidden(panel);
        }
    }

    public void addPanel(AbstractPanel panel, PanelType panelType) {
        validateNotNull(panel, "panel");
        validateNotNull(panelType, "panelType");

        boolean fullLayout = layout == Layout.FULL;

        addPanel(getTabbedFull(), panel, fullLayout);
        layoutPanels.get(panelType).add(panel);

        switch (panelType) {
            case SELECT:
                addPanel(getTabbedSelect(), panel, !fullLayout);
                getTabbedSelect().revalidate();
                break;
            case STATUS:
                addPanel(getTabbedStatus(), panel, !fullLayout);
                getTabbedStatus().revalidate();
                break;
            case WORK:
                addPanel(getTabbedWork(), panel, !fullLayout);
                getTabbedWork().revalidate();
                break;
            default:
                break;
        }
    }

    public void removePanels(List<AbstractPanel> panels, PanelType panelType) {
        validateNotNull(panels, "panels");
        validateNotNull(panelType, "panelType");

        removePanels(getTabbedFull(), panels);
        panels.forEach(layoutPanels.get(panelType)::remove);

        switch (panelType) {
            case SELECT:
                removePanels(getTabbedSelect(), panels);
                break;
            case STATUS:
                removePanels(getTabbedStatus(), panels);
                break;
            case WORK:
                removePanels(getTabbedWork(), panels);
                break;
            default:
                break;
        }
    }

    private static void removePanels(TabbedPanel2 tabbedPanel, List<AbstractPanel> panels) {
        for (AbstractPanel panel : panels) {
            removeTabPanel(tabbedPanel, panel);
        }
        tabbedPanel.revalidate();
    }

    private static void removeTabPanel(TabbedPanel2 tabbedPanel, AbstractPanel panel) {
        tabbedPanel.removeTab(panel);
    }

    public void removePanel(AbstractPanel panel, PanelType panelType) {
        validateNotNull(panel, "panel");
        validateNotNull(panelType, "panelType");

        removeTabPanel(getTabbedFull(), panel);
        layoutPanels.get(panelType).remove(panel);
        getTabbedFull().revalidate();

        switch (panelType) {
            case SELECT:
                removeTabPanel(getTabbedSelect(), panel);
                getTabbedSelect().revalidate();
                break;
            case STATUS:
                removeTabPanel(getTabbedStatus(), panel);
                getTabbedStatus().revalidate();
                break;
            case WORK:
                removeTabPanel(getTabbedWork(), panel);
                getTabbedWork().revalidate();
                break;
            default:
                break;
        }
    }

    public List<AbstractPanel> getPanels(PanelType panelType) {
        validateNotNull(panelType, "panelType");

        List<AbstractPanel> panels = new ArrayList<>();
        switch (panelType) {
            case SELECT:
                panels.addAll(getTabbedSelect().getPanels());
                break;
            case STATUS:
                panels.addAll(getTabbedStatus().getPanels());
                break;
            case WORK:
                panels.addAll(getTabbedWork().getPanels());
                break;
            default:
                break;
        }
        return panels;
    }

    public SortedSet<AbstractPanel> getSortedPanels(PanelType panelType) {
        validateNotNull(panelType, "panelType");

        List<AbstractPanel> panels = getPanels(panelType);
        SortedSet<AbstractPanel> sortedPanels =
                new TreeSet<>(
                        new Comparator<AbstractPanel>() {

                            @Override
                            public int compare(
                                    AbstractPanel abstractPanel, AbstractPanel otherAbstractPanel) {
                                String name = abstractPanel.getName();
                                String otherName = otherAbstractPanel.getName();
                                if (name == null) {
                                    if (otherName == null) {
                                        return 0;
                                    }
                                    return -1;
                                } else if (otherName == null) {
                                    return 1;
                                }
                                return name.compareTo(otherName);
                            }
                        });
        sortedPanels.addAll(panels);
        return sortedPanels;
    }

    public void setPanelsVisible(boolean visible) {
        if (layout == Layout.FULL) {
            getTabbedFull().setPanelsVisible(visible);
        } else {
            getTabbedSelect().setPanelsVisible(visible);
            getTabbedWork().setPanelsVisible(visible);
            getTabbedStatus().setPanelsVisible(visible);
        }
    }

    public void pinVisiblePanels() {
        if (layout == Layout.FULL) {
            getTabbedFull().pinVisibleTabs();
        } else {
            getTabbedSelect().pinVisibleTabs();
            getTabbedWork().pinVisibleTabs();
            getTabbedStatus().pinVisibleTabs();
        }
    }

    public void unpinVisiblePanels() {
        if (layout == Layout.FULL) {
            getTabbedFull().unpinTabs();
        } else {
            getTabbedSelect().unpinTabs();
            getTabbedWork().unpinTabs();
            getTabbedStatus().unpinTabs();
        }
    }

    public void showPanel(AbstractPanel panel) {
        validateNotNull(panel, "panel");

        if (layout == Layout.FULL) {
            getTabbedFull().setVisible(panel, true);
        } else {
            getTabbedSelect().setVisible(panel, true);
            getTabbedStatus().setVisible(panel, true);
            getTabbedWork().setVisible(panel, true);
        }
        panel.setTabFocus();
    }

    void setResponsePanelPosition(ResponsePanelPosition position) {
        validateNotNull(position, "position");

        requestTabIndex = getCurrentRequestTabIndex();

        responsePanelPosition = position;
        if (layout == Layout.FULL) {
            updateFullLayout();
            return;
        }

        Component currentTabbedPanel = componentMaximiser.getMaximisedComponent();
        if (componentMaximiser.isComponentMaximised()) {
            componentMaximiser.unmaximiseComponent();
        }

        boolean selectRequest = removeSplitRequestAndResponsePanel(tabbedWork);

        switch (position) {
            case PANEL_ABOVE:
                splitResponsePanelWithWorkTabbedPanel(JSplitPane.VERTICAL_SPLIT);
                break;
            case PANELS_SIDE_BY_SIDE:
                splitResponsePanelWithWorkTabbedPanel(JSplitPane.HORIZONTAL_SPLIT);
                break;
            case TAB_SIDE_BY_SIDE:
                splitResponsePanelWithRequestPanel(JSplitPane.HORIZONTAL_SPLIT, tabbedWork);

                getPaneWork().removeAll();
                getPaneWork().add(getTabbedWork());
                getPaneWork().validate();
                break;
            case TABS_SIDE_BY_SIDE:
            default:
                if (currentTabbedPanel == responseTabbedPanel) {
                    currentTabbedPanel = tabbedWork;
                }
                insertResponseTab(tabbedWork);

                getPaneWork().removeAll();
                getPaneWork().add(getTabbedWork());
                getPaneWork().validate();
        }

        if (selectRequest
                || (getTabbedWork().getTabCount() > 0
                        && getTabbedWork().getSelectedComponent() == null)) {
            getTabbedWork()
                    .setSelectedComponent(
                            responsePanelPosition == ResponsePanelPosition.TAB_SIDE_BY_SIDE
                                    ? splitRequestAndResponsePanel
                                    : requestPanel);
        }

        if (currentTabbedPanel != null) {
            componentMaximiser.maximiseComponent(currentTabbedPanel);
        }
    }

    boolean hasAnyDetachedRequestResponseTabs() {
        var tabbedPanel = layout == Layout.FULL ? getTabbedFull() : getTabbedWork();
        return tabbedPanel.getDetachedTabs().containsKey(requestPanel)
                || tabbedPanel.getDetachedTabs().containsKey(responsePanel)
                || tabbedPanel.getDetachedTabs().containsKey(splitRequestAndResponsePanel)
                || responseTabbedPanel.getDetachedTabs().containsKey(responsePanel);
    }

    void closeAllDetachedRequestResponseTabs() {
        var tabbedPanel = layout == Layout.FULL ? getTabbedFull() : getTabbedWork();
        var workDetachedTabs = tabbedPanel.getDetachedTabs();
        if (workDetachedTabs.containsKey(requestPanel)) {
            workDetachedTabs.get(requestPanel).reattach();
        }
        if (workDetachedTabs.containsKey(responsePanel)) {
            workDetachedTabs.get(responsePanel).reattach();
        }
        if (workDetachedTabs.containsKey(splitRequestAndResponsePanel)) {
            workDetachedTabs.get(splitRequestAndResponsePanel).reattach();
        }
        if (responseTabbedPanel.getDetachedTabs().containsKey(responsePanel)) {
            responseTabbedPanel.getDetachedTabs().get(responsePanel).reattach();
        }
    }

    private void updateFullLayout() {
        boolean selectRequest = removeSplitRequestAndResponsePanel(tabbedFull);

        if (responsePanelPosition == ResponsePanelPosition.TAB_SIDE_BY_SIDE) {
            splitResponsePanelWithRequestPanel(JSplitPane.HORIZONTAL_SPLIT, tabbedFull);
        } else {
            addRequestResponseTabs(tabbedFull);
        }
        getFullLayoutPanel().validate();

        if (selectRequest
                || (getTabbedFull().getTabCount() > 0
                        && getTabbedFull().getSelectedComponent() == null)) {
            tabbedFull.setSelectedComponent(
                    responsePanelPosition == ResponsePanelPosition.TAB_SIDE_BY_SIDE
                            ? splitRequestAndResponsePanel
                            : requestPanel);
        }
    }

    private void addRequestResponseTabs(TabbedPanel2 tabbedPanel) {
        if (!tabbedPanel.getDetachedTabs().containsKey(requestPanel)) {
            tabbedPanel.addTab(requestPanel, requestTabIndex);
        }
        insertResponseTab(tabbedPanel);
    }

    private void insertResponseTab(TabbedPanel2 tabbedPanel) {
        if (!tabbedPanel.getDetachedTabs().containsKey(responsePanel)) {
            tabbedPanel.addTab(responsePanel, tabbedPanel.indexOfComponent(requestPanel) + 1);
        }
    }

    private String getNormalisedTabName(AbstractPanel panel) {
        return showTabNames ? panel.getName() : "";
    }

    private void splitResponsePanelWithWorkTabbedPanel(int orientation) {
        if (responseTabbedPanel.getDetachedTabs().containsKey(responsePanel)) {
            getPaneWork().removeAll();
            getPaneWork().add(getTabbedWork());
            return;
        }

        responseTabbedPanel.hideAllTabs();

        responseTabbedPanel.addTab(
                getNormalisedTabName(responsePanel), responsePanel.getIcon(), responsePanel);

        getPaneWork().removeAll();

        JSplitPane split = createSplitPane(orientation);

        split.setRightComponent(responseTabbedPanel);
        split.setLeftComponent(getTabbedWork());

        getPaneWork().add(split);
        getPaneWork().validate();
    }

    private static JSplitPane createSplitPane(int orientation) {
        JSplitPane splitPane = new JSplitPane(orientation);
        splitPane.setDividerSize(DisplayUtils.getScaledSize(6));
        splitPane.setResizeWeight(0.5D);
        splitPane.setContinuousLayout(false);
        splitPane.setDoubleBuffered(true);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        return splitPane;
    }

    private void splitResponsePanelWithRequestPanel(int orientation, TabbedPanel2 tabbedPanel) {
        if (splitRequestAndResponsePanel == null) {
            splitRequestAndResponsePanel = new AbstractPanel();
            splitRequestAndResponsePanel.setLayout(new BorderLayout());
            splitRequestAndResponsePanel.setName(
                    Constant.messages.getString("http.panel.requestAndResponse.title"));
            splitRequestAndResponsePanel.setIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource("/resource/icon/16/handshake.png")));
            splitRequestAndResponsePanel.setHideable(false);

            splitRequestAndResponse = createSplitPane(orientation);
            splitRequestAndResponsePanel.add(splitRequestAndResponse);

            layoutPanels.get(PanelType.WORK).add(splitRequestAndResponsePanel);
        }

        Component selectedComponent = tabbedPanel.getSelectedComponent();

        splitRequestAndResponse.setLeftComponent(requestPanel);
        tabbedPanel.removeTab(requestPanel);
        splitRequestAndResponse.setRightComponent(responsePanel);
        tabbedPanel.removeTab(responsePanel);

        if (!tabbedPanel.getDetachedTabs().containsKey(splitRequestAndResponsePanel)) {
            tabbedPanel.addTab(splitRequestAndResponsePanel, requestTabIndex);
            if (selectedComponent == requestPanel || selectedComponent == responsePanel) {
                tabbedPanel.setSelectedComponent(splitRequestAndResponsePanel);
            }
        }
    }

    private boolean removeSplitRequestAndResponsePanel(TabbedPanel2 tabbedPanel) {
        boolean selectRequest = false;
        int pos = tabbedPanel.indexOfComponent(splitRequestAndResponsePanel);
        if (pos != -1) {
            selectRequest = tabbedPanel.getSelectedComponent() == splitRequestAndResponsePanel;
            tabbedPanel.removeTab(splitRequestAndResponsePanel);
            addRequestResponseTabs(tabbedPanel);
        }
        return selectRequest;
    }

    private void saveDividerLocation(String prefix, int location) {
        if (location > 0) {
            LOGGER.debug(
                    "Saving preference {}{}.{}={}",
                    prefnzPrefix,
                    prefix,
                    PREF_DIVIDER_LOCATION,
                    location);
            this.preferences.put(
                    prefnzPrefix + prefix + "." + PREF_DIVIDER_LOCATION,
                    Integer.toString(location));

            try {
                this.preferences.flush();
            } catch (final BackingStoreException e) {
                LOGGER.error("Error while saving the preferences", e);
            }
        }
    }

    private int restoreDividerLocation(String prefix, int fallback) {
        int result = fallback;
        final String sizestr =
                preferences.get(prefnzPrefix + prefix + "." + PREF_DIVIDER_LOCATION, null);
        if (sizestr != null) {
            int location = 0;
            try {
                location = Integer.parseInt(sizestr.trim());
            } catch (final Exception e) {

            }
            if (location > 0) {
                result = location;
                LOGGER.debug(
                        "Restoring preference {}{}.{}={}",
                        prefnzPrefix,
                        prefix,
                        PREF_DIVIDER_LOCATION,
                        location);
            }
        }
        return result;
    }

    private final class DividerResizedListener implements PropertyChangeListener {

        private final String prefix;

        public DividerResizedListener(String prefix) {
            super();
            assert prefix != null;
            this.prefix = prefix;
        }

        @Override
        public void propertyChange(PropertyChangeEvent evt) {
            JSplitPane component = (JSplitPane) evt.getSource();
            if (component != null) {
                LOGGER.debug(
                        "{}{}.location={}", prefnzPrefix, prefix, component.getDividerLocation());
                saveDividerLocation(prefix, component.getDividerLocation());
            }
        }
    }
}
