package org.parosproxy.paros.core.scanner;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.InvalidParameterException;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.Alert.Source;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpStatusCode;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.extension.anticsrf.ExtensionAntiCSRF;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.model.Tech;
import org.zaproxy.zap.model.TechSet;

public abstract class AbstractPlugin implements Plugin, Comparable<Object> {

    private static final String[] NO_DEPENDENCIES = {};

    protected static final int PATTERN_PARAM = Pattern.CASE_INSENSITIVE | Pattern.MULTILINE;

    protected static final String CRLF = "\r\n";

    private HostProcess parent = null;
    private HttpMessage msg = null;
    private int sourceMessageId = 0;
    private boolean enabled = true;
    private final Logger logger = LogManager.getLogger(getClass());
    private Configuration config = null;

    private int delayInMs;
    private ExtensionAntiCSRF extAntiCSRF = null;
    private AlertThreshold defaultAttackThreshold = AlertThreshold.MEDIUM;
    private static final AlertThreshold[] alertThresholdsSupported =
            new AlertThreshold[] {AlertThreshold.MEDIUM};
    private AttackStrength defaultAttackStrength = AttackStrength.MEDIUM;
    private static final AttackStrength[] attackStrengthsSupported =
            new AttackStrength[] {AttackStrength.MEDIUM};
    private TechSet techSet;
    private Date started = null;
    private Date finished = null;
    private AddOn.Status status = AddOn.Status.unknown;

    public AbstractPlugin() {
        this.techSet = TechSet.getAllTech();
    }

    @Override
    public String getCodeName() {
        String result = getClass().getName();
        int pos = getClass().getName().lastIndexOf(".");
        if (pos > -1) {
            result = result.substring(pos + 1);
        }
        return result;
    }

    @Override
    public String[] getDependency() {
        return NO_DEPENDENCIES;
    }

    @Override
    public void init(HttpMessage msg, HostProcess parent) {
        this.msg = msg.cloneAll();
        sourceMessageId = getId(msg.getHistoryRef());
        this.parent = parent;
        init();
    }

    private static int getId(HistoryReference historyReference) {
        return historyReference != null ? historyReference.getHistoryId() : 0;
    }

    int getSourceMessageId() {
        return sourceMessageId;
    }

    public void init() {}

    protected HttpMessage getNewMsg() {
        return msg.cloneRequest();
    }

    protected HttpMessage getBaseMsg() {
        return msg;
    }

    protected void sendAndReceive(HttpMessage message) throws IOException {
        sendAndReceive(message, true);
    }

    protected void sendAndReceive(HttpMessage message, boolean isFollowRedirect)
            throws IOException {
        sendAndReceive(message, isFollowRedirect, true);
    }

    protected void sendAndReceive(
            HttpMessage message, boolean isFollowRedirect, boolean handleAntiCSRF)
            throws IOException {

        if (this.parent.getScannerParam().isInjectPluginIdInHeader()) {
            message.getRequestHeader()
                    .setHeader(HttpHeader.X_ZAP_SCAN_ID, Integer.toString(getId()));
        }

        message.getRequestHeader().setHeader(HttpHeader.IF_MODIFIED_SINCE, null);
        message.getRequestHeader().setHeader(HttpHeader.IF_NONE_MATCH, null);

        updateRequestContentLength(message);

        delayRequest();

        parent.performScannerHookBeforeScan(message, this);

        boolean send = true;
        if (parent.handleAntiCsrfTokens() && handleAntiCSRF) {
            if (extAntiCSRF == null) {
                extAntiCSRF =
                        Control.getSingleton()
                                .getExtensionLoader()
                                .getExtension(ExtensionAntiCSRF.class);
            }
            if (extAntiCSRF != null) {
                send =
                        !extAntiCSRF.regenerateAntiCsrfToken(
                                message,
                                tokenMsg -> sendAndReceive(tokenMsg, true, false),
                                msg -> sendMessageImpl(msg, isFollowRedirect),
                                false);
            }
        }

        if (send) {
            sendMessageImpl(message, isFollowRedirect);
        }

        decodeResponseBody(message);

        parent.notifyNewMessage(this, message);

        parent.performScannerHookAfterScan(message, this);
    }

