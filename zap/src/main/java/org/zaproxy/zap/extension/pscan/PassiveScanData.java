package org.zaproxy.zap.extension.pscan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpStatusCode;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.extension.custompages.ExtensionCustomPages;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.users.User;

public class PassiveScanData {

    private static final Logger LOGGER = LogManager.getLogger(PassiveScanData.class);

    private static ExtensionUserManagement extUserMgmt = null;

    private final HttpMessage message;
    private final Context context;
    private final TechSet techSet;

    private List<User> userList = null;
    private Map<CustomPage.Type, Boolean> customPageMap;

    public PassiveScanData(HttpMessage msg) {
        this.message = msg;
        this.context = getContext(message);

        if (getContext() == null) {
            this.userList = Collections.emptyList();
            this.techSet = TechSet.getAllTech();
        } else {
            this.techSet = getContext().getTechSet();
        }
    }

    public HttpMessage getMessage() {
        return message;
    }

    private static Context getContext(HttpMessage message) {
        List<Context> contextList =
                Model.getSingleton()
                        .getSession()
                        .getContextsForUrl(message.getRequestHeader().getURI().toString());
        if (contextList.isEmpty()) {
            LOGGER.debug("No Context found for: {}", message.getRequestHeader().getURI());
            return null;
        }
        return contextList.get(0);
    }

    public List<User> getUsers() {
        if (userList != null) {
            return userList;
        }
        if (getExtensionUserManagement() == null) {
            userList = Collections.emptyList();
            return userList;
        }
        userList =
                Collections.unmodifiableList(
                        new ArrayList<>(
                                getExtensionUserManagement()
                                        .getContextUserAuthManager(getContext().getId())
                                        .getUsers()));
        return userList;
    }

    private static ExtensionUserManagement getExtensionUserManagement() {
        return extUserMgmt != null
                ? extUserMgmt
                : Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionUserManagement.class);
    }

    static void setExtUserMgmt(ExtensionUserManagement extUserMgmt) {
        PassiveScanData.extUserMgmt = extUserMgmt;
    }

    public boolean hasContext() {
        return context != null;
    }

    public Context getContext() {
        return context;
    }

    public TechSet getTechSet() {
        return techSet;
    }

    private boolean isCustomPage(HttpMessage msg, CustomPage.Type cpType) {
        if (context == null) {
            return false;
        }
        if (customPageMap == null) {
            customPageMap = new HashMap<>();
        }
        return customPageMap.computeIfAbsent(
                cpType, type -> context.isCustomPageWithFallback(msg, type));
    }

    public boolean isPage200(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.OK_200)) {
            return true;
        }
        return msg.getResponseHeader().getStatusCode() == HttpStatusCode.OK;
    }

    public boolean isPage500(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return true;
        }
        return msg.getResponseHeader().getStatusCode() == HttpStatusCode.INTERNAL_SERVER_ERROR;
    }

    public boolean isPage404(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)
                || isCustomPage(msg, CustomPage.Type.ERROR_500)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
            return true;
        }
        return msg.getResponseHeader().getStatusCode() == HttpStatusCode.NOT_FOUND;
    }

    public boolean isPageOther(HttpMessage msg) {
        return isCustomPage(msg, CustomPage.Type.OTHER);
    }

    public boolean isPageAuthIssue(HttpMessage msg) {
        if (isCustomPage(msg, CustomPage.Type.OK_200)) {
            return false;
        }
        if (isCustomPage(msg, CustomPage.Type.AUTH_4XX)) {
            return true;
        }
        return ExtensionCustomPages.AUTH_HTTP_STATUS_CODES.contains(
                msg.getResponseHeader().getStatusCode());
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
        if (isCustomPage(msg, CustomPage.Type.NOTFOUND_404)) {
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
}
