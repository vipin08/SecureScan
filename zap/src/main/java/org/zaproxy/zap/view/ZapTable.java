package org.zaproxy.zap.view;

import java.awt.Container;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.commons.lang3.StringUtils;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.action.AbstractActionExt;
import org.jdesktop.swingx.table.ColumnControlButton;
import org.jdesktop.swingx.table.DefaultTableColumnModelExt;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.utils.StickyScrollbarAdjustmentListener;
import org.zaproxy.zap.utils.TableExportAction;

@SuppressWarnings("serial")
public class ZapTable extends JXTable {

    private static final long serialVersionUID = 8303870012122236918L;
    private static final String COLUMN_NAME = "ColumnName";
    private static final String COLUMN_INDEX = "ColumnIndex";
    private static final String COLUMN_MODEL_INDEX = "ColumnModelIndex";
    private static final String COLUMN_CONFIGURATION = "ColumnConfiguration_";
    private static final String COLUMN = "Column";

    private boolean autoScroll;
    private AutoScrollAction autoScrollAction;
    private StickyScrollbarAdjustmentListener autoScrollScrollbarAdjustmentListener;
    private String persistanceIdentifier;
    protected TableColumnConfiguration config = null;

    public ZapTable() {
        super();
        init();
    }

    public ZapTable(TableModel dataModel) {
        super(dataModel);

        init();
    }

    public void persistColumnConfiguration() {
        if (StringUtils.isEmpty(this.persistanceIdentifier)) {
            return;
        }
        config = new TableColumnConfiguration();
        List<TableColumn> columns = ((DefaultTableColumnModelExt) columnModel).getColumns(false);
        for (TableColumn column : columns) {
            if (getColumnExt(column.getIdentifier()).isVisible()) {
                int index = columns.indexOf(column);
                config.addColumn(
                        new TableColumnConfig(
                                column.getIdentifier().toString(), index, column.getModelIndex()));
            }
        }
        config.saveToConfig(this.persistanceIdentifier);
    }

    protected void loadColumnConfiguration(String persistanceIdentifier) {
        TableColumnConfiguration config =
                TableColumnConfiguration.loadFromConfig(persistanceIdentifier);
        this.persistanceIdentifier = persistanceIdentifier;
        this.config = config;
        if (config != null) {
            config.apply(this);
        }
    }

    protected void applyDefaultColumnConfigurations() {}

    private void init() {
        setDoubleBuffered(true);
        setColumnControlVisible(true);

        JComponent columnControl = getColumnControl();
        if (columnControl instanceof ZapColumnControlButton) {
            ZapColumnControlButton zapColumnControl = ((ZapColumnControlButton) columnControl);
            autoScrollAction = createAutoScrollAction();
            if (autoScrollAction != null) {
                zapColumnControl.addAction(autoScrollAction);
            }
            TableExportAction<ZapTable> exportAction = createTableExportAction();
            if (exportAction != null) {
                zapColumnControl.addAction(exportAction);
            }
            zapColumnControl.addAction(new ResetColumnsToDefaultAction(this));
            zapColumnControl.populatePopup();
        }

        setAutoScrollOnNewValues(true);
    }

    protected AutoScrollAction createAutoScrollAction() {
        return new AutoScrollAction(this);
    }

    protected AutoScrollAction getAutoScrollAction() {
        return autoScrollAction;
    }

    protected TableExportAction<ZapTable> createTableExportAction() {
        return new TableExportAction<>(this);
    }

    public void setAutoScrollOnNewValues(boolean autoScroll) {
        if (this.autoScroll == autoScroll) {
            return;
        }
        if (this.autoScroll) {
            removeAutoScrollScrollbarAdjustmentListener();
        }

        this.autoScroll = autoScroll;

        if (autoScrollAction != null) {
            autoScrollAction.putValue(Action.SELECTED_KEY, autoScroll);
        }

        if (this.autoScroll) {
            addAutoScrollScrollbarAdjustmentListener();
        }
    }

    public boolean isAutoScrollOnNewValues() {
        return autoScroll;
    }

    private void addAutoScrollScrollbarAdjustmentListener() {
        JScrollPane scrollPane = getEnclosingScrollPane();
        if (scrollPane != null && autoScrollScrollbarAdjustmentListener == null) {
            autoScrollScrollbarAdjustmentListener = new StickyScrollbarAdjustmentListener();
            scrollPane
                    .getVerticalScrollBar()
                    .addAdjustmentListener(autoScrollScrollbarAdjustmentListener);
        }
    }

