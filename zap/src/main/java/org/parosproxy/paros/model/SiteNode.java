package org.parosproxy.paros.model;

import java.awt.EventQueue;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import javax.swing.ImageIcon;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.MutableTreeNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.extension.alert.AlertSet;
import org.zaproxy.zap.model.SessionStructure;

@SuppressWarnings("serial")
public class SiteNode extends DefaultMutableTreeNode {

    private static final long serialVersionUID = 7987615016786179150L;

    private final String cleanName;
    private String nodeName = null;
    private String hierarchicNodeName = null;
    private String nonRegexHierarchicNodeName;
    private HistoryReference historyReference = null;
    private Vector<HistoryReference> pastHistoryList = new Vector<>(10);

    private SiteMap siteMap = null;
    private AlertSet alerts = new AlertSet();
    private boolean justSpidered = false;

    private ArrayList<String> icons = null;
    private ArrayList<Boolean> clearIfManual = null;

    private static final Logger LOGGER = LogManager.getLogger(SiteNode.class);
    private boolean isIncludedInScope = false;
    private boolean isExcludedFromScope = false;
    private boolean filtered = false;
    private boolean dataDriven = false;

    private boolean calculateHighestAlert;

    private Alert highestAlert;

    public SiteNode(SiteMap siteMap, int type, String nodeName) {
        this(siteMap, type, nodeName, nodeName);
    }

    public SiteNode(SiteMap siteMap, int type, String nodeName, String cleanName) {
        super();
        this.siteMap = siteMap;
        this.nodeName = nodeName;
        this.cleanName = cleanName;
        this.dataDriven = nodeName.contains(SessionStructure.DATA_DRIVEN_NODE_PREFIX);
        this.icons = new ArrayList<>();
        this.clearIfManual = new ArrayList<>();
        if (type == HistoryReference.TYPE_SPIDER) {
            this.justSpidered = true;
        }
    }

    public void setCustomIcons(ArrayList<String> i, ArrayList<Boolean> c) {
        synchronized (this.icons) {
            this.icons.clear();
            this.icons.addAll(i);
            this.clearIfManual = c;
        }
    }

    public void addCustomIcon(String resourceName, boolean clearIfManual) {
        synchronized (this.icons) {
            if (!this.icons.contains(resourceName)) {
                this.icons.add(resourceName);
                this.clearIfManual.add(clearIfManual);
                this.nodeChanged();
            }
        }
    }

    public void removeCustomIcon(String resourceName) {
        synchronized (this.icons) {
            if (this.icons.contains(resourceName)) {
                int i = this.icons.indexOf(resourceName);
                this.icons.remove(i);
                this.clearIfManual.remove(i);
                this.nodeChanged();
            }
        }
    }

    public List<ImageIcon> getCustomIcons() {
        List<ImageIcon> iconList = new ArrayList<>();
        if (justSpidered) {
            iconList.add(new ImageIcon(Constant.class.getResource("/resource/icon/10/spider.png")));
        }
        synchronized (this.icons) {
            if (!this.icons.isEmpty()) {
                for (Iterator<String> it = icons.iterator(); it.hasNext(); ) {
                    String icon = it.next();
                    URL url = Constant.class.getResource(icon);
                    if (url == null) {
                        url = ExtensionFactory.getAddOnLoader().getResource(icon);
                        if (url == null) {
                            LOGGER.warn("Failed to find icon: {}", icon);
                            it.remove();
                        }
                    }

                    if (url != null) {
                        iconList.add(new ImageIcon(url));
                    }
                }
            }
        }
        return iconList;
    }

    private void calculateHighestAlert() {
        highestAlert = alerts.getHighestRisk();
    }

    public Alert getHighestAlert() {
        return this.highestAlert;
    }

    @Override
    public String toString() {
        if (calculateHighestAlert) {
            calculateHighestAlert();
        }
        return nodeName;
    }

