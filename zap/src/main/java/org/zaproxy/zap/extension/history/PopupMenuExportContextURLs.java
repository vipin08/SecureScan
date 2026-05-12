package org.zaproxy.zap.extension.history;

import java.awt.Component;
import java.io.File;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.view.SiteMapPanel;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.model.Context;

@Deprecated
public class PopupMenuExportContextURLs extends PopupMenuExportURLs {

    private static final long serialVersionUID = -4426560452505908380L;

    private static Logger LOG = LogManager.getLogger(PopupMenuExportURLs.class);

    public PopupMenuExportContextURLs(String menuItem, Extension extension) {
        super(menuItem, extension);
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (SiteMapPanel.CONTEXT_TREE_COMPONENT_NAME.equals(invoker.getName())) {
            Context ctx = View.getSingleton().getSiteTreePanel().getSelectedContext();
            if (ctx != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void performAction() {
        Context ctx = extension.getView().getSiteTreePanel().getSelectedContext();
        if (ctx == null) {
            View.getSingleton()
                    .showWarningDialog(
                            Constant.messages.getString("exportUrls.popup.context.error"));
            LOG.debug("No context selected, when trying to export URLs for a context.");
            return;
        }

        File file = super.getOutputFile();
        if (file == null) {
            return;
        }

        List<Context> contexts = extension.getView().getSiteTreePanel().getSelectedContexts();
        SortedSet<String> allUrls = new TreeSet<>();

        for (Context c : contexts) {
            this.getOutputSet(c, allUrls);
        }
        super.writeURLs(file, allUrls);
    }

    private void getOutputSet(Context ctx, SortedSet<String> outputSet) {

        for (SiteNode node : ctx.getNodesInContextFromSiteTree()) {
            outputSet.add(node.getHistoryReference().getURI().toString());
        }
    }
}
