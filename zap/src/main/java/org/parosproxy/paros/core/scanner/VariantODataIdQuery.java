package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpMessage;

public class VariantODataIdQuery implements Variant {

    private static final Logger LOGGER = LogManager.getLogger(VariantODataIdQuery.class);

    public static final String RESOURCE_ID_PREFIX = "__ID__";

    private ResourceParameter resourceParameter = null;

    private static final Pattern patternResourceIdentifierUnquoted =
            Pattern.compile("/(\\w*)\\(([\\w']*)\\)");

    private static final Pattern patternResourceMultipleIdentifier =
            Pattern.compile("/\\w*\\((.*)\\)");

    private static final Pattern patternResourceMultipleIdentifierDetail =
            Pattern.compile("(\\w*)=([\\w']*)");

    private String beforeMultipleIDs = null;
    private String afterMultipleIDs = null;

    private List<NameValuePair> listParams = null;

    private static final String SHORT_NAME = "odataid";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public void setMessage(HttpMessage msg) {
        URI uri = msg.getRequestHeader().getURI();
        parse(uri);
    }

    private void parse(URI uri) {
        try {
            resourceParameter = null;

            beforeMultipleIDs = null;
            afterMultipleIDs = null;
            listParams = null;

            String path = uri.getPath();

            if (path != null) {

                String resourceName = "";
                String resourceID;

                Matcher matcher = patternResourceIdentifierUnquoted.matcher(path);
                if (matcher.find()) {
                    resourceName = matcher.group(1);
                    resourceID = matcher.group(2);

                    String subString = resourceName + "(" + resourceID + ")";
                    int begin = path.indexOf(subString);
                    int end = begin + subString.length();

                    String beforeSubstring = path.substring(0, begin);
                    String afterSubstring = path.substring(end);

                    resourceParameter =
                            new ResourceParameter(
                                    resourceName, resourceID, beforeSubstring, afterSubstring);

                } else {

                    matcher = patternResourceMultipleIdentifier.matcher(path);
                    if (matcher.find()) {

                        String multipleIdentifierSection = matcher.group(1);

                        int begin = path.indexOf(multipleIdentifierSection);
                        int end = begin + multipleIdentifierSection.length();

                        beforeMultipleIDs = path.substring(0, begin);
                        afterMultipleIDs = path.substring(end);

                        listParams = new ArrayList<>();

                        matcher =
                                patternResourceMultipleIdentifierDetail.matcher(
                                        multipleIdentifierSection);
                        int i = 1;
                        while (matcher.find()) {

                            String paramName = matcher.group(1);
                            String value = matcher.group(2);

                            NameValuePair vp =
                                    new NameValuePair(
                                            NameValuePair.TYPE_QUERY_STRING, paramName, value, i++);
                            listParams.add(vp);
                        }
                    }
                }
            }

        } catch (URIException e) {
            LOGGER.error("{} {}", e.getMessage(), uri, e);
        }
    }

    @Override
    public Vector<NameValuePair> getParamList() {
        Vector<NameValuePair> params = new Vector<>();

        if (resourceParameter != null) {
            params.add(
                    new NameValuePair(
                            NameValuePair.TYPE_QUERY_STRING,
                            resourceParameter.getParameterName(),
                            resourceParameter.getValue(),
                            1));
        }

        if (listParams != null) {
            params.addAll(listParams);
        }

        return params;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {

        if (resourceParameter != null && resourceParameter.getParameterName().equals(param)) {

            String query = value;
            String modifiedPath = resourceParameter.getModifiedPath(value);

            try {
                msg.getRequestHeader().getURI().setPath(modifiedPath);

            } catch (URIException e) {
                throw new RuntimeException("Error with uri " + modifiedPath, e);

            } catch (NullPointerException e) {
                throw new RuntimeException("Error with uri " + modifiedPath, e);
            }

            return query;

        } else if (listParams != null) {

            StringBuilder sb = new StringBuilder();
            StringBuilder sbQuery = new StringBuilder();

            sb.append(beforeMultipleIDs);

            boolean firstPass = true;
            for (NameValuePair nv : listParams) {
                if (firstPass) {
                    firstPass = false;

                } else {
                    sbQuery.append(",");
                }

                sbQuery.append(nv.getName()).append("=");

                if (nv.getName().equals(param)) {
                    sbQuery.append(value);

                } else {
                    sbQuery.append(nv.getValue());
                }
            }

            sb.append(sbQuery);
            sb.append(afterMultipleIDs);

            String path = sb.toString();
            String query = sbQuery.toString();

            try {
                msg.getRequestHeader().getURI().setPath(path);

            } catch (URIException | NullPointerException e) {
                throw new RuntimeException("Error with uri " + path, e);
            }

            return query;
        }

        return "";
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {

        return setParameter(msg, originalPair, param, value);
    }

    static class ResourceParameter {

        private String parameterName;
        private String resourceName;
        private String originalValue;
        private String pathBeforeParameter;
        private String pathAfterParameter;

        public ResourceParameter(
                String resourceName,
                String originalValue,
                String pathBeforeParameter,
                String pathAfterParameter) {
            super();

            this.resourceName = resourceName;
            this.parameterName = RESOURCE_ID_PREFIX + resourceName;
            this.originalValue = originalValue;
            this.pathBeforeParameter = pathBeforeParameter;
            this.pathAfterParameter = pathAfterParameter;
        }

        public String getValue() {
            return this.originalValue;
        }

        public String getParameterName() {
            return this.parameterName;
        }

        public String getModifiedPath(String newIdValue) {
            StringBuilder builder = new StringBuilder();
            builder.append(this.pathBeforeParameter)
                    .append(this.resourceName)
                    .append("(")
                    .append(newIdValue)
                    .append(")")
                    .append(this.pathAfterParameter);

            return builder.toString();
        }
    }
}
