package org.zaproxy.zap.extension.alert;

import org.parosproxy.paros.core.scanner.Alert;

public class TextAlertTree {

    private TextAlertTree() {}

    public static String toString(AlertTreeModel model) {
        StringBuilder sb = new StringBuilder();

        dumpRoot(model.getRoot(), sb);

        return sb.toString();
    }

    private static void dumpRoot(AlertNode root, StringBuilder sb) {
        sb.append("- Alerts\n");
        root.children().asIterator().forEachRemaining(child -> dumpAlert((AlertNode) child, sb));
    }

    private static void dumpAlert(AlertNode node, StringBuilder sb) {
        sb.append("  - ");
        sb.append(Alert.MSG_RISK[node.getRisk()]);
        sb.append(": ");
        sb.append(node.getNodeName());
        sb.append("\n");
        node.children()
                .asIterator()
                .forEachRemaining(child -> dumpAlertInstance((AlertNode) child, sb));
    }

    private static void dumpAlertInstance(AlertNode node, StringBuilder sb) {
        sb.append("    - ");
        sb.append(node.getNodeName());
        sb.append("\n");
    }
}
