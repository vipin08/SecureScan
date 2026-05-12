package org.parosproxy.paros.core.scanner;

import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import org.apache.commons.httpclient.URI;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordAlert;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.XMLStringUtil;

public class Alert implements Comparable<Alert> {

    public enum Source {

        UNKNOWN(0, "alert.source.unknown"),

        ACTIVE(1, "alert.source.active"),

        MANUAL(2, "alert.source.manual"),

        PASSIVE(3, "alert.source.passive"),

        TOOL(4, "alert.source.tool");

        private final int id;
        private final String i18nKey;

        private Source(int id, String i18nKey) {
            this.id = id;
            this.i18nKey = i18nKey;
        }

        public int getId() {
            return id;
        }

        public String getI18nKey() {
            return i18nKey;
        }

        public static Source getSource(int id) {
            switch (id) {
                case 0:
                    return UNKNOWN;
                case 1:
                    return ACTIVE;
                case 2:
                    return MANUAL;
                case 3:
                    return PASSIVE;
                case 4:
                    return TOOL;
                default:
                    return UNKNOWN;
            }
        }
    }

    public static final int RISK_INFO = 0;
    public static final int RISK_LOW = 1;
    public static final int RISK_MEDIUM = 2;
    public static final int RISK_HIGH = 3;

    public static final int NUMBER_RISKS = 4;

    public static final int CONFIDENCE_FALSE_POSITIVE = 0;

    public static final int CONFIDENCE_LOW = 1;

    public static final int CONFIDENCE_MEDIUM = 2;
    public static final int CONFIDENCE_HIGH = 3;
    public static final int CONFIDENCE_USER_CONFIRMED = 4;

    public static final String[] MSG_RISK = {"Informational", "Low", "Medium", "High"};

    public static final String[] MSG_CONFIDENCE = {
        "False Positive", "Low", "Medium", "High", "Confirmed"
    };

    private static final String CWE_KEY = "CWE-";
    private static final String CWE_URL_BASE = "https:

    private static final String SYSTEMIC_KEY = "SYSTEMIC";

    private int alertId = -1; 
    private int historyId;
    private int pluginId = -1;
    private String name = "";
    private int risk = RISK_INFO;
    private int confidence = CONFIDENCE_MEDIUM;
    private String description = "";
    private String uri = "";
    private String param = "";
    private String attack = "";
    private String otherInfo = "";
    private String solution = "";
    private String reference = "";
    private String evidence = "";
    private String inputVector = "";
    private int cweId = -1;
    private int wascId = -1;

    private HttpMessage message = null;

    private int sourceHistoryId = 0;
    private HistoryReference historyRef = null;

    private static final Logger LOGGER = LogManager.getLogger(Alert.class);

    private String method = "";
    private String postData;
    private URI msgUri = null;
    private Source source = Source.UNKNOWN;
    private String alertRef = "";
    private String nodeName;
    private Map<String, String> tags = Collections.emptyMap();
    private Boolean systemic;

    public Alert(int pluginId) {
        this.pluginId = pluginId;
        if (pluginId > -1) {

            this.alertRef = Integer.toString(pluginId);
        }
    }

    public Alert(int pluginId, int risk, int confidence, String name) {
        this(pluginId);
        setRiskConfidence(risk, confidence);
        setName(name);
    }

    public Alert(RecordAlert recordAlert) {
        this(
                recordAlert.getPluginId(),
                recordAlert.getRisk(),
                recordAlert.getConfidence(),
                recordAlert.getAlert());

        HistoryReference hRef = null;
        try {
            hRef = new HistoryReference(recordAlert.getHistoryId());

        } catch (HttpMalformedHeaderException e) {

            LOGGER.debug(e.getMessage(), e);
        } catch (Exception e) {

            LOGGER.error(e.getMessage(), e);
        }

        init(recordAlert, hRef);
    }

