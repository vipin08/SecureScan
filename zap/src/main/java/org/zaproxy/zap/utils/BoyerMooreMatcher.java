package org.zaproxy.zap.utils;

import java.util.HashMap;
import java.util.Map;

public class BoyerMooreMatcher {

    private Map<Character, Integer> occurrence;
    private String pattern;

    public BoyerMooreMatcher(String pattern) {

        this.pattern = pattern;
        this.occurrence = new HashMap<>();

        for (int i = 0; i < pattern.length(); i++) {
            occurrence.put(pattern.charAt(i), i);
        }
    }

    public int findInContent(String content) {
        int n = content.length();
        int m = pattern.length();
        int skip;
        char val;

        for (int i = 0; i <= n - m; i = i + skip) {
            skip = 0;
            for (int j = m - 1; j >= 0; j--) {
                if (pattern.charAt(j) != content.charAt(i + j)) {
                    val = content.charAt(i + j);

                    skip =
                            (occurrence.get(val) != null)
                                    ? Math.max(1, j - occurrence.get(val))
                                    : j + 1;

                    break;
                }
            }

            if (skip == 0) {
                return i;
            }
        }

        return -1;
    }

    public String getPattern() {
        return pattern;
    }
}
