package org.zaproxy.zap.extension.script;

import java.awt.EventQueue;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.table.AbstractTableModel;
import javax.swing.tree.TreeNode;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdesktop.swingx.JXTable;
import org.parosproxy.paros.CommandLine;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.CommandLineArgument;
import org.parosproxy.paros.extension.CommandLineListener;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.utils.ThreadUtils;

public class ExtensionScript extends ExtensionAdaptor implements CommandLineListener {

    public static final int EXTENSION_ORDER = 60;
    public static final String NAME = "ExtensionScript";

    @Deprecated public static final ImageIcon ICON = View.isInitialised() ? getScriptIcon() : null;

    public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    private static ImageIcon scriptIcon;

    public static final String SCRIPTS_DIR = "scripts";
    public static final String TEMPLATES_DIR = SCRIPTS_DIR + File.separator + "templates";
    private static final String LANG_ENGINE_SEP = " : ";

    @Deprecated
    protected static final String SCRIPT_CONSOLE_HOME_PAGE =
            "https:

    protected static final String SCRIPT_NAME_ATT = "zap.script.name";

    public static final String TYPE_HTTP_SENDER = "httpsender";
    public static final String TYPE_PROXY = "proxy";
    public static final String TYPE_STANDALONE = "standalone";
    public static final String TYPE_TARGETED = "targeted";

    private ScriptEngineManager mgr = new ScriptEngineManager();
    private ScriptParam scriptParam = null;
    private OptionsScriptPanel optionsScriptPanel = null;

    private ScriptTreeModel treeModel = null;
    private List<ScriptEngineWrapper> engineWrappers = new ArrayList<>();
    private Map<String, ScriptType> typeMap = new HashMap<>();
    private ProxyListenerScript proxyListener = null;
    private HttpSenderScriptListener httpSenderScriptListener;

    private List<ScriptEventListener> listeners = new ArrayList<>();
    private MultipleWriters writers = new MultipleWriters();
    private ScriptUI scriptUI = null;

    private CommandLineArgument[] arguments = new CommandLineArgument[1];
    private static final int ARG_SCRIPT_IDX = 0;

    private static final Logger LOGGER = LogManager.getLogger(ExtensionScript.class);

    private boolean shouldLoadScriptsOnScriptTypeRegistration;

    private List<File> trackedDirs = Collections.synchronizedList(new ArrayList<>());

    private List<ScriptOutputListener> outputListeners = new CopyOnWriteArrayList<>();

    public ExtensionScript() {
        super(NAME);
        this.setOrder(EXTENSION_ORDER);

        ScriptEngine se = mgr.getEngineByName("ECMAScript");
        if (se != null) {
            this.registerScriptEngineWrapper(new JavascriptEngineWrapper(se.getFactory()));
        }
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("script.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        this.registerScriptType(
                new ScriptType(
                        TYPE_PROXY,
                        "script.type.proxy",
                        createIcon("/resource/icon/16/script-proxy.png"),
                        true));
        this.registerScriptType(
                new ScriptType(
                        TYPE_STANDALONE,
                        "script.type.standalone",
                        createIcon("/resource/icon/16/script-standalone.png"),
                        false,
                        new String[] {ScriptType.CAPABILITY_APPEND}));
        this.registerScriptType(
                new ScriptType(
                        TYPE_TARGETED,
                        "script.type.targeted",
                        createIcon("/resource/icon/16/script-targeted.png"),
                        false));
        this.registerScriptType(
                new ScriptType(
                        TYPE_HTTP_SENDER,
                        "script.type.httpsender",
                        createIcon("/resource/icon/16/script-httpsender.png"),
                        true));

        extensionHook.addSessionListener(new ClearScriptVarsOnSessionChange());

        extensionHook.addProxyListener(this.getProxyListener());
        extensionHook.addHttpSenderListener(getHttpSenderScriptListener());
        extensionHook.addOptionsParamSet(getScriptParam());

        extensionHook.addCommandLine(getCommandLineArguments());

        if (hasView()) {
            extensionHook.getHookView().addOptionPanel(getOptionsScriptPanel());
        } else {

            this.addWriter(new PrintWriter(System.out));
        }
    }

    private ImageIcon createIcon(String resourcePath) {
        if (getView() == null) {
            return null;
        }
        return new ImageIcon(ExtensionScript.class.getResource(resourcePath));
    }

    private OptionsScriptPanel getOptionsScriptPanel() {
        if (optionsScriptPanel == null) {
            optionsScriptPanel = new OptionsScriptPanel(this);
        }
        return optionsScriptPanel;
    }

    private ProxyListenerScript getProxyListener() {
        if (this.proxyListener == null) {
            this.proxyListener = new ProxyListenerScript(this);
        }
        return this.proxyListener;
    }

    private HttpSenderScriptListener getHttpSenderScriptListener() {
        if (this.httpSenderScriptListener == null) {
            this.httpSenderScriptListener = new HttpSenderScriptListener(this);
        }
        return this.httpSenderScriptListener;
    }

    public List<String> getScriptingEngines() {
        List<String> engineNames = new ArrayList<>();
        List<ScriptEngineFactory> engines = mgr.getEngineFactories();
        for (ScriptEngineFactory engine : engines) {
            engineNames.add(engine.getLanguageName() + LANG_ENGINE_SEP + engine.getEngineName());
        }
        for (ScriptEngineWrapper sew : this.engineWrappers) {
            if (sew.isVisible() && !engines.contains(sew.getFactory())) {
                engineNames.add(sew.getLanguageName() + LANG_ENGINE_SEP + sew.getEngineName());
            }
        }

        Collections.sort(engineNames);
        return engineNames;
    }

