package org.zaproxy.zap.extension.httpsessions;

import java.awt.Component;
import java.util.regex.Pattern;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.zaproxy.zap.extension.search.ExtensionSearch;

@SuppressWarnings("serial")
public class PopupMenuSessionSearch extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionSearch extSearch = null;
    private HttpSessionsPanel httpSessionsPanel = null;

    public PopupMenuSessionSearch(final HttpSessionsPanel httpSessionsPanel) {
        super(Constant.messages.getString("httpsessions.popup.find"));
        this.httpSessionsPanel = httpSessionsPanel;
        this.addActionListener(
                ae -> {
                    Pattern pattern =
                            Pattern.compile(
                                    httpSessionsPanel
                                            .getSelectedSession()
                                            .getTokenValuesString()
                                            .replaceAll(";", "|"));
                    search(pattern);
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (HttpSessionsPanel.PANEL_NAME.equals(invoker.getName())) {
            this.setEnabled(httpSessionsPanel.getSelectedSession() != null);
            return true;
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }

    private ExtensionSearch getExtensionSearch() {
        if (extSearch == null) {
            extSearch =
                    Control.getSingleton().getExtensionLoader().getExtension(ExtensionSearch.class);
        }
        return extSearch;
    }

    private void search(Pattern p) {
        getExtensionSearch().search(p.pattern(), ExtensionSearch.Type.All, true, false);
    }
}
