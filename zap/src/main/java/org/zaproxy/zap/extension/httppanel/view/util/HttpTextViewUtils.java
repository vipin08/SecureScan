package org.zaproxy.zap.extension.httppanel.view.util;

import javax.swing.JTextArea;
import javax.swing.text.BadLocationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpHeader;

public final class HttpTextViewUtils {

    public static final int[] INVALID_POSITION = {};

    private static final Logger LOGGER = LogManager.getLogger(HttpTextViewUtils.class);

    private HttpTextViewUtils() {}

    public static int[] getHeaderToViewPosition(JTextArea view, String header, int start, int end) {
        validateView(view);
        validateHeader(header);
        validateStartEnd(start, end);

        if (!isValidStartEndForLength(start, end, header.length())) {
            return INVALID_POSITION;
        }

        int excessChars = 0;

        int pos = 0;
        while ((pos = header.indexOf(HttpHeader.CRLF, pos)) != -1 && pos < start) {
            pos += 2;
            ++excessChars;
        }

        int len = view.getDocument().getLength();
        int finalStartPos = start - excessChars;
        if (finalStartPos > len) {
            return INVALID_POSITION;
        }

        if (pos != -1) {
            while ((pos = header.indexOf(HttpHeader.CRLF, pos)) != -1 && pos < end) {
                pos += 2;
                ++excessChars;
            }
        }

        int finalEndPos = end - excessChars;
        if (finalEndPos > len) {
            return INVALID_POSITION;
        }

        return new int[] {finalStartPos, finalEndPos};
    }

    private static void validateView(JTextArea view) {
        if (view == null || view.getDocument() == null) {
            throw new IllegalArgumentException(
                    "Parameter view must not be null and must have a Document.");
        }
    }

    private static void validateHeader(String header) {
        if (header == null) {
            throw new IllegalArgumentException("Parameter header must not be null.");
        }
    }

    private static void validateStartEnd(int start, int end) {
        if (start < 0) {
            throw new IllegalArgumentException("Parameter start must not be negative.");
        }
        if (end < 0) {
            throw new IllegalArgumentException("Parameter end must not be negative.");
        }
        if (start > end) {
            throw new IllegalArgumentException("Parameter start must not be greater than end.");
        }
    }

    private static boolean isValidStartEndForLength(int start, int end, int length) {
        if (start > length || end > length) {
            return false;
        }
        return true;
    }

    public static int[] getBodyToViewPosition(JTextArea view, String header, int start, int end) {
        validateView(view);
        validateHeader(header);
        validateStartEnd(start, end);

        if (!isValidStartEndForLength(start, end, view.getDocument().getLength())) {
            return INVALID_POSITION;
        }

        int excessChars = 0;

        int pos = 0;
        while ((pos = header.indexOf(HttpHeader.CRLF, pos)) != -1) {
            pos += 2;
            ++excessChars;
        }

        int len = view.getDocument().getLength();
        int bodyLen = len - header.length() + excessChars;
        if (bodyLen < 0 || start > bodyLen || end > bodyLen) {
            return INVALID_POSITION;
        }

        int finalStartPos = start + header.length() - excessChars;
        int finalEndPos = end + header.length() - excessChars;
        return new int[] {finalStartPos, finalEndPos};
    }

    public static int[] getViewToHeaderPosition(JTextArea view, int start, int end) {
        validateView(view);
        validateStartEnd(start, end);

        if (!isValidStartEndForLength(start, end, view.getDocument().getLength())) {
            return INVALID_POSITION;
        }

        return getViewToHeaderPositionImpl(view, start, end);
    }

    private static int[] getViewToHeaderPositionImpl(JTextArea view, int start, int end) {
        int finalStartPos = start;
        try {
            finalStartPos += view.getLineOfOffset(finalStartPos);
        } catch (BadLocationException e) {

            LOGGER.error(e.getMessage(), e);
            return INVALID_POSITION;
        }

        int finalEndPos = end;
        try {
            finalEndPos += view.getLineOfOffset(finalEndPos);
        } catch (BadLocationException e) {

            LOGGER.error(e.getMessage(), e);
            return INVALID_POSITION;
        }
        return new int[] {finalStartPos, finalEndPos};
    }

    public static int[] getViewToHeaderBodyPosition(
            JTextArea view, String header, int start, int end) {
        validateView(view);
        validateHeader(header);
        validateStartEnd(start, end);

        if (!isValidStartEndForLength(start, end, view.getDocument().getLength())) {
            return INVALID_POSITION;
        }

        int excessChars = 0;
        int pos = 0;
        while ((pos = header.indexOf("\r\n", pos)) != -1) {
            pos += 2;
            ++excessChars;
        }

        if (start + excessChars < header.length()) {
            int[] position = getViewToHeaderPositionImpl(view, start, end);
            if (position[1] > header.length()) {
                position[1] = header.length();
            }
            return position;
        }

        int finalStartPos = start + excessChars - header.length();
        int finalEndPos = end + excessChars - header.length();
        return new int[] {finalStartPos, finalEndPos, 0};
    }
}
