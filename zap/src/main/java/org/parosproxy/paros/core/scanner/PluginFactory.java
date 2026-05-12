package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.configuration.BaseConfiguration;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.zaproxy.zap.control.ExtensionFactory;

public class PluginFactory {

    private static final Logger LOGGER = LogManager.getLogger(PluginFactory.class);
    private static List<AbstractPlugin> loadedPlugins = null;
    private static Map<Integer, Plugin> mapLoadedPlugins;

    private List<Plugin> listAllPlugin = new ArrayList<>();
    private LinkedHashMap<Integer, Plugin> mapAllPlugin =
            new LinkedHashMap<>(); 
    private LinkedHashMap<String, Plugin> mapAllPluginOrderCodeName =
            new LinkedHashMap<>(); 
    private List<Plugin> listPending = new ArrayList<>();
    private List<Plugin> listRunning = new ArrayList<>();
    private List<Plugin> listCompleted = new ArrayList<>();
    private int totalPluginToRun = 0;
    private boolean init = false;
    private Configuration config;
    private boolean locked;

    public PluginFactory() {
        super();
        HierarchicalConfiguration configuration = new HierarchicalConfiguration();
        configuration.setDelimiterParsingDisabled(true);
        config = configuration;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    private static synchronized void initPlugins() {
        if (loadedPlugins == null) {
            init(true);
        }
    }

    static void init(boolean includeAddOns) {
        loadedPlugins = new ArrayList<>();
        if (includeAddOns) {
            loadedPlugins.addAll(ExtensionFactory.getAddOnLoader().getActiveScanRules());
        }

        Collections.sort(loadedPlugins, riskComparator);

        mapLoadedPlugins = new HashMap<>();
        for (Plugin plugin : loadedPlugins) {
            checkPluginId(plugin);
            mapLoadedPlugins.put(plugin.getId(), plugin);
        }
    }

    private static void checkPluginId(Plugin plugin) {
        if (plugin.getId() == -1) {
            LOGGER.error(
                    "The active scan rule [{}] does not have a defined ID.",
                    plugin.getClass().getCanonicalName());
        }
    }

    public static Plugin getLoadedPlugin(int id) {
        initPlugins();
        return mapLoadedPlugins.get(id);
    }

    private static List<AbstractPlugin> getLoadedPlugins() {
        if (loadedPlugins == null) {
            initPlugins();
        }
        return loadedPlugins;
    }

    public static boolean isPluginLoaded(AbstractPlugin plugin) {
        if (loadedPlugins == null) {
            return false;
        }
        return isPluginLoadedImpl(plugin);
    }

    private static boolean isPluginLoadedImpl(AbstractPlugin plugin) {
        for (AbstractPlugin otherPlugin : getLoadedPlugins()) {
            if (otherPlugin == plugin) {
                return true;
            }
        }
        return false;
    }

    public static void loadedPlugin(AbstractPlugin plugin) {
        if (!isPluginLoadedImpl(plugin)) {
            checkPluginId(plugin);
            getLoadedPlugins().add(plugin);
            mapLoadedPlugins.put(plugin.getId(), plugin);
            Collections.sort(loadedPlugins, riskComparator);
        }
    }

    public static void unloadedPlugin(AbstractPlugin plugin) {
        if (loadedPlugins == null) {
            return;
        }
        for (Iterator<AbstractPlugin> it = getLoadedPlugins().iterator(); it.hasNext(); ) {
            if (it.next() == plugin) {
                it.remove();
                mapLoadedPlugins.remove(plugin.getId());
                return;
            }
        }
    }

    private static final Comparator<AbstractPlugin> riskComparator =
            new Comparator<>() {
                @Override
                public int compare(AbstractPlugin e1, AbstractPlugin e2) {

                    int res = e1.getStatus().compareTo(e2.getStatus());
                    if (res != 0) {
                        return -res;
                    }

                    if (e1.getRisk() > e2.getRisk()) {

                        return -1;

                    } else if (e1.getRisk() < e2.getRisk()) {
                        return 1;

                    } else {

                        if (e1.getId() < e2.getId()) {

                            return -1;

                        } else if (e1.getId() > e2.getId()) {
                            return 1;

                        } else {
                            return 0;
                        }
                    }
                }
            };

    public void reset() {
        Iterator<Plugin> iterator;
        Plugin plugin;
        synchronized (mapAllPlugin) {
            this.listPending.clear();
            this.listRunning.clear();
            this.listCompleted.clear();

            iterator = mapAllPlugin.values().iterator();
            while (iterator.hasNext()) {

                plugin = iterator.next();
                if (plugin.isEnabled()) {
                    enableDependency(plugin);
                }
            }

            iterator = mapAllPlugin.values().iterator();
            while (iterator.hasNext()) {

                plugin = iterator.next();
                if (plugin.isEnabled()) {
                    addAllDependencies(plugin, listPending);
                    if (!listPending.contains(plugin)) {
                        listPending.add(plugin);
                    }
                }
            }

            totalPluginToRun = listPending.size();
        }
        this.init = true;
    }

    private void enableDependency(Plugin plugin) {

        String[] dependency = plugin.getDependency();
        if (dependency == null || dependency.length == 0) {
            return;
        }

        List<Plugin> dependencies = new ArrayList<>(dependency.length);
        if (addAllDependencies(plugin, dependencies)) {
            for (Plugin dep : dependencies) {
                if (!dep.isEnabled()) {
                    dep.setEnabled(true);
                }
            }
        } else {
            plugin.setEnabled(false);
            plugin.setAlertThreshold(Plugin.AlertThreshold.OFF);
            LOGGER.warn(
                    "Disabled scanner '{}' because of unfulfilled dependencies.", plugin.getName());
        }
    }

    public boolean hasAllDependenciesAvailable(Plugin plugin) {
        List<Plugin> deps = new ArrayList<>();
        return addAllDependencies(plugin, deps);
    }

    public boolean addAllDependencies(Plugin plugin, List<Plugin> to) {
        String[] dependencies = plugin.getDependency();
        if (dependencies == null || dependencies.length == 0) {
            return true;
        }

        boolean allDepsAvailable = true;
        List<String> deps = new ArrayList<>(Arrays.asList(dependencies));
        for (String dependency : deps) {
            Plugin pluginDep = mapAllPluginOrderCodeName.get(dependency);
            if (pluginDep == null) {
                allDepsAvailable = false;
            } else if (!to.contains(pluginDep)) {
                allDepsAvailable &= addAllDependencies(pluginDep, to);
                to.add(pluginDep);
            }
        }
        return allDepsAvailable;
    }

    public List<Plugin> getDependentPlugins(Plugin plugin) {
        List<Plugin> dependentPlugins = new ArrayList<>();
        addDependentPlugins(plugin.getCodeName(), dependentPlugins);
        return dependentPlugins;
    }

    private void addDependentPlugins(String pluginName, List<Plugin> to) {
        for (Plugin plugin : listAllPlugin) {
            String[] dependencies = plugin.getDependency();
            if (dependencies != null && dependencies.length != 0) {
                if (Arrays.asList(dependencies).contains(pluginName) && !to.contains(plugin)) {
                    to.add(plugin);
                    addDependentPlugins(plugin.getCodeName(), to);
                }
            }
        }
    }

    public List<Plugin> getDependencies(Plugin plugin) {
        String[] dependencies = plugin.getDependency();
        if (dependencies == null || dependencies.length == 0) {
            return Collections.emptyList();
        }

        List<String> deps = new ArrayList<>(Arrays.asList(dependencies));
        List<Plugin> depsPlugins = new ArrayList<>(deps.size());
        for (String dependency : deps) {
            Plugin pluginDep = mapAllPluginOrderCodeName.get(dependency);
            if (pluginDep != null) {
                depsPlugins.add(pluginDep);
            }
        }
        return depsPlugins;
    }

    public synchronized void loadAllPlugin(Configuration config) {
        LOGGER.debug("loadAllPlugin");
        this.config = config;

        synchronized (mapAllPlugin) {
            mapAllPlugin.clear();
            listAllPlugin.clear();
            mapAllPluginOrderCodeName.clear();

            for (int i = 0; i < getLoadedPlugins().size(); i++) {

                try {
                    Plugin loadedPlugin = getLoadedPlugins().get(i);
                    if (!loadedPlugin.isVisible()) {
                        LOGGER.info("Plugin {} not visible", loadedPlugin.getName());
                        continue;
                    }

                    if (loadedPlugin.isDepreciated()) {

                        LOGGER.info("Plugin {} deprecated", loadedPlugin.getName());
                        continue;
                    }

                    if (!canAddPlugin(mapAllPlugin, loadedPlugin)) {
                        continue;
                    }

                    boolean disable =
                            locked && !config.getKeys("plugins.p" + loadedPlugin.getId()).hasNext();

                    Plugin plugin = createNewPlugin(loadedPlugin, config);
                    if (disable) {
                        plugin.setAlertThreshold(AlertThreshold.OFF);
                    }

                    LOGGER.debug(
                            "loaded plugin {} with: Threshold={} Strength={}",
                            plugin.getName(),
                            plugin.getAlertThreshold().name(),
                            plugin.getAttackStrength());

                    mapAllPlugin.put(plugin.getId(), plugin);
                    mapAllPluginOrderCodeName.put(plugin.getCodeName(), plugin);

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
            Iterator<Plugin> iterator = mapAllPlugin.values().iterator();
            while (iterator.hasNext()) {
                listAllPlugin.add(iterator.next());
            }
        }
    }

    private static Plugin createNewPlugin(Plugin plugin, Configuration config)
            throws ReflectiveOperationException {
        Plugin newPlugin = plugin.getClass().getDeclaredConstructor().newInstance();
        newPlugin.setConfig(new BaseConfiguration());
        plugin.cloneInto(newPlugin);

        newPlugin.setConfig(config);
        newPlugin.createParamIfNotExist();
        newPlugin.loadFrom(config);
        return newPlugin;
    }

    private static boolean canAddPlugin(Map<Integer, Plugin> plugins, Plugin plugin) {
        Plugin existingPlugin = plugins.get(plugin.getId());
        if (existingPlugin == null) {
            return true;
        }

        if (existingPlugin.getName().equals(plugin.getName())) {
            if (existingPlugin.getStatus().compareTo(plugin.getStatus()) > 0) {
                LOGGER.info(
                        "Ignoring (apparently) less stable scanner version, id={}, ExistingPlugin[Status={}, Class={}], LessStablePlugin[Status={}, Class={}]",
                        plugin.getId(),
                        existingPlugin.getStatus(),
                        existingPlugin.getClass().getCanonicalName(),
                        plugin.getStatus(),
                        plugin.getClass().getCanonicalName());
                return false;
            }

            if (existingPlugin.getStatus() != plugin.getStatus()) {
                LOGGER.info(
                        "Replacing existing scanner with (apparently) stabler version, id={}, ExistingPlugin[Status={}, Class={}], StablerPlugin[Status={}, Class={}]",
                        plugin.getId(),
                        existingPlugin.getStatus(),
                        existingPlugin.getClass().getCanonicalName(),
                        plugin.getStatus(),
                        plugin.getClass().getCanonicalName());
                return true;
            }
        }

        LOGGER.error(
                "Duplicate id {} {} {}",
                plugin.getId(),
                plugin.getClass().getCanonicalName(),
                existingPlugin.getClass().getCanonicalName());
        return true;
    }

    public synchronized void loadFrom(PluginFactory pf) {
        LOGGER.debug("loadFrom {}", pf.listAllPlugin.size());
        for (Plugin plugin : pf.listAllPlugin) {
            Plugin p = this.mapAllPlugin.get(plugin.getId());
            if (p != null) {
                plugin.cloneInto(p);
            }
        }
    }

    public List<Plugin> getAllPlugin() {
        return listAllPlugin;
    }

    @Override
    public PluginFactory clone() {
        PluginFactory clone = new PluginFactory();
        Plugin pluginCopy;
        for (Plugin plugin : listAllPlugin) {
            try {
                pluginCopy = plugin.getClass().getDeclaredConstructor().newInstance();
                pluginCopy.setConfig(clone.config);
                plugin.cloneInto(pluginCopy);
                clone.addPlugin(pluginCopy);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return clone;
    }

    public boolean addPlugin(String name) {
        try {
            Class<?> c = ExtensionFactory.getAddOnLoader().loadClass(name);
            Plugin plugin = (AbstractPlugin) c.getDeclaredConstructor().newInstance();

            boolean duplicatedId = mapAllPlugin.get(plugin.getId()) != null;
            if (this.addPlugin(plugin)) {
                LOGGER.info("loaded plugin {}", plugin.getName());
                if (duplicatedId) {
                    LOGGER.error(
                            "Duplicate id {} {}",
                            plugin.getName(),
                            mapAllPlugin.get(plugin.getId()).getName());
                }
                return true;
            }

            if (!plugin.isVisible()) {
                LOGGER.info("Plugin {} not visible", plugin.getName());
                return false;
            }

            if (plugin.isDepreciated()) {
                LOGGER.info("Plugin {} deprecated", plugin.getName());
                return false;
            }
            return false;
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            return false;
        }
    }

    private boolean addPlugin(Plugin plugin) {
        listAllPlugin.add(plugin);
        plugin.setConfig(this.config);

        plugin.createParamIfNotExist();
        if (!plugin.isVisible()) {
            return false;
        }

        if (plugin.isDepreciated()) {
            return false;
        }

        mapAllPlugin.put(plugin.getId(), plugin);
        mapAllPluginOrderCodeName.put(plugin.getCodeName(), plugin);

        return true;
    }

    public boolean removePlugin(String className) {
        for (int i = 0; i < listAllPlugin.size(); i++) {
            Plugin plugin = listAllPlugin.get(i);
            if (plugin.getClass().getName().equals(className)) {
                listAllPlugin.remove(plugin);
                mapAllPlugin.remove(plugin.getId());
                mapAllPluginOrderCodeName.remove(plugin.getCodeName());
                return true;
            }
        }

        return false;
    }

    public Plugin getPlugin(int id) {

        return mapAllPlugin.get(id);
    }

    public void setAllPluginEnabled(boolean enabled) {
        for (int i = 0; i < listAllPlugin.size(); i++) {

            Plugin plugin = listAllPlugin.get(i);
            plugin.setEnabled(enabled);
        }
    }

    synchronized boolean existPluginToRun() {
        if (!init) {
            this.reset();
        }
        if (probeNextPlugin() != null) {
            return true;
        }

        if (!listPending.isEmpty() || !listRunning.isEmpty()) {
            return true;
        }

        return false;
    }

    private Plugin probeNextPlugin() {
        Plugin plugin = null;
        int i = 0;
        while (i < listPending.size()) {

            plugin = listPending.get(i);
            if (isAllDependencyCompleted(plugin)) {
                return plugin;
            }
            i++;
        }

        return null;
    }

    synchronized Plugin nextPlugin() {
        if (!init) {
            this.reset();
        }

        Plugin plugin = probeNextPlugin();
        if (plugin == null) {
            return null;
        }

        listPending.remove(plugin);
        plugin.setTimeStarted();
        listRunning.add(plugin);

        return plugin;
    }

    private boolean isAllDependencyCompleted(Plugin plugin) {

        String[] dependency = plugin.getDependency();
        if (dependency == null || dependency.length == 0) {
            return true;
        }

        synchronized (listCompleted) {
            for (int i = 0; i < dependency.length; i++) {
                boolean isFound = false;
                for (int j = 0; j < listCompleted.size() && !isFound; j++) {

                    Plugin completed = listCompleted.get(j);
                    if (completed.getCodeName().equalsIgnoreCase(dependency[i])) {
                        isFound = true;
                    }
                }

                if (!isFound) {
                    return false;
                }
            }
        }

        return true;
    }

    public void saveTo(Configuration conf) throws ConfigurationException {
        for (Plugin plugin : listAllPlugin) {
            plugin.saveTo(conf);
        }
    }

    public void loadFrom(Configuration config) throws ConfigurationException {
        for (Plugin plugin : listAllPlugin) {
            plugin.loadFrom(config);
        }
    }

    synchronized void setRunningPluginCompleted(Plugin plugin) {
        if (listRunning.remove(plugin)) {
            Plugin completedPlugin = mapAllPlugin.get(plugin.getId());
            listCompleted.add(completedPlugin);
            completedPlugin.setTimeFinished();
        }
    }

    boolean isRunning(Plugin plugin) {
        return listRunning.contains(plugin);
    }

    int totalPluginToRun() {
        return totalPluginToRun;
    }

    int totalPluginCompleted() {
        return listCompleted.size();
    }

    List<Plugin> getPending() {
        return this.listPending;
    }

    List<Plugin> getRunning() {
        return this.listRunning;
    }

    List<Plugin> getCompleted() {
        return this.listCompleted;
    }

    public int getEnabledPluginCount() {
        int count = 0;
        for (Plugin plugin : listAllPlugin) {
            if (plugin.isEnabled()) {
                count++;
            }
        }
        return count;
    }
}
