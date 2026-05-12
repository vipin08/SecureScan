package org.zaproxy.zap.extension.ascan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Plugin;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.core.scanner.Plugin.AttackStrength;
import org.parosproxy.paros.core.scanner.PluginFactory;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.view.StatusUI;

@SuppressWarnings("serial")
public class CategoryTableModel extends DefaultTableModel {

    private static final long serialVersionUID = 1L;
    private Map<String, String> i18nToStr = null;

    private static final String[] columnNames = {
        Constant.messages.getString("ascan.policy.table.testname"),
        Constant.messages.getString("ascan.policy.table.threshold"),
        Constant.messages.getString("ascan.policy.table.strength"),
        Constant.messages.getString("ascan.policy.table.status")
    };

    private static final int STATUS_COLUMN_IDX = 3;

    private List<PluginWrapper> listTestCategory;

    private PluginFactory pluginFactory;
    private int category;
    private AlertThreshold defaultThreshold;

    public CategoryTableModel() {}

    public void setTable(
            int category, PluginFactory pluginFactory, AlertThreshold defaultThreshold) {

        listTestCategory.clear();
        this.pluginFactory = pluginFactory;
        this.category = category;
        this.defaultThreshold = defaultThreshold;
        for (Plugin test : pluginFactory.getAllPlugin()) {
            if (test.getCategory() == category) {
                listTestCategory.add(
                        new PluginWrapper(test, View.getSingleton().getStatusUI(test.getStatus())));
            }
        }
        fireTableDataChanged();
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == STATUS_COLUMN_IDX) {
            return StatusUI.class;
        }
        return String.class;
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0: 
                return false;
            case 1: 
                return true;
            case 2: 
                return true;
            case STATUS_COLUMN_IDX:
                return false;
            default:
                return false;
        }
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        Plugin test = listTestCategory.get(row).getPlugin();
        switch (col) {
            case 0:
                break;
            case 1:
                AlertThreshold af = AlertThreshold.valueOf(i18nToStr((String) value));
                boolean enable = !AlertThreshold.OFF.equals(af);
                if (test.isEnabled() != enable) {
                    if (enable) {
                        String[] dependencies = test.getDependency();
                        if (dependencies != null && dependencies.length != 0) {
                            List<Plugin> allDeps = new ArrayList<>(dependencies.length);
                            if (!pluginFactory.addAllDependencies(test, allDeps)) {
                                View.getSingleton()
                                        .showWarningDialog(
                                                Constant.messages.getString(
                                                        "ascan.policy.unfulfilled.dependencies"));
                                return;
                            }

                            List<Plugin> disabledDependencies = new ArrayList<>();
                            for (Plugin plugin : allDeps) {
                                if (!plugin.isEnabled()) {
                                    disabledDependencies.add(plugin);
                                }
                            }

                            if (!disabledDependencies.isEmpty()) {
                                setPluginsEnabled(disabledDependencies, true);
                            }
                        }
                    } else {
                        List<Plugin> enabledDependents = new ArrayList<>();
                        for (Plugin plugin : pluginFactory.getDependentPlugins(test)) {
                            if (plugin.isEnabled()) {
                                enabledDependents.add(plugin);
                            }
                        }

                        if (!enabledDependents.isEmpty()) {
                            setPluginsEnabled(enabledDependents, false);
                        }
                    }
                }

                test.setAlertThreshold(af);
                test.setEnabled(enable);
                fireTableCellUpdated(row, col);

                break;
            case 2:
                test.setAttackStrength(AttackStrength.valueOf(i18nToStr((String) value)));
                fireTableCellUpdated(row, col);
                break;
        }
    }

    private void setPluginsEnabled(List<Plugin> plugins, boolean enabled) {
        AlertThreshold alertThreshold = enabled ? defaultThreshold : AlertThreshold.OFF;
        for (Plugin plugin : plugins) {
            plugin.setEnabled(enabled);
            plugin.setAlertThreshold(alertThreshold);

            if (plugin.getCategory() == category) {
                int rowDep = getPluginRow(plugin);
                if (rowDep != -1) {
                    fireTableCellUpdated(rowDep, 1);
                }
            }
        }
    }

    private int getPluginRow(Plugin plugin) {
        for (int i = 0; i < listTestCategory.size(); i++) {
            if (plugin.equals(listTestCategory.get(i).getPlugin())) {
                return i;
            }
        }
        return -1;
    }

    private String strToI18n(String str) {

        return Constant.messages.getString("ascan.policy.level." + str.toLowerCase(Locale.ROOT));
    }

    private String i18nToStr(String str) {

        if (i18nToStr == null) {
            i18nToStr = new HashMap<>();
            for (AlertThreshold at : AlertThreshold.values()) {
                i18nToStr.put(this.strToI18n(at.name()), at.name());
            }
            for (AttackStrength as : AttackStrength.values()) {
                i18nToStr.put(this.strToI18n(as.name()), as.name());
            }
        }
        return i18nToStr.get(str);
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public int getRowCount() {
        return getTestList().size();
    }

    @Override
    public Object getValueAt(int row, int col) {
        PluginWrapper wrapper = listTestCategory.get(row);
        switch (col) {
            case 0:
                return wrapper.getPlugin().getDisplayName();
            case 1:
                if (!wrapper.getPlugin().isEnabled()) {
                    return AlertThreshold.OFF;
                }
                return strToI18n(wrapper.getPlugin().getAlertThreshold(true).name());
            case 2:
                return strToI18n(wrapper.getPlugin().getAttackStrength(true).name());
            case STATUS_COLUMN_IDX:
                return wrapper.getStatus();
            default:
                return "";
        }
    }

    private List<PluginWrapper> getTestList() {
        if (listTestCategory == null) {
            listTestCategory = new ArrayList<>();
        }
        return listTestCategory;
    }

    private static class PluginWrapper {

        private final Plugin plugin;
        private final StatusUI status;

        public PluginWrapper(Plugin plugin, StatusUI status) {
            this.plugin = plugin;
            this.status = status;
        }

        public Plugin getPlugin() {
            return plugin;
        }

        public StatusUI getStatus() {
            return status;
        }
    }
}