    public void registerScriptEngineWrapper(ScriptEngineWrapper wrapper) {
        LOGGER.debug(
                "registerEngineWrapper {} : {}",
                wrapper.getLanguageName(),
                wrapper.getEngineName());
        this.engineWrappers.add(wrapper);

        setScriptEngineWrapper(getTreeModel().getScriptsNode(), wrapper, wrapper);
        setScriptEngineWrapper(getTreeModel().getTemplatesNode(), wrapper, wrapper);

        this.loadTemplates(wrapper);

        synchronized (trackedDirs) {
            String engineName =
                    wrapper.getLanguageName() + LANG_ENGINE_SEP + wrapper.getEngineName();
            for (File dir : trackedDirs) {
                for (ScriptType type : this.getScriptTypes()) {
                    addScriptsFromDir(dir, type, engineName, false);
                }
            }
        }

        if (scriptUI != null) {
            try {
                scriptUI.engineAdded(wrapper);
            } catch (Exception e) {
                LOGGER.error("An error occurred while notifying ScriptUI:", e);
            }
        }
    }

    private void setScriptEngineWrapper(
            ScriptNode baseNode,
            ScriptEngineWrapper engineWrapper,
            ScriptEngineWrapper newEngineWrapper) {
        for (@SuppressWarnings("unchecked")
                Enumeration<TreeNode> e = baseNode.depthFirstEnumeration();
                e.hasMoreElements(); ) {
            ScriptNode node = (ScriptNode) e.nextElement();
            if (node.getUserObject() != null && (node.getUserObject() instanceof ScriptWrapper)) {
                ScriptWrapper scriptWrapper = (ScriptWrapper) node.getUserObject();
                if (hasSameScriptEngine(scriptWrapper, engineWrapper)) {
                    scriptWrapper.setEngine(newEngineWrapper);
                    if (newEngineWrapper == null) {
                        if (scriptWrapper.isEnabled()) {
                            setEnabled(scriptWrapper, false);
                            scriptWrapper.setPreviouslyEnabled(true);
                        }
                    } else if (scriptWrapper.isPreviouslyEnabled()) {
                        setEnabled(scriptWrapper, true);
                        scriptWrapper.setPreviouslyEnabled(false);
                    }
                }
            }
        }
    }

    public static boolean hasSameScriptEngine(
            ScriptWrapper scriptWrapper, ScriptEngineWrapper engineWrapper) {
        if (scriptWrapper.getEngine() != null) {
            return scriptWrapper.getEngine() == engineWrapper;
        }

        return isSameScriptEngine(
                scriptWrapper.getEngineName(),
                engineWrapper.getEngineName(),
                engineWrapper.getLanguageName());
    }

    public static boolean isSameScriptEngine(
            String name, String engineName, String engineLanguage) {
        if (name == null) {
            return false;
        }

        if (name.indexOf(LANG_ENGINE_SEP) > 0) {
            if (name.equals(engineLanguage + LANG_ENGINE_SEP + engineName)) {
                return true;
            }
            return false;
        }

        return name.equals(engineName);
    }

    public void removeScriptEngineWrapper(ScriptEngineWrapper wrapper) {
        LOGGER.debug(
                "Removing script engine: {} : {}",
                wrapper.getLanguageName(),
                wrapper.getEngineName());
        if (this.engineWrappers.remove(wrapper)) {
            if (scriptUI != null) {
                try {
                    scriptUI.engineRemoved(wrapper);
                } catch (Exception e) {
                    LOGGER.error("An error occurred while notifying ScriptUI:", e);
                }
            }

            setScriptEngineWrapper(getTreeModel().getScriptsNode(), wrapper, null);
            processTemplatesOfRemovedEngine(getTreeModel().getTemplatesNode(), wrapper);
        }
    }

    private void processTemplatesOfRemovedEngine(
            ScriptNode baseNode, ScriptEngineWrapper engineWrapper) {
        @SuppressWarnings("unchecked")
        List<TreeNode> templateNodes = Collections.list(baseNode.depthFirstEnumeration());
        for (TreeNode tpNode : templateNodes) {
            ScriptNode node = (ScriptNode) tpNode;
            if (node.getUserObject() != null && (node.getUserObject() instanceof ScriptWrapper)) {
                ScriptWrapper scriptWrapper = (ScriptWrapper) node.getUserObject();
                if (hasSameScriptEngine(scriptWrapper, engineWrapper)) {
                    if (engineWrapper.isDefaultTemplate(scriptWrapper)) {
                        removeTemplate(scriptWrapper);
                    } else {
                        scriptWrapper.setEngine(null);
                        nodeStructureChanged(scriptWrapper);
                    }
                }
            }
        }
    }

    public ScriptEngineWrapper getEngineWrapper(String name) {
        ScriptEngineWrapper sew = getEngineWrapperImpl(name);
        if (sew == null) {
            throw new InvalidParameterException("No such engine: " + name);
        }
        return sew;
    }

    private ScriptEngineWrapper getEngineWrapperImpl(String name) {
        if (name != null && name.contains("Nashorn")) {

            name = "Graal.js";
        }

        for (ScriptEngineWrapper sew : this.engineWrappers) {
            if (isSameScriptEngine(name, sew.getEngineName(), sew.getLanguageName())) {
                return sew;
            }
        }

        List<ScriptEngineFactory> engines = mgr.getEngineFactories();
        ScriptEngine engine = null;
        for (ScriptEngineFactory e : engines) {
            if (isSameScriptEngine(name, e.getEngineName(), e.getLanguageName())) {
                engine = e.getScriptEngine();
                break;
            }
        }
        if (engine != null) {
            DefaultEngineWrapper dew = new DefaultEngineWrapper(engine.getFactory());
            this.registerScriptEngineWrapper(dew);
            return dew;
        }
        return null;
    }

