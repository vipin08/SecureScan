package org.zaproxy.zap.extension.pscan;

import javax.script.ScriptException;
import net.htmlparser.jericho.Source;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.pscan.scanner.ScriptsPassiveScanner;

@Deprecated(since = "2.15.0", forRemoval = true)
@SuppressWarnings("removal")
public interface PassiveScript {

    void scan(ScriptsPassiveScanner scriptsPassiveScanner, HttpMessage msg, Source source)
            throws ScriptException;

    default boolean appliesToHistoryType(int historyType) {
        return PluginPassiveScanner.getDefaultHistoryTypes().contains(historyType);
    }
}