    private void sendMessageImpl(HttpMessage message, boolean isFollowRedirect) throws IOException {
        if (isFollowRedirect) {
            parent.getHttpSender().sendAndReceive(message, getParent().getRedirectRequestConfig());
        } else {
            parent.getHttpSender().sendAndReceive(message, false);
        }
    }

    protected void decodeResponseBody(HttpMessage message) {}

    @SuppressWarnings("removal")
    private void delayRequest() {
        if (getDelayInMs() > 0) {
            try {
                Thread.sleep(getDelayInMs());
            } catch (InterruptedException e) {

            }
        }
    }

    protected void updateRequestContentLength(HttpMessage message) {
        int bodyLength = message.getRequestBody().length();
        String method = message.getRequestHeader().getMethod();
        if (bodyLength == 0
                && (HttpRequestHeader.GET.equalsIgnoreCase(method)
                        || HttpRequestHeader.CONNECT.equalsIgnoreCase(method)
                        || HttpRequestHeader.DELETE.equalsIgnoreCase(method)
                        || HttpRequestHeader.HEAD.equalsIgnoreCase(method)
                        || HttpRequestHeader.TRACE.equalsIgnoreCase(method))) {
            message.getRequestHeader().setHeader(HttpHeader.CONTENT_LENGTH, null);
            return;
        }
        message.getRequestHeader().setContentLength(bodyLength);
    }

