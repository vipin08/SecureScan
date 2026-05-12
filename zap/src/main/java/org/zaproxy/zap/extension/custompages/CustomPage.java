package org.zaproxy.zap.extension.custompages;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.utils.EnableableInterface;

public interface CustomPage extends EnableableInterface {

    int getContextId();

    void setContextId(int contextId);

    String getPageMatcher();

    void setPageMatcher(String pageMatcher);

    CustomPageMatcherLocation getPageMatcherLocation();

    void setPageMatcherLocation(CustomPageMatcherLocation cppmt);

    boolean isRegex();

    void setRegex(boolean regex);

    Type getType();

    void setType(Type cpt);

    boolean isCustomPage(HttpMessage msg, Type cpt);

    enum Type {
        ERROR_500(1, "custompages.type.error"),
        NOTFOUND_404(2, "custompages.type.notfound"),
        OK_200(3, "custompages.type.ok"),

        OTHER(4, "custompages.type.other"),

        AUTH_4XX(5, "custompages.type.auth");

        private final int id;
        private final String name;
        private final String nameKey;

        Type(int id, String nameKey) {
            this.id = id;
            this.name = Constant.messages.getString(nameKey);
            this.nameKey = nameKey;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        String getNameKey() {
            return nameKey;
        }

        public static Type getCustomPageTypeWithId(int id) {
            for (Type customPageType : values()) {
                if (customPageType.id == id) {
                    return customPageType;
                }
            }
            return getDefaultType();
        }

        protected static Type getDefaultType() {
            return ERROR_500;
        }

        public static String describeCustomPageTypes() {
            StringBuilder descCustomPageTypes = new StringBuilder();
            descCustomPageTypes.append("Available Custom Page Types (ID : Name): \n");
            for (Type cpt : Type.values()) {
                descCustomPageTypes.append(cpt.getId()).append(" : ").append(cpt.getName());
                descCustomPageTypes.append("\n");
            }

            return descCustomPageTypes.toString();
        }

        @Override
        public String toString() {
            if (getName() == null) {
                return name();
            }
            return getName();
        }
    }
}