    private void init(RecordAlert recordAlert, HistoryReference ref) {
        historyId = recordAlert.getHistoryId();
        this.alertId = recordAlert.getAlertId();
        this.source = Source.getSource(recordAlert.getSourceId());
        setDetail(
                recordAlert.getDescription(),
                recordAlert.getUri(),
                recordAlert.getParam(),
                recordAlert.getAttack(),
                recordAlert.getOtherInfo(),
                recordAlert.getSolution(),
                recordAlert.getReference(),
                recordAlert.getEvidence(),
                recordAlert.getCweId(),
                recordAlert.getWascId(),
                null);
        setInputVector(recordAlert.getInputVector());
        setHistoryRef(ref);
        setSourceHistoryId(recordAlert.getSourceHistoryId());
        String alertRef = recordAlert.getAlertRef();
        if (alertRef != null) {
            this.setAlertRef(alertRef);
        }
        this.setNodeName(recordAlert.getNodeName());
    }

    public Alert(RecordAlert recordAlert, HistoryReference ref) {
        this(
                recordAlert.getPluginId(),
                recordAlert.getRisk(),
                recordAlert.getConfidence(),
                recordAlert.getAlert());

        init(recordAlert, ref);
    }

    public void setRiskConfidence(int risk, int confidence) {
        setRisk(risk);
        setConfidence(confidence);
    }

    public void setRisk(int risk) {
        this.risk = risk;
    }

    public void setConfidence(int confidence) {
        this.confidence = confidence;
    }

    public void setName(String name) {
        this.name = (name == null) ? "" : name;
    }

    public void setDetail(
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String reference,
            String evidence,
            int cweId,
            int wascId,
            HttpMessage msg) {
        setDescription(description);
        setUri(uri);
        setParam(param);
        setAttack(attack);
        setOtherInfo(otherInfo);
        setSolution(solution);
        setReference(reference);
        setMessage(msg);
        setEvidence(evidence);
        setCweId(cweId);
        setWascId(wascId);
        if (msg != null) {
            setHistoryRef(msg.getHistoryRef());
        }
    }

    private void setDetail(
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String reference,
            HistoryReference href) {
        setDescription(description);
        setUri(uri);
        setParam(param);
        setAttack(attack);
        setOtherInfo(otherInfo);
        setSolution(solution);
        setReference(reference);
        setHistoryRef(href);
    }

    public void setUri(String uri) {
        this.uri = (uri == null) ? "" : uri;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description;
    }

    public void setParam(String param) {
        this.param = (param == null) ? "" : param;
    }

    public void setOtherInfo(String otherInfo) {
        this.otherInfo = (otherInfo == null) ? "" : otherInfo;
    }

    public void setSolution(String solution) {
        this.solution = (solution == null) ? "" : solution;
    }

    public void setReference(String reference) {
        this.reference = (reference == null) ? "" : reference;
    }

    public void setMessage(HttpMessage message) {
        if (message != null) {
            this.message = message;
            this.method = message.getRequestHeader().getMethod();
            this.postData = message.getRequestBody().toString();
            this.msgUri = message.getRequestHeader().getURI();
        } else {

            this.message = null;
        }
    }

    @Override
    public int compareTo(Alert alert2) {
        if (alert2 == null) {
            return 1;
        }

        if (this.alertId == alert2.getAlertId()) {
            return 0;
        }

        if (risk < alert2.risk) {
            return -1;
        } else if (risk > alert2.risk) {
            return 1;
        }

        if (confidence < alert2.confidence) {
            return -1;
        } else if (confidence > alert2.confidence) {
            return 1;
        }

        if (pluginId < alert2.pluginId) {
            return -1;
        } else if (pluginId > alert2.pluginId) {
            return 1;
        }

        int result = compareStrings(alertRef, alert2.alertRef);
        if (result != 0) {
            return result;
        }

        result = name.compareToIgnoreCase(alert2.name);
        if (result != 0) {
            return result;
        }

        result = method.compareToIgnoreCase(alert2.method);
        if (result != 0) {
            return result;
        }

        if (StringUtils.isNotBlank(nodeName) && StringUtils.isNotBlank(alert2.nodeName)) {
            result = nodeName.compareTo(alert2.nodeName);
        } else {
            result = uri.compareTo(alert2.uri);
        }
        if (result != 0) {
            return result;
        }

        result = param.compareToIgnoreCase(alert2.param);
        if (result != 0) {
            return result;
        }

        result = compareStrings(evidence, alert2.evidence);
        if (result != 0) {
            return result;
        }

        result = inputVector.compareTo(alert2.inputVector);
        if (result != 0) {
            return result;
        }

        return compareStrings(attack, alert2.attack);
    }

