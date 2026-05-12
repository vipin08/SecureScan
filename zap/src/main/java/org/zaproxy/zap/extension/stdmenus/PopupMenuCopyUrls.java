package org.zaproxy.zap.extension.stdmenus;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.List;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.view.popup.PopupMenuItemHistoryReferenceContainer;

@Deprecated
public class PopupMenuCopyUrls extends PopupMenuItemHistoryReferenceContainer
        implements ClipboardOwner {

    private static final long serialVersionUID = 1L;

    public PopupMenuCopyUrls(String label) {
        super(label, true);
    }

    @Override
    public void performAction(HistoryReference href) {}

    @Override
    protected void performHistoryReferenceActions(List<HistoryReference> hrefs) {
        StringBuilder sb = new StringBuilder();
        for (HistoryReference href : hrefs) {
            sb.append(href.getURI().toString());
            sb.append("\n");
        }

        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new StringSelection(sb.toString()), this);
    }

    @Override
    protected boolean isButtonEnabledForHistoryReference(HistoryReference historyReference) {
        return true;
    }

    @Override
    public boolean isSafe() {
        return true;
    }

    @Override
    public void lostOwnership(Clipboard clipboard, Transferable contents) {

    }
}
