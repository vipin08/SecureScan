package org.zaproxy.zap.extension.script;

import java.util.List;
import org.parosproxy.paros.core.scanner.AbstractPlugin;
import org.parosproxy.paros.network.HttpMessage;

public interface SequenceScript {

    void scanSequence();

    HttpMessage runSequenceBefore(HttpMessage msg, AbstractPlugin plugin);

    void runSequenceAfter(HttpMessage msg, AbstractPlugin plugin);

    boolean isPartOfSequence(HttpMessage msg);

    List<HttpMessage> getAllRequestsInScript();
}