    public boolean isParentOf(String nodeName) {
        if (nodeName == null) {
            return false;
        }
        return nodeName.compareTo(this.nodeName) < 0;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getName() {
        String name = this.getNodeName();
        if (this.isLeaf() && !isRootChild()) {
            int colonIndex = name.indexOf(":");
            if (colonIndex > 0) {

                name = name.substring(colonIndex + 1);
            }
        }
        return name;
    }

    private boolean isRootChild() {
        return getParent() != null && getParent().isRoot();
    }

    public String getCleanNodeName() {
        return getCleanNodeName(true);
    }

    public String getCleanNodeName(boolean specialNodesAsRegex) {
        if (specialNodesAsRegex && this.isDataDriven()) {

            return "(.+?)";
        }
        return cleanName;
    }

    public String getHierarchicNodeName() {
        return getHierarchicNodeName(true);
    }

    public String getHierarchicNodeName(boolean specialNodesAsRegex) {
        if (hierarchicNodeName != null && specialNodesAsRegex) {
            return hierarchicNodeName;
        } else if (nonRegexHierarchicNodeName != null && !specialNodesAsRegex) {
            return nonRegexHierarchicNodeName;
        }

        if (this.isRoot()) {
            hierarchicNodeName = "";
        } else if (this.getParent().isRoot()) {
            hierarchicNodeName = this.getNodeName();
        } else {
            String nodeName = this.getCleanNodeName(specialNodesAsRegex);
            String name;
            if (nodeName.startsWith("/")) {

                name = this.getParent().getHierarchicNodeName(specialNodesAsRegex) + nodeName;
            } else {
                name = this.getParent().getHierarchicNodeName(specialNodesAsRegex) + "/" + nodeName;
            }
            if (!specialNodesAsRegex) {
                nonRegexHierarchicNodeName = name;
                return name;
            }
            hierarchicNodeName = name;
        }
        return hierarchicNodeName;
    }

    public HistoryReference getHistoryReference() {
        return historyReference;
    }

    public void setHistoryReference(HistoryReference historyReference) {

        if (getHistoryReference() != null) {

            if (this.justSpidered
                    && (historyReference.getHistoryType() == HistoryReference.TYPE_PROXIED
                            || historyReference.getHistoryType()
                                    == HistoryReference.TYPE_ZAP_USER)) {
                this.justSpidered = false;
                this.nodeChanged();
            }

            if (!this.icons.isEmpty()
                    && (historyReference.getHistoryType() == HistoryReference.TYPE_PROXIED
                            || historyReference.getHistoryType()
                                    == HistoryReference.TYPE_ZAP_USER)) {
                synchronized (this.icons) {
                    for (int i = 0; i < this.clearIfManual.size(); ++i) {
                        if (this.clearIfManual.get(i) && this.icons.size() > i) {
                            this.icons.remove(i);
                            this.clearIfManual.remove(i);
                        }
                    }
                }
                this.nodeChanged();
            }
            if (HistoryReference.TYPE_SCANNER == historyReference.getHistoryType()) {
                getPastHistoryReference().add(historyReference);
                return;
            }

            if (!getPastHistoryReference().contains(getHistoryReference())) {
                getPastHistoryReference().add(getHistoryReference());
            }
        }

        this.historyReference = historyReference;
        this.historyReference.setSiteNode(this);
    }

    private void nodeChanged() {
        if (this.siteMap == null || !View.isInitialised()) {
            return;
        }
        if (EventQueue.isDispatchThread()) {
            nodeChangedEventHandler();
        } else {
            try {
                EventQueue.invokeLater(
                        new Runnable() {
                            @Override
                            public void run() {
                                nodeChangedEventHandler();
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void nodeChangedEventHandler() {
        this.siteMap.nodeChanged(this);
    }

    public Vector<HistoryReference> getPastHistoryReference() {
        return pastHistoryList;
    }

    public boolean hasAlert(Alert alert) {
        return alerts.hasAlert(alert.getAlertId());
    }

    public void addAlert(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert must not be null");
        }
        if (this.getParent() == null) {

            return;
        }
        if (this.alerts.hasSimilar(alert)) {
            return;
        }
        this.alerts.add(alert);
        this.getParent().addAlert(alert);
        highestAlert = alerts.getHighestRisk();
        if (this.siteMap != null) {

            siteMap.applyFilter(this);
        }
        this.nodeChanged();
    }

    public void updateAlert(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert must not be null");
        }
        boolean updated = false;
        updated = alerts.add(alert);

        if (updated) {
            setCalculateHighestAlertIfSameAlert(alert);
            if (this.getParent() != null) {
                this.getParent().updateAlert(alert);
            }
            if (this.siteMap != null) {

                siteMap.applyFilter(this);
            }
            this.nodeChanged();
        }
    }

    public List<Alert> getAlerts() {
        return alerts.getAllUnique();
    }

    private void clearChildAlert(Alert alert, SiteNode child) {

        boolean removed = true;
        alerts.remove(alert);
        if (this.getChildCount() > 0) {
            SiteNode c = (SiteNode) this.getFirstChild();
            while (c != null) {
                if (!c.equals(child)) {
                    if (c.hasAlert(alert)) {
                        alerts.add(alert);
                        removed = false;
                        break;
                    }
                }
                c = (SiteNode) this.getChildAfter(c);
            }
        }
        if (removed) {
            setCalculateHighestAlertIfSameAlert(alert);
            nodeChanged();
            if (this.getParent() != null) {
                this.getParent().clearChildAlert(alert, this);
            }
        }
    }

    public void deleteAlert(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert must not be null");
        }
        if (!alerts.remove(alert)) {
            return;
        }

        setCalculateHighestAlertIfSameAlert(alert);

        if (this.getParent() != null) {
            this.getParent().clearChildAlert(alert, this);
        }
        if (this.siteMap != null) {

            siteMap.applyFilter(this);
        }
        this.nodeChanged();
    }

    private void setCalculateHighestAlertIfSameAlert(Alert alert) {
        if (highestAlert != null && highestAlert.getAlertId() == alert.getAlertId()) {
            calculateHighestAlert = true;
            highestAlert = null;
        }
    }

    public void deleteAlerts(List<Alert> alerts) {
        if (this.alerts.removeAll(alerts)) {

            if (this.getParent() != null) {
                this.getParent().clearChildAlerts(alerts);
            }
            if (this.siteMap != null) {

                siteMap.applyFilter(this);
            }
            calculateHighestAlert = true;
            this.nodeChanged();
        }
    }

    public void deleteAllAlerts() {
        for (int i = 0; i < getChildCount(); i++) {
            ((SiteNode) getChildAt(i)).deleteAllAlerts();
        }

        if (!alerts.isEmpty()) {
            alerts.clear();
            highestAlert = null;
            calculateHighestAlert = false;
            if (this.siteMap != null) {

                siteMap.applyFilter(this);
            }
            nodeChanged();
        }
    }

    private void clearChildAlerts(List<Alert> alerts) {
        List<Alert> alertsToRemove = new ArrayList<>(alerts);
        if (this.getChildCount() > 0) {
            SiteNode c = (SiteNode) this.getFirstChild();
            while (c != null) {
                alertsToRemove.removeAll(c.alerts.getAll());
                c = (SiteNode) this.getChildAfter(c);
            }
        }
        boolean changed = this.alerts.removeAll(alertsToRemove);
        if (changed) {
            calculateHighestAlert = true;
            if (this.getParent() != null) {
                this.getParent().clearChildAlerts(alertsToRemove);
            }
            nodeChangedEventHandler();
        }
    }

    public boolean hasHistoryType(int type) {
        if (this.historyReference == null) {
            return false;
        }
        if (this.historyReference.getHistoryType() == type) {
            return true;
        }
        for (HistoryReference href : this.pastHistoryList) {
            if (href.getHistoryType() == type) {
                return true;
            }
        }
        return false;
    }

    public boolean hasJustHistoryType(int type) {
        if (this.historyReference == null) {
            return false;
        }
        if (this.historyReference.getHistoryType() != type) {
            return false;
        }
        for (HistoryReference href : this.pastHistoryList) {
            if (href.getHistoryType() != type) {
                return false;
            }
        }
        return true;
    }

    public boolean isIncludedInScope() {
        return isIncludedInScope;
    }

    public void setIncludedInScope(boolean isIncludedInScope, boolean applyToChildNodes) {
        this.isIncludedInScope = isIncludedInScope;
        if (siteMap != null) {

            siteMap.applyFilter(this);
        }
        this.nodeChanged();

        if (applyToChildNodes && this.getChildCount() > 0) {
            SiteNode c = (SiteNode) this.getFirstChild();
            while (c != null) {
                c.setIncludedInScope(isIncludedInScope, applyToChildNodes);
                c = (SiteNode) this.getChildAfter(c);
            }
        }
    }

    public boolean isExcludedFromScope() {
        return isExcludedFromScope;
    }

    public void setExcludedFromScope(boolean isExcludedFromScope, boolean applyToChildNodes) {
        this.isExcludedFromScope = isExcludedFromScope;
        if (isExcludedFromScope) {
            this.isIncludedInScope = false;
        }
        if (siteMap != null) {

            siteMap.applyFilter(this);
        }
        this.nodeChanged();

        if (applyToChildNodes && this.getChildCount() > 0) {
            SiteNode c = (SiteNode) this.getFirstChild();
            while (c != null) {
                c.setExcludedFromScope(isExcludedFromScope, applyToChildNodes);
                c = (SiteNode) this.getChildAfter(c);
            }
        }
    }

    @Override
    public void setParent(MutableTreeNode newParent) {
        if (newParent == this) {
            return;
        }
        super.setParent(newParent);
    }

    @Override
    public SiteNode getParent() {
        return (SiteNode) super.getParent();
    }

    public boolean isFiltered() {
        return filtered;
    }

    protected void setFiltered(boolean filtered) {
        this.filtered = filtered;
    }

    public boolean isDataDriven() {
        return dataDriven;
    }
}
