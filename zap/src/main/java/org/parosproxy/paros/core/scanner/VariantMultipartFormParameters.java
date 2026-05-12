package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.core.scanner.InputVector;

public class VariantMultipartFormParameters implements Variant {

    private static final Logger LOGGER = LogManager.getLogger(VariantMultipartFormParameters.class);
    private static final String DOUBLE_HYPHEN = "--";
    private static final Pattern FIELD_NAME_PATTERN =
            Pattern.compile(
                    "\\s*content-disposition\\s*:.*\\s+name\\s*\\=?\\s*\\\"?(?<name>.[^;\\\"\\n]*)\\\"?\\;?.*",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern FIELD_VALUE_PATTERN = Pattern.compile("[\\r\\n]{2}(?<value>.*)");
    private static final Pattern FILENAME_PART_PATTERN =
            Pattern.compile(
                    "\\s*content-disposition\\s*:.*filename\\s*\\=?\\s*\\\"?(?<filename>.[^;\"\\n]*)\\\"?\\;?.*",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern CONTENTTYPE_PART_PATTERN =
            Pattern.compile(
                    "\\s*content-disposition.*content-type\\s*:\\s*\\s*\\\"?(?<contenttype>.[^;\"\\r\\n]*)\\\"?\\;?.*",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private List<NameValuePair> params = Collections.emptyList();
    private List<MultipartFormParameter> multiPartParams = new ArrayList<>();

    private static final String SHORT_NAME = "multipart";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public void setMessage(HttpMessage msg) {
        if (msg == null) {
            throw new IllegalArgumentException("Parameter message must not be null.");
        }

        String contentType = msg.getRequestHeader().getNormalisedContentTypeValue();
        if (contentType == null || !contentType.startsWith("multipart/form-data")) {
            return;
        }

        try {
            parseImpl(msg, msg.getRequestHeader().getHeader(HttpHeader.CONTENT_TYPE));
        } catch (Exception e) {
            LOGGER.error("An error occurred while parsing multipart content:", e);
        }
    }

    private void parseImpl(HttpMessage msg, String contentType) {
        ArrayList<NameValuePair> extractedParameters = new ArrayList<>();
        int position = 0;
        int offset = 0;
        String bareBoundary = getBoundary(contentType, msg);
        if (bareBoundary == null) {
            return;
        }
        String boundaryCrlf = bareBoundary + HttpHeader.CRLF;
        for (String part : msg.getRequestBody().toString().split(Pattern.quote(boundaryCrlf))) {
            if (!StringUtils.isBlank(part)) {
                int partOffset = part.indexOf(HttpHeader.CRLF + HttpHeader.CRLF);
                if (partOffset < 0) {

                    continue;
                }
                String partHeaderLine = part.substring(0, partOffset);
                boolean isFileParam = partHeaderLine.contains("filename=");
                part = boundaryCrlf + part;
                Matcher nameMatcher = FIELD_NAME_PATTERN.matcher(partHeaderLine);
                Matcher valueMatcher = FIELD_VALUE_PATTERN.matcher(part);
                nameMatcher.find();
                valueMatcher.find();
                if (StringUtils.isBlank(valueMatcher.group("value"))) {
                    valueMatcher.find();

                }

                String name = nameMatcher.group("name");

                String value =
                        part.replaceAll(
                                Pattern.quote(boundaryCrlf + partHeaderLine)
                                        + HttpHeader.CRLF
                                        + HttpHeader.CRLF,
                                "");
                value =
                        value.replaceAll(
                                HttpHeader.CRLF
                                        + "("
                                        + Pattern.quote(bareBoundary)
                                        + DOUBLE_HYPHEN
                                        + HttpHeader.CRLF
                                        + ")?$",
                                ""); 
                if (isFileParam) {
                    position += 2;
                    extractedParameters.add(
                            new NameValuePair(
                                    NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM,
                                    name,
                                    value,
                                    position));
                } else {
                    extractedParameters.add(
                            new NameValuePair(
                                    NameValuePair.TYPE_MULTIPART_DATA_PARAM,
                                    name,
                                    value,
                                    position));
                }
                int start =
                        offset
                                + part.indexOf(HttpHeader.CRLF + HttpHeader.CRLF)
                                + 4; 
                int end = start + value.length();
                LOGGER.debug(
                        "Name: {} O: {} S: {} E: {} Pos: {}", name, offset, start, end, position);
                multiPartParams.add(
                        new MultipartFormParameter(
                                name,
                                valueMatcher.group("value"),
                                start,
                                end,
                                position,
                                MultipartFormParameter.Type.GENERAL));
                LOGGER.debug("Name: {} value: {}", name, valueMatcher.group("value"));
                if (isFileParam) {
                    position -= 2;

                    Matcher fnValueMatcher = FILENAME_PART_PATTERN.matcher(part);
                    fnValueMatcher.find();
                    String fnValue = fnValueMatcher.group("filename");
                    extractedParameters.add(
                            extractedParameters.size() - 1,
                            new NameValuePair(
                                    NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME,
                                    name,
                                    fnValue,
                                    position));
                    int fnStart = offset + part.indexOf(fnValue);
                    int fnEnd = fnStart + fnValue.length();
                    LOGGER.debug(
                            "Name: {} O: {} S: {} E: {} Pos: {}",
                            name,
                            offset,
                            fnStart,
                            fnEnd,
                            position);
                    multiPartParams.add(
                            multiPartParams.size() - 1,
                            new MultipartFormParameter(
                                    name,
                                    fnValue,
                                    fnStart,
                                    fnEnd,
                                    position,
                                    MultipartFormParameter.Type.FILE_NAME));

                    Matcher ctValueMatcher = CONTENTTYPE_PART_PATTERN.matcher(part);
                    ctValueMatcher.find();
                    String ctValue = ctValueMatcher.group("contenttype");
                    extractedParameters.add(
                            extractedParameters.size() - 1,
                            new NameValuePair(
                                    NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE,
                                    name,
                                    ctValue,
                                    ++position));
                    int ctStart = offset + part.indexOf(ctValue);
                    int ctEnd = ctStart + ctValue.length();
                    LOGGER.debug(
                            "Name: {} O: {} S: {} E: {} Pos: {}",
                            name,
                            offset,
                            ctStart,
                            ctEnd,
                            position);
                    multiPartParams.add(
                            multiPartParams.size() - 1,
                            new MultipartFormParameter(
                                    name,
                                    ctValue,
                                    ctStart,
                                    ctEnd,
                                    position,
                                    MultipartFormParameter.Type.FILE_CONTENT_TYPE));
                }
            }
            position++;
            offset = offset + part.length();
        }
        params = Collections.unmodifiableList(extractedParameters);
    }

    @Override
    public List<NameValuePair> getParamList() {
        return params;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(
                msg,
                Collections.singletonList(originalPair.getPosition()),
                Collections.singletonList(value));
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(
                msg,
                Collections.singletonList(originalPair.getPosition()),
                Collections.singletonList(value));
    }

    @Override
    public void setParameters(HttpMessage msg, List<InputVector> inputVectors) {
        this.setParameter(
                msg,
                inputVectors.stream().map(InputVector::getPosition).collect(Collectors.toList()),
                inputVectors.stream().map(InputVector::getValue).collect(Collectors.toList()));
    }

    private String setParameter(
            HttpMessage msg, List<Integer> nameValuePairPositions, List<String> values) {
        StringBuilder newBodyBuilder = new StringBuilder(msg.getRequestBody().toString());
        int offset = 0;
        for (int index = 0; index < nameValuePairPositions.size(); index++) {
            int originalPosition = nameValuePairPositions.get(index);
            String value = values.get(index);
            int idx = originalPosition - 1;

            MultipartFormParameter mpPart = this.multiPartParams.get(idx);
            LOGGER.debug(
                    "i: {} pos: {} S: {} E: {} O: {}",
                    idx,
                    originalPosition,
                    mpPart.getStart(),
                    mpPart.getEnd(),
                    offset);
            newBodyBuilder.replace(mpPart.getStart() + offset, mpPart.getEnd() + offset, value);
            offset = offset + value.length() - mpPart.getEnd() + mpPart.getStart();
        }
        String newBody = newBodyBuilder.toString();
        msg.getRequestBody().setBody(newBody);
        return newBody;
    }

    private static String getBoundary(String contentTypeHeader, HttpMessage msg) {
        int index = contentTypeHeader.lastIndexOf("boundary=");
        if (index == -1) {
            return getBoundaryFromBody(msg);
        }
        String boundary = contentTypeHeader.substring(index + 9); 
        if (boundary.charAt(0) == '"') {
            index = boundary.lastIndexOf('"');
            boundary = boundary.substring(1, index);
        }

        boundary = DOUBLE_HYPHEN + boundary;

        return boundary;
    }

    private static String getBoundaryFromBody(HttpMessage msg) {
        String body = msg.getRequestBody().toString();
        if (body.startsWith(DOUBLE_HYPHEN) && hasAtleasetOneParam(body)) {
            return body.substring(0, body.indexOf(HttpHeader.CRLF));
        }
        return null;
    }

    private static boolean hasAtleasetOneParam(String body) {

        return body.contains(HttpHeader.CRLF) && StringUtils.countMatches(body, DOUBLE_HYPHEN) > 3;
    }
}
