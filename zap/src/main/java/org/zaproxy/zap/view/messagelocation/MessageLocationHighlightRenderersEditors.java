package org.zaproxy.zap.view.messagelocation;

import java.util.HashMap;
import java.util.Map;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

public final class MessageLocationHighlightRenderersEditors {

    private static MessageLocationHighlightRenderersEditors instance = null;

    private Map<Class<? extends MessageLocationHighlight>, TableCellEditor> editors;
    private Map<Class<? extends MessageLocationHighlight>, TableCellRenderer> renderers;

    private MessageLocationHighlightRenderersEditors() {
        editors = new HashMap<>();
        renderers = new HashMap<>();
    }

    public static MessageLocationHighlightRenderersEditors getInstance() {
        if (instance == null) {
            createInstance();
        }
        return instance;
    }

    private static synchronized void createInstance() {
        if (instance == null) {
            instance = new MessageLocationHighlightRenderersEditors();
        }
    }

    public void addEditor(
            Class<? extends MessageLocationHighlight> classHighlight, TableCellEditor editor) {
        editors.put(classHighlight, editor);
    }

    public TableCellEditor getEditor(Class<? extends MessageLocationHighlight> classHighlight) {
        return editors.get(classHighlight);
    }

    public void removeEditor(Class<? extends MessageLocationHighlight> classHighlight) {
        editors.remove(classHighlight);
    }

    public void addRenderer(
            Class<? extends MessageLocationHighlight> classHighlight, TableCellRenderer renderer) {
        renderers.put(classHighlight, renderer);
    }

    public TableCellRenderer getRenderer(Class<? extends MessageLocationHighlight> classHighlight) {
        return renderers.get(classHighlight);
    }

    public void removeRenderer(Class<? extends MessageLocationHighlight> classHighlight) {
        renderers.remove(classHighlight);
    }
}
