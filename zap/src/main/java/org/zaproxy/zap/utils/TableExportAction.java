package org.zaproxy.zap.utils;

import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.view.widgets.WritableFileChooser;

public class TableExportAction<T extends JTable> extends AbstractAction {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER = LogManager.getLogger(TableExportAction.class);

    private static final String CSV_EXTENSION = ".csv";

    private static String defaultText;

    private static Icon defaultIcon;

    private T exportTable;

    public TableExportAction(T table) {
        this(table, getDefaultText(), getDefaultIcon());
    }

    public TableExportAction(T table, String name) {
        this(table, name, getDefaultIcon());
    }

    public TableExportAction(T table, String name, Icon icon) {
        super(name, icon);
        exportTable = table;
    }

    public static String getDefaultText() {
        if (defaultText == null) {
            defaultText = Constant.messages.getString("export.button.name");
        }
        return defaultText;
    }

    public static Icon getDefaultIcon() {
        if (defaultIcon == null) {
            defaultIcon =
                    DisplayUtils.getScaledIcon(
                            TableExportAction.class.getResource("/resource/icon/16/115.png"));
        }
        return defaultIcon;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        WritableFileChooser chooser =
                new WritableFileChooser(Model.getSingleton().getOptionsParam().getUserDirectory()) {

                    private static final long serialVersionUID = 1L;

                    @Override
                    public void approveSelection() {
                        File file = getSelectedFile();
                        if (file != null) {
                            String filePath = file.getAbsolutePath();
                            if (!filePath.toLowerCase(Locale.ROOT).endsWith(CSV_EXTENSION)) {
                                setSelectedFile(new File(filePath + CSV_EXTENSION));
                            }
                        }

                        super.approveSelection();
                    }
                };

        chooser.setSelectedFile(
                new File(Constant.messages.getString("export.button.default.filename")));
        if (chooser.showSaveDialog(View.getSingleton().getMainFrame())
                == WritableFileChooser.APPROVE_OPTION) {
            boolean success = true;
            try (CSVPrinter pw =
                    new CSVPrinter(
                            Files.newBufferedWriter(
                                    chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8),
                            CSVFormat.DEFAULT)) {
                pw.printRecord(getColumnNames());
                int rowCount = getTable().getRowCount();
                for (int row = 0; row < rowCount; row++) {
                    pw.printRecord(getRowCells(row));
                }
            } catch (Exception ex) {
                success = false;
                JOptionPane.showMessageDialog(
                        View.getSingleton().getMainFrame(),
                        Constant.messages.getString("export.button.error")
                                + "\n"
                                + ex.getMessage());
                LOGGER.error("Export Failed: {}", ex.getMessage(), ex);
            }

            if (success) {
                JOptionPane.showMessageDialog(
                        View.getSingleton().getMainFrame(),
                        Constant.messages.getString("export.button.success"));
            }
        }
    }

    protected List<String> getColumnNames() {
        List<String> columnNamesList = new ArrayList<>();
        for (int col = 0; col < getTable().getColumnCount(); col++) {
            columnNamesList.add(
                    getTable().getColumnModel().getColumn(col).getHeaderValue().toString());
        }
        return columnNamesList;
    }

    protected List<Object> getRowCells(int row) {
        List<Object> cells = new ArrayList<>();
        for (int col = 0; col < getTable().getColumnCount(); col++) {
            Object value = getTable().getValueAt(row, col);
            cells.add(value == null ? "" : value.toString());
        }
        return cells;
    }

    protected T getTable() {
        return exportTable;
    }

    public void setTable(T table) {
        this.exportTable = table;
    }
}
