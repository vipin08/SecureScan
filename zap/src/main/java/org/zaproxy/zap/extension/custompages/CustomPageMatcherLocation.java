package org.zaproxy.zap.extension.custompages;

import org.parosproxy.paros.Constant;

public enum CustomPageMatcherLocation {
    RESPONSE_CONTENT(1, "custompages.content.location.response"),
    URL(2, "custompages.content.location.url");

    private final int id;
    private final String name;
    private final String nameKey;

    private CustomPageMatcherLocation(int id, String nameKey) {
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

    public static CustomPageMatcherLocation getCustomPagePageMatcherLocationWithId(int id) {
        for (CustomPageMatcherLocation cpct : values()) {
            if (cpct.getId() == id) {
                return cpct;
            }
        }
        return getDefaultLocation();
    }

    public static CustomPageMatcherLocation getDefaultLocation() {
        return RESPONSE_CONTENT;
    }

    public static String describeCustomPagePageMatcherLocationss() {
        StringBuilder descCustomPagePageMatcherLocations = new StringBuilder();
        descCustomPagePageMatcherLocations.append(
                "Available Custom Page Page Matcher Locations (ID : Name): \n");
        for (CustomPageMatcherLocation cpct : CustomPageMatcherLocation.values()) {
            descCustomPagePageMatcherLocations
                    .append(cpct.getId())
                    .append(" : ")
                    .append(cpct.getName());
            descCustomPagePageMatcherLocations.append("\n");
        }

        return descCustomPagePageMatcherLocations.toString();
    }

    @Override
    public String toString() {
        if (getName() == null) {
            return name();
        }
        return getName();
    }
}
