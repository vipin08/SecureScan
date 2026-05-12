package org.zaproxy.zap.utils;

public class HirshbergMatcher {

    public static final double MIN_RATIO = 0.0;

    public static final double MAX_RATIO = 1.0;

    private static int[] algB(int m, int n, String a, String b) {

        int[][] k = new int[2][n + 1];
        for (int j = 0; j <= n; j++) {
            k[1][j] = 0;
        }

        for (int i = 1; i <= m; i++) {

            for (int j = 0; j <= n; j++) {
                k[0][j] = k[1][j];
            }

            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    k[1][j] = k[0][j - 1] + 1;
                } else {
                    k[1][j] = Math.max(k[1][j - 1], k[0][j]);
                }
            }
        }

        return k[1];
    }

    private static void algC(StringBuilder sb, int m, int n, String a, String b) {
        int i;
        int j;

        if (n == 0) {

        } else if (m == 1) {
            for (j = 0; j < n; j++) {
                if (a.charAt(0) == b.charAt(j)) {
                    sb.append(a.charAt(0));
                    break;
                }
            }

        } else {
            i = (int) Math.floor(((double) m) / 2);

            int[] l1 = algB(i, n, a.substring(0, i), b);
            int[] l2 = algB(m - i, n, reverseString(a.substring(i)), reverseString(b));

            int k = findK(l1, l2, n);

            algC(sb, i, k, a.substring(0, i), b.substring(0, k));
            algC(sb, m - i, n - k, a.substring(i), b.substring(k));
        }
    }

    private static String reverseString(String in) {
        StringBuilder out = new StringBuilder(in).reverse();
        return out.toString();
    }

    private static int findK(int[] l1, int[] l2, int n) {
        int m = 0;
        int k = 0;

        for (int j = 0; j <= n; j++) {
            if (m < (l1[j] + l2[n - j])) {
                m = l1[j] + l2[n - j];
                k = j;
            }
        }

        return k;
    }

    public String getLCS(String strA, String strB) {
        if ("".equals(strA)) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        algC(sb, strA.length(), strB.length(), strA, strB);
        return sb.toString();
    }

    public double getMatchRatio(String strA, String strB) {
        if (strA == null && strB == null) {
            return MAX_RATIO;

        } else if (strA == null || strB == null) {
            return MIN_RATIO;
        }

        if (strA.isEmpty() && strB.isEmpty()) {
            return MAX_RATIO;

        } else if (strA.isEmpty() || strB.isEmpty()) {
            return MIN_RATIO;
        }

        return (double) getLCS(strA, strB).length() / Math.max(strA.length(), strB.length());
    }
}
