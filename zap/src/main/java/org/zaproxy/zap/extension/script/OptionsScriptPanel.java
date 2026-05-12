package org.zaproxy.zap.extension.script;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SortOrder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.view.AbstractMultipleOptionsBaseTablePanel;

@SuppressWarnings("serial")
public class OptionsScriptPanel extends AbstractParamPanel {

    private static final long serialVersionUID = 1L;

    private ExtensionScript extension;
    private AntiCsrfMultipleOptionsPanel tokensOptionsPanel;
    private OptionsScriptTableModel scriptDirModel = null;
    private JCheckBox enableScriptsFromDirs;

    public OptionsScriptPanel(ExtensionScript extension) {
        super();
        this.extension = extension;
        initialize();
    }

    private void initialize() {
        this.setName(Constant.messages.getString("options.script.title"));
        this.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.fill = GridBagConstraints.BOTH;

        this.enableScriptsFromDirs =
                new JCheckBox(
                        Constant.messages.getString(
                                "options.script.dialog.dirs.enableLoadedScripts"));

        this.add(new ZapHtmlLabel(Constant.messages.getString("options.script.label.dirs")), gbc);

        this.add(enableScriptsFromDirs, gbc);
        tokensOptionsPanel = new AntiCsrfMultipleOptionsPanel(this.extension, getScriptDirModel());

        gbc.weighty = 1.0;
        this.add(tokensOptionsPanel, gbc);
    }

    @Override
    public void initParam(Object obj) {
        OptionsParam optionsParam = (OptionsParam) obj;
        ScriptParam param = optionsParam.getParamSet(ScriptParam.class);
        getScriptDirModel().setTokens(param.getScriptDirs());
        tokensOptionsPanel.setRemoveWithoutConfirmation(!param.isConfirmRemoveDir());
        enableScriptsFromDirs.setSelected(param.isEnableScriptsFromDirs());
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        OptionsParam optionsParam = (OptionsParam) obj;
        ScriptParam param = optionsParam.getParamSet(ScriptParam.class);

        List<File> dirs = getScriptDirModel().getElements();

        for (File dir : param.getScriptDirs()) {
            if (!dirs.contains(dir)) {

                extension.removeScriptsFromDir(dir);
            }
        }

        for (File dir : dirs) {
            if (!param.getScriptDirs().contains(dir)) {

                extension.addScriptsFromDir(dir);
            }
        }

        param.setScriptDirs(dirs);
        param.setConfirmRemoveDir(!tokensOptionsPanel.isRemoveWithoutConfirmation());
        param.setEnableScriptsFromDirs(enableScriptsFromDirs.isSelected());
    }

    private OptionsScriptTableModel getScriptDirModel() {
        if (scriptDirModel == null) {
            scriptDirModel = new OptionsScriptTableModel();
        }
        return scriptDirModel;
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.options.script";
    }

    private static class AntiCsrfMultipleOptionsPanel
            extends AbstractMultipleOptionsBaseTablePanel<File> {

        private static final long serialVersionUID = -115340627058929308L;

        private static final String REMOVE_DIALOG_TITLE =
                Constant.messages.getString("options.script.dialog.dirs.remove.title");
        private static final String REMOVE_DIALOG_TEXT =
                Constant.messages.getString("options.script.dialog.dirs.remove.text");

        private static final String REMOVE_DIALOG_CONFIRM_BUTTON_LABEL =
                Constant.messages.getString("options.script.dialog.dirs.remove.button.confirm");
        private static final String REMOVE_DIALOG_CANCEL_BUTTON_LABEL =
                Constant.messages.getString("options.script.dialog.dirs.remove.button.cancel");

        private static final String REMOVE_DIALOG_CHECKBOX_LABEL =
                Constant.messages.getString("options.script.dialog.dirs.remove.checkbox.label");

        private static ExtensionScript extension;

        public AntiCsrfMultipleOptionsPanel(ExtensionScript ext, OptionsScriptTableModel model) {
            super(model);
            extension = ext;
            getTable().setSortOrder(0, SortOrder.ASCENDING);
        }

        @Override
        public File showAddDialogue() {
            return showDirSelectDialog(null);
        }

        @Override
        public File showModifyDialogue(File dir) {
            return showDirSelectDialog(dir);
        }

        private File showDirSelectDialog(File dir) {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                if (extension.getScriptCount(file) == 0) {

                    if (View.getSingleton()
                                    .showConfirmDialog(
                                            this,
                                            Constant.messages.getString(
                                                    "options.script.dialog.dirs.noscripts.warning"))
                            == JFileChooser.APPROVE_OPTION) {
                        return file;
                    }
                } else {
                    return file;
                }
            }
            return null;
        }

        @Override
        public boolean showRemoveDialogue(File f) {
            JCheckBox removeWithoutConfirmationCheckBox =
                    new JCheckBox(REMOVE_DIALOG_CHECKBOX_LABEL);
            Object[] messages = {REMOVE_DIALOG_TEXT, " ", removeWithoutConfirmationCheckBox};
            int option =
                    JOptionPane.showOptionDialog(
                            View.getSingleton().getMainFrame(),
                            messages,
                            REMOVE_DIALOG_TITLE,
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            new String[] {
                                REMOVE_DIALOG_CONFIRM_BUTTON_LABEL,
                                REMOVE_DIALOG_CANCEL_BUTTON_LABEL
                            },
                            null);

            if (option == JOptionPane.OK_OPTION) {
                setRemoveWithoutConfirmation(removeWithoutConfirmationCheckBox.isSelected());

                return true;
            }

            return false;
        }
    }
}