    private int compareStrings(String string, String otherString) {
        if (string == null) {
            if (otherString == null) {
                return 0;
            }
            return -1;
        } else if (otherString == null) {
            return 1;
        }
        return string.compareTo(otherString);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }

        Alert item = (Alert) obj;
        if (this.alertId == item.getAlertId()) {
            return true;
        }

        if (risk != item.risk) {
            return false;
        }
        if (confidence != item.confidence) {
            return false;
        }
        if (pluginId != item.pluginId) {
            return false;
        }
        if (!alertRef.equals(item.alertRef)) {
            return false;
        }
        if (!name.equals(item.name)) {
            return false;
        }
        if (!method.equalsIgnoreCase(item.method)) {
            return false;
        }
        if (nodeName != null && item.nodeName != null) {
            if (!nodeName.equals(item.nodeName)) {
                return false;
            }
        } else if (!uri.equals(item.uri)) {
            return false;
        }
        if (!param.equalsIgnoreCase(item.param)) {
            return false;
        }
        if (!otherInfo.equalsIgnoreCase(item.otherInfo)) {
            return false;
        }
        if (evidence == null) {
            if (item.evidence != null) {
                return false;
            }
        } else if (!evidence.equals(item.evidence)) {
            return false;
        }
        if (!inputVector.equals(item.inputVector)) {
            return false;
        }
        if (attack == null) {
            if (item.attack != null) {
                return false;
            }
        } else if (!attack.equals(item.attack)) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + risk;
        result = prime * result + confidence;
        result = prime * result + ((evidence == null) ? 0 : evidence.hashCode());
        result = prime * result + inputVector.hashCode();
        result = prime * result + name.hashCode();
        result = prime * result + otherInfo.hashCode();
        result = prime * result + param.hashCode();
        result = prime * result + pluginId;
        result = prime * result + alertRef.hashCode();
        result = prime * result + method.hashCode();
        if (nodeName != null) {
            result = prime * result + nodeName.hashCode();
        } else {
            result = prime * result + uri.hashCode();
        }
        result = prime * result + ((attack == null) ? 0 : attack.hashCode());
        return result;
    }

    public Alert newInstance() {
        Alert item = new Alert(this.pluginId);
        item.setAlertId(alertId);
        item.setHistoryId(historyId);
        item.setRiskConfidence(this.risk, this.confidence);
        item.setName(this.name);
        item.setDetail(
                this.description,
                this.uri,
                this.param,
                this.attack,
                this.otherInfo,
                this.solution,
                this.reference,
                this.historyRef);
        item.setEvidence(this.evidence);
        item.setInputVector(inputVector);
        item.setCweId(this.cweId);
        item.setWascId(this.wascId);
        item.setSource(this.source);
        item.setTags(this.tags);
        item.setNodeName(this.nodeName);
        return item;
    }

    public String toPluginXML(String urls) {
        StringBuilder sb = new StringBuilder(150); 
        sb.append("<alertitem>\r\n");
        sb.append("  <pluginid>").append(pluginId).append("</pluginid>\r\n");
        sb.append("  <alertRef>").append(alertRef).append("</alertRef>\r\n");
        sb.append("  <alert>")
                .append(replaceEntity(name))
                .append("</alert>\r\n"); 

        sb.append("  <name>").append(replaceEntity(name)).append("</name>\r\n");
        sb.append("  <riskcode>").append(risk).append("</riskcode>\r\n");
        sb.append("  <confidence>").append(confidence).append("</confidence>\r\n");
        sb.append("  <riskdesc>")
                .append(replaceEntity(MSG_RISK[risk] + " (" + MSG_CONFIDENCE[confidence] + ")"))
                .append("</riskdesc>\r\n");
        sb.append("  <desc>").append(replaceEntity(paragraph(description))).append("</desc>\r\n");

        sb.append(urls);

        sb.append("  <solution>")
                .append(replaceEntity(paragraph(solution)))
                .append("</solution>\r\n");

        if (otherInfo != null && otherInfo.length() > 0) {
            sb.append("  <otherinfo>")
                    .append(replaceEntity(paragraph(otherInfo)))
                    .append("</otherinfo>\r\n");
        }
        sb.append("  <reference>")
                .append(replaceEntity(paragraph(reference)))
                .append("</reference>\r\n");
        if (cweId > 0) {
            sb.append("  <cweid>").append(cweId).append("</cweid>\r\n");
        }
        if (wascId > 0) {
            sb.append("  <wascid>").append(wascId).append("</wascid>\r\n");
        }
        sb.append("  <sourceid>").append(source.getId()).append("</sourceid>\r\n");

        sb.append("</alertitem>\r\n");
        return sb.toString();
    }

    public String replaceEntity(String text) {
        String result = null;
        if (text != null) {
            result = entityEncode(text);
        }
        return result;
    }

    private static String entityEncode(String text) {
        String result = text;

        if (result == null) {
            return result;
        }

        return StringEscapeUtils.escapeXml10(XMLStringUtil.escapeControlChrs(result));
    }

    public String paragraph(String text) {
        return "<p>" + text.replaceAll("\\r\\n", "</p><p>").replaceAll("\\n", "</p><p>") + "</p>";
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPluginId() {
        return pluginId;
    }

    public HttpMessage getMessage() {
        if (this.message != null) {
            return this.message;
        }
        if (this.historyRef != null) {
            try {
                return this.historyRef.getHttpMessage();
            } catch (HttpMalformedHeaderException | DatabaseException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return null;
    }

    public String getOtherInfo() {
        return otherInfo;
    }

    public String getParam() {
        return param;
    }

    public String getReference() {
        return reference;
    }

    public int getConfidence() {
        return confidence;
    }

    public int getRisk() {
        return risk;
    }

    public ImageIcon getIcon() {
        if (confidence == Alert.CONFIDENCE_FALSE_POSITIVE) {

            return DisplayUtils.getScaledIcon(Constant.OK_FLAG_IMAGE_URL);
        }

        switch (risk) {
            case Alert.RISK_INFO:
                return DisplayUtils.getScaledIcon(Constant.INFO_FLAG_IMAGE_URL);
            case Alert.RISK_LOW:
                return DisplayUtils.getScaledIcon(Constant.LOW_FLAG_IMAGE_URL);
            case Alert.RISK_MEDIUM:
                return DisplayUtils.getScaledIcon(Constant.MED_FLAG_IMAGE_URL);
            case Alert.RISK_HIGH:
                return DisplayUtils.getScaledIcon(Constant.HIGH_FLAG_IMAGE_URL);
        }
        return null;
    }

    @Deprecated
    public URL getIconUrl() {
        if (confidence == Alert.CONFIDENCE_FALSE_POSITIVE) {

            return Constant.OK_FLAG_IMAGE_URL;
        }

        switch (risk) {
            case Alert.RISK_INFO:
                return Constant.INFO_FLAG_IMAGE_URL;
            case Alert.RISK_LOW:
                return Constant.LOW_FLAG_IMAGE_URL;
            case Alert.RISK_MEDIUM:
                return Constant.MED_FLAG_IMAGE_URL;
            case Alert.RISK_HIGH:
                return Constant.HIGH_FLAG_IMAGE_URL;
        }
        return null;
    }

    public String getSolution() {
        return solution;
    }

    public String getUri() {
        return uri;
    }

    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    public String getUrlParamXML() {
        StringBuilder sb = new StringBuilder(200); 
        sb.append("  <uri>").append(replaceEntity(uri)).append("</uri>\r\n");
        sb.append("  <method>").append(replaceEntity(method)).append("</method>\r\n");
        if (param != null && param.length() > 0) {
            sb.append("  <param>").append(replaceEntity(param)).append("</param>\r\n");
        }
        if (attack != null && attack.length() > 0) {
            sb.append("  <attack>").append(replaceEntity(attack)).append("</attack>\r\n");
        }
        if (evidence != null && evidence.length() > 0) {
            sb.append("  <evidence>").append(replaceEntity(evidence)).append("</evidence>\r\n");
        }
        return sb.toString();
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getHistoryId() {
        return historyId;
    }

    public int getSourceHistoryId() {
        return sourceHistoryId;
    }

    public void setSourceHistoryId(int sourceHistoryId) {
        this.sourceHistoryId = sourceHistoryId;
    }

    public HistoryReference getHistoryRef() {
        return this.historyRef;
    }

    public void setHistoryRef(HistoryReference historyRef) {
        this.historyRef = historyRef;
        if (historyRef != null) {
            this.message = null;
            this.method = historyRef.getMethod();
            this.msgUri = historyRef.getURI();
            this.postData = historyRef.getRequestBody();
            this.sourceHistoryId = historyRef.getHistoryId();
        }
    }

    public String getAttack() {
        return attack;
    }

    public void setAttack(String attack) {
        this.attack = (attack == null) ? "" : attack;
    }

    public String getMethod() {
        return method;
    }

    public String getPostData() {
        return postData;
    }

    public URI getMsgUri() {
        return msgUri;
    }

    public String getEvidence() {
        return evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = (evidence == null) ? "" : evidence;
    }

    public String getInputVector() {
        return inputVector;
    }

    public void setInputVector(String inputVector) {
        this.inputVector = inputVector == null ? "" : inputVector;
    }

    public int getCweId() {
        return cweId;
    }

    public void setCweId(int cweId) {
        this.cweId = cweId;
    }

    public int getWascId() {
        return wascId;
    }

    public void setWascId(int wascId) {
        this.wascId = wascId;
    }

    public Map<String, String> getTags() {
        return tags;
    }

    public void setTags(Map<String, String> tags) {
        if (tags != null) {
            this.tags = tags;
        }
    }

    public Source getSource() {
        return source;
    }

    public void setSource(Source source) {
        if (source == null) {
            throw new IllegalArgumentException("Parameter source must not be null.");
        }
        this.source = source;
    }

    public String getAlertRef() {
        return alertRef;
    }

    public void setAlertRef(String alertRef) {
        if (alertRef == null) {
            throw new IllegalArgumentException("Alert reference must not be null");
        }
        if (alertRef.length() > 0) {
            if (alertRef.length() >= 256) {
                throw new IllegalArgumentException("Alert reference too big: " + alertRef.length());
            }
            if (!alertRef.startsWith(Integer.toString(this.pluginId))) {
                throw new IllegalArgumentException(
                        "Alert reference "
                                + alertRef
                                + " must start with the plugin id "
                                + this.pluginId);
            }
        }
        this.alertRef = alertRef;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public boolean isSystemic() {
        if (systemic == null) {
            systemic = this.getTags().containsKey(SYSTEMIC_KEY);
        }
        return systemic;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private int alertId = -1;
        private int pluginId;
        private String name;
        private int risk = RISK_INFO;
        private int confidence = CONFIDENCE_MEDIUM;
        private String description;
        private String uri;
        private String param;
        private String attack;
        private String otherInfo;
        private String solution;
        private String reference;
        private String evidence;
        private String inputVector;
        private int cweId = -1;
        private int wascId = -1;
        private HttpMessage message;
        private int sourceHistoryId;
        private HistoryReference historyRef;
        private Source source = Source.UNKNOWN;
        private String alertRef;
        private Map<String, String> tags;

        protected Builder() {}

        public Builder setAlertId(int alertId) {
            this.alertId = alertId;
            return this;
        }

        public Builder setPluginId(int pluginId) {
            this.pluginId = pluginId;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setRisk(int risk) {
            this.risk = risk;
            return this;
        }

        public Builder setConfidence(int confidence) {
            this.confidence = confidence;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder setUri(String uri) {
            this.uri = uri;
            return this;
        }

        public Builder setParam(String param) {
            this.param = param;
            return this;
        }

        public Builder setAttack(String attack) {
            this.attack = attack;
            return this;
        }

        public Builder setOtherInfo(String otherInfo) {
            this.otherInfo = otherInfo;
            return this;
        }

        public Builder setSolution(String solution) {
            this.solution = solution;
            return this;
        }

        public Builder setReference(String reference) {
            this.reference = reference;
            return this;
        }

        public Builder setEvidence(String evidence) {
            this.evidence = evidence;
            return this;
        }

        public Builder setInputVector(String inputVector) {
            this.inputVector = inputVector;
            return this;
        }

        public Builder setCweId(int cweId) {
            this.cweId = cweId;
            return this;
        }

        public Builder setWascId(int wascId) {
            this.wascId = wascId;
            return this;
        }

        public Builder setMessage(HttpMessage message) {
            this.message = message;
            return this;
        }

        public Builder setSourceHistoryId(int sourceHistoryId) {
            this.sourceHistoryId = sourceHistoryId;
            return this;
        }

        public Builder setHistoryRef(HistoryReference historyRef) {
            this.historyRef = historyRef;
            return this;
        }

        public Builder setSource(Source source) {
            this.source = source;
            return this;
        }

        public Builder setAlertRef(String alertRef) {
            this.alertRef = alertRef;
            return this;
        }

        public Builder setTags(Map<String, String> tags) {
            this.tags = tags;
            return this;
        }

        public Builder addTag(String tag) {
            addTag(tag, "");
            return this;
        }

        public Builder addTag(String tag, String value) {
            if (this.tags == null) {
                this.tags = new HashMap<>();
            }
            this.tags.put(tag, value);
            return this;
        }

        public Builder removeTag(String tag) {
            if (this.tags == null) {
                return this;
            }
            this.tags.remove(tag);
            return this;
        }

        public Builder removeTag(String tag, String value) {
            if (this.tags == null) {
                return this;
            }
            this.tags.remove(tag, value);
            return this;
        }

        public final Alert build() {
            String alertUri = uri;
            if (alertUri == null || alertUri.isEmpty()) {
                if (historyRef != null) {
                    alertUri = historyRef.getURI().toString();
                } else if (message != null) {
                    alertUri = message.getRequestHeader().getURI().toString();
                }
            }

            Alert alert = new Alert(pluginId);
            alert.setAlertId(alertId);
            alert.setName(name);
            alert.setRisk(risk);
            alert.setConfidence(confidence);
            alert.setDescription(description);
            alert.setUri(alertUri);
            alert.setParam(param);
            alert.setAttack(attack);
            alert.setOtherInfo(otherInfo);
            alert.setSolution(solution);
            alert.setReference(reference);
            alert.setEvidence(evidence);
            alert.setInputVector(inputVector);
            alert.setCweId(cweId);
            alert.setWascId(wascId);
            alert.setMessage(message);
            alert.setSourceHistoryId(sourceHistoryId);
            alert.setHistoryRef(historyRef);
            alert.setSource(source);
            if (alertRef != null) {
                alert.setAlertRef(alertRef);
            }
            alert.setTags(withCweTag(tags, cweId));

            return alert;
        }

        private static String createCweUrl(int cweId) {
            if (cweId <= 0) {
                return "";
            }
            return CWE_URL_BASE + cweId + ".html";
        }

        private static Map<String, String> withCweTag(Map<String, String> existingTags, int cweId) {
            String cweUrl = createCweUrl(cweId);
            if (cweUrl.isEmpty()) {
                return existingTags == null ? null : new HashMap<>(existingTags);
            }
            Map<String, String> newTags =
                    existingTags == null ? new HashMap<>() : new HashMap<>(existingTags);
            newTags.put(CWE_KEY + cweId, cweUrl);
            return newTags;
        }
    }

    public static boolean isValidRisk(int risk) {
        return risk >= RISK_INFO && risk <= RISK_HIGH;
    }

    public static boolean isValidConfidence(int confidence) {
        return confidence >= CONFIDENCE_FALSE_POSITIVE && confidence <= CONFIDENCE_USER_CONFIRMED;
    }
}
