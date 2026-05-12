package org.zaproxy.zap.extension.script;

import java.awt.event.MouseAdapter;
import java.io.Writer;
import java.util.List;
import javax.swing.TransferHandler;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreeCellRenderer;

public interface ScriptUI {

    void engineAdded(ScriptEngineWrapper scriptEngineWrapper);

    void engineRemoved(ScriptEngineWrapper scriptEngineWrapper);

    ScriptNode getSelectedNode();

    List<ScriptNode> getSelectedNodes();

    default void addSelectionListener(TreeSelectionListener tsl) {

    }

    default void removeSelectionListener(TreeSelectionListener tsl) {

    }

    void addMouseListener(MouseAdapter adapter);

    void removeMouseListener(MouseAdapter mouseListener);

    void addRenderer(Class<?> c, TreeCellRenderer renderer);

    void removeRenderer(Class<?> klass);

    void addScriptTreeTransferHandler(Class<?> klass, TransferHandler th);

    void removeScriptTreeTransferHandler(Class<?> klass);

    void displayScript(ScriptWrapper script);

    default void displayScript(ScriptWrapper script, boolean allowFocus) {
        displayScript(script);
    }

    boolean isScriptDisplayed(ScriptWrapper script);

    void selectNode(ScriptNode node, boolean expand);

    default void selectNode(ScriptNode node, boolean expand, boolean allowFocus) {
        selectNode(node, expand);
    }

    void disableScriptDialog(Class<?> klass);

    void removeDisableScriptDialog(Class<?> klass);

    String getTreeName();

    Writer getOutputWriter();
}