    public String getEngineNameForExtension(String ext) {
        ScriptEngine engine = mgr.getEngineByExtension(ext);
        if (engine != null) {
            return engine.getFactory().getLanguageName()
                    + LANG_ENGINE_SEP
                    + engine.getFactory().getEngineName();
        }
        for (ScriptEngineWrapper sew : this.engineWrappers) {
            if (sew.getExtensions() != null) {
                for (String extn : sew.getExtensions()) {
                    if (ext.equals(extn)) {
                        return sew.getLanguageName() + LANG_ENGINE_SEP + sew.getEngineName();
                    }
                }
            }
        }
        return null;
    }

    protected ScriptParam getScriptParam() {
        if (this.scriptParam == null) {
            this.scriptParam = new ScriptParam();
        }
        return this.scriptParam;
    }

    public ScriptTreeModel getTreeModel() {
        if (this.treeModel == null) {
            this.treeModel = new ScriptTreeModel();
        }
        return this.treeModel;
    }

    public void registerScriptType(ScriptType type) {
        if (typeMap.containsKey(type.getName())) {
            throw new InvalidParameterException("ScriptType already registered: " + type.getName());
        }
        this.typeMap.put(type.getName(), type);
        this.getTreeModel().addType(type);

        if (shouldLoadScriptsOnScriptTypeRegistration) {
            addScripts(type);
            loadScriptTemplates(type);
        }

        synchronized (trackedDirs) {
            for (File dir : trackedDirs) {
                addScriptsFromDir(dir, type, null, false);
            }
        }
    }

    private void addScripts(ScriptType type) {
        for (ScriptWrapper script : this.getScriptParam().getScripts()) {
            if (!type.getName().equals(script.getTypeName())) {
                continue;
            }

            try {
                loadScript(script);
                addScript(script, false, false);
            } catch (MalformedInputException e) {
                LOGGER.warn(
                        "Failed to add script \"{}\", contains invalid character sequence (UTF-8).",
                        script.getName());
            } catch (InvalidParameterException | IOException e) {
                LOGGER.error("Failed to add script: {}", script.getName(), e);
            }
        }
    }

    @Deprecated
    public void removeScripType(ScriptType type) {
        removeScriptType(type);
    }

    public void removeScriptType(ScriptType type) {
        ScriptType scriptType = typeMap.remove(type.getName());
        if (scriptType != null) {
            getTreeModel().removeType(scriptType);
        }
    }

    public ScriptType getScriptType(String name) {
        return this.typeMap.get(name);
    }

    public Collection<ScriptType> getScriptTypes() {
        return typeMap.values();
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("script.desc");
    }

