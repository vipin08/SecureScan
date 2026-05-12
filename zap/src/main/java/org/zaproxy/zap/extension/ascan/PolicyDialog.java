package org.zaproxy.zap.extension.ascan;

import java.awt.HeadlessException;
import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Category;
import org.parosproxy.paros.view.AbstractParamDialog;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.utils.DisplayUtils;

@SuppressWarnings("serial")
public class PolicyDialog extends AbstractParamDialog {

    private static final long serialVersionUID = 1L;
    private static final String POLICY =
            Constant.messages.getString("ascan.policy.dialog.title"); 
    private static final String[] ROOT = {};
    private ExtensionActiveScan extension;
    private PolicyAllCategoryPanel policyAllCategoryPanel = null;
    private List<AbstractParamPanel> additionalPanels = new ArrayList<>();
    private PolicyManagerDialog pmd;
    private ScanPolicy policy;
    private String currentName;

    public PolicyDialog(ExtensionActiveScan extension, PolicyManagerDialog pmd, ScanPolicy policy)
            throws HeadlessException {
        super(pmd, true, POLICY, Constant.messages.getString("ascan.policy.title"));
        this.extension = extension;
        this.pmd = pmd;
        this.policy = policy;
        this.currentName = policy.getName();
        initialize();
    }

    private void initialize() {
        this.setTitle(POLICY);
        this.setSize(DisplayUtils.getScaledDimension(750, 420));
        addParamPanel(null, getPolicyAllCategoryPanel(), false);

        for (int i = 0; i < Category.getAllNames().length; i++) {
            addParamPanel(
                    ROOT,
                    Category.getName(i),
                    new PolicyCategoryPanel(
                            i, policy.getPluginFactory(), policy.getDefaultThreshold()),
                    true);
        }

        this.setFooter(Constant.messages.getString("ascan.policy.dialog.footer"));
    }

    public void addPolicyPanel(AbstractParamPanel panel) {
        this.additionalPanels.add(panel);
        addParamPanel(ROOT, panel.getName(), panel, true);
    }

    public PolicyAllCategoryPanel getPolicyAllCategoryPanel() {
        if (policyAllCategoryPanel == null) {
            policyAllCategoryPanel = new PolicyAllCategoryPanel(this.pmd, extension, policy);
            policyAllCategoryPanel.setName(Constant.messages.getString("ascan.policy.title"));
        }

        return policyAllCategoryPanel;
    }

    @Override
    public void saveParam() throws Exception {
        super.saveParam();
        extension.getPolicyManager().savePolicy(policy, policy.isReadOnly() ? null : currentName);
        pmd.policyNamesChanged();
    }
}
