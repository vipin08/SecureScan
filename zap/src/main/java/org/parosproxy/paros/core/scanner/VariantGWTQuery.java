package org.parosproxy.paros.core.scanner;

public class VariantGWTQuery extends VariantAbstractRPCQuery {

    public static final String GWT_RPC_CONTENT_TYPE = "text/x-gwt-rpc";

    public static final int RPC_SEPARATOR_CHAR = '|';
    public static final int FLAG_RPC_TOKEN_INCLUDED = 0x2;

    private static final String SHORT_NAME = "gwt";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public boolean isValidContentType(String contentType) {
        return contentType.startsWith(GWT_RPC_CONTENT_TYPE);
    }

    @Override
    public void parseContent(String content) {
        GWTStringTokenizer st = new GWTStringTokenizer(content, RPC_SEPARATOR_CHAR);
        int version = Integer.parseInt(st.nextToken());
        int flags = Integer.parseInt(st.nextToken());

        int columns = Integer.parseInt(st.nextToken());
        int[] stringTableIndices = new int[columns + 1];
        String[] stringTable = new String[columns];
        for (int i = 0; i < columns; i++) {
            stringTableIndices[i] = st.getPosition();
            stringTable[i] = st.nextToken();
        }

        stringTableIndices[columns] = st.getPosition();

        String moduleBaseUrl = stringTable[Integer.parseInt(st.nextToken()) - 1];
        String strongName = stringTable[Integer.parseInt(st.nextToken()) - 1];
        String rpcToken = null;

        if ((flags & FLAG_RPC_TOKEN_INCLUDED) == FLAG_RPC_TOKEN_INCLUDED) {

            rpcToken = stringTable[Integer.parseInt(st.nextToken()) - 1];
        }

        String serviceInterfaceName = stringTable[Integer.parseInt(st.nextToken()) - 1];
        String serviceMethodName = stringTable[Integer.parseInt(st.nextToken()) - 1];

        int paramCount = Integer.parseInt(st.nextToken());

        String[] parameterTypes = new String[paramCount];
        for (int i = 0; i < parameterTypes.length; i++) {

            parameterTypes[i] = stringTable[Integer.parseInt(st.nextToken()) - 1];
        }

        for (int i = 0; i < paramCount; i++) {
            String strIndex = st.nextToken();
            if (parameterTypes[i].startsWith("java.lang.String")) {
                int idx = Integer.parseInt(strIndex);
                if (idx > 0) {
                    addParameter(
                            String.valueOf(i),
                            stringTableIndices[idx - 1],
                            stringTableIndices[idx] - 1,
                            false,
                            true);
                }
            }
        }
    }

    @Override
    public String getEscapedValue(String value, boolean toQuote) {

        StringBuilder buf = new StringBuilder(value.length());
        int idx = 0;
        int ch;

        while (idx < value.length()) {
            ch = value.charAt(idx++);
            if (ch == 0) {
                buf.append("\\0");

            } else if (ch == 92) { 
                buf.append("\\\\");

            } else if (ch == 124) { 

                buf.append("\\!");

            } else if ((ch >= 0xD800) && (ch < 0xFFFF)) {
                buf.append(String.format("\\u%04x", ch));

            } else {
                buf.append((char) ch);
            }
        }

        return buf.toString();
    }

    @Override
    public String getUnescapedValue(String value) {

        if (value.indexOf('\\') < 0) {
            return value;

        } else {
            StringBuilder buf = new StringBuilder(value.length());
            int idx = 0;
            char ch;

            while (idx < value.length()) {
                ch = value.charAt(idx++);
                if (ch == '\\') {
                    if (idx == value.length()) {

                        break;
                    }

                    ch = value.charAt(idx++);
                    switch (ch) {
                        case '0':
                            buf.append('\u0000');
                            break;

                        case '!':
                            buf.append((char) RPC_SEPARATOR_CHAR);
                            break;

                        case '\\':
                            buf.append(ch);
                            break;

                        case 'u':
                            try {
                                if (idx + 4 < value.length()) {
                                    ch = (char) Integer.parseInt(value.substring(idx, idx + 4), 16);
                                    buf.append(ch);

                                } else {

                                }

                            } catch (NumberFormatException ex) {

                            }

                            idx += 4;
                            break;

                        default:

                    }
                } else {
                    buf.append(ch);
                }
            }

            return buf.toString();
        }
    }

    protected class GWTStringTokenizer {

        private String str;
        private int delim;
        private int currentPosition;

        public GWTStringTokenizer(String str, int delim) {
            this.str = str;
            this.delim = delim;
        }

        public String nextToken() {
            int nextDelimPosition = str.indexOf(delim, currentPosition);
            if (nextDelimPosition < 0) {
                nextDelimPosition = str.length();
            }

            String token = str.substring(currentPosition, nextDelimPosition);
            currentPosition = nextDelimPosition + 1;
            return token;
        }

        public boolean hasMoreTokens() {
            return (currentPosition < str.length());
        }

        public int getPosition() {
            return currentPosition;
        }
    }
}
