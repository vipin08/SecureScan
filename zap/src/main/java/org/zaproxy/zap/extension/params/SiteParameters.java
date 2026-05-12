package org.zaproxy.zap.extension.params;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.parosproxy.paros.db.RecordParam;
import org.parosproxy.paros.network.HtmlParameter;
import org.parosproxy.paros.network.HtmlParameter.Type;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httpsessions.ExtensionHttpSessions;
import org.zaproxy.zap.utils.ThreadUtils;

public class SiteParameters {
    private ExtensionParams extension;
    private String site;
    private ParamsTableModel model = new ParamsTableModel();
    private Map<String, HtmlParameterStats> cookieParams = new HashMap<>();
    private Map<String, HtmlParameterStats> urlParams = new HashMap<>();
    private Map<String, HtmlParameterStats> formParams = new HashMap<>();
    private Map<String, HtmlParameterStats> headerParams = new HashMap<>();
    private Map<String, HtmlParameterStats> multipartParams = new HashMap<>();

    public SiteParameters(ExtensionParams extension, String site) {
        this.extension = extension;
        this.site = site;
    }

    public String getSite() {
        return site;
    }

    public void setSite(String site) {
        this.site = site;
    }

    public boolean hasParams() {
        return !cookieParams.isEmpty()
                || !urlParams.isEmpty()
                || !formParams.isEmpty()
                || !headerParams.isEmpty()
                || !multipartParams.isEmpty();
    }

    public HtmlParameterStats getParam(HtmlParameter.Type type, String name) {
        switch (type) {
            case cookie:
                return cookieParams.get(name);
            case url:
                return urlParams.get(name);
            case form:
                return formParams.get(name);
            case header:
                return headerParams.get(name);
            case multipart:
                return multipartParams.get(name);
        }
        return null;
    }

    public List<HtmlParameterStats> getParams(HtmlParameter.Type type) {
        List<HtmlParameterStats> params = new ArrayList<>();
        switch (type) {
            case cookie:
                params.addAll(this.cookieParams.values());
                break;
            case url:
                params.addAll(this.urlParams.values());
                break;
            case form:
                params.addAll(this.formParams.values());
                break;
            case header:
                params.addAll(this.headerParams.values());
                break;
            case multipart:
                params.addAll(this.multipartParams.values());
                break;
        }
        return params;
    }

    public List<HtmlParameterStats> getParams() {
        List<HtmlParameterStats> params = new ArrayList<>();
        params.addAll(this.cookieParams.values());
        params.addAll(this.urlParams.values());
        params.addAll(this.formParams.values());
        params.addAll(this.headerParams.values());
        params.addAll(this.multipartParams.values());
        return params;
    }

    public synchronized HtmlParameterStats addParam(
            String site, HtmlParameter param, HttpMessage msg) {
        Map<String, HtmlParameterStats> params = null;
        HtmlParameterStats p;

        switch (param.getType()) {
            case cookie:
                params = cookieParams;
                break;
            case url:
                params = urlParams;
                break;
            case form:
                params = formParams;
                break;
            case header:
                params = headerParams;
                break;
            case multipart:
                params = multipartParams;
                break;
        }

        if (params != null && params.containsKey(param.getName())) {
            p = params.get(param.getName());
            p.incTimesUsed();
            p.addValue(param.getValue());
        } else {

            p =
                    new HtmlParameterStats(
                            site,
                            param.getName(),
                            param.getType(),
                            param.getValue(),
                            param.getFlags());

            ExtensionHttpSessions extSession = extension.getExtensionHttpSessions();
            if (extSession != null) {
                if (param.getType().equals(Type.cookie)
                        && extSession.isSessionToken(site, param.getName())) {

                    p.addFlag(HtmlParameter.Flags.session.name());
                }
            }

            if (params == null) {
                params = new HashMap<>();
            }
            params.put(param.getName(), p);
            ThreadUtils.invokeLater(() -> model.addHtmlParameterStats(p));
        }
        return p;
    }

    public ParamsTableModel getModel() {
        return model;
    }

    private Set<String> stringToSet(String str) {
        Set<String> set = new HashSet<>();

        String[] array = str.split(",");
        for (String s : array) {
            set.add(s);
        }
        return set;
    }

    public synchronized void addParam(String site2, RecordParam param) {
        Map<String, HtmlParameterStats> params = null;

        HtmlParameter.Type type = HtmlParameter.Type.valueOf(param.getType());
        switch (type) {
            case cookie:
                params = cookieParams;
                break;
            case url:
                params = urlParams;
                break;
            case form:
                params = formParams;
                break;
            case header:
                params = headerParams;
                break;
            case multipart:
                params = multipartParams;
                break;
        }

        HtmlParameterStats p =
                new HtmlParameterStats(
                        param.getParamId(),
                        site,
                        param.getName(),
                        param.getType(),
                        param.getUsed(),
                        stringToSet(param.getValues()),
                        stringToSet(param.getFlags()));
        if (params != null) {
            params.put(param.getName(), p);
            ThreadUtils.invokeLater(() -> model.addHtmlParameterStats(p));
        }
    }
}
