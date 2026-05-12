package org.zaproxy.zap.extension.siterefresh;

import java.awt.Component;
import javax.swing.JTree;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteMap;
import org.zaproxy.zap.view.popup.MenuWeights;

public class PopupMenuSitesRefresh extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    public PopupMenuSitesRefresh() {
        super(Constant.messages.getString("siterefresh.popop"));

        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        Session session = Model.getSingleton().getSession();
                        SiteMap map = session.getSiteTree();
                        map.reload();
                    }
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker instanceof JTree) {
            JTree tree = (JTree) invoker;
            if (tree.getName().equals("treeSite")) {
                this.setEnabled(true);
                return true;
            }
        }
        return false;
    }

    @Override
    public int getWeight() {
        return MenuWeights.MENU_SITE_REFRESH_WEIGHT;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
