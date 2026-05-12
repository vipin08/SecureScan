package org.zaproxy.zap.extension.httppanel.view.posttable;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.table.AbstractTableModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;

public class RequestPostTableModel extends AbstractTableModel {

    private static final long serialVersionUID = -3239987476977015394L;
    private static final String[] columnNames = {
        Constant.messages.getString("http.panel.view.table.paramName"),
        Constant.messages.getString("http.panel.view.table.paramValue")
    }; 
    private static final Pattern pSeparator = Pattern.compile("([^=&]+)[=]([^=&]*)");
    private Vector<String[]> listPair = new Vector<>();
    private boolean editable = true;
    private boolean isChanged = false;

    private static final Logger LOGGER = LogManager.getLogger(RequestPostTableModel.class);

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public RequestPostTableModel() {
        super();
    }

    @Override
    public int getColumnCount() {
        return 2;
    }

    @Override
    public int getRowCount() {
        return listPair.size();
    }

    @Override
    public Object getValueAt(int row, int col) {
        String[] cell = listPair.get(row);
        return cell[col];
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    public synchronized void setText(String body) {
        isChanged = false;
        listPair.clear();
        String name = null;
        String value = null;
        Matcher matcher = pSeparator.matcher(body);

        int cnt = 0;

        while (matcher.find()) {
            cnt++;
            String[] cell = new String[2];
            try {
                name = URLDecoder.decode(matcher.group(1), "8859_1");
                value = URLDecoder.decode(matcher.group(2), "8859_1");
                cell[0] = name;
                cell[1] = value;
                listPair.add(cell);
            } catch (UnsupportedEncodingException | IllegalArgumentException e) {

                LOGGER.error(e.getMessage(), e);
            }
        }

        if (cnt == 0) {
            if (body.isEmpty()) {
                if (editable) {

                    listPair.add(new String[] {"", ""});
                }
            }
        } else {
            if (editable) {

                listPair.add(new String[] {"", ""});
            }
        }

        fireTableDataChanged();
    }

    public synchronized String getText() {
        StringBuilder sb = new StringBuilder();
        boolean hasValues = false;

        for (String[] cell : listPair) {
            try {
                String name = URLEncoder.encode(cell[0], "UTF8");
                String value = URLEncoder.encode(cell[1], "UTF8");

                if (name.length() > 0) {
                    if (hasValues) {
                        sb.append('&');
                    }
                    sb.append(name);
                    sb.append('=');
                    sb.append(value);

                    hasValues = true;
                }
            } catch (UnsupportedEncodingException | IllegalArgumentException e) {

                LOGGER.error(e.getMessage(), e);
            }
        }
        return sb.toString();
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return isEditable();
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        if (row < listPair.size() - 1) {
            String[] cells = listPair.get(row);
            cells[col] = (String) value;

            fireTableCellUpdated(row, col);
            isChanged = true;
        } else {
            if (!value.equals("")) {
                String[] cells = listPair.get(row);
                cells[col] = (String) value;

                String[] nCells = {"", ""};
                listPair.add(nCells);

                fireTableCellUpdated(row, col);
                isChanged = true;
            }
        }
    }

    public boolean hasChanged() {
        return isChanged;
    }
}