    private void removeAutoScrollScrollbarAdjustmentListener() {
        JScrollPane scrollPane = getEnclosingScrollPane();
        if (scrollPane != null && autoScrollScrollbarAdjustmentListener != null) {
            scrollPane
                    .getVerticalScrollBar()
                    .removeAdjustmentListener(autoScrollScrollbarAdjustmentListener);
            autoScrollScrollbarAdjustmentListener = null;
        }
    }

    @Override
    protected void configureEnclosingScrollPane() {
        super.configureEnclosingScrollPane();

        if (isAutoScrollOnNewValues()) {
            addAutoScrollScrollbarAdjustmentListener();
        }
    }

    @Override
    protected void unconfigureEnclosingScrollPane() {
        super.unconfigureEnclosingScrollPane();

        if (isAutoScrollOnNewValues()) {
            removeAutoScrollScrollbarAdjustmentListener();
        }
    }

    @Override
    protected JScrollPane getEnclosingScrollPane() {
        Container p = SwingUtilities.getUnwrappedParent(this);
        if (p instanceof JViewport) {
            Container gp = p.getParent();
            if (gp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) gp;

                JViewport viewport = scrollPane.getViewport();
                if (viewport == null || SwingUtilities.getUnwrappedView(viewport) != this) {
                    return null;
                }
                return scrollPane;
            }
        }
        return null;
    }

    @Override
    public Point getPopupLocation(final MouseEvent event) {

        if (event != null) {
            final int row = rowAtPoint(event.getPoint());
            if (row < 0) {
                getSelectionModel().clearSelection();
            } else if (!getSelectionModel().isSelectedIndex(row)) {
                getSelectionModel().setSelectionInterval(row, row);
            }
        }
        return super.getPopupLocation(event);
    }

    @Override
    protected JComponent createDefaultColumnControl() {
        return new ZapColumnControlButton(this);
    }

    @SuppressWarnings("serial")
    protected static class ZapColumnControlButton extends ColumnControlButton {

        private static final long serialVersionUID = -2888568545235496369L;

        private List<Action> customActions;

        public ZapColumnControlButton(JXTable table) {
            super(table);
        }

        public ZapColumnControlButton(JXTable table, Icon icon) {
            super(table, icon);
        }

        @Override
        public void populatePopup() {
            super.populatePopup();

            if (customActions != null && popup instanceof DefaultColumnControlPopup) {
                ((DefaultColumnControlPopup) popup).addAdditionalActionItems(customActions);
            }
        }

        public void addAction(Action action) {
            if (customActions == null) {
                customActions = new ArrayList<>(1);
            }
            customActions.add(action);
        }
    }

    protected static class AutoScrollAction extends AbstractActionExt {

        private static final long serialVersionUID = 5518182106427836717L;

        private final ZapTable table;

        public AutoScrollAction(ZapTable table) {
            super(Constant.messages.getString("view.table.autoscroll.label"));
            putValue(
                    Action.SHORT_DESCRIPTION,
                    Constant.messages.getString("view.table.autoscroll.tooltip"));

            this.table = table;
        }

        public AutoScrollAction(String label, Icon icon, ZapTable table) {
            super(label, icon);

            this.table = table;
        }

        @Override
        public boolean isStateAction() {
            return true;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            table.setAutoScrollOnNewValues(!table.isAutoScrollOnNewValues());
        }
    }

    protected static class ResetColumnsToDefaultAction extends AbstractActionExt {
        private static final long serialVersionUID = 8724735213507882662L;
        private final ZapTable table;

        public ResetColumnsToDefaultAction(ZapTable table) {
            super(Constant.messages.getString("view.table.resetColumns.label"));
            putValue(
                    Action.SHORT_DESCRIPTION,
                    Constant.messages.getString("view.table.resetColumns.tooltip"));

            this.table = table;
        }

        @Override
        public boolean isStateAction() {
            return false;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            table.createDefaultColumnsFromModel();
            table.applyDefaultColumnConfigurations();
        }
    }

    private static class TableColumnConfiguration {
        private List<TableColumnConfig> columnConfigs = new ArrayList<>();

        public List<TableColumnConfig> getColumnConfigs() {
            return columnConfigs;
        }

        public void addColumn(TableColumnConfig column) {
            TableColumnConfig found = this.findColumnByName(column.getName());
            if (found == null) {
                this.columnConfigs.add(column);
            }
        }

        public void apply(ZapTable table) {

            this.rearrangeColumns(table);
            this.hideInvisibleColumns(table);
        }

        private void rearrangeColumns(ZapTable table) {
            for (int i = 0; i < this.columnConfigs.size(); i++) {
                TableColumnConfig meta = this.columnConfigs.get(i);
                javax.swing.table.TableColumn column =
                        findColumnByIndex(table, meta.getModelIndex());
                if (column != null) {
                    int columnIndex = table.columnModel.getColumnIndex(column.getIdentifier());
                    table.moveColumn(columnIndex, meta.getIndex());
                }
            }
        }

        private TableColumn findColumnByIndex(ZapTable table, int modelIndex) {
            List<javax.swing.table.TableColumn> columns =
                    ((DefaultTableColumnModelExt) table.columnModel).getColumns(true);
            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i).getModelIndex() == modelIndex) {
                    return columns.get(i);
                }
            }
            return null;
        }

        private void hideInvisibleColumns(ZapTable table) {
            List<javax.swing.table.TableColumn> columns =
                    ((DefaultTableColumnModelExt) table.columnModel).getColumns(true);
            for (int i = 0; i < columns.size(); i++) {
                javax.swing.table.TableColumn column = columns.get(i);
                TableColumnConfig meta = findColumnConfigByIndex(column.getModelIndex());
                if (meta == null) {
                    table.getColumnExt(column.getIdentifier()).setVisible(false);
                }
            }
        }

        private TableColumnConfig findColumnByName(String name) {
            for (TableColumnConfig t : this.columnConfigs) {
                if (t.getName().equals(name)) {
                    return t;
                }
            }
            return null;
        }

        private TableColumnConfig findColumnConfigByIndex(int modelIndex) {
            for (TableColumnConfig t : this.columnConfigs) {
                if (t.getModelIndex() == modelIndex) {
                    return t;
                }
            }
            return null;
        }

        public static TableColumnConfiguration loadFromConfig(String persistanceIdentifier) {
            FileConfiguration config = Model.getSingleton().getOptionsParam().getConfig();

            TableColumnConfiguration tableColumnConfig = new TableColumnConfiguration();
            int i = 0;
            while (true) {
                String elementBaseKey = getElementBaseKey(persistanceIdentifier, i);
                Object columnName = config.getProperty(elementBaseKey + COLUMN_NAME);
                Object columnIndex = config.getProperty(elementBaseKey + COLUMN_INDEX);
                Object modelIndex = config.getProperty(elementBaseKey + COLUMN_MODEL_INDEX);
                if (StringUtils.isEmpty((String) columnName)) {
                    break;
                }
                tableColumnConfig.addColumn(
                        new TableColumnConfig(
                                columnName.toString(),
                                Integer.parseInt(columnIndex.toString()),
                                Integer.parseInt(modelIndex.toString())));
                i++;
            }
            if (tableColumnConfig.getColumnConfigs().size() == 0) {
                return null;
            }
            return tableColumnConfig;
        }

        private static String getElementBaseKey(String persistanceIdentifier, int index) {
            return COLUMN_CONFIGURATION + persistanceIdentifier + COLUMN + "(" + index + ").";
        }

        private static FileConfiguration getConfig() {
            return Model.getSingleton().getOptionsParam().getConfig();
        }

        public void saveToConfig(String persistanceIdentifier) {

            clearConfigSection(persistanceIdentifier);
            for (int i = 0; i < columnConfigs.size(); i++) {
                TableColumnConfig column = columnConfigs.get(i);
                String elementBaseKey = getElementBaseKey(persistanceIdentifier, i);
                getConfig().setProperty(elementBaseKey + COLUMN_NAME, column.getName());
                getConfig().setProperty(elementBaseKey + COLUMN_INDEX, column.getIndex());
                getConfig()
                        .setProperty(elementBaseKey + COLUMN_MODEL_INDEX, column.getModelIndex());
            }
        }

        private static void clearConfigSection(String persistanceIdentifier) {
            TableColumnConfiguration tableColumnConfig = loadFromConfig(persistanceIdentifier);
            if (tableColumnConfig == null) {
                return;
            }
            HierarchicalConfiguration config = (HierarchicalConfiguration) getConfig();
            config.clearTree(COLUMN_CONFIGURATION + persistanceIdentifier);
        }
    }

    private static class TableColumnConfig {
        private String name;
        private int index;
        private int modelIndex;

        TableColumnConfig(String name, int index, int modelIndex) {
            this.setName(name);
            this.setIndex(index);
            this.setModelIndex(modelIndex);
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public int getModelIndex() {
            return modelIndex;
        }

        public void setModelIndex(int modelIndex) {
            this.modelIndex = modelIndex;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            TableColumnConfig that = (TableColumnConfig) o;

            if (index != that.index) {
                return false;
            }
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            int result = name.hashCode();
            result = 31 * result + index;
            return result;
        }
    }
}
