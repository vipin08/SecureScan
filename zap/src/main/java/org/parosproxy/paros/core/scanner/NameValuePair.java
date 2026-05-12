package org.parosproxy.paros.core.scanner;

public class NameValuePair implements Comparable<NameValuePair> {

    public static final int TYPE_URL_PATH = ScannerParam.TARGET_URLPATH;
    public static final int TYPE_QUERY_STRING = ScannerParam.TARGET_QUERYSTRING;
    public static final int TYPE_COOKIE = ScannerParam.TARGET_COOKIE;
    public static final int TYPE_HEADER = ScannerParam.TARGET_HTTPHEADERS;
    public static final int TYPE_POST_DATA = ScannerParam.TARGET_POSTDATA;

    public static final int TYPE_MULTIPART_DATA_PARAM = 33;

    public static final int TYPE_MULTIPART_DATA_FILE_PARAM = 34;

    public static final int TYPE_MULTIPART_DATA_FILE_NAME = 35;

    public static final int TYPE_MULTIPART_DATA_FILE_CONTENTTYPE = 36;

    public static final int TYPE_JSON = 37;

    public static final int TYPE_GRAPHQL_INLINE = 38;

    public static final int TYPE_GRPC_WEB_TEXT = 39;

    public static final int TYPE_PLAIN_BODY = 40;

    public static final int TYPE_UNDEFINED = -1;

    private final int targetType;
    private String name;
    private String value;
    private int position;

    public NameValuePair(int type, String name, String value, int position) {
        super();
        this.targetType = type;
        this.name = name;
        this.value = value;
        this.position = position;
    }

    public int getType() {
        return targetType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + position;
        result = prime * result + targetType;
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        NameValuePair other = (NameValuePair) obj;
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        if (position != other.position) {
            return false;
        }
        if (targetType != other.targetType) {
            return false;
        }
        if (value == null) {
            if (other.value != null) {
                return false;
            }
        } else if (!value.equals(other.value)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder strBuilder = new StringBuilder(75);
        strBuilder.append("[Position=").append(position);
        strBuilder.append(", Type=").append(targetType);
        if (name != null) {
            strBuilder.append(", Name=").append(name);
        }
        if (value != null) {
            strBuilder.append(", Value=").append(value);
        }
        strBuilder.append(']');
        return strBuilder.toString();
    }

    @Override
    public int compareTo(NameValuePair nvp) {
        if (nvp == null) {
            return -1;
        }
        if (nvp.targetType != targetType) {
            return nvp.targetType - targetType;
        }
        if (nvp.position != position) {
            return nvp.position - position;
        }
        int cmp;
        if (nvp.name != null && name != null) {
            cmp = nvp.name.compareTo(name);
            if (cmp != 0) {
                return cmp;
            }
        } else if (nvp.name == null || name == null) {

            return nvp.name != null ? -1 : 1;
        }
        if (nvp.value != null && value != null) {
            cmp = nvp.value.compareTo(value);
            if (cmp != 0) {
                return cmp;
            }
        } else if (nvp.value == null || value == null) {
            return nvp.value != null ? -1 : 1;
        }
        return 0;
    }
}
