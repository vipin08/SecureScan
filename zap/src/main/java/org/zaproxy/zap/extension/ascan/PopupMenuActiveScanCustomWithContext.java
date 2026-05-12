package org.zaproxy.zap.extension.ascan;

import javax.swing.ImageIcon;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.extension.stdmenus.PopupContextTreeMenu;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.view.popup.MenuWeights;

public class PopupMenuActiveScanCustomWithContext extends PopupContextTreeMenu {

    private static final long serialVersionUID = 1L;

    public PopupMenuActiveScanCustomWithContext(ExtensionActiveScan extension) {
        super(false);

        this.setText(extension.getMessages().getString("ascan.custom.popup"));
        this.setIcon(
                new ImageIcon(
                        PopupMenuActiveScanCustomWithContext.class.getResource(
                                "/resource/icon/16/093.png")));

        this.addActionListener(
                e -> {
                    Context context = Model.getSingleton().getSession().getContext(getContextId());
                    extension.showCustomScanDialog(new Target(context));
                });
        this.setWeight(MenuWeights.MENU_CONTEXT_ACTIVE_WEIGHT);
    }
}
