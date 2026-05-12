package org.zaproxy.zap.view;

import java.awt.Frame;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.StructuralSiteNode;
import org.zaproxy.zap.utils.DisplayUtils;

public class ContextCreateDialog extends StandardFieldsDialog {

    private static final long serialVersionUID = 1L;

    private static final String NAME_FIELD = "context.label.name";
    private static final String DESC_FIELD = "context.label.desc";
    private static final String TOP_NODE = "context.label.top";
    private static final String IN_SCOPE_FIELD = "context.inscope.label";

    private SiteNode topNode = null;

    public ContextCreateDialog(Frame owner) {
        super(owner, "context.create.title", DisplayUtils.getScaledDimension(400, 300));
        this.addTextField(NAME_FIELD, null);
        this.addNodeSelectField(TOP_NODE, null, false, false);
        this.addMultilineField(DESC_FIELD, "");
        this.addCheckBoxField(IN_SCOPE_FIELD, true);
    }

    @Override
    public void siteNodeSelected(String field, SiteNode node) {
        topNode = node;
        if (node != null && this.isEmptyField(NAME_FIELD)) {

            this.setFieldValue(NAME_FIELD, node.getNodeName());
        }
    }

    @Override
    public void save() {
        Context ctx =
                Model.getSingleton().getSession().getNewContext(this.getStringValue(NAME_FIELD));
        ctx.setDescription(this.getStringValue(DESC_FIELD));
        ctx.setInScope(this.getBoolValue(IN_SCOPE_FIELD));
        if (topNode != null) {
            try {
                ctx.addIncludeInContextRegex(new StructuralSiteNode(topNode).getRegexPattern());
            } catch (DatabaseException e) {

            }
        }

        Model.getSingleton().getSession().saveContext(ctx);
    }

    @Override
    public String validateFields() {
        if (this.isEmptyField(NAME_FIELD)) {
            return Constant.messages.getString("context.create.warning.noname");
        }
        if (Model.getSingleton().getSession().getContext(getStringValue(NAME_FIELD)) != null) {
            return Constant.messages.getString("context.error.name.duplicated");
        }
        return null;
    }
}