    private void refreshScript(ScriptWrapper script) {
        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.refreshScript(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    private void reloadIfChangedOnDisk(ScriptWrapper script) {
        if (script.hasChangedOnDisk() && !script.isChanged()) {
            try {
                LOGGER.debug(
                        "Reloading script as its been changed on disk {}",
                        script.getFile().getAbsolutePath());
                script.reloadScript();
            } catch (IOException e) {
                LOGGER.error("Failed to reload script {}", script.getFile().getAbsolutePath(), e);
            }
        }
    }

    public ScriptWrapper getScript(String name) {
        ScriptWrapper script = getScriptImpl(name);
        if (script != null) {
            refreshScript(script);
            reloadIfChangedOnDisk(script);
        }
        return script;
    }

    private ScriptWrapper getScriptImpl(String name) {
        return this.getTreeModel().getScript(name);
    }

    public ScriptNode addScript(ScriptWrapper script) {
        return this.addScript(script, true);
    }

    public ScriptNode addScript(ScriptWrapper script, boolean display) {
        return addScript(script, display, true);
    }

    private ScriptNode addScript(ScriptWrapper script, boolean display, boolean save) {
        if (script == null) {
            return null;
        }
        setEngine(script);
        ScriptNode node = this.getTreeModel().addScript(script);

        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.scriptAdded(script, display);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
        if (save && script.isLoadOnStart() && script.getFile() != null) {
            this.getScriptParam().addScript(script);
            this.getScriptParam().saveScripts();
        }
        return node;
    }

    private void logScriptEventListenerException(
            ScriptEventListener listener, ScriptWrapper script, Exception e) {
        String classname = listener.getClass().getCanonicalName();
        String scriptName = script.getName();
        LOGGER.error(
                "Error while notifying '{}' with script '{}', cause: {}",
                classname,
                scriptName,
                e.getMessage(),
                e);
    }

    public void saveScript(ScriptWrapper script) throws IOException {
        refreshScript(script);
        script.saveScript();
        this.setChanged(script, false);

        this.getScriptParam().removeScript(script);
        this.getScriptParam().addScript(script);
        this.getScriptParam().saveScripts();

        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.scriptSaved(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    public void removeScript(ScriptWrapper script) {
        script.setLoadOnStart(false);
        this.getScriptParam().removeScript(script);
        this.getScriptParam().saveScripts();
        this.getTreeModel().removeScript(script);
        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.scriptRemoved(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    public void removeTemplate(ScriptWrapper template) {
        this.getTreeModel().removeTemplate(template);
        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.templateRemoved(template);
            } catch (Exception e) {
                logScriptEventListenerException(listener, template, e);
            }
        }
    }

    public ScriptNode addTemplate(ScriptWrapper template) {
        return this.addTemplate(template, true);
    }

    public ScriptNode addTemplate(ScriptWrapper template, boolean display) {
        if (template == null) {
            return null;
        }
        ScriptNode node = this.getTreeModel().addTemplate(template);

        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.templateAdded(template, display);
            } catch (Exception e) {
                logScriptEventListenerException(listener, template, e);
            }
        }
        return node;
    }

    @Override
    public void postInit() {
        ScriptEngineWrapper ecmaScriptEngineWrapper = null;
        final List<String[]> scriptsNotAdded = new ArrayList<>(1);
        for (ScriptWrapper script : this.getScriptParam().getScripts()) {

            if (script.getEngine() == null && isRhinoScriptEngine(script.getEngineName())) {
                if (ecmaScriptEngineWrapper == null) {
                    ecmaScriptEngineWrapper = getEcmaScriptEngineWrapper();
                }
                if (ecmaScriptEngineWrapper != null) {
                    LOGGER.info(
                            "Changing [{}] (ECMAScript) script engine from [{}] to [{}].",
                            script.getName(),
                            script.getEngineName(),
                            ecmaScriptEngineWrapper.getEngineName());
                    script.setEngine(ecmaScriptEngineWrapper);
                }
            }

            try {
                this.loadScript(script);
                if (script.getType() != null) {
                    this.addScript(script, false, false);
                } else {
                    LOGGER.warn(
                            "Failed to add script \"{}\", provided script type \"{}\" not found, available: {}",
                            script.getName(),
                            script.getTypeName(),
                            getScriptTypesNames());
                    scriptsNotAdded.add(
                            new String[] {
                                script.getName(),
                                script.getEngineName(),
                                Constant.messages.getString(
                                        "script.info.scriptsNotAdded.error.missingType",
                                        script.getTypeName())
                            });
                }

            } catch (MalformedInputException e) {
                LOGGER.warn(
                        "Failed to add script \"{}\", contains invalid character sequence (UTF-8).",
                        script.getName());
                scriptsNotAdded.add(
                        new String[] {
                            script.getName(),
                            script.getEngineName(),
                            Constant.messages.getString(
                                    "script.info.scriptsNotAdded.error.invalidChars")
                        });
            } catch (InvalidParameterException | IOException e) {
                LOGGER.error(e.getMessage(), e);
                scriptsNotAdded.add(
                        new String[] {
                            script.getName(),
                            script.getEngineName(),
                            Constant.messages.getString("script.info.scriptsNotAdded.error.other")
                        });
            }
        }

        informScriptsNotAdded(scriptsNotAdded);

        this.loadTemplates();

        boolean enableScriptsFromDirs = this.getScriptParam().isEnableScriptsFromDirs();
        for (File dir : this.getScriptParam().getScriptDirs()) {

            int numAdded = addScriptsFromDir(dir, enableScriptsFromDirs);
            LOGGER.debug("Added {} scripts from dir: {}", numAdded, dir.getAbsolutePath());
        }
        shouldLoadScriptsOnScriptTypeRegistration = true;

        Path defaultScriptsDir = Paths.get(Constant.getZapHome(), SCRIPTS_DIR, SCRIPTS_DIR);
        for (ScriptType scriptType : typeMap.values()) {
            Path scriptTypeDir = defaultScriptsDir.resolve(scriptType.getName());
            if (Files.notExists(scriptTypeDir)) {
                try {
                    Files.createDirectories(scriptTypeDir);
                } catch (IOException e) {
                    LOGGER.warn(
                            "Failed to create directory for script type: {}",
                            scriptType.getName(),
                            e);
                }
            }
        }
    }

    private static boolean isRhinoScriptEngine(String engineName) {
        return "Mozilla Rhino".equals(engineName) || "Rhino".equals(engineName);
    }

    private ScriptEngineWrapper getEcmaScriptEngineWrapper() {
        for (ScriptEngineWrapper sew : this.engineWrappers) {
            if ("ECMAScript".equals(sew.getLanguageName())) {
                return sew;
            }
        }
        return null;
    }

    private List<String> getScriptTypesNames() {
        return getScriptTypes().stream()
                .collect(ArrayList::new, (c, e) -> c.add(e.getName()), ArrayList::addAll);
    }

    private void informScriptsNotAdded(final List<String[]> scriptsNotAdded) {
        if (!hasView() || scriptsNotAdded.isEmpty()) {
            return;
        }

        final List<Object> optionPaneContents = new ArrayList<>(2);
        optionPaneContents.add(Constant.messages.getString("script.info.scriptsNotAdded.message"));

        JXTable table =
                new JXTable(
                        new AbstractTableModel() {

                            private static final long serialVersionUID = -457689656746030560L;

                            @Override
                            public String getColumnName(int column) {
                                if (column == 0) {
                                    return Constant.messages.getString(
                                            "script.info.scriptsNotAdded.table.column.scriptName");
                                } else if (column == 1) {
                                    return Constant.messages.getString(
                                            "script.info.scriptsNotAdded.table.column.scriptEngine");
                                }
                                return Constant.messages.getString(
                                        "script.info.scriptsNotAdded.table.column.errorCause");
                            }

                            @Override
                            public Object getValueAt(int rowIndex, int columnIndex) {
                                return scriptsNotAdded.get(rowIndex)[columnIndex];
                            }

                            @Override
                            public int getRowCount() {
                                return scriptsNotAdded.size();
                            }

                            @Override
                            public int getColumnCount() {
                                return 3;
                            }
                        });

        table.setColumnControlVisible(true);
        table.setVisibleRowCount(Math.min(scriptsNotAdded.size() + 1, 5));
        table.packAll();
        optionPaneContents.add(new JScrollPane(table));

        EventQueue.invokeLater(
                new Runnable() {

                    @Override
                    public void run() {
                        JOptionPane.showMessageDialog(
                                getView().getMainFrame(),
                                optionPaneContents.toArray(),
                                Constant.PROGRAM_NAME,
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                });
    }

    public int addScriptsFromDir(File dir) {
        return addScriptsFromDir(dir, false);
    }

    private int addScriptsFromDir(File dir, boolean enableScripts) {
        LOGGER.debug("Adding scripts from dir: {}", dir.getAbsolutePath());
        trackedDirs.add(dir);
        int addedScripts = 0;
        for (ScriptType type : this.getScriptTypes()) {
            addedScripts += addScriptsFromDir(dir, type, null, enableScripts);
        }
        return addedScripts;
    }

    private int addScriptsFromDir(
            File dir, ScriptType type, String targetEngineName, boolean enableScripts) {
        int addedScripts = 0;
        File typeDir = new File(dir, type.getName());
        if (typeDir.exists()) {
            for (File f : typeDir.listFiles()) {
                String ext = f.getName().substring(f.getName().lastIndexOf(".") + 1);
                String engineName = this.getEngineNameForExtension(ext);

                if (engineName != null
                        && (targetEngineName == null || engineName.equals(targetEngineName))) {
                    try {
                        if (f.canWrite()) {
                            String scriptName = this.getUniqueScriptName(f.getName(), ext);
                            LOGGER.debug("Loading script {}", scriptName);
                            ScriptWrapper sw =
                                    new ScriptWrapper(
                                            scriptName,
                                            "",
                                            this.getEngineWrapper(engineName),
                                            type,
                                            enableScripts,
                                            f);
                            this.loadScript(sw);
                            this.addScript(sw, false);
                        } else {

                            String scriptName = this.getUniqueTemplateName(f.getName(), ext);
                            LOGGER.debug("Loading script {}", scriptName);
                            ScriptWrapper sw =
                                    new ScriptWrapper(
                                            scriptName,
                                            "",
                                            this.getEngineWrapper(engineName),
                                            type,
                                            false,
                                            f);
                            this.loadScript(sw);
                            this.addTemplate(sw, false);
                        }
                        addedScripts++;
                    } catch (Exception e) {
                        LOGGER.error(e.getMessage(), e);
                    }
                } else {
                    LOGGER.debug("Ignoring {}", f.getName());
                }
            }
        }
        return addedScripts;
    }

    public int removeScriptsFromDir(File dir) {
        LOGGER.debug("Removing scripts from dir: {}", dir.getAbsolutePath());
        trackedDirs.remove(dir);
        int removedScripts = 0;

        for (ScriptType type : this.getScriptTypes()) {

            File locDir = new File(dir, type.getName());
            if (locDir.exists()) {

                for (ScriptWrapper sw : this.getScripts(type)) {
                    if (isSavedInDir(sw, locDir)) {
                        this.removeScript(sw);
                        removedScripts++;
                    }
                }
                for (ScriptWrapper sw : this.getTemplates(type)) {
                    if (isSavedInDir(sw, locDir)) {
                        this.removeTemplate(sw);
                        removedScripts++;
                    }
                }
            }
        }
        return removedScripts;
    }

    private static boolean isSavedInDir(ScriptWrapper scriptWrapper, File directory) {
        File file = scriptWrapper.getFile();
        if (file == null) {
            return false;
        }
        return file.getParentFile().equals(directory);
    }

    public int getScriptCount(File dir) {
        int scripts = 0;

        for (ScriptType type : this.getScriptTypes()) {
            File locDir = new File(dir, type.getName());
            if (locDir.exists()) {
                for (File f : locDir.listFiles()) {
                    String ext = f.getName().substring(f.getName().lastIndexOf(".") + 1);
                    String engineName = this.getEngineNameForExtension(ext);
                    if (engineName != null) {
                        scripts++;
                    }
                }
            }
        }
        return scripts;
    }

    private String getUniqueScriptName(String name, String ext) {
        if (this.getScriptImpl(name) == null) {

            return name;
        }

        String stub = name.substring(0, name.length() - ext.length() - 1);
        int index = 1;
        do {
            index++;
            name = stub + "(" + index + ")." + ext;
        } while (this.getScriptImpl(name) != null);

        return name;
    }

    private String getUniqueTemplateName(String name, String ext) {
        if (this.getTreeModel().getTemplate(name) == null) {

            return name;
        }

        String stub = name.substring(0, name.length() - ext.length() - 1);
        int index = 1;
        do {
            index++;
            name = stub + "(" + index + ")." + ext;
        } while (this.getTreeModel().getTemplate(name) != null);

        return name;
    }

    private void loadTemplates() {
        this.loadTemplates(null);
    }

    private void loadTemplates(ScriptEngineWrapper engine) {
        for (ScriptType type : this.getScriptTypes()) {
            loadScriptTemplates(type, engine);
        }
    }

    private void loadScriptTemplates(ScriptType type) {
        loadScriptTemplates(type, null);
    }

    private void loadScriptTemplates(ScriptType type, ScriptEngineWrapper engine) {
        File locDir =
                new File(
                        Constant.getZapHome()
                                + File.separator
                                + TEMPLATES_DIR
                                + File.separator
                                + type.getName());
        File stdDir =
                new File(
                        Constant.getZapInstall()
                                + File.separator
                                + TEMPLATES_DIR
                                + File.separator
                                + type.getName());

        if (locDir.exists()) {
            for (File f : locDir.listFiles()) {
                loadTemplate(f, type, engine, false);
            }
        }
        if (stdDir.exists()) {
            for (File f : stdDir.listFiles()) {

                loadTemplate(f, type, engine, true);
            }
        }
    }

    private void loadTemplate(
            File f, ScriptType type, ScriptEngineWrapper engine, boolean ignoreDuplicates) {
        if (f.getName().indexOf(".") > 0) {
            if (this.getTreeModel().getTemplate(f.getName()) == null) {
                String ext = f.getName().substring(f.getName().lastIndexOf(".") + 1);
                String engineName = this.getEngineNameForExtension(ext);
                if (engineName != null
                        && (engine == null || engine.getExtensions().contains(ext))) {
                    try {
                        ScriptWrapper template =
                                new ScriptWrapper(
                                        f.getName(),
                                        "",
                                        this.getEngineWrapper(engineName),
                                        type,
                                        false,
                                        f);
                        this.loadScript(template);
                        this.addTemplate(template);
                    } catch (InvalidParameterException e) {
                        if (!ignoreDuplicates) {
                            LOGGER.error(e.getMessage(), e);
                        }
                    } catch (IOException e) {
                        LOGGER.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    public ScriptWrapper loadScript(ScriptWrapper script) throws IOException {
        try {
            return loadScript(script, DEFAULT_CHARSET);
        } catch (MalformedInputException e) {
            if (Charset.defaultCharset() == DEFAULT_CHARSET) {

                throw e;
            }

            LOGGER.debug(
                    "Failed to load script [{}] using [{}], falling back to [{}].",
                    script.getName(),
                    DEFAULT_CHARSET,
                    Charset.defaultCharset(),
                    e);
            return loadScript(script, Charset.defaultCharset());
        }
    }

    public ScriptWrapper loadScript(ScriptWrapper script, Charset charset) throws IOException {
        if (script == null) {
            throw new IllegalArgumentException("Parameter script must not be null.");
        }
        if (charset == null) {
            throw new IllegalArgumentException("Parameter charset must not be null.");
        }
        script.loadScript(charset);

        if (script.getType() == null) {

            script.setType(this.getScriptType(script.getTypeName()));
        }
        setEngine(script);
        return script;
    }

    private void setEngine(ScriptWrapper script) {
        if (script.getEngine() != null) {
            return;
        }
        ScriptEngineWrapper sew = getEngineWrapperImpl(script.getEngineName());
        if (sew == null) {
            return;
        }
        script.setEngine(sew);
    }

    public List<ScriptWrapper> getScripts(String type) {
        return this.getScripts(this.getScriptType(type));
    }

    public List<ScriptWrapper> getScripts(ScriptType type) {
        List<ScriptWrapper> scripts = new ArrayList<>();
        if (type == null) {
            return scripts;
        }
        for (ScriptNode node : this.getTreeModel().getNodes(type.getName())) {
            ScriptWrapper script = (ScriptWrapper) node.getUserObject();
            refreshScript(script);
            scripts.add((ScriptWrapper) node.getUserObject());
        }
        return scripts;
    }

    public List<ScriptWrapper> getTemplates(ScriptType type) {
        List<ScriptWrapper> scripts = new ArrayList<>();
        if (type == null) {
            return scripts;
        }
        for (ScriptWrapper script : this.getTreeModel().getTemplates(type)) {
            scripts.add(script);
        }
        return scripts;
    }

    private Writer getWriters(ScriptWrapper script) {
        Writer delegatee = this.writers;
        Writer writer = script.getWriter();
        if (writer != null) {

            MultipleWriters scriptWriters = new MultipleWriters();
            scriptWriters.addWriter(writer);
            scriptWriters.addWriter(writers);
            delegatee = scriptWriters;
        }
        return new ScriptWriter(script, delegatee, outputListeners);
    }

    public Invocable invokeScript(ScriptWrapper script) throws ScriptException {
        LOGGER.debug("invokeScript {}", script.getName());
        preInvokeScript(script);

        try {
            return withAddOnClassLoader(() -> invokeScriptImpl(script));
        } catch (IOException e) {
            throw new ScriptException(e);
        }
    }

    private static <T> T withAddOnClassLoader(ScriptCallable<T> callable)
            throws ScriptException, IOException {
        ClassLoader previousContextClassLoader = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(ExtensionFactory.getAddOnLoader());
        try {
            return callable.call();
        } finally {
            Thread.currentThread().setContextClassLoader(previousContextClassLoader);
        }
    }

    private interface ScriptCallable<T> {

        T call() throws ScriptException, IOException;
    }

    private void preInvokeScript(ScriptWrapper script) throws ScriptException {
        setEngine(script);

        if (script.getEngine() == null) {
            throw new ScriptException("Failed to find script engine: " + script.getEngineName());
        }

        refreshScript(script);
        script.setLastErrorDetails("");
        script.setLastException(null);
        script.setLastOutput("");

        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.preInvoke(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    private Invocable invokeScriptImpl(ScriptWrapper script) {
        ScriptEngine se = script.getEngine().getEngine();
        Writer writer = getWriters(script);
        se.getContext().setWriter(writer);

        String scriptName = script.getName();
        se.getContext().setAttribute(ScriptEngine.FILENAME, scriptName, ScriptContext.ENGINE_SCOPE);

        se.getContext().setAttribute(SCRIPT_NAME_ATT, scriptName, ScriptContext.ENGINE_SCOPE);

        se.put("control", Control.getSingleton());
        se.put("model", getModel());

        if (hasView()) {
            se.put("view", getView());
        }

        reloadIfChangedOnDisk(script);
        recordScriptCalledStats(script);

        try {
            se.eval(script.getContents());
        } catch (Exception e) {
            handleScriptException(script, writer, e);
        } catch (NoClassDefFoundError | ExceptionInInitializerError e) {
            if (e.getCause() instanceof Exception) {
                handleScriptException(script, writer, (Exception) e.getCause());
            } else {
                handleUnspecifiedScriptError(script, writer, e.getMessage());
            }
        }

        if (se instanceof Invocable) {
            return (Invocable) se;
        }
        return null;
    }

    public Invocable invokeScriptWithOutAddOnLoader(ScriptWrapper script) throws ScriptException {
        LOGGER.debug("invokeScriptWithOutAddOnLoader {}", script.getName());
        preInvokeScript(script);

        return invokeScriptImpl(script);
    }

    public void handleScriptException(ScriptWrapper script, Exception exception) {
        handleScriptException(script, getWriters(script), exception);
    }

    private void handleScriptException(ScriptWrapper script, Writer writer, Exception exception) {
        recordScriptFailedStats(script);
        Exception cause = exception;
        if (cause instanceof ScriptException && cause.getCause() instanceof Exception) {

            cause = (Exception) cause.getCause();
        }
        try {
            writer.append(cause.toString());
        } catch (IOException ignore) {
            LOGGER.error(cause.getMessage(), cause);
        }
        this.setError(script, cause);
        this.setEnabled(script, false);
    }

    public void handleScriptError(ScriptWrapper script, String error) {
        recordScriptFailedStats(script);
        try {
            getWriters(script).append(error);
        } catch (IOException ignore) {

        }
        this.setError(script, error);
        this.setEnabled(script, false);
    }

    public void invokeTargetedScript(ScriptWrapper script, HttpMessage msg) {
        validateScriptType(script, TYPE_TARGETED);

        Writer writer = getWriters(script);
        try {

            TargetedScript s = this.getInterface(script, TargetedScript.class);

            if (s != null) {
                recordScriptCalledStats(script);
                s.invokeWith(msg);

            } else {
                handleUnspecifiedScriptError(
                        script,
                        writer,
                        Constant.messages.getString("script.interface.targeted.error"));
            }

        } catch (Exception e) {
            handleScriptException(script, writer, e);
        }
    }

    private static void validateScriptType(ScriptWrapper script, String scriptType)
            throws IllegalArgumentException {
        if (!scriptType.equals(script.getTypeName())) {
            throw new IllegalArgumentException(
                    "Script "
                            + script.getName()
                            + " is not a '"
                            + scriptType
                            + "' script: "
                            + script.getTypeName());
        }
    }

    public void handleFailedScriptInterface(ScriptWrapper script, String errorMessage) {
        handleUnspecifiedScriptError(script, getWriters(script), errorMessage);
    }

    private void handleUnspecifiedScriptError(
            ScriptWrapper script, Writer writer, String errorMessage) {
        recordScriptFailedStats(script);
        try {
            writer.append(errorMessage);
        } catch (IOException e) {
            LOGGER.debug("Failed to append script error message because of an exception:", e);
            LOGGER.warn("Failed to append error message: {}", errorMessage);
        }
        this.setError(script, errorMessage);
        this.setEnabled(script, false);
    }

    public boolean invokeProxyScript(ScriptWrapper script, HttpMessage msg, boolean request) {
        validateScriptType(script, TYPE_PROXY);

        Writer writer = getWriters(script);
        try {

            ProxyScript s = this.getInterface(script, ProxyScript.class);

            if (s != null) {
                recordScriptCalledStats(script);
                if (request) {
                    return s.proxyRequest(msg);
                } else {
                    return s.proxyResponse(msg);
                }

            } else {
                handleUnspecifiedScriptError(
                        script,
                        writer,
                        Constant.messages.getString("script.interface.proxy.error"));
            }

        } catch (Exception e) {
            handleScriptException(script, writer, e);
        }

        return true;
    }

    public void invokeSenderScript(
            ScriptWrapper script,
            HttpMessage msg,
            int initiator,
            HttpSender sender,
            boolean request) {
        validateScriptType(script, TYPE_HTTP_SENDER);

        Writer writer = getWriters(script);
        try {
            HttpSenderScript senderScript = this.getInterface(script, HttpSenderScript.class);

            if (senderScript != null) {
                recordScriptCalledStats(script);
                if (request) {
                    senderScript.sendingRequest(msg, initiator, new HttpSenderScriptHelper(sender));
                } else {
                    senderScript.responseReceived(
                            msg, initiator, new HttpSenderScriptHelper(sender));
                }
            } else {
                handleUnspecifiedScriptError(
                        script,
                        writer,
                        Constant.messages.getString("script.interface.httpsender.error"));
            }
        } catch (Exception e) {
            handleScriptException(script, writer, e);
        }
    }

    public void setChanged(ScriptWrapper script, boolean changed) {
        script.setChanged(changed);
        ScriptNode node = this.getTreeModel().getNodeForScript(script);
        if (node != null) {
            if (node.getNodeName().equals(script.getName())) {

                nodeStructureChanged(script);
            } else {

                node.setNodeName(script.getName());
                ThreadUtils.invokeAndWaitHandled(
                        () -> getTreeModel().nodeStructureChanged(node.getParent()));
            }
        }

        notifyScriptChanged(script);
    }

    private void notifyScriptChanged(ScriptWrapper script) {
        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.scriptChanged(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    public void setEnabled(ScriptWrapper script, boolean enabled) {
        if (!script.getType().isEnableable()) {
            return;
        }

        if (enabled && script.getEngine() == null) {
            return;
        }

        script.setEnabled(enabled);
        getScriptParam().saveScriptProperties(script);
        nodeStructureChanged(script);

        notifyScriptChanged(script);
    }

    private void nodeStructureChanged(ScriptWrapper script) {
        ThreadUtils.invokeAndWaitHandled(() -> getTreeModel().nodeStructureChanged(script));
    }

    public void setError(ScriptWrapper script, String details) {
        script.setError(true);
        script.setLastErrorDetails(details);
        script.setLastOutput(details);

        nodeStructureChanged(script);

        for (ScriptEventListener listener : this.listeners) {
            try {
                listener.scriptError(script);
            } catch (Exception e) {
                logScriptEventListenerException(listener, script, e);
            }
        }
    }

    public void setError(ScriptWrapper script, Exception e) {
        script.setLastException(e);
        String message = e.getMessage();
        setError(script, message != null ? message : ExceptionUtils.getRootCauseMessage(e));
    }

    public void addListener(ScriptEventListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(ScriptEventListener listener) {
        this.listeners.remove(listener);
    }

    public void addWriter(Writer writer) {
        this.writers.addWriter(writer);
    }

    public void removeWriter(Writer writer) {
        this.writers.removeWriter(writer);
    }

    public void addScriptOutputListener(ScriptOutputListener listener) {
        outputListeners.add(
                Objects.requireNonNull(listener, "The parameter listener must not be null."));
    }

    public void removeScriptOutputListener(ScriptOutputListener listener) {
        outputListeners.remove(
                Objects.requireNonNull(listener, "The parameter listener must not be null."));
    }

    public ScriptUI getScriptUI() {
        return scriptUI;
    }

    public void setScriptUI(ScriptUI scriptUI) {
        if (this.scriptUI != null) {
            throw new InvalidParameterException(
                    "A script UI has already been set - only one is supported");
        }
        this.scriptUI = scriptUI;
    }

    public void removeScriptUI() {
        this.scriptUI = null;
    }

    public <T> ScriptsCache<T> createScriptsCache(Configuration<T> config) {
        return new ScriptsCache<>(this, config);
    }

    public <T> T getInterface(ScriptWrapper script, Class<T> class1)
            throws ScriptException, IOException {

        T iface = withAddOnClassLoader(() -> script.getInterface(class1));

        if (iface != null) {

            return iface;
        }

        if (script.isRunnableStandalone()) {
            return null;
        }

        Invocable invocable = invokeScript(script);
        if (invocable != null) {
            return withAddOnClassLoader(() -> invocable.getInterface(class1));
        }
        return null;
    }

    public <T> T getInterfaceWithOutAddOnLoader(ScriptWrapper script, Class<T> clazz)
            throws ScriptException, IOException {
        T iface = script.getInterface(clazz);
        if (iface != null) {

            return iface;
        }
        return invokeScriptWithOutAddOnLoader(script).getInterface(clazz);
    }

    @Override
    public List<String> getUnsavedResources() {

        List<String> list = new ArrayList<>();
        for (ScriptType type : this.getScriptTypes()) {
            for (ScriptWrapper script : this.getScripts(type)) {
                if (script.isChanged()) {
                    list.add(Constant.messages.getString("script.resource", script.getName()));
                }
            }
        }
        return list;
    }

    private void openCmdLineFile(File f) throws IOException, ScriptException {
        if (!f.exists()) {
            CommandLine.info(
                    Constant.messages.getString("script.cmdline.nofile", f.getAbsolutePath()));
            return;
        }
        if (!f.canRead()) {
            CommandLine.info(
                    Constant.messages.getString("script.cmdline.noread", f.getAbsolutePath()));
            return;
        }
        int dotIndex = f.getName().lastIndexOf(".");
        if (dotIndex <= 0) {
            CommandLine.info(
                    Constant.messages.getString("script.cmdline.noext", f.getAbsolutePath()));
            return;
        }
        String ext = f.getName().substring(dotIndex + 1);
        String engineName = this.getEngineNameForExtension(ext);
        if (engineName == null) {
            CommandLine.info(Constant.messages.getString("script.cmdline.noengine", ext));
            return;
        }
        ScriptWrapper sw =
                new ScriptWrapper(
                        f.getName(), "", engineName, this.getScriptType(TYPE_STANDALONE), true, f);

        this.loadScript(sw);
        this.addScript(sw);
        if (!hasView()) {

            this.invokeScript(sw);

            Exception e = sw.getLastException();
            if (e != null) {
                CommandLine.error(e.getMessage(), e);
            }
        }
    }

    @Override
    public void execute(CommandLineArgument[] args) {
        if (args[ARG_SCRIPT_IDX].isEnabled()) {
            for (String script : args[ARG_SCRIPT_IDX].getArguments()) {
                try {
                    openCmdLineFile(new File(script));
                } catch (Exception e) {
                    CommandLine.error(e.getMessage(), e);
                }
            }
        }
    }

    private CommandLineArgument[] getCommandLineArguments() {

        arguments[ARG_SCRIPT_IDX] =
                new CommandLineArgument(
                        "-script",
                        1,
                        null,
                        "",
                        "-script <script>         "
                                + Constant.messages.getString("script.cmdline.help"));
        return arguments;
    }

    @Override
    public boolean handleFile(File file) {
        int dotIndex = file.getName().lastIndexOf(".");
        if (dotIndex <= 0) {

            return false;
        }
        String ext = file.getName().substring(dotIndex + 1);
        String engineName = this.getEngineNameForExtension(ext);
        if (engineName == null) {

            return false;
        }
        try {
            openCmdLineFile(file);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            return false;
        }

        return true;
    }

    @Override
    public List<String> getHandledExtensions() {

        List<String> exts = new ArrayList<>();
        for (ScriptEngineWrapper sew : this.engineWrappers) {
            exts.addAll(sew.getExtensions());
        }

        return exts;
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    public static ImageIcon getScriptIcon() {
        if (scriptIcon == null) {
            scriptIcon =
                    new ImageIcon(ExtensionScript.class.getResource("/resource/icon/16/059.png"));
        }
        return scriptIcon;
    }

    private static class ClearScriptVarsOnSessionChange implements SessionChangedListener {

        @Override
        public void sessionChanged(Session session) {}

        @Override
        public void sessionAboutToChange(Session session) {
            ScriptVars.clear();
        }

        @Override
        public void sessionScopeChanged(Session session) {}

        @Override
        public void sessionModeChanged(Mode mode) {}
    }

    private static class ScriptWriter extends Writer {

        private final ScriptWrapper script;
        private final Writer delegatee;
        private final List<ScriptOutputListener> outputListeners;

        public ScriptWriter(
                ScriptWrapper script,
                Writer delegatee,
                List<ScriptOutputListener> outputListeners) {
            this.script = Objects.requireNonNull(script);
            this.delegatee = Objects.requireNonNull(delegatee);
            this.outputListeners = Objects.requireNonNull(outputListeners);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            delegatee.write(cbuf, off, len);
            if (!outputListeners.isEmpty()) {
                String output = new String(cbuf, off, len);
                outputListeners.forEach(e -> e.output(script, output));
            }
        }

        @Override
        public void flush() throws IOException {
            delegatee.flush();
        }

        @Override
        public void close() throws IOException {
            delegatee.close();
        }
    }

    public static void recordScriptCalledStats(ScriptWrapper sw) {
        if (sw != null) {
            Stats.incCounter("stats.script.call." + sw.getEngineName() + "." + sw.getTypeName());
        }
    }

    public static void recordScriptFailedStats(ScriptWrapper sw) {
        if (sw != null) {
            Stats.incCounter("stats.script.error." + sw.getEngineName() + "." + sw.getTypeName());
        }
    }
}
