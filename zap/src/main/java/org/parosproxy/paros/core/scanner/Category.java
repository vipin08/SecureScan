package org.parosproxy.paros.core.scanner;

import org.parosproxy.paros.Constant;

public class Category {
    public static final int INFO_GATHER = 0;
    public static final int BROWSER = 1;
    public static final int SERVER = 2;
    public static final int MISC = 3;
    public static final int INJECTION = 4;

    private static String[] names = {
        Constant.messages.getString("scanner.category.info"),
        Constant.messages.getString("scanner.category.browser"),
        Constant.messages.getString("scanner.category.server"),
        Constant.messages.getString("scanner.category.misc"),
        Constant.messages.getString("scanner.category.inject")
    };

    public static String getName(int category) {
        String result = Constant.messages.getString("scanner.category.undef");
        if (category < names.length) {
            result = names[category];
        }
        return result;
    }

    public static int getCategory(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return 0;
    }

    public static String[] getAllNames() {
        return names;
    }

    public static int length() {
        return names.length;
    }
}
