package org.zaproxy.zap.utils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.HierarchicalConfiguration;

public class ContentMatcher {

    private static final String TAG_PATTERN = "Pattern";
    private static final String ATTRIBUTE_TYPE = "[@type]";
    private static final String TAG_PATTERN_TYPE_REGEX = "regex";

    private List<BoyerMooreMatcher> strings;
    private List<Pattern> patterns;

    public static ContentMatcher getInstance(String xmlFileName) {
        ContentMatcher cm = new ContentMatcher();

        try {
            cm.loadXMLPatternDefinitions(cm.getClass().getResourceAsStream(xmlFileName));

        } catch (ConfigurationException ex) {
            throw new IllegalArgumentException(
                    "Failed to initialize the ContentMatcher object using: " + xmlFileName, ex);
        }

        return cm;
    }

    public static ContentMatcher getInstance(InputStream xmlInputStream) {
        ContentMatcher cm = new ContentMatcher();

        try {
            cm.loadXMLPatternDefinitions(xmlInputStream);

        } catch (ConfigurationException ex) {
            throw new IllegalArgumentException(
                    "Failed to initialize the ContentMatcher object using that stream", ex);
        }

        return cm;
    }

    protected void loadXMLPatternDefinitions(InputStream xmlInputStream)
            throws ConfigurationException {
        strings = new ArrayList<>();
        patterns = new ArrayList<>();

        ZapXmlConfiguration configuration = new ZapXmlConfiguration(xmlInputStream);
        for (HierarchicalConfiguration entry : configuration.configurationsAt(TAG_PATTERN)) {
            String value = entry.getString("", "");
            if (!value.isEmpty()) {
                if (TAG_PATTERN_TYPE_REGEX.equalsIgnoreCase(entry.getString(ATTRIBUTE_TYPE))) {
                    patterns.add(Pattern.compile(value));
                } else {
                    strings.add(new BoyerMooreMatcher(value));
                }
            }
        }
    }

    public String findInContent(String content) {

        for (BoyerMooreMatcher matcher : strings) {
            if (matcher.findInContent(content) >= 0) return matcher.getPattern();
        }

        Matcher matcher;
        for (Pattern pattern : patterns) {
            matcher = pattern.matcher(content);
            if (matcher.find()) {
                return matcher.group();
            }
        }

        return null;
    }

    public List<String> findAllInContent(String content) {

        List<String> results = new LinkedList<>();

        for (BoyerMooreMatcher matcher : strings) {
            if (matcher.findInContent(content) >= 0) results.add(matcher.getPattern());
        }

        Matcher matcher;
        for (Pattern pattern : patterns) {
            matcher = pattern.matcher(content);
            if (matcher.find()) {
                results.add(content);
            }
        }

        return results;
    }

    List<Pattern> getPatterns() {
        return patterns;
    }

    List<BoyerMooreMatcher> getStrings() {
        return strings;
    }
}
