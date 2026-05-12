package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.core.scanner.InputVector;
import org.zaproxy.zap.core.scanner.InputVectorBuilder;
import org.zaproxy.zap.extension.anticsrf.ExtensionAntiCSRF;
import org.zaproxy.zap.extension.ascan.VariantFactory;

public abstract class AbstractAppParamPlugin extends AbstractAppPlugin {

    private List<Variant> listVariant;
    private NameValuePair originalPair = null;
    private Variant variant = null;

    private ExtensionAntiCSRF extensionAntiCsrf;

    VariantFactory getVariantFactory() {
        return Model.getSingleton().getVariantFactory();
    }

    @Override
    public void scan() {
        listVariant =
                getVariantFactory()
                        .createVariants(this.getParent().getScannerParam(), this.getBaseMsg());

        if (listVariant.isEmpty()) {
            getParent()
                    .pluginSkipped(
                            this,
                            Constant.messages.getString(
                                    "ascan.progress.label.skipped.reason.noinputvectors"));
            return;
        }

        for (int i = 0; i < listVariant.size() && !isStop(); i++) {

            HttpMessage msg = getNewMsg();

            variant = listVariant.get(i);
            try {
                variant.setMessage(msg);
                this.scan(this.variant.getParamList());
            } catch (Exception e) {
                getLogger()
                        .error(
                                "Error occurred while scanning with variant {}",
                                variant.getClass().getCanonicalName(),
                                e);
            }

            while (getParent().isPaused() && !isStop()) {
                Util.sleep(500);
            }
        }
    }

    protected void scan(List<NameValuePair> nameValuePairs) {
        for (int i = 0; i < nameValuePairs.size() && !isStop(); i++) {

            originalPair = nameValuePairs.get(i);

            if (!isToExclude(originalPair)) {

                HttpMessage msg = getNewMsg();

                try {
                    scan(msg, originalPair);
                } catch (Exception e) {
                    getLogger().error("Error occurred while scanning a message:", e);
                }
            }
        }
    }

    @Override
    protected void decodeResponseBody(HttpMessage message) {
        if (variant == null) {
            return;
        }

        variant.decodeResponseBody(message);
    }

    private boolean isToExclude(NameValuePair param) {
        if (param.getType() == NameValuePair.TYPE_POST_DATA
                && getParent().getScannerParam().isExcludeAntiCsrfTokens()) {
            if (extensionAntiCsrf == null) {
                extensionAntiCsrf =
                        Control.getSingleton()
                                .getExtensionLoader()
                                .getExtension(ExtensionAntiCSRF.class);
            }
            if (extensionAntiCsrf != null && extensionAntiCsrf.isAntiCsrfToken(param.getName())) {
                return true;
            }
        }

        List<ScannerParamFilter> excludedParameters = getParameterExclusionFilters(param);

        HttpMessage msg = getBaseMsg();

        for (ScannerParamFilter filter : excludedParameters) {
            if (filter.isToExclude(msg, param)) {
                return true;
            }
        }

        return false;
    }

    private List<ScannerParamFilter> getParameterExclusionFilters(NameValuePair parameter) {
        List<ScannerParamFilter> globalExclusionFilters =
                this.getParent()
                        .getScannerParam()
                        .getExcludedParamList(NameValuePair.TYPE_UNDEFINED);
        List<ScannerParamFilter> exclusionFilters =
                getParent().getScannerParam().getExcludedParamList(parameter.getType());

        if (globalExclusionFilters == null) {
            if (exclusionFilters != null) {
                return exclusionFilters;
            }
            return Collections.emptyList();
        } else if (exclusionFilters == null) {
            return globalExclusionFilters;
        }

        List<ScannerParamFilter> allFilters =
                new ArrayList<>(globalExclusionFilters.size() + exclusionFilters.size());
        allFilters.addAll(globalExclusionFilters);
        allFilters.addAll(exclusionFilters);
        return allFilters;
    }

    public void scan(HttpMessage msg, String param, String value) {}

    public void scan(HttpMessage msg, NameValuePair originalParam) {
        scan(msg, originalParam.getName(), originalParam.getValue());
    }

    protected String setParameter(HttpMessage message, String param, String value) {
        return variant.setParameter(message, originalPair, param, value);
    }

    protected String setEscapedParameter(HttpMessage message, String param, String value) {
        return variant.setEscapedParameter(message, originalPair, param, value);
    }

    protected InputVectorBuilder getBuilder() {
        return new InputVectorBuilder();
    }

    protected void setParameters(HttpMessage message, List<InputVector> inputVectors) {
        variant.setParameters(message, inputVectors);
    }

    @Override
    protected AlertBuilder newAlert() {
        AlertBuilder builder = super.newAlert();
        if (variant != null) {
            builder.setInputVector(variant.getShortName());
        }
        if (originalPair != null) {
            builder.setParam(originalPair.getName());
        }
        return builder;
    }
}
