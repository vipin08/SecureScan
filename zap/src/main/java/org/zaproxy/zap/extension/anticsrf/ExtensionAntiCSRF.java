package org.zaproxy.zap.extension.anticsrf;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.htmlparser.jericho.Element;
import net.htmlparser.jericho.HTMLElementName;
import net.htmlparser.jericho.Source;
import org.apache.commons.lang3.Strings;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.extension.history.HistoryFilter;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HtmlParameter;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.pscan.ExtensionPassiveScan;
import org.zaproxy.zap.utils.ErrorUtils;

public class ExtensionAntiCSRF extends ExtensionAdaptor implements SessionChangedListener {

    public static final String NAME = "ExtensionAntiCSRF";
    public static final String TAG = "AntiCSRF";

    private Map<String, AntiCsrfToken> valueToToken = new HashMap<>();

    private OptionsAntiCsrfPanel optionsAntiCsrfPanel = null;
    private PopupMenuGenerateForm popupMenuGenerateForm = null;

    private static final Logger LOGGER = LogManager.getLogger(ExtensionAntiCSRF.class);

    private AntiCsrfParam antiCsrfParam;
    private AntiCsrfDetectScanner antiCsrfDetectScanner;

    private HistoryReferenceFactory historyReferenceFactory;

    public ExtensionAntiCSRF() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(NAME);
        this.setOrder(50);
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    @Override
    public void init() {
        antiCsrfParam = new AntiCsrfParam();
        antiCsrfDetectScanner = new AntiCsrfDetectScanner(this);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("acsrf.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        extensionHook.addOptionsParamSet(antiCsrfParam);

        final ExtensionHistory extensionHistory =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionHistory.class);
        if (extensionHistory != null) {
            historyReferenceFactory =
                    new HistoryReferenceFactory() {

                        @Override
                        public HistoryReference createHistoryReference(int id) {
                            return extensionHistory.getHistoryReference(id);
                        }
                    };
        } else {
            historyReferenceFactory =
                    new HistoryReferenceFactory() {

                        @Override
                        public HistoryReference createHistoryReference(int id)
                                throws HttpMalformedHeaderException, DatabaseException {
                            return new HistoryReference(id);
                        }
                    };
        }
        AntiCsrfToken.setHistoryReferenceFactory(historyReferenceFactory);

        extensionHook.addSessionListener(this);

        if (getView() != null) {
            extensionHook.getHookView().addOptionPanel(getOptionsAntiCsrfPanel());
            extensionHook.getHookMenu().addPopupMenuItem(this.getPopupMenuGenerateForm());
        }

        ExtensionPassiveScan extensionPassiveScan =
                Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionPassiveScan.class);
        if (extensionPassiveScan != null) {
            extensionPassiveScan.addPassiveScanner(antiCsrfDetectScanner);
        }

