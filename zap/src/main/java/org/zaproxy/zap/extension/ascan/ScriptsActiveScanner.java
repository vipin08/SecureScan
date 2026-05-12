package org.zaproxy.zap.extension.ascan;

import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.AbstractAppParamPlugin;
import org.parosproxy.paros.core.scanner.AbstractPlugin.AlertBuilder;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.core.scanner.Category;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.script.ExtensionScript;
import org.zaproxy.zap.extension.script.ScriptWrapper;
import org.zaproxy.zap.extension.script.ScriptsCache;
import org.zaproxy.zap.extension.script.ScriptsCache.CachedScript;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;
import org.zaproxy.zap.extension.script.ScriptsCache.InterfaceProvider;

@Deprecated(since = "2.15.0", forRemoval = true)
@SuppressWarnings("removal")
public class ScriptsActiveScanner extends AbstractAppParamPlugin {

    private ExtensionScript extension = null;
    private ScriptsCache<ActiveScript> cachedScripts;

    private static final Logger LOGGER = LogManager.getLogger(ScriptsActiveScanner.class);

    private Set<ScriptWrapper> scriptsNoInterface = new HashSet<>();

    @Override
    public int getId() {
        return 50000;
    }

    @Override
    public String getName() {
        return Constant.messages.getString("ascan.scripts.activescanner.title");
    }

    @Override
    public String[] getDependency() {
        return null;
    }

    @Override
    public String getDescription() {
        return "N/A";
    }

    @Override
    public int getCategory() {
        return Category.MISC;
    }

    @Override
    public String getSolution() {
        return "N/A";
    }

    @Override
    public String getReference() {
        return "N/A";
    }

    @Override
    public void init() {
        if (shouldSkipScan()) {
            getParent()
                    .pluginSkipped(this, Constant.messages.getString("ascan.scripts.skip.reason"));
        }
    }

    private boolean shouldSkipScan() {
        if (this.getExtension() == null) {
            return true;
        }

        List<ScriptWrapper> scripts = getActiveScripts();
        if (scripts.isEmpty()) {
            return true;
        }

        for (ScriptWrapper script : scripts) {
            if (script.isEnabled()) {
                return false;
            }
        }

        return true;
    }

    private List<ScriptWrapper> getActiveScripts() {
        return this.getExtension().getScripts(ExtensionActiveScan.SCRIPT_TYPE_ACTIVE);
    }

    private ExtensionScript getExtension() {
        if (extension == null) {
            extension =
                    Control.getSingleton().getExtensionLoader().getExtension(ExtensionScript.class);
        }
        return extension;
    }

    @Override
    public void scan() {
        List<ScriptWrapper> scripts = this.getActiveScripts();

        for (Iterator<ScriptWrapper> it = scripts.iterator(); it.hasNext() && !isStop(); ) {
            ScriptWrapper script = it.next();
            try {
                if (script.isEnabled()) {
                    ActiveScript2 s = extension.getInterface(script, ActiveScript2.class);

                    if (s != null) {
                        HttpMessage msg = this.getNewMsg();
                        LOGGER.debug(
                                "Calling script {} scanNode for {}",
                                script.getName(),
                                msg.getRequestHeader().getURI());
                        s.scanNode(this, msg);
                    } else {
                        scriptsNoInterface.add(script);
                    }
                }

            } catch (Exception e) {
                extension.handleScriptException(script, e);
            }
        }

        if (!isStop()) {
            InterfaceProvider<ActiveScript> interfaceProvider =
                    (scriptWrapper, targetInterface) -> {
                        ActiveScript s = extension.getInterface(scriptWrapper, targetInterface);
                        if (s != null) {
                            return s;
                        }
                        if (scriptsNoInterface.contains(scriptWrapper)) {
                            extension.handleFailedScriptInterface(
                                    scriptWrapper,
                                    Constant.messages.getString(
                                            "ascan.scripts.interface.active.error",
                                            scriptWrapper.getName()));
                        }
                        return null;
                    };
            cachedScripts =
                    getExtension()
                            .createScriptsCache(
                                    Configuration.<ActiveScript>builder()
                                            .setScriptType(ExtensionActiveScan.SCRIPT_TYPE_ACTIVE)
                                            .setTargetInterface(ActiveScript.class)
                                            .setInterfaceProvider(interfaceProvider)
                                            .build());
            super.scan();
        }
        scriptsNoInterface.clear();
    }

    @Override
    public void scan(HttpMessage msg, String param, String value) {
        cachedScripts.refresh();

        for (CachedScript<ActiveScript> cachedScript : cachedScripts.getCachedScripts()) {
            if (isStop()) {
                return;
            }

            ScriptWrapper script = cachedScript.getScriptWrapper();
            try {
                LOGGER.debug(
                        "Calling script {} scan for {} param={} value={}",
                        script.getName(),
                        msg.getRequestHeader().getURI(),
                        param,
                        value);
                cachedScript.getScript().scan(this, msg, param, value);

            } catch (Exception e) {
                extension.handleScriptException(script, e);
            }
        }
    }

    @Override
    public boolean isStop() {
        return super.isStop();
    }

    public String setParam(HttpMessage msg, String param, String value) {
        return super.setParameter(msg, param, value);
    }

    @Override
    public void sendAndReceive(HttpMessage msg) throws IOException {
        super.sendAndReceive(msg);
    }

    @Override
    public void sendAndReceive(HttpMessage msg, boolean isFollowRedirect) throws IOException {
        super.sendAndReceive(msg, isFollowRedirect);
    }

    @Override
    public void sendAndReceive(HttpMessage msg, boolean isFollowRedirect, boolean handleAntiCSRF)
            throws IOException {
        super.sendAndReceive(msg, isFollowRedirect, handleAntiCSRF);
    }

    @Override
    public AlertBuilder newAlert() {
        return super.newAlert();
    }

    @Deprecated
    public void raiseAlert(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String evidence,
            int cweId,
            int wascId,
            HttpMessage msg) {
        super.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                cweId,
                wascId,
                msg);
    }

    @Deprecated
    public void raiseAlert(
            int risk,
            int confidence,
            String name,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String evidence,
            String reference,
            int cweId,
            int wascId,
            HttpMessage msg) {
        super.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                reference,
                cweId,
                wascId,
                msg);
    }

    @Override
    public int getRisk() {
        return Alert.RISK_INFO;
    }

    @Override
    public int getCweId() {
        return 0;
    }

    @Override
    public int getWascId() {
        return 0;
    }

    @Override
    public boolean isPage200(HttpMessage msg) {
        return super.isPage200(msg);
    }

    @Override
    public boolean isPage404(HttpMessage msg) {
        return super.isPage404(msg);
    }

    @Override
    public boolean isPage500(HttpMessage msg) {
        return super.isPage500(msg);
    }

    @Override
    public boolean isPageOther(HttpMessage msg) {
        return super.isPageOther(msg);
    }
}
