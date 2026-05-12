package org.zaproxy.zap.model;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.parosproxy.paros.model.Session;

public interface ContextDataFactory {

    void loadContextData(Session session, Context context);

    void persistContextData(Session session, Context context);

    void exportContextData(Context ctx, Configuration config);

    void importContextData(Context ctx, Configuration config) throws ConfigurationException;
}
