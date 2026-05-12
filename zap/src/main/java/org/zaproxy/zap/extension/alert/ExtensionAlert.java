package org.zaproxy.zap.extension.alert;

import java.awt.EventQueue;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JTree;
import javax.swing.tree.TreePath;
import org.apache.commons.httpclient.URIException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordAlert;
import org.parosproxy.paros.db.RecordScan;
import org.parosproxy.paros.db.TableAlert;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.OptionsChangedListener;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteMap;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.view.MainFooterPanel;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.db.TableAlertTag;
import org.zaproxy.zap.eventBus.Event;
import org.zaproxy.zap.extension.XmlReporterExtension;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.utils.ErrorUtils;
import org.zaproxy.zap.utils.ThreadUtils;
import org.zaproxy.zap.view.popup.MenuWeights;

public class ExtensionAlert extends ExtensionAdaptor
        implements SessionChangedListener, XmlReporterExtension, OptionsChangedListener {

    public static final String NAME = "ExtensionAlert";
    public static final String ALERT_TAG_PREFIX = "ALERT-TAG:";
    private static final Logger LOGGER = LogManager.getLogger(ExtensionAlert.class);
    private Map<Integer, HistoryReference> hrefs = new HashMap<>();
    private AlertTreeModel treeModel = null;
    private AlertTreeModel filteredTreeModel = null;
    private AlertPanel alertPanel = null;
    private RecordScan recordScan = null;
    private PopupMenuAlert popupMenuAlertAdd;
    private PopupMenuAlertEdit popupMenuAlertEdit = null;
    private PopupMenuAlertSetFalsePositive popupMenuAlertSetFalsePositive = null;
    private PopupMenuAlertDelete popupMenuAlertDelete = null;
    private PopupMenuAlertsRefresh popupMenuAlertsRefresh = null;
    private PopupMenuShowAlerts popupMenuShowAlerts = null;
    private AlertParam alertParam = null;
    private OptionsAlertPanel optionsPanel = null;
    private Properties alertOverrides = new Properties();
    private AlertAddDialog dialogAlertAdd;

    private Map<String, Map<String, AtomicInteger>> siteToSystemicAlertMap =
            new ConcurrentHashMap<>();

    public ExtensionAlert() {
        super(NAME);
        this.setOrder(27);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("alerts.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);
        extensionHook.addOptionsParamSet(getAlertParam());
        if (getView() != null) {
            extensionHook.getHookView().addOptionPanel(getOptionsPanel());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAlertAdd());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAlertEdit());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAlertSetFalsePositive());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAlertDelete());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAlertsRefresh());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuShowAlerts());

            extensionHook.getHookView().addStatusPanel(getAlertPanel());

            ExtensionHelp.enableHelpKey(getAlertPanel(), "ui.tabs.alerts");
        }
        extensionHook.addSessionListener(this);
        extensionHook.addOptionsChangedListener(this);
        extensionHook.addApiImplementor(new AlertAPI(this));
    }

    @Override
    public void optionsLoaded() {
        reloadOverridesFile();
    }

    @Override
    public void optionsChanged(OptionsParam optionsParam) {
        reloadOverridesFile();
    }

    public boolean reloadOverridesFile() {
        this.alertOverrides.clear();

        String filename = this.getAlertParam().getOverridesFilename();
        if (filename != null && filename.length() > 0) {
            File file = new File(filename);
            if (!file.isFile() || !file.canRead()) {
                LOGGER.error("Cannot read alert overrides file {}", file.getAbsolutePath());
                return false;
            }

            try (BufferedReader br =
                    Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                this.alertOverrides.load(br);
                LOGGER.info(
                        "Read {} overrides from {}",
                        this.alertOverrides.size(),
                        file.getAbsolutePath());
                return true;
            } catch (IOException e) {
                LOGGER.error("Failed to read alert overrides file {}", file.getAbsolutePath(), e);
                return false;
            }
        }
        return true;
    }

    private OptionsAlertPanel getOptionsPanel() {
        if (optionsPanel == null) {
            optionsPanel = new OptionsAlertPanel();
        }
        return optionsPanel;
    }

    protected AlertParam getAlertParam() {
        if (alertParam == null) {
            alertParam = new AlertParam();
        }
        return alertParam;
    }

    public void alertFound(Alert alert, HistoryReference ref) {
        if (isInvalid(alert)) {
            return;
        }

        if (alert.getMessage().getHistoryRef() != null) {
            ref = alert.getMessage().getHistoryRef();
        }
        try {
            alert.setNodeName(SessionStructure.getNodeName(getModel(), alert.getMessage()));
        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }

        try {
            int sourceHistoryId = alert.getSourceHistoryId();
            LOGGER.debug("alertFound {} {}", alert.getName(), alert.getUri());
            if (ref == null) {
                ref = alert.getHistoryRef();
            }
            if (ref == null) {
                ref = createHistoryReference(HistoryReference.TYPE_SCANNER, alert.getMessage());
                alert.setHistoryRef(ref);
            } else if (HistoryReference.getTemporaryTypes().contains(ref.getHistoryType())) {
                int tempType = ref.getHistoryType();
                int permanentType = getPermanentType(tempType);
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug(
                            "Attempting to create an alert for temporary message {}, type will be changed to permanent: {}",
                            tempType,
                            permanentType,
                            new Exception());
                }

                ref = createHistoryReference(permanentType, alert.getMessage());
                alert.setHistoryRef(ref);
            }

            if (alert.getSource() == Alert.Source.UNKNOWN) {
                alert.setSource(Alert.Source.TOOL);
            }

            alert.setSourceHistoryId(sourceHistoryId == 0 ? ref.getHistoryId() : sourceHistoryId);
            copyHistoryTags(alert, alert.getSourceHistoryId());

            hrefs.put(ref.getHistoryId(), ref);

            this.applyOverrides(alert);

            writeAlertToDB(alert, ref);
        } catch (Exception e) {
            if (ErrorUtils.handleDiskSpaceException(e)) {

                return;
            }
            LOGGER.error(e.getMessage(), e);
        }

        final HistoryReference fRef = ref;
        ThreadUtils.invokeAndWaitHandled(() -> alertFoundEventHandler(alert, fRef));
    }

    private void alertFoundEventHandler(Alert alert, HistoryReference ref) {
        try {
            synchronized (this.getTreeModel()) {
                if (this.getTreeModel().addPathEventHandler(alert) != null) {
                    if (isInFilter(alert)) {
                        this.getFilteredTreeModel().addPath(alert);
                    }
                    if (getView() != null) {
                        getAlertPanel().expandRoot();
                        this.recalcAlerts();
                    }
                } else {
                    return;
                }
            }

            try {
                SessionStructure.addPath(Model.getSingleton(), ref, alert.getMessage());
                ref.addAlert(alert);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }

            alert.setMessage(null);

            publishAlertEvent(alert, AlertEventPublisher.ALERT_ADDED_EVENT);

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    private static void copyHistoryTags(Alert alert, int sourceHistoryId) throws DatabaseException {

        List<String> tags = HistoryReference.getTags(sourceHistoryId);
        if (tags.isEmpty()) {
            return;
        }
        Map<String, String> ctags = new HashMap<>(alert.getTags());
        for (String tag : tags) {
            if (tag.startsWith(ALERT_TAG_PREFIX)) {
                String tagValue = tag.substring(ALERT_TAG_PREFIX.length()).trim();
                if (!tagValue.isBlank()) {
                    int eqIndex = tagValue.indexOf('=');
                    if (eqIndex < 0) {
                        ctags.put(tagValue, "");
                    } else if (eqIndex > 0) {
                        ctags.put(tagValue.substring(0, eqIndex), tagValue.substring(eqIndex + 1));
                    }
                }
            }
        }
        alert.setTags(ctags);
    }

    private static boolean isInvalid(Alert alert) {
        if (alert.getUri().isEmpty() || alert.getMessage() == null) {
            LOGGER.error(
                    "Attempting to raise an alert without URI or HTTP message, Plugin ID: {} Alert Name:{}\n\t{}",
                    alert.getPluginId(),
                    alert.getName(),
                    StringUtils.join(Thread.currentThread().getStackTrace(), "\n\t"));
            return true;
        }
        return false;
    }

    private HistoryReference createHistoryReference(int historyType, HttpMessage message)
            throws HttpMalformedHeaderException, DatabaseException {
        return new HistoryReference(getModel().getSession(), historyType, message);
    }

    private static int getPermanentType(int historyType) {
        switch (historyType) {
            case HistoryReference.TYPE_TEMPORARY:
                return HistoryReference.TYPE_ZAP_USER;
            case HistoryReference.TYPE_SCANNER_TEMPORARY:
                return HistoryReference.TYPE_SCANNER;
            case HistoryReference.TYPE_AUTHENTICATION:
                return HistoryReference.TYPE_ZAP_USER;
            case HistoryReference.TYPE_SPIDER_TASK:
                return HistoryReference.TYPE_SPIDER;
            case HistoryReference.TYPE_SEQUENCE_TEMPORARY:
                return HistoryReference.TYPE_ZAP_USER;
            case HistoryReference.TYPE_SPIDER_AJAX_TEMPORARY:
                return HistoryReference.TYPE_SPIDER_AJAX;
            case HistoryReference.TYPE_SPIDER_TEMPORARY:
                return HistoryReference.TYPE_SPIDER;
            case HistoryReference.TYPE_FUZZER_TEMPORARY:
                return HistoryReference.TYPE_FUZZER;
            case HistoryReference.TYPE_CLIENT_SPIDER_TEMPORARY:
                return HistoryReference.TYPE_CLIENT_SPIDER;
            default:
                return HistoryReference.TYPE_SCANNER;
        }
    }

    protected void applyOverrides(Alert alert) {
        if (this.alertOverrides.isEmpty()) {

            return;
        }
        String changedName = this.alertOverrides.getProperty(alert.getPluginId() + ".name");
        if (changedName != null) {
            alert.setName(applyOverride(alert.getName(), changedName));
        }
        String changedDesc = this.alertOverrides.getProperty(alert.getPluginId() + ".description");
        if (changedDesc != null) {
            alert.setDescription(applyOverride(alert.getDescription(), changedDesc));
        }
        String changedSolution = this.alertOverrides.getProperty(alert.getPluginId() + ".solution");
        if (changedSolution != null) {
            alert.setSolution(applyOverride(alert.getSolution(), changedSolution));
        }
        String changedOther = this.alertOverrides.getProperty(alert.getPluginId() + ".otherInfo");
        if (changedOther != null) {
            alert.setOtherInfo(applyOverride(alert.getOtherInfo(), changedOther));
        }
        String changedReference =
                this.alertOverrides.getProperty(alert.getPluginId() + ".reference");
        if (changedReference != null) {
            alert.setReference(applyOverride(alert.getReference(), changedReference));
        }
        Map<String, String> tags = new HashMap<>(alert.getTags());
        for (Map.Entry<Object, Object> e : this.alertOverrides.entrySet()) {
            String propertyKey = e.getKey().toString();
            if (propertyKey.startsWith(alert.getPluginId() + ".tag.")) {
                String tagKey = propertyKey.substring((alert.getPluginId() + ".tag.").length());
                tags.put(
                        tagKey,
                        applyOverride(
                                alert.getTags().getOrDefault(tagKey, ""), e.getValue().toString()));
            }
        }
        alert.setTags(tags);
    }

    protected void setAlertOverrideProperty(String key, String value) {
        this.alertOverrides.put(key, value);
    }

    private String applyOverride(String original, String override) {
        if (override.startsWith("+")) {
            return original + override.substring(1);
        } else if (override.startsWith("-")) {
            return override.substring(1) + original;
        } else {
            return override;
        }
    }

    private void publishAlertEvent(Alert alert, String event) {
        int historyId = alert.getHistoryId();
        HistoryReference historyReference = hrefs.get(historyId);
        if (historyReference == null) {
            historyReference =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionHistory.class)
                            .getHistoryReference(historyId);
        }

        Map<String, String> map = new HashMap<>();
        map.put(AlertEventPublisher.ALERT_ID, Integer.toString(alert.getAlertId()));
        map.put(AlertEventPublisher.HISTORY_REFERENCE_ID, Integer.toString(historyId));
        map.put(
                AlertEventPublisher.SOURCE_HISTORY_REFERENCE_ID,
                Integer.toString(alert.getSourceHistoryId()));
        map.put(AlertEventPublisher.NAME, alert.getName());
        map.put(AlertEventPublisher.PLUGIN_ID, Integer.toString(alert.getPluginId()));
        map.put(AlertEventPublisher.URI, alert.getUri().toString());
        map.put(AlertEventPublisher.PARAM, alert.getParam());
        map.put(AlertEventPublisher.RISK, Integer.toString(alert.getRisk()));
        map.put(AlertEventPublisher.RISK_STRING, Alert.MSG_RISK[alert.getRisk()]);
        map.put(AlertEventPublisher.CONFIDENCE, Integer.toString(alert.getConfidence()));
        map.put(AlertEventPublisher.CONFIDENCE_STRING, Alert.MSG_CONFIDENCE[alert.getConfidence()]);
        map.put(AlertEventPublisher.SOURCE, Integer.toString(alert.getSource().getId()));
        ZAP.getEventBus()
                .publishSyncEvent(
                        AlertEventPublisher.getPublisher(),
                        new Event(
                                AlertEventPublisher.getPublisher(),
                                event,
                                new Target(historyReference.getSiteNode()),
                                map));
    }

    private void addAlertToTree(final Alert alert) {

        if (Constant.isLowMemoryOptionSet()) {
            return;
        }

        if (!hasView() || EventQueue.isDispatchThread()) {
            addAlertToTreeEventHandler(alert);

        } else {

            try {

                EventQueue.invokeLater(
                        new Runnable() {

                            @Override
                            public void run() {
                                addAlertToTreeEventHandler(alert);
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private boolean isInFilter(Alert alert) {

        return this.getModel().getSession().isInScope(alert.getHistoryRef());
    }

    private void addAlertToTreeEventHandler(Alert alert) {

        synchronized (this.getTreeModel()) {
            this.getTreeModel().addPath(alert);
            if (isInFilter(alert)) {
                this.getFilteredTreeModel().addPath(alert);
            }
            if (getView() != null) {
                getAlertPanel().expandRoot();
                this.recalcAlerts();
            }
        }
    }

    AlertPanel getAlertPanel() {
        if (alertPanel == null) {
            alertPanel = new AlertPanel(this);
            alertPanel.setSize(345, 122);
            setMainTreeModel();
        }

        return alertPanel;
    }

    AlertTreeModel getTreeModel() {
        if (treeModel == null) {
            treeModel = new AlertTreeModel(this);
        }
        return treeModel;
    }

    private AlertTreeModel getFilteredTreeModel() {
        if (filteredTreeModel == null) {
            filteredTreeModel = new AlertTreeModel(this);
        }
        return filteredTreeModel;
    }

    public String getTextAlertTree() {
        return TextAlertTree.toString(getTreeModel());
    }

    private void writeAlertToDB(Alert alert, HistoryReference ref)
            throws HttpMalformedHeaderException, DatabaseException {

        TableAlert tableAlert = getModel().getDb().getTableAlert();
        int scanId = 0;
        if (recordScan != null) {
            scanId = recordScan.getScanId();
        }
        RecordAlert recordAlert =
                tableAlert.write(
                        scanId,
                        alert.getPluginId(),
                        alert.getName(),
                        alert.getRisk(),
                        alert.getConfidence(),
                        alert.getDescription(),
                        alert.getUri(),
                        alert.getParam(),
                        alert.getAttack(),
                        alert.getOtherInfo(),
                        alert.getSolution(),
                        alert.getReference(),
                        alert.getEvidence(),
                        alert.getCweId(),
                        alert.getWascId(),
                        ref.getHistoryId(),
                        alert.getSourceHistoryId(),
                        alert.getSource().getId(),
                        alert.getAlertRef(),
                        alert.getInputVector(),
                        alert.getNodeName());

        int alertId = recordAlert.getAlertId();
        alert.setAlertId(alertId);
        alert.setHistoryId(recordAlert.getHistoryId());

        TableAlertTag tableAlertTag = getModel().getDb().getTableAlertTag();
        for (Map.Entry<String, String> e : alert.getTags().entrySet()) {
            tableAlertTag.insertOrUpdate(alertId, e.getKey(), e.getValue());
        }
    }

    public void updateAlert(Alert alert) throws HttpMalformedHeaderException, DatabaseException {
        LOGGER.debug("updateAlert {} {}", alert.getName(), alert.getUri());
        HistoryReference hRef = hrefs.get(alert.getHistoryId());
        if (hRef != null) {
            updateAlertInDB(alert);
            hRef.updateAlert(alert);
            publishAlertEvent(alert, AlertEventPublisher.ALERT_CHANGED_EVENT);
            updateAlertInTree(alert);
        }
    }

    private void updateAlertInDB(Alert alert)
            throws HttpMalformedHeaderException, DatabaseException {

        TableAlert tableAlert = getModel().getDb().getTableAlert();
        tableAlert.update(
                alert.getAlertId(),
                alert.getName(),
                alert.getRisk(),
                alert.getConfidence(),
                alert.getDescription(),
                alert.getUri(),
                alert.getParam(),
                alert.getAttack(),
                alert.getOtherInfo(),
                alert.getSolution(),
                alert.getReference(),
                alert.getEvidence(),
                alert.getCweId(),
                alert.getWascId(),
                alert.getSourceHistoryId(),
                alert.getInputVector(),
                alert.getNodeName());

        int alertId = alert.getAlertId();
        TableAlertTag tableAlertTag = getModel().getDb().getTableAlertTag();
        Map<String, String> existingTags = tableAlertTag.getTagsByAlertId(alertId);
        Map<String, String> newTags = alert.getTags();
        for (Map.Entry<String, String> e : existingTags.entrySet()) {
            if (!newTags.containsKey(e.getKey())) {
                tableAlertTag.delete(alertId, e.getKey());
            }
        }
        for (Map.Entry<String, String> e : newTags.entrySet()) {
            tableAlertTag.insertOrUpdate(alertId, e.getKey(), e.getValue());
        }
    }

    public void displayAlert(Alert alert) {
        LOGGER.debug("displayAlert {} {}", alert.getName(), alert.getUri());
        this.alertPanel.getAlertViewPanel().displayAlert(alert);
    }

    @Deprecated
    public void updateAlertInTree(Alert originalAlert, Alert alert) {
        this.updateAlertInTree(alert);
    }

    public void updateAlertInTree(Alert alert) {
        if (Constant.isLowMemoryOptionSet()) {
            return;
        }

        if (getView() == null || EventQueue.isDispatchThread()) {
            updateAlertInTreeEventHandler(alert);
        } else {
            try {
                EventQueue.invokeAndWait(
                        new Runnable() {
                            @Override
                            public void run() {
                                updateAlertInTreeEventHandler(alert);
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void updateAlertInTreeEventHandler(Alert alert) {
        this.getTreeModel().updatePath(alert);
        if (isInFilter(alert)) {
            this.getFilteredTreeModel().updatePath(alert);
        }
        this.recalcAlerts();

        if (hasView()) {
            JTree alertTree = this.getAlertPanel().getTreeAlert();
            AlertNode node = getTreeModel().getAlertNode(alert);
            if (node != null) {
                TreePath alertPath = new TreePath(node.getPath());
                alertTree.setSelectionPath(alertPath);
                alertTree.scrollPathToVisible(alertPath);
            }
        }
    }

    @Override
    public void sessionChanged(final Session session) {
        ThreadUtils.invokeAndWaitHandled(() -> sessionChangedEventHandler(session));
    }

    private void sessionChangedEventHandler(Session session) {
        setTreeModel(new AlertTreeModel(this));

        treeModel = null;
        filteredTreeModel = null;
        hrefs = new HashMap<>();
        siteToSystemicAlertMap = new ConcurrentHashMap<>();

        if (session == null) {

            return;
        }

        try {
            refreshAlert(session);
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }
        setTreeModel(getTreeModel());
    }

    private void refreshAlert(Session session) throws DatabaseException {
        if (Constant.isLowMemoryOptionSet()) {
            return;
        }
        SiteMap siteTree = this.getModel().getSession().getSiteTree();

        TableAlert tableAlert = getModel().getDb().getTableAlert();
        TableAlertTag tableAlertTag = getModel().getDb().getTableAlertTag();

        Vector<Integer> v = tableAlert.getAlertList();

        final ExtensionHistory extensionHistory =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionHistory.class);

        for (int i = 0; i < v.size(); i++) {
            int alertId = v.get(i);
            RecordAlert recAlert = tableAlert.read(alertId);
            int historyId = recAlert.getHistoryId();
            HistoryReference historyReference = null;
            if (extensionHistory != null) {
                historyReference = extensionHistory.getHistoryReference(historyId);
            }

            if (historyReference == null) {
                historyReference = this.hrefs.get(historyId);
            }

            Alert alert;
            if (historyReference != null) {
                alert = new Alert(recAlert, historyReference);
            } else {
                alert = new Alert(recAlert);
            }
            alert.setTags(tableAlertTag.getTagsByAlertId(alertId));
            historyReference = alert.getHistoryRef();
            if (historyReference != null) {

                addAlertToTree(alert);
                Integer key = historyId;
                if (!hrefs.containsKey(key)) {
                    this.hrefs.put(key, alert.getHistoryRef());
                }
            }
        }
        siteTree.nodeStructureChanged(siteTree.getRoot());
    }

    private PopupMenuAlert getPopupMenuAlertAdd() {
        if (popupMenuAlertAdd == null) {
            popupMenuAlertAdd =
                    new PopupMenuAlert(Constant.messages.getString("alert.add.popup"), this);
            popupMenuAlertAdd.setWeight(MenuWeights.MENU_NEW_ALERT_WEIGHT);
        }
        return popupMenuAlertAdd;
    }

    private PopupMenuAlertEdit getPopupMenuAlertEdit() {
        if (popupMenuAlertEdit == null) {
            popupMenuAlertEdit = new PopupMenuAlertEdit(this);
        }
        return popupMenuAlertEdit;
    }

    private PopupMenuAlertSetFalsePositive getPopupMenuAlertSetFalsePositive() {
        if (popupMenuAlertSetFalsePositive == null) {
            popupMenuAlertSetFalsePositive = new PopupMenuAlertSetFalsePositive();
        }
        return popupMenuAlertSetFalsePositive;
    }

    private PopupMenuAlertDelete getPopupMenuAlertDelete() {
        if (popupMenuAlertDelete == null) {
            popupMenuAlertDelete = new PopupMenuAlertDelete();
        }
        return popupMenuAlertDelete;
    }

    private PopupMenuAlertsRefresh getPopupMenuAlertsRefresh() {
        if (popupMenuAlertsRefresh == null) {
            popupMenuAlertsRefresh = new PopupMenuAlertsRefresh();
        }
        return popupMenuAlertsRefresh;
    }

    private PopupMenuShowAlerts getPopupMenuShowAlerts() {
        if (popupMenuShowAlerts == null) {
            popupMenuShowAlerts =
                    new PopupMenuShowAlerts(Constant.messages.getString("alerts.view.popup"), this);
            popupMenuShowAlerts.setWeight(MenuWeights.MENU_ALERTS_NODE_WEIGHT);
        }
        return popupMenuShowAlerts;
    }

    public void deleteAlert(Alert alert) {
        LOGGER.debug("deleteAlert {} {}", alert.getName(), alert.getUri());

        try {
            getModel().getDb().getTableAlert().deleteAlert(alert.getAlertId());
            getModel().getDb().getTableAlertTag().deleteAllTagsForAlert(alert.getAlertId());
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }

        deleteAlertFromDisplay(alert);
        publishAlertEvent(alert, AlertEventPublisher.ALERT_REMOVED_EVENT);
    }

    public void deleteAllAlerts() {
        try {
            getModel().getDb().getTableAlert().deleteAllAlerts();
            getModel().getDb().getTableAlertTag().deleteAllTags();
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }

        if (!Constant.isLowMemoryOptionSet()) {
            SiteMap siteTree = this.getModel().getSession().getSiteTree();
            siteTree.getRoot().deleteAllAlerts();
        }

        for (HistoryReference href : hrefs.values()) {
            href.deleteAllAlerts();
        }

        ZAP.getEventBus()
                .publishSyncEvent(
                        AlertEventPublisher.getPublisher(),
                        new Event(
                                AlertEventPublisher.getPublisher(),
                                AlertEventPublisher.ALL_ALERTS_REMOVED_EVENT,
                                null));

        hrefs = new HashMap<>();

        treeModel = null;
        filteredTreeModel = null;
        setTreeModel(getTreeModel());
    }

    private void deleteAlertFromDisplay(final Alert alert) {
        if (getView() == null || Constant.isLowMemoryOptionSet()) {

            return;
        }
        if (EventQueue.isDispatchThread()) {
            deleteAlertFromDisplayEventHandler(alert);

        } else {

            try {
                EventQueue.invokeAndWait(
                        new Runnable() {

                            @Override
                            public void run() {
                                deleteAlertFromDisplayEventHandler(alert);
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void deleteAlertFromDisplayEventHandler(Alert alert) {
        synchronized (this.getTreeModel()) {
            this.getTreeModel().deletePath(alert);
            this.getFilteredTreeModel().deletePath(alert);
            List<HistoryReference> toDelete = new ArrayList<>();
            for (HistoryReference href : hrefs.values()) {
                if (href.hasAlert(alert)) {
                    href.deleteAlert(alert);
                    if (!href.hasAlerts()) {
                        toDelete.add(href);
                    }
                }
            }
            for (HistoryReference href : toDelete) {
                hrefs.remove(href.getHistoryId());
            }
        }

        this.recalcAlerts();
    }

    public void deleteHistoryReferenceAlerts(HistoryReference hRef) {
        List<Alert> alerts = hRef.getAlerts();
        SiteMap siteTree = this.getModel().getSession().getSiteTree();

        synchronized (this.getTreeModel()) {
            for (int i = 0; i < alerts.size(); i++) {
                Alert alert = alerts.get(i);

                this.getTreeModel().deletePath(alert);
                this.getFilteredTreeModel().deletePath(alert);

                try {
                    getModel().getDb().getTableAlert().deleteAlert(alert.getAlertId());
                    getModel().getDb().getTableAlertTag().deleteAllTagsForAlert(alert.getAlertId());
                } catch (DatabaseException e) {
                    LOGGER.error("Failed to delete alert with ID: {}", alert.getAlertId(), e);
                }
            }

            SiteNode node = hRef.getSiteNode();
            if (node == null) {
                node = siteTree.findNode(hRef.getURI(), hRef.getMethod(), hRef.getRequestBody());
            }

            if (node != null) {
                node.deleteAlerts(alerts);
            }
            alerts.clear();
            this.recalcAlerts();
        }

        hrefs.remove(hRef.getHistoryId());
    }

    void recalcAlerts() {
        if (!hasView()) {
            return;
        }

        int totalInfo = 0;
        int totalLow = 0;
        int totalMedium = 0;
        int totalHigh = 0;

        AlertNode parent = (AlertNode) getAlertPanel().getTreeAlert().getModel().getRoot();
        if (parent != null) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                AlertNode child = parent.getChildAt(i);
                switch (child.getRisk()) {
                    case Alert.RISK_INFO:
                        totalInfo++;
                        break;
                    case Alert.RISK_LOW:
                        totalLow++;
                        break;
                    case Alert.RISK_MEDIUM:
                        totalMedium++;
                        break;
                    case Alert.RISK_HIGH:
                        totalHigh++;
                        break;
                }
            }
        }
        MainFooterPanel footer = getView().getMainFrame().getMainFooterPanel();
        footer.setAlertInfo(totalInfo);
        footer.setAlertLow(totalLow);
        footer.setAlertMedium(totalMedium);
        footer.setAlertHigh(totalHigh);
    }

    public List<Alert> getAllAlerts() {
        List<Alert> allAlerts = new ArrayList<>();

        TableAlert tableAlert = getModel().getDb().getTableAlert();
        TableAlertTag tableAlertTag = getModel().getDb().getTableAlertTag();
        Vector<Integer> v;
        try {

            v = tableAlert.getAlertList();

            for (int i = 0; i < v.size(); i++) {
                int alertId = v.get(i);
                RecordAlert recAlert = tableAlert.read(alertId);
                Alert alert = new Alert(recAlert);
                if (alert.getHistoryRef() != null) {

                    if (!allAlerts.contains(alert)) {
                        alert.setTags(tableAlertTag.getTagsByAlertId(alertId));
                        allAlerts.add(alert);
                    }
                }
            }
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return allAlerts;
    }

    @Override
    public String getXml(SiteNode site) {
        StringBuilder xml = new StringBuilder();
        xml.append("<alerts>");
        List<Alert> alerts = site.getAlerts();
        SortedSet<String> handledAlerts = new TreeSet<>();

        for (int i = 0; i < alerts.size(); i++) {
            Alert alert = alerts.get(i);
            if (alert.getConfidence() != Alert.CONFIDENCE_FALSE_POSITIVE) {
                if (this.getAlertParam().isMergeRelatedIssues()) {
                    String fingerprint = alertFingerprint(alert);
                    if (handledAlerts.add(fingerprint)) {

                        StringBuilder sb = new StringBuilder();
                        sb.append("  <instances>\n");
                        int count = 0;
                        for (int j = i; j < alerts.size(); j++) {

                            Alert alert2 = alerts.get(j);
                            if (fingerprint.equals(alertFingerprint(alert2))) {
                                if (this.getAlertParam().getMaximumInstances() == 0
                                        || count < this.getAlertParam().getMaximumInstances()) {
                                    sb.append("  <instance>\n");
                                    sb.append(alert2.getUrlParamXML());
                                    sb.append("  </instance>\n");
                                }
                                count++;
                            }
                        }
                        sb.append("  </instances>\n");
                        sb.append("  <count>");
                        sb.append(count);
                        sb.append("</count>\n");
                        xml.append(alert.toPluginXML(sb.toString()));
                    }
                } else {
                    String urlParamXML = alert.getUrlParamXML();
                    xml.append(alert.toPluginXML(urlParamXML));
                }
            }
        }
        xml.append("</alerts>");
        return xml.toString();
    }

    private String alertFingerprint(Alert alert) {
        return alert.getPluginId()
                + "/"
                + alert.getName()
                + "/"
                + alert.getRisk()
                + "/"
                + alert.getConfidence();
    }

    @Override
    public void sessionAboutToChange(Session session) {}

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("alerts.desc");
    }

    @Override
    public void sessionScopeChanged(Session session) {

        synchronized (this.getTreeModel()) {
            this.getFilteredTreeModel().getRoot().removeAllChildren();
            AlertNode root = this.getTreeModel().getRoot();
            filterTree(root);
            this.getFilteredTreeModel().nodeStructureChanged(root);
        }

        this.recalcAlerts();
    }

    private void filterTree(AlertNode node) {
        Alert alert = node.getAlert();
        if (alert != null) {
            if (this.isInFilter(alert)) {
                this.getFilteredTreeModel().addPath(alert);
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            this.filterTree(node.getChildAt(i));
        }
    }

    @Override
    public void sessionModeChanged(Mode mode) {

    }

    public void setAlertTabFocus() {
        this.getAlertPanel().setTabFocus();
    }

    public void setShowJustInScope(boolean inScope) {
        if (inScope) {
            setLinkWithSitesTreeSelection(false);
            setTreeModel(this.getFilteredTreeModel());
        } else {
            setMainTreeModel();
        }
    }

    void setMainTreeModel() {
        setTreeModel(getTreeModel());
    }

    private void setTreeModel(AlertTreeModel alertTreeModel) {
        if (getView() == null) {
            return;
        }
        getAlertPanel().getTreeAlert().setModel(alertTreeModel);
        recalcAlerts();
    }

    public void setLinkWithSitesTreeSelection(boolean enabled) {
        getAlertPanel().setLinkWithSitesTreeSelection(enabled);
    }

    public void showAlertAddDialog(HistoryReference ref) {
        if (dialogAlertAdd == null || !dialogAlertAdd.isVisible()) {
            dialogAlertAdd = new AlertAddDialog(getView().getMainFrame(), false);
            dialogAlertAdd.setVisible(true);
            dialogAlertAdd.setHistoryRef(ref);
        }
    }

    public void showAlertAddDialog(HttpMessage httpMessage, int historyType) {
        if (dialogAlertAdd == null || !dialogAlertAdd.isVisible()) {
            dialogAlertAdd = new AlertAddDialog(getView().getMainFrame(), false);
            dialogAlertAdd.setHttpMessage(httpMessage, historyType);
            dialogAlertAdd.setVisible(true);
        }
    }

    public void showAlertEditDialog(Alert alert) {
        if (dialogAlertAdd == null || !dialogAlertAdd.isVisible()) {
            dialogAlertAdd = new AlertAddDialog(getView().getMainFrame(), false);
            dialogAlertAdd.setVisible(true);
            dialogAlertAdd.setAlert(alert);
        }
    }

    AlertAddDialog getDialogAlertAdd() {
        return dialogAlertAdd;
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    @Override
    public boolean supportsLowMemory() {
        return true;
    }

    public boolean isNewAlert(Alert alertToCheck) {
        return (getTreeModel().getAlertNode(alertToCheck) == null);
    }

    public boolean isOverSystemicLimit(Alert alert) {
        if (alert == null || !alert.isSystemic()) {
            return false;
        }
        try {

            Map<String, AtomicInteger> m =
                    siteToSystemicAlertMap.computeIfAbsent(
                            SessionStructure.getHostName(alert.getMsgUri()),
                            a -> new ConcurrentHashMap<>());
            int count =
                    m.computeIfAbsent(alert.getAlertRef(), a -> new AtomicInteger())
                            .incrementAndGet();
            int limit = getAlertParam().getSystemicLimit();
            return limit > 0 && count > limit;
        } catch (URIException e) {

        }
        return false;
    }
}
