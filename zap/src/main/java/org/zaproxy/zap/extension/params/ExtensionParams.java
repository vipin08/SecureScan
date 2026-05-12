package org.zaproxy.zap.extension.params;

import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.swing.tree.TreeNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.core.scanner.NameValuePair;
import org.parosproxy.paros.core.scanner.VariantMultipartFormParameters;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordParam;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.ExtensionHookView;
import org.parosproxy.paros.extension.ExtensionLoader;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HtmlParameter;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpHeaderField;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.anticsrf.ExtensionAntiCSRF;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.extension.httpsessions.ExtensionHttpSessions;
import org.zaproxy.zap.extension.pscan.ExtensionPassiveScan;
import org.zaproxy.zap.extension.search.ExtensionSearch;
import org.zaproxy.zap.utils.ErrorUtils;
import org.zaproxy.zap.utils.ThreadUtils;
import org.zaproxy.zap.view.SiteMapListener;
import org.zaproxy.zap.view.SiteMapTreeCellRenderer;

public class ExtensionParams extends ExtensionAdaptor
        implements SessionChangedListener,  SiteMapListener {

    public static final String NAME = "ExtensionParams";

    private ParamsPanel paramsPanel = null;
    private PopupMenuParamSearch popupMenuSearch = null;
    private PopupMenuAddAntiCSRF popupMenuAddAntiCsrf = null;
    private PopupMenuRemoveAntiCSRF popupMenuRemoveAntiCsrf = null;
    private PopupMenuAddSession popupMenuAddSession = null;
    private PopupMenuRemoveSession popupMenuRemoveSession = null;
    private Map<String, SiteParameters> siteParamsMap = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(ExtensionParams.class);

    private ExtensionHttpSessions extensionHttpSessions;
    private ParamScanner paramScanner;

    public ExtensionParams() {
        super(NAME);
        this.setOrder(58);
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("params.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);
        extensionHook.addApiImplementor(new ParamsAPI(this));
        extensionHook.addSessionListener(this);
        extensionHook.addSiteMapListener(this);

        if (getView() != null) {
            @SuppressWarnings("unused")
            ExtensionHookView pv = extensionHook.getHookView();
            extensionHook.getHookView().addStatusPanel(getParamsPanel());

            final ExtensionLoader extLoader = Control.getSingleton().getExtensionLoader();
            if (extLoader.isExtensionEnabled(ExtensionSearch.NAME)) {
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuParamSearch());
            }

            if (extLoader.isExtensionEnabled(ExtensionAntiCSRF.NAME)) {
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAddAntiCSRF());
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuRemoveAntiCSRF());
            }

            if (extLoader.isExtensionEnabled(ExtensionHttpSessions.NAME)) {
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAddSession());
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuRemoveSession());
            }

            ExtensionHelp.enableHelpKey(getParamsPanel(), "ui.tabs.params");
        }

        ExtensionPassiveScan extensionPassiveScan =
                Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionPassiveScan.class);
        if (extensionPassiveScan != null) {
            paramScanner = new ParamScanner(this);
            extensionPassiveScan.addPassiveScanner(new ParamScanner(this));
        }
    }

    @Override
    public void unload() {
        ExtensionPassiveScan extensionPassiveScan =
                Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionPassiveScan.class);
        if (extensionPassiveScan != null) {
            extensionPassiveScan.removePassiveScanner(paramScanner);
        }

        super.unload();
    }

    private PopupMenuParamSearch getPopupMenuParamSearch() {
        if (popupMenuSearch == null) {
            popupMenuSearch = new PopupMenuParamSearch();
            popupMenuSearch.setExtension(this);
        }
        return popupMenuSearch;
    }

    private PopupMenuAddAntiCSRF getPopupMenuAddAntiCSRF() {
        if (popupMenuAddAntiCsrf == null) {
            popupMenuAddAntiCsrf = new PopupMenuAddAntiCSRF();
            popupMenuAddAntiCsrf.setExtension(this);
        }
        return popupMenuAddAntiCsrf;
    }

    private PopupMenuRemoveAntiCSRF getPopupMenuRemoveAntiCSRF() {
        if (popupMenuRemoveAntiCsrf == null) {
            popupMenuRemoveAntiCsrf = new PopupMenuRemoveAntiCSRF();
            popupMenuRemoveAntiCsrf.setExtension(this);
        }
        return popupMenuRemoveAntiCsrf;
    }

    private PopupMenuAddSession getPopupMenuAddSession() {
        if (popupMenuAddSession == null) {
            popupMenuAddSession = new PopupMenuAddSession();
            popupMenuAddSession.setExtension(this);
        }
        return popupMenuAddSession;
    }

    private PopupMenuRemoveSession getPopupMenuRemoveSession() {
        if (popupMenuRemoveSession == null) {
            popupMenuRemoveSession = new PopupMenuRemoveSession();
            popupMenuRemoveSession.setExtension(this);
        }
        return popupMenuRemoveSession;
    }

    protected ParamsPanel getParamsPanel() {
        if (paramsPanel == null) {
            paramsPanel = new ParamsPanel(this);
        }
        return paramsPanel;
    }

    @Override
    public void sessionChanged(final Session session) {
        ThreadUtils.invokeAndWaitHandled(() -> sessionChangedEventHandler(session));
    }

    protected ExtensionHttpSessions getExtensionHttpSessions() {
        if (extensionHttpSessions == null) {
            extensionHttpSessions =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionHttpSessions.class);
        }
        return extensionHttpSessions;
    }

    private void sessionChangedEventHandler(Session session) {

        siteParamsMap = new HashMap<>();
        if (getView() != null) {
            this.getParamsPanel().reset();
        }
        if (session == null) {

            return;
        }

        SiteNode root = session.getSiteTree().getRoot();
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = root.children();
        while (en.hasMoreElements()) {
            String site = ((SiteNode) en.nextElement()).getNodeName();
            if (getView() != null) {
                this.getParamsPanel().addSite(site);
            }
        }

        try {
            List<RecordParam> params = Model.getSingleton().getDb().getTableParam().getAll();

            for (RecordParam param : params) {
                SiteParameters sps = this.getSiteParameters(param.getSite());
                sps.addParam(param.getSite(), param);
            }
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public boolean onHttpRequestSend(HttpMessage msg) {

        String site =
                msg.getRequestHeader().getHostName() + ":" + msg.getRequestHeader().getHostPort();

        if (getView() != null) {
            this.getParamsPanel().addSite(site);
        }

        SiteParameters sps = this.siteParamsMap.get(site);
        if (sps == null) {
            sps = new SiteParameters(this, site);
            this.siteParamsMap.put(site, sps);
        }

        TreeSet<HtmlParameter> params;
        Iterator<HtmlParameter> iter;
        try {
            params = msg.getRequestHeader().getCookieParams();
            iter = params.iterator();
            while (iter.hasNext()) {
                persist(sps.addParam(site, iter.next(), msg));
            }
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Failed to obtain the cookies: {}", e.getMessage(), e);
        }

        params = msg.getUrlParams();
        iter = params.iterator();
        while (iter.hasNext()) {
            persist(sps.addParam(site, iter.next(), msg));
        }

        ExtensionAntiCSRF extAntiCSRF =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionAntiCSRF.class);

        params = msg.getFormParams();
        iter = params.iterator();
        HtmlParameter param;
        while (iter.hasNext()) {
            param = iter.next();
            if (extAntiCSRF != null && extAntiCSRF.isAntiCsrfToken(param.getName())) {
                param.addFlag(HtmlParameter.Flags.anticsrf.name());
            }
            persist(sps.addParam(site, param, msg));
        }

        VariantMultipartFormParameters params2 = new VariantMultipartFormParameters();
        params2.setMessage(msg);
        for (NameValuePair nvp : params2.getParamList()) {
            if (nvp.getType() == NameValuePair.TYPE_MULTIPART_DATA_PARAM
                    || nvp.getType() == NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME) {
                persist(
                        sps.addParam(
                                site,
                                new HtmlParameter(
                                        HtmlParameter.Type.multipart,
                                        nvp.getName(),
                                        nvp.getValue()),
                                msg));
            }
        }

        return true;
    }

    private String setToString(Set<String> set) {
        StringBuilder sb = new StringBuilder();
        if (set == null) {
            return "";
        }

        synchronized (set) {
            for (String str : set) {
                if (sb.length() > 0) {
                    sb.append(',');
                }

                sb.append(str.replace(",", "%2C"));
            }
        }
        return sb.toString();
    }

    private void persist(HtmlParameterStats param) {
        try {
            if (param.getId() < 0) {

                RecordParam rp =
                        Model.getSingleton()
                                .getDb()
                                .getTableParam()
                                .insert(
                                        param.getSite(),
                                        param.getType().name(),
                                        param.getName(),
                                        param.getTimesUsed(),
                                        setToString(param.getFlags()),
                                        setToString(param.getValues()));
                param.setId(rp.getParamId());
            } else {

                Model.getSingleton()
                        .getDb()
                        .getTableParam()
                        .update(
                                param.getId(),
                                param.getTimesUsed(),
                                setToString(param.getFlags()),
                                setToString(param.getValues()));
            }
        } catch (DatabaseException e) {
            if (ErrorUtils.hasCause(e, "truncation")) {
                LOGGER.warn("Could not add or update param: {}", param.getName());
                LOGGER.warn(
                        "It is likely that the length of one of the data elements exceeded the column size.");
                LOGGER.warn(e.getMessage());
                LOGGER.debug(e.getMessage(), e);
            } else if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public boolean onHttpResponseReceive(HttpMessage msg) {

        String site =
                msg.getRequestHeader().getHostName() + ":" + msg.getRequestHeader().getHostPort();

        if (getView() != null) {
            this.getParamsPanel().addSite(site);
        }

        SiteParameters sps = this.getSiteParameters(site);

        try {
            TreeSet<HtmlParameter> params = msg.getResponseHeader().getCookieParams();
            Iterator<HtmlParameter> iter = params.iterator();
            while (iter.hasNext()) {
                persist(sps.addParam(site, iter.next(), msg));
            }
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Failed to obtain the cookies: {}", e.getMessage(), e);
        }

        List<HttpHeaderField> headersList = msg.getResponseHeader().getHeaders();
        List<String> setCookieHeaders =
                Arrays.asList(
                        HttpHeader.SET_COOKIE.toLowerCase(), HttpHeader.SET_COOKIE2.toLowerCase());
        for (HttpHeaderField hdrField : headersList) {
            if (setCookieHeaders.contains(hdrField.getName().toLowerCase())) {
                continue;
            }
            HtmlParameter headerParam =
                    new HtmlParameter(
                            HtmlParameter.Type.header, hdrField.getName(), hdrField.getValue());
            ThreadUtils.invokeLater(() -> persist(sps.addParam(site, headerParam, msg)));
        }

        return true;
    }

    @Override
    public void nodeSelected(SiteNode node) {

        this.getParamsPanel().nodeSelected(node);
    }

    @Override
    public void onReturnNodeRendererComponent(
            SiteMapTreeCellRenderer component, boolean leaf, SiteNode value) {}

    protected void searchForSelectedParam() {

        HtmlParameterStats item = this.getParamsPanel().getSelectedParam();
        if (item != null) {
            ExtensionSearch extSearch =
                    Control.getSingleton().getExtensionLoader().getExtension(ExtensionSearch.class);

            if (extSearch != null) {
                if (HtmlParameter.Type.url.equals(item.getType())) {
                    extSearch.search(
                            "[?&]" + Pattern.quote(item.getName()) + "=.*",
                            ExtensionSearch.Type.URL,
                            true,
                            false);
                } else if (HtmlParameter.Type.cookie.equals(item.getType())) {
                    extSearch.search(
                            Pattern.quote(item.getName()) + "=.*",
                            ExtensionSearch.Type.Header,
                            true,
                            false);
                } else if (HtmlParameter.Type.header.equals(item.getType())) {
                    extSearch.search(
                            Pattern.quote(item.getName()) + ":.*",
                            ExtensionSearch.Type.Header,
                            true,
                            false);
                } else if (HtmlParameter.Type.multipart.equals(item.getType())) {
                    extSearch.search(
                            "(?i)\\s*content-disposition\\s*:.*\\s+name\\s*\\=?\\s*\\\"?"
                                    + Pattern.quote(item.getName()),
                            ExtensionSearch.Type.Request,
                            true,
                            false);
                } else {

                    extSearch.search(
                            Pattern.quote(item.getName()) + "=.*",
                            ExtensionSearch.Type.Request,
                            true,
                            false);
                }
            }
        }
    }

    public void addAntiCsrfToken() {
        HtmlParameterStats item = this.getParamsPanel().getSelectedParam();

        ExtensionAntiCSRF extAntiCSRF =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionAntiCSRF.class);

        if (extAntiCSRF != null && item != null) {
            extAntiCSRF.addAntiCsrfTokenName(item.getName());
            item.addFlag(HtmlParameter.Flags.anticsrf.name());

            this.getParamsPanel().getParamsTable().repaint();

        }
    }

    public void removeAntiCsrfToken() {
        HtmlParameterStats item = this.getParamsPanel().getSelectedParam();

        ExtensionAntiCSRF extAntiCSRF =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionAntiCSRF.class);

        if (extAntiCSRF != null && item != null) {
            extAntiCSRF.removeAntiCsrfTokenName(item.getName());
            item.removeFlag(HtmlParameter.Flags.anticsrf.name());

            this.getParamsPanel().getParamsTable().repaint();

        }
    }

    public boolean hasSite(String site) {
        return siteParamsMap.containsKey(site);
    }

    public boolean hasParameters(String site) {
        SiteParameters siteParameters = siteParamsMap.get(site);
        if (siteParameters == null) {
            return false;
        }
        return siteParameters.hasParams();
    }

    public SiteParameters getSiteParameters(String site) {
        SiteParameters sps = this.siteParamsMap.get(site);
        if (sps == null) {
            sps = new SiteParameters(this, site);
            siteParamsMap.put(site, sps);
        }
        return sps;
    }

    public Collection<SiteParameters> getAllSiteParameters() {
        return this.siteParamsMap.values();
    }

    public void addSessionToken() {

        HtmlParameterStats item = this.getParamsPanel().getSelectedParam();
        if (item != null) {

            ExtensionHttpSessions extSession = this.getExtensionHttpSessions();
            if (extSession != null) {
                extSession.addHttpSessionToken(
                        this.getParamsPanel().getCurrentSite(), item.getName());
            }

            item.addFlag(HtmlParameter.Flags.session.name());

            this.getParamsPanel().getParamsTable().repaint();
        }
    }

    public void removeSessionToken() {
        HtmlParameterStats item = this.getParamsPanel().getSelectedParam();

        if (item != null) {

            ExtensionHttpSessions extSession = this.getExtensionHttpSessions();
            if (extSession != null) {
                extSession.removeHttpSessionToken(
                        this.getParamsPanel().getCurrentSite(), item.getName());
            }

            item.removeFlag(HtmlParameter.Flags.session.name());

            this.getParamsPanel().getParamsTable().repaint();
        }
    }

    public HtmlParameterStats getSelectedParam() {
        return this.getParamsPanel().getSelectedParam();
    }

    @Override
    public void sessionAboutToChange(Session session) {}

    @Override
    public void sessionScopeChanged(Session session) {}

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("params.desc");
    }

    @Override
    public void sessionModeChanged(Mode mode) {

    }
}
