package org.zaproxy.zap.extension.help;

import java.awt.Component;
import java.util.Hashtable;
import java.util.Locale;
import javax.help.HelpModel;
import javax.help.HelpSet;
import javax.help.JHelpSearchNavigator;
import javax.help.SearchView;

public class ZapSearchView extends SearchView {

    private static final long serialVersionUID = 1L;

    public ZapSearchView(HelpSet hs, String name, String label, Hashtable<?, ?> params) {
        super(hs, name, label, params);
    }

    public ZapSearchView(
            HelpSet hs, String name, String label, Locale locale, Hashtable<?, ?> params) {
        super(hs, name, label, locale, params);
    }

    @Override
    public Component createNavigator(HelpModel model) {
        return new JHelpSearchNavigator(this, model) {

            private static final long serialVersionUID = 1L;

            @Override
            public String getUIClassID() {
                return "ZapHelpSearchNavigatorUI";
            }
        };
    }
}
