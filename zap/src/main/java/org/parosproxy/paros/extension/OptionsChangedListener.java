package org.parosproxy.paros.extension;

import org.parosproxy.paros.model.OptionsParam;

public interface OptionsChangedListener {
    void optionsChanged(OptionsParam optionsParam);
}