        AntiCsrfAPI api = new AntiCsrfAPI(this);
        api.addApiOptions(getParam());
        extensionHook.addApiImplementor(api);
    }

    @Override
    public void unload() {
        ExtensionPassiveScan extensionPassiveScan =
                Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionPassiveScan.class);
        if (extensionPassiveScan != null) {
            extensionPassiveScan.removePassiveScanner(antiCsrfDetectScanner);
        }

        super.unload();
    }

    private PopupMenuGenerateForm getPopupMenuGenerateForm() {
        if (popupMenuGenerateForm == null) {
            this.popupMenuGenerateForm =
                    new PopupMenuGenerateForm(
                            Constant.messages.getString("anticsrf.genForm.popup"));
        }
        return popupMenuGenerateForm;
    }

    private OptionsAntiCsrfPanel getOptionsAntiCsrfPanel() {
        if (optionsAntiCsrfPanel == null) {
            optionsAntiCsrfPanel = new OptionsAntiCsrfPanel();
        }
        return optionsAntiCsrfPanel;
    }

    protected AntiCsrfParam getParam() {
        return antiCsrfParam;
    }

    void setParam(AntiCsrfParam antiCsrfParam) {
        this.antiCsrfParam = antiCsrfParam;
    }

    public List<String> getAntiCsrfTokenNames() {
        return this.getParam().getTokensNames();
    }

    public void addAntiCsrfTokenName(String token) {
        this.getParam().addToken(token);
    }

    public void removeAntiCsrfTokenName(String token) {
        this.getParam().removeToken(token);
    }

    public void registerAntiCsrfToken(AntiCsrfToken token) {
        LOGGER.debug(
                "registerAntiCsrfToken {} {}",
                token.getMsg().getRequestHeader().getURI(),
                token.getValue());
        synchronized (valueToToken) {
            try {
                HistoryReference hRef = token.getMsg().getHistoryRef();
                if (hRef == null) {
                    hRef =
                            new HistoryReference(
                                    getModel().getSession(),
                                    HistoryReference.TYPE_TEMPORARY,
                                    token.getMsg());
                    token.getMsg().setHistoryRef(null);
                }

                token.setHistoryReferenceId(hRef.getHistoryId());
                valueToToken.put(getURLEncode(token.getValue()), token);
            } catch (HttpMalformedHeaderException | DatabaseException e) {
                if (!ErrorUtils.handleDiskSpaceException(e)) {
                    LOGGER.error("Failed to persist the message: ", e);
                }
            }
        }
    }

    public boolean requestHasToken(HttpMessage msg) {
        return this.requestHasToken(msg.getRequestBody().toString());
    }

    public boolean requestHasToken(String reqBody) {
        Set<String> values;
        synchronized (valueToToken) {
            values = Collections.unmodifiableSet(new HashSet<>(valueToToken.keySet()));
        }
        for (String token : values) {
            if (reqBody.indexOf(token) >= 0) {
                return true;
            }
        }
        return false;
    }

    public List<AntiCsrfToken> getTokens(HttpMessage msg) {
        return this.getTokens(
                msg.getRequestBody().toString(), msg.getRequestHeader().getURI().toString());
    }

    private List<AntiCsrfToken> getTokens(String reqBody, String targetUrl) {
        List<AntiCsrfToken> tokens = new ArrayList<>();
        Set<String> values;
        synchronized (valueToToken) {
            values = Collections.unmodifiableSet(new HashSet<>(valueToToken.keySet()));
        }

        for (String value : values) {
            if (reqBody.indexOf(value) >= 0) {
                AntiCsrfToken token = valueToToken.get(value).clone();
                token.setTargetURL(targetUrl);
                tokens.add(token);
            }
        }

        return tokens;
    }

    public String getTokenValue(HttpMessage tokenMsg, String tokenName) {
        Source source = new Source(tokenMsg.getResponseBody().toString());
        List<Element> formElements = source.getAllElements(HTMLElementName.FORM);

        if (formElements != null && formElements.size() > 0) {

            for (Element formElement : formElements) {
                List<Element> inputElements = formElement.getAllElements(HTMLElementName.INPUT);

                if (inputElements != null && inputElements.size() > 0) {

                    for (Element inputElement : inputElements) {
                        String id = inputElement.getAttributeValue("ID");
                        if (id != null && id.equalsIgnoreCase(tokenName)) {
                            return inputElement.getAttributeValue("VALUE");
                        }
                        String name = inputElement.getAttributeValue("NAME");
                        if (name != null && name.equalsIgnoreCase(tokenName)) {
                            return inputElement.getAttributeValue("VALUE");
                        }
                    }
                }
            }
        }
        return null;
    }

    public List<AntiCsrfToken> getTokensFromResponse(HttpMessage msg) {
        return getTokensFromResponse(msg, new Source(msg.getResponseBody().toString()));
    }

    public List<AntiCsrfToken> getTokensFromResponse(HttpMessage msg, Source source) {
        List<AntiCsrfToken> list = new ArrayList<>();
        List<Element> formElements = source.getAllElements(HTMLElementName.FORM);

        if (formElements != null && formElements.size() > 0) {

            LOGGER.debug("Found {} forms", formElements.size());
            int formIndex = 0;

            for (Element formElement : formElements) {
                List<Element> inputElements = formElement.getAllElements(HTMLElementName.INPUT);

                if (inputElements != null && inputElements.size() > 0) {

                    LOGGER.debug("Found {} inputs", inputElements.size());
                    for (Element inputElement : inputElements) {
                        String value = inputElement.getAttributeValue("VALUE");
                        if (value == null) {
                            continue;
                        }

                        String attId = inputElement.getAttributeValue("ID");
                        boolean found = false;
                        if (isAntiCsrfToken(attId)) {
                            list.add(new AntiCsrfToken(msg, attId, value, formIndex));
                            found = true;
                        }
                        if (!found) {
                            String name = inputElement.getAttributeValue("NAME");
                            if (isAntiCsrfToken(name)) {
                                list.add(new AntiCsrfToken(msg, name, value, formIndex));
                            }
                        }
                    }
                }
                formIndex++;
            }
        }
        return list;
    }

    @Override
    public void sessionChanged(Session session) {
        if (session == null) {

            return;
        }

        synchronized (valueToToken) {
            valueToToken.clear();
        }

        try {
            List<Integer> list =
                    getModel()
                            .getDb()
                            .getTableHistory()
                            .getHistoryIdsOfHistType(
                                    session.getSessionId(),
                                    HistoryReference.TYPE_PROXIED,
                                    HistoryReference.TYPE_ZAP_USER);
            HistoryFilter filter = new HistoryFilter();
            filter.setTags(Arrays.asList(new String[] {TAG}));

            AntiCsrfDetectScanner antiCsrfDetectScanner = new AntiCsrfDetectScanner(this);
            for (Integer i : list) {
                HistoryReference hRef = historyReferenceFactory.createHistoryReference(i);
                if (filter.matches(hRef)) {
                    HttpMessage msg = hRef.getHttpMessage();
                    Source src = new Source(msg.getResponseBody().toString());

                    if (msg.isResponseFromTargetHost()) {
                        antiCsrfDetectScanner.scanHttpResponseReceive(
                                msg, hRef.getHistoryId(), src);
                    }
                }
            }
        } catch (DatabaseException | HttpMalformedHeaderException e) {
            if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public boolean isAntiCsrfToken(String name) {
        if (name == null) {
            return false;
        }
        for (String tokenName : this.getAntiCsrfTokenNames()) {
            if (this.getParam().isPartialMatchingEnabled() && Strings.CI.contains(name, tokenName)
                    || tokenName.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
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
        return Constant.messages.getString("anticsrf.desc");
    }

    @Override
    public void sessionModeChanged(Mode mode) {

    }

    public String generateForm(int hrefId) throws Exception {
        ExtensionHistory extHist =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionHistory.class);
        if (extHist != null) {
            HistoryReference hr = extHist.getHistoryReference(hrefId);
            if (hr != null) {
                return generateForm(hr.getHttpMessage());
            }
        }
        return null;
    }

    public String generateForm(HttpMessage msg) throws UnsupportedEncodingException {
        return generateForm(msg, "");
    }

    String generateForm(HttpMessage msg, String actionUrl) throws UnsupportedEncodingException {

        String requestUri = msg.getRequestHeader().getURI().toString();
        if (!actionUrl.isEmpty()) {
            requestUri = actionUrl;
        }
        StringBuilder sb = new StringBuilder(300);
        sb.append("<html>\n");
        sb.append("<body>\n");
        sb.append("<h3>");
        String uriEscaped = StringEscapeUtils.escapeHtml4(requestUri);
        sb.append(uriEscaped);
        sb.append("</h3>");
        sb.append("<form id=\"f1\" method=\"POST\" action=\"").append(uriEscaped).append("\">\n");
        sb.append("<table>\n");

        TreeSet<HtmlParameter> params = msg.getFormParams();
        Iterator<HtmlParameter> iter = params.iterator();
        while (iter.hasNext()) {
            HtmlParameter htmlParam = iter.next();
            String name = StringEscapeUtils.escapeHtml4(urlDecode(htmlParam.getName()));
            String value = StringEscapeUtils.escapeHtml4(urlDecode(htmlParam.getValue()));
            sb.append("<tr><td>\n");
            sb.append(name);
            sb.append("<td>");
            sb.append("<input name=\"");
            sb.append(name);
            sb.append("\" value=\"");
            sb.append(value);
            sb.append("\" size=\"100\">");
            sb.append("</tr>\n");
        }

        sb.append("</table>\n");
        sb.append("<input id=\"submit\" type=\"submit\" value=\"Submit\"/>\n");
        sb.append("</form>\n");
        sb.append("</body>\n");
        sb.append("</html>\n");

        return sb.toString();
    }

    private static String urlDecode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException ignore) {

        }
        return value;
    }

    static interface HistoryReferenceFactory {

        HistoryReference createHistoryReference(int id)
                throws DatabaseException, HttpMalformedHeaderException;
    }

    public void regenerateAntiCsrfToken(HttpMessage message, HttpMessageSender httpSender) {
        try {
            regenerateAntiCsrfToken(message, httpSender, null, true);
        } catch (IOException e) {

            LOGGER.error("An error occurred while regenerating the token:", e);
        }
    }

    public boolean regenerateAntiCsrfToken(
            HttpMessage message,
            HttpMessageSender tokenSender,
            HttpMessageSender messageSender,
            boolean registerToken)
            throws IOException {
        String reqBody = message.getRequestBody().toString();

        AntiCsrfToken antiCsrfToken = null;
        synchronized (valueToToken) {
            for (String value : valueToToken.keySet()) {
                if (reqBody.indexOf(value) >= 0) {
                    antiCsrfToken = valueToToken.get(value).clone();
                    antiCsrfToken.setTargetURL(message.getRequestHeader().getURI().toString());
                    break;
                }
            }
        }

        if (antiCsrfToken == null) {
            return false;
        }

        synchronized (antiCsrfToken) {
            String tokenValue = null;
            try {
                HttpMessage tokenMsg = antiCsrfToken.getMsg().cloneRequest();
                tokenSender.sendAndReceive(tokenMsg);

                tokenValue = getTokenValue(tokenMsg, antiCsrfToken.getName());
            } catch (Exception e) {
                LOGGER.warn(e.getMessage(), e);
            }

            if (tokenValue == null) {
                return false;
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(
                        "regenerateAntiCsrfToken replacing {} with {}",
                        antiCsrfToken.getValue(),
                        getURLEncode(tokenValue));
            }
            String replaced =
                    message.getRequestBody()
                            .toString()
                            .replace(
                                    getURLEncode(antiCsrfToken.getValue()),
                                    getURLEncode(tokenValue));
            message.setRequestBody(replaced);
            message.getRequestHeader().setContentLength(message.getRequestBody().length());

            if (messageSender != null) {
                messageSender.sendAndReceive(message);
            }

            if (registerToken) {
                registerAntiCsrfToken(
                        new AntiCsrfToken(
                                message,
                                antiCsrfToken.getName(),
                                tokenValue,
                                antiCsrfToken.getFormIndex()));
            }

            return true;
        }
    }

    private static String getURLEncode(String msg) {
        String result = "";
        try {
            result = URLEncoder.encode(msg, "UTF8");
        } catch (UnsupportedEncodingException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return result;
    }
}
