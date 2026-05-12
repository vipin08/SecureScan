package org.parosproxy.paros.extension;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import org.parosproxy.paros.db.Database;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DatabaseUnsupportedException;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.Version;
import org.zaproxy.zap.control.AddOn;

public interface Extension {

    String getName();

    String getUIName();

    String getDescription();

    @Deprecated
    default Version getVersion() {
        return null;
    }

    void init();

    void initModel(Model model);

    void initView(ViewDelegate view);

    Model getModel();

    ViewDelegate getView();

    void start();

    void stop();

    void destroy();

    void initXML(Session session, OptionsParam options);

    void hook(ExtensionHook hook);

    boolean isDepreciated();

    int getOrder();

    void setOrder(int order);

    boolean isEnabled();

    void setEnabled(boolean enabled);

    List<Class<? extends Extension>> getDependencies();

    boolean isCore();

    default String getAuthor() {
        AddOn addOn = getAddOn();
        if (addOn != null) {
            return addOn.getAuthor();
        }
        return "";
    }

    default URL getURL() {
        return null;
    }

    ResourceBundle getMessages();

    void setMessages(ResourceBundle messages);

    String getI18nPrefix();

    void setI18nPrefix(String prefix);

    void optionsLoaded();

    boolean canUnload();

    void unload();

    List<String> getUnsavedResources();

    List<String> getActiveActions();

    void postInstall();

    void postInit();

    void databaseOpen(Database db) throws DatabaseException, DatabaseUnsupportedException;

    AddOn getAddOn();

    void setAddOn(AddOn addOn);

    boolean supportsDb(String type);

    boolean supportsLowMemory();
}
