package org.zaproxy.zap.view;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.view.View;

public class HrefTypeInfo implements Comparable<HrefTypeInfo> {

    private static final Logger LOGGER = LogManager.getLogger(HrefTypeInfo.class);

    static final Map<Integer, HrefTypeInfo> values;

    static {
        values = new HashMap<>();

        addTypeImpl(
                new HrefTypeInfo(
                        HistoryReference.TYPE_PROXIED,
                        Constant.messages.getString("view.href.type.name.proxy")));

        addTypeImpl(
                new HrefTypeInfo(
                        HistoryReference.TYPE_PROXY_CONNECT,
                        Constant.messages.getString("view.href.type.name.proxy")));

        addTypeImpl(
                new HrefTypeInfo(
                        HistoryReference.TYPE_AUTHENTICATION,
                        Constant.messages.getString("view.href.type.name.auth")));
    }

    public static final HrefTypeInfo NO_TYPE = new HrefTypeInfo(-1, "");

    public static final HrefTypeInfo UNDEFINED_TYPE =
            new HrefTypeInfo(-2, Constant.messages.getString("view.href.type.name.undefined"));

    private final int source;
    private final String name;
    private Icon icon;

    public HrefTypeInfo(final int source, final String name) {
        super();
        this.source = source;
        this.name = name;
        this.icon = createIcon(source);
    }

    public HrefTypeInfo(final int source, final String name, Icon icon) {
        super();
        this.source = source;
        this.name = name;
        this.icon = icon;
    }

    public int getType() {
        return source;
    }

    public Icon getIcon() {
        return icon;
    }

    private static Icon createIcon(int source) {
        if (!View.isInitialised()) {
            return null;
        }
        switch (source) {
            case HistoryReference.TYPE_PROXIED:
            case HistoryReference.TYPE_PROXY_CONNECT:
                return new ImageIcon(
                        HrefTypeInfo.class.getResource("/resource/icon/16/doublearrow.png"));
            case HistoryReference.TYPE_AUTHENTICATION:
                return new ImageIcon(
                        HrefTypeInfo.class.getResource(
                                "/resource/icon/16/181.png")); 
            default:
                return null;
        }
    }

    @Override
    public int hashCode() {
        return 31 + source;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null) {
            return false;
        }
        if (getClass() != object.getClass()) {
            return false;
        }
        HrefTypeInfo other = (HrefTypeInfo) object;
        if (source != other.source) {
            return false;
        }
        return true;
    }

    @Override
    public int compareTo(HrefTypeInfo other) {
        return name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return name;
    }

    public static HrefTypeInfo getFromType(final int type) {
        if (type == -1) {
            return NO_TYPE;
        }

        HrefTypeInfo hrefTypeInfo = values.get(type);
        if (hrefTypeInfo == null) {
            return UNDEFINED_TYPE;
        }
        return hrefTypeInfo;
    }

    public static void addType(HrefTypeInfo typeInfo) {
        Objects.requireNonNull(typeInfo);

        int type = typeInfo.getType();

        if (type == NO_TYPE.source || type == UNDEFINED_TYPE.source) {
            LOGGER.warn("Attempting to override logic type: {}", type);
            return;
        }

        if (values.containsKey(type)) {
            LOGGER.warn("Attempting to add an existing type: {}", type);
            return;
        }

        addTypeImpl(typeInfo);
    }

    private static void addTypeImpl(HrefTypeInfo typeInfo) {
        values.put(typeInfo.getType(), typeInfo);
    }

    public static void removeType(HrefTypeInfo typeInfo) {
        Objects.requireNonNull(typeInfo);

        values.remove(typeInfo.getType());
    }
}