    @Override
    public void run() {

        try {
            if (!isStop()) {
                this.started = new Date();
                scan();
            }

        } catch (Exception e) {
            getLog().error(e.getMessage(), e);
        } finally {
            notifyPluginCompleted(getParent());
            this.finished = new Date();
        }
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String uri,
            String param,
            String attack,
            String otherInfo,
            HttpMessage msg) {

        bingo(
                risk,
                confidence,
                this.getName(),
                this.getDescription(),
                uri,
                param,
                attack,
                otherInfo,
                this.getSolution(),
                msg);
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            HttpMessage msg) {

        newAlert()
                .setRisk(risk)
                .setConfidence(confidence)
                .setName(name)
                .setDescription(description)
                .setUri(uri)
                .setParam(param)
                .setAttack(attack)
                .setOtherInfo(otherInfo)
                .setSolution(solution)
                .setMessage(msg)
                .raise();
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String evidence,
            HttpMessage msg) {

        bingo(
                risk,
                confidence,
                this.getName(),
                this.getDescription(),
                uri,
                param,
                attack,
                otherInfo,
                this.getSolution(),
                evidence,
                msg);
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String evidence,
            HttpMessage msg) {

        newAlert()
                .setRisk(risk)
                .setConfidence(confidence)
                .setName(name)
                .setDescription(description)
                .setUri(uri)
                .setParam(param)
                .setAttack(attack)
                .setOtherInfo(otherInfo)
                .setSolution(solution)
                .setEvidence(evidence)
                .setMessage(msg)
                .raise();
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String evidence,
            int cweId,
            int wascId,
            HttpMessage msg) {
        bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                this.getReference(),
                cweId,
                wascId,
                msg);
    }

    @Deprecated
    protected void bingo(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String evidence,
            String reference,
            int cweId,
            int wascId,
            HttpMessage msg) {

        newAlert()
                .setRisk(risk)
                .setConfidence(confidence)
                .setName(name)
                .setDescription(description)
                .setUri(uri)
                .setParam(param)
                .setAttack(attack)
                .setOtherInfo(otherInfo)
                .setSolution(solution)
                .setEvidence(evidence)
                .setReference(reference)
                .setCweId(cweId)
                .setWascId(wascId)
                .setMessage(msg)
                .raise();
    }

    protected boolean isFileExist(HttpMessage msg) {
        return isPage200(msg);
    }

    private boolean isCustomPage(HttpMessage msg, CustomPage.Type cpType) {
        return parent.isCustomPage(msg, cpType);
    }

    protected boolean isPage200(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.OK_200)) {
            return true;
        }
        return HttpStatusCode.isSuccess(msg.getResponseHeader().getStatusCode());
    }

    protected boolean isPage500(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return true;
        }
        return msg.getResponseHeader().getStatusCode() == HttpStatusCode.INTERNAL_SERVER_ERROR;
    }

    protected boolean isPage404(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
            return true;
        }
        return !parent.getAnalyser().isFileExist(msg);
    }

    protected boolean isPageOther(HttpMessage msg) {
        return isCustomPage(msg, CustomPage.Type.OTHER);
    }

    protected boolean isPageAuthIssue(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)) {
            return false;
        }
        return isCustomPage(msg, CustomPage.Type.AUTH_4XX);
    }

    public boolean isSuccess(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.OK_200)) {
            return true;
        }
        return HttpStatusCode.isSuccess(msg.getResponseHeader().getStatusCode());
    }

    public boolean isClientError(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)
                || !parent.getAnalyser().isFileExist(msg)) {
            return true;
        }
        return HttpStatusCode.isClientError(msg.getResponseHeader().getStatusCode());
    }

    public boolean isServerError(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return true;
        }
        return HttpStatusCode.isServerError(msg.getResponseHeader().getStatusCode());
    }

    protected boolean isStop() {

        return parent.isStop() || parent.isSkipped(this);
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isVisible() {
        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            setProperty("enabled", Boolean.toString(enabled));
            if (enabled && getAlertThreshold() == AlertThreshold.OFF) {
                setAlertThreshold(AlertThreshold.DEFAULT);
            }
        }
    }

    @Override
    public AlertThreshold getAlertThreshold() {
        return this.getAlertThreshold(false);
    }

    @Override
    public AlertThreshold getAlertThreshold(boolean incDefault) {
        AlertThreshold level = null;
        try {
            level = AlertThreshold.valueOf(getProperty("level"));

        } catch (Exception e) {

        }

        if (level == null) {
            if (this.isEnabled()) {
                if (incDefault) {
                    level = AlertThreshold.DEFAULT;

                } else {
                    level = defaultAttackThreshold;
                }

            } else {
                level = AlertThreshold.OFF;

            }

        } else if (level.equals(AlertThreshold.DEFAULT)) {
            if (incDefault) {
                level = AlertThreshold.DEFAULT;

            } else {
                level = defaultAttackThreshold;
            }

        }

        return level;
    }

    @Override
    public void setAlertThreshold(AlertThreshold level) {
        setProperty("level", level.name());
        setEnabledFromLevel();
    }

    @Override
    public void setDefaultAlertThreshold(AlertThreshold level) {
        AlertThreshold oldDefaultAlertThreshold = defaultAttackThreshold;
        this.defaultAttackThreshold = level;
        if ((defaultAttackThreshold == AlertThreshold.OFF
                        || oldDefaultAlertThreshold == AlertThreshold.OFF)
                && getAlertThreshold(true) == AlertThreshold.DEFAULT) {
            setEnabled(defaultAttackThreshold != AlertThreshold.OFF);
        }
    }

    private void setEnabledFromLevel() {
        AlertThreshold level = getAlertThreshold(true);
        setEnabled(
                level != AlertThreshold.OFF
                        && !(level == AlertThreshold.DEFAULT
                                && this.defaultAttackThreshold == AlertThreshold.OFF));
    }

    @Override
    public AlertThreshold[] getAlertThresholdsSupported() {
        return alertThresholdsSupported;
    }

    @Override
    public AttackStrength getAttackStrength(boolean incDefault) {
        AttackStrength level = null;
        try {
            level = AttackStrength.valueOf(getProperty("strength"));

        } catch (Exception e) {

        }

        if (level == null) {
            if (incDefault) {
                level = AttackStrength.DEFAULT;

            } else {
                level = this.defaultAttackStrength;
            }

        } else if (level.equals(AttackStrength.DEFAULT)) {
            if (incDefault) {
                level = AttackStrength.DEFAULT;

            } else {
                level = this.defaultAttackStrength;
            }

        }

        return level;
    }

    @Override
    public AttackStrength getAttackStrength() {
        return this.getAttackStrength(false);
    }

    @Override
    public void setAttackStrength(AttackStrength level) {
        setProperty("strength", level.name());
    }

    @Override
    public void setDefaultAttackStrength(AttackStrength strength) {
        this.defaultAttackStrength = strength;
    }

    @Override
    public AttackStrength[] getAttackStrengthsSupported() {
        return attackStrengthsSupported;
    }

    @Override
    public int compareTo(Object obj) {
        int result = -1;
        if (obj instanceof AbstractPlugin) {
            AbstractPlugin test = (AbstractPlugin) obj;
            if (getId() < test.getId()) {
                result = -1;

            } else if (getId() > test.getId()) {
                result = 1;

            } else {
                result = 0;
            }
        }

        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (compareTo(obj) == 0) {
            return true;
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getId());
    }

    protected boolean matchHeaderPattern(HttpMessage msg, String header, Pattern pattern) {
        if (msg.getResponseHeader().isEmpty()) {
            return false;
        }

        String val = msg.getResponseHeader().getHeader(header);
        if (val == null) {
            return false;
        }

        Matcher matcher = pattern.matcher(val);
        return matcher.find();
    }

    protected boolean matchBodyPattern(
            HttpMessage msg,
            Pattern pattern,
            StringBuilder sb) { 
        Matcher matcher = pattern.matcher(msg.getResponseBody().toString());
        boolean result = matcher.find();
        if (result) {
            if (sb != null) {
                sb.append(matcher.group());
            }
        }
        return result;
    }

    protected void writeProgress(String msg) {

    }

    public HostProcess getParent() {
        return parent;
    }

    protected String stripOff(String body, String pattern) {
        String urlEncodePattern = getURLEncode(pattern);
        String urlDecodePattern = getURLDecode(pattern);
        String htmlEncodePattern1 = getHTMLEncode(pattern);
        String htmlEncodePattern2 = getHTMLEncode(urlEncodePattern);
        String htmlEncodePattern3 = getHTMLEncode(urlDecodePattern);
        String result =
                body.replaceAll("\\Q" + pattern + "\\E", "")
                        .replaceAll("\\Q" + urlEncodePattern + "\\E", "")
                        .replaceAll("\\Q" + urlDecodePattern + "\\E", "");
        result =
                result.replaceAll("\\Q" + htmlEncodePattern1 + "\\E", "")
                        .replaceAll("\\Q" + htmlEncodePattern2 + "\\E", "")
                        .replaceAll("\\Q" + htmlEncodePattern3 + "\\E", "");
        return result;
    }

    public static String getURLEncode(String msg) {
        String result = "";
        try {
            result = URLEncoder.encode(msg, "UTF8");

        } catch (UnsupportedEncodingException ignore) {

        }

        return result;
    }

    public static String getURLDecode(String msg) {
        String result = "";
        try {
            result = URLDecoder.decode(msg, "UTF8");

        } catch (UnsupportedEncodingException ignore) {

        }

        return result;
    }

    public static String getHTMLEncode(String msg) {
        String result = msg.replaceAll("<", "&#60;");
        result = result.replaceAll(">", "&#62;");
        return result;
    }

    protected Kb getKb() {
        return getParent().getKb();
    }

    @Deprecated
    protected org.apache.log4j.Logger getLog() {
        return org.apache.log4j.Logger.getLogger(getClass());
    }

    protected Logger getLogger() {
        return logger;
    }

    public String getProperty(String key) {
        return this.getProperty(config, key);
    }

    private String getProperty(Configuration conf, String key) {
        return conf.getString("plugins." + "p" + getId() + "." + key);
    }

    public void setProperty(String key, String value) {
        this.setProperty(config, key, value);
    }

    private void setProperty(Configuration conf, String key, String value) {
        conf.setProperty("plugins." + "p" + getId() + "." + key, value);
    }

    @Override
    public void setConfig(Configuration config) {
        this.config = config;
    }

    @Override
    public Configuration getConfig() {
        return config;
    }

    @Override
    public void saveTo(Configuration conf) {
        setProperty(conf, "enabled", Boolean.toString(enabled));
        setProperty(conf, "level", getProperty("level"));
        setProperty(conf, "strength", getProperty("strength"));
    }

    @Override
    public void loadFrom(Configuration conf) {
        setProperty("level", getProperty(conf, "level"));
        setProperty("strength", getProperty(conf, "strength"));
        String enabledProperty = getProperty(conf, "enabled");
        if (enabledProperty != null) {
            enabled = Boolean.parseBoolean(enabledProperty);
        } else {
            enabled = getAlertThreshold() != AlertThreshold.OFF;
            enabledProperty = Boolean.toString(enabled);
        }
        setProperty("enabled", enabledProperty);
    }

    @Override
    public void cloneInto(Plugin plugin) {
        if (plugin instanceof AbstractPlugin) {
            AbstractPlugin ap = (AbstractPlugin) plugin;
            ap.setAlertThreshold(this.getAlertThreshold(true));
            ap.setEnabled(this.isEnabled());
            ap.setAttackStrength(this.getAttackStrength(true));
            ap.setDefaultAlertThreshold(this.defaultAttackThreshold);
            ap.setDefaultAttackStrength(this.defaultAttackStrength);
            ap.setTechSet(this.getTechSet());
            ap.setStatus(this.getStatus());
            ap.saveTo(plugin.getConfig());
        } else {
            throw new InvalidParameterException("Not an AbstractPlugin");
        }
    }

    @Override
    public void createParamIfNotExist() {
        if (getProperty("enabled") == null) {
            setEnabled(getAlertThreshold() != AlertThreshold.OFF);
        }
    }

    @Override
    public boolean isDepreciated() {
        return false;
    }

    @Override
    public int getRisk() {
        return Alert.RISK_MEDIUM;
    }

    @Override
    @SuppressWarnings("removal")
    @Deprecated(since = "2.13.0", forRemoval = true)
    public int getDelayInMs() {
        return delayInMs;
    }

    @Override
    @SuppressWarnings("removal")
    @Deprecated(since = "2.13.0", forRemoval = true)
    public void setDelayInMs(int delayInMs) {
        this.delayInMs = delayInMs;
    }

    @Override
    public boolean inScope(Tech tech) {
        return this.techSet.includes(tech);
    }

    protected boolean isAnyInScope(Tech... techs) {
        return this.techSet.includesAny(techs);
    }

    @Override
    public void setTechSet(TechSet ts) {
        if (ts == null) {
            throw new IllegalArgumentException("Parameter ts must not be null.");
        }
        this.techSet = ts;
    }

    public TechSet getTechSet() {
        return this.techSet;
    }

    @Override
    public boolean targets(TechSet technologies) {
        return true;
    }

    @Override
    public Date getTimeStarted() {
        return this.started;
    }

    @Override
    public Date getTimeFinished() {
        return this.finished;
    }

    @Override
    public void setTimeStarted() {
        this.started = new Date();
        this.finished = null;
    }

    @Override
    public void setTimeFinished() {
        this.finished = new Date();
    }

    @Override
    public int getCweId() {

        return 0;
    }

    @Override
    public int getWascId() {

        return 0;
    }

    @Override
    public Map<String, String> getAlertTags() {
        return null;
    }

    @Override
    public AddOn.Status getStatus() {
        return status;
    }

    public void setStatus(AddOn.Status status) {
        this.status = status;
    }

    @Override
    public final String getDisplayName() {
        return StringUtils.isBlank(this.getName())
                ? this.getClass().getSimpleName()
                : this.getName();
    }

    protected AlertBuilder newAlert() {
        return new AlertBuilder(this);
    }

    public static final class AlertBuilder extends Alert.Builder {

        private final AbstractPlugin plugin;
        private boolean messageSet;

        private AlertBuilder(AbstractPlugin plugin) {
            this.plugin = plugin;

            setPluginId(plugin.getId());
            setName(plugin.getName());
            setRisk(plugin.getRisk());
            setDescription(plugin.getDescription());
            setSolution(plugin.getSolution());
            setReference(plugin.getReference());
            setCweId(plugin.getCweId());
            setWascId(plugin.getWascId());
            setTags(plugin.getAlertTags());
            setSourceHistoryId(plugin.getSourceMessageId());
        }

        @Override
        public AlertBuilder setAlertId(int alertId) {
            super.setAlertId(alertId);
            return this;
        }

        @Override
        public AlertBuilder setPluginId(int pluginId) {
            super.setPluginId(pluginId);
            return this;
        }

        @Override
        public AlertBuilder setName(String name) {
            super.setName(name);
            return this;
        }

        @Override
        public AlertBuilder setRisk(int risk) {
            super.setRisk(risk);
            return this;
        }

        @Override
        public AlertBuilder setConfidence(int confidence) {
            super.setConfidence(confidence);
            return this;
        }

        @Override
        public AlertBuilder setDescription(String description) {
            super.setDescription(description);
            return this;
        }

        @Override
        public AlertBuilder setUri(String uri) {
            super.setUri(uri);
            return this;
        }

        @Override
        public AlertBuilder setParam(String param) {
            super.setParam(param);
            return this;
        }

        @Override
        public AlertBuilder setAttack(String attack) {
            super.setAttack(attack);
            return this;
        }

        @Override
        public AlertBuilder setOtherInfo(String otherInfo) {
            super.setOtherInfo(otherInfo);
            return this;
        }

        @Override
        public AlertBuilder setSolution(String solution) {
            super.setSolution(solution);
            return this;
        }

        @Override
        public AlertBuilder setReference(String reference) {
            super.setReference(reference);
            return this;
        }

        @Override
        public AlertBuilder setEvidence(String evidence) {
            super.setEvidence(evidence);
            return this;
        }

        @Override
        public AlertBuilder setInputVector(String inputVector) {
            super.setInputVector(inputVector);
            return this;
        }

        @Override
        public AlertBuilder setCweId(int cweId) {
            super.setCweId(cweId);
            return this;
        }

        @Override
        public AlertBuilder setWascId(int wascId) {
            super.setWascId(wascId);
            return this;
        }

        @Override
        public AlertBuilder setMessage(HttpMessage message) {
            super.setMessage(message);
            messageSet = message != null;
            return this;
        }

        @Override
        public AlertBuilder setSourceHistoryId(int sourceHistoryId) {
            super.setSourceHistoryId(sourceHistoryId);
            return this;
        }

        @Override
        public AlertBuilder setHistoryRef(HistoryReference historyRef) {
            super.setHistoryRef(historyRef);
            return this;
        }

        @Override
        public AlertBuilder setSource(Source source) {
            super.setSource(source);
            return this;
        }

        @Override
        public AlertBuilder setAlertRef(String alertRef) {
            super.setAlertRef(alertRef);
            return this;
        }

        @Override
        public AlertBuilder setTags(Map<String, String> tags) {
            super.setTags(tags);
            return this;
        }

        @Override
        public AlertBuilder addTag(String tag) {
            super.addTag(tag);
            return this;
        }

        @Override
        public AlertBuilder addTag(String tag, String value) {
            super.addTag(tag, value);
            return this;
        }

        @Override
        public AlertBuilder removeTag(String tag) {
            super.removeTag(tag);
            return this;
        }

        @Override
        public AlertBuilder removeTag(String tag, String value) {
            super.removeTag(tag, value);
            return this;
        }

        public void raise() {
            if (!messageSet) {
                throw new IllegalStateException(
                        "A HTTP message must be set before raising the alert.");
            }

            Alert alert = build();
            plugin.logger.debug(
                    "New alert pluginid={} {} uri={}",
                    alert.getPluginId(),
                    alert.getName(),
                    alert.getUri());
            plugin.parent.alertFound(alert);
        }
    }
}
