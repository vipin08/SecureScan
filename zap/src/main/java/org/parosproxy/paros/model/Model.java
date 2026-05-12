package org.parosproxy.paros.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.Database;
import org.parosproxy.paros.db.paros.ParosDatabase;
import org.xml.sax.SAXException;
import org.zaproxy.zap.control.ControlOverrides;
import org.zaproxy.zap.db.sql.DbSQL;
import org.zaproxy.zap.extension.ascan.VariantFactory;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.ContextDataFactory;

public class Model {

    private static Model model = null;

    private static final String DBNAME_TEMPLATE = Constant.DBNAME_TEMPLATE;

    private String DBNAME_UNTITLED = Constant.getInstance().DBNAME_UNTITLED;
    private static int DBNAME_COPY = 1;

    private Session session = null;
    private OptionsParam optionsParam = null;
    private Database db = null;
    private String currentDBNameUntitled = "";

    private static final Logger LOGGER = LogManager.getLogger(Model.class);
    private List<ContextDataFactory> contextDataFactories = new ArrayList<>();
    private VariantFactory variantFactory = new VariantFactory();

    private boolean postInitialisation;

    public Model() {

        session = new Session(this);
        optionsParam = new OptionsParam();
    }

    public OptionsParam getOptionsParam() {
        if (optionsParam == null) {
            optionsParam = new OptionsParam();
        }
        return optionsParam;
    }

    public void setOptionsParam(OptionsParam param) {
        optionsParam = param;
    }

    public Session getSession() {
        if (session == null) {
            session = new Session(this);
        }
        return session;
    }

    public Session newSession() {
        session = new Session(this);

        session.saveContext(
                session.getNewContext(Constant.messages.getString("context.default.name")));
        return session;
    }

    public void openSession(String fileName)
            throws SQLException, SAXException, IOException, Exception {
        getSession().open(fileName);
    }

    public void openSession(String fileName, final SessionListener callback) {
        getSession().open(fileName, callback);
    }

    public void openSession(final File file, final SessionListener callback) {
        getSession().open(file, callback);
    }

    public void saveSession(final String fileName, final SessionListener callback) {
        getSession().save(fileName, callback);
    }

    public void saveSession(String fileName) throws Exception {
        getSession().save(fileName);
    }

    public void persistSessionProperties() throws Exception {
        getSession().persistProperties();
    }

    public void snapshotSession(final String fileName, final SessionListener callback) {
        getSession().snapshot(fileName, callback);
    }

    public void discardSession() {
        getSession().discard();
    }

    public void closeSession() {
        getSession().close();
    }

    public void init(ControlOverrides overrides) throws SAXException, IOException, Exception {
        getOptionsParam().load(Constant.getInstance().FILE_CONFIG, overrides);

        if (overrides.isExperimentalDb()) {
            LOGGER.info("Using experimental database :/");
            db = DbSQL.getSingleton().initDatabase();
        } else {
            db = new ParosDatabase();
        }
        db.setDatabaseOptions(getOptionsParam().getDatabaseParam());

        createAndOpenUntitledDb();

        HistoryReference.setTableHistory(getDb().getTableHistory());
        HistoryReference.setTableTag(getDb().getTableTag());
        HistoryReference.setTableAlert(getDb().getTableAlert());
    }

    public static Model getSingleton() {
        if (model == null) {

            createSingleton();
        }
        return model;
    }

    private static synchronized void createSingleton() {
        if (model == null) {
            model = new Model();
        }
    }

    public static void setSingletonForTesting(Model testModel) {
        model = testModel;
        model.contextDataFactories = new ArrayList<>();
    }

    public Database getDb() {
        return db;
    }

    public void moveSessionDb(String destFile) throws Exception {

        copySessionDb(currentDBNameUntitled, destFile);

    }

    protected void copySessionDb(String currentFile, String destFile) throws Exception {

        getDb().close(false, false);

        FileCopier copier = new FileCopier();

        File fileIn1 = new File(currentFile + ".data");
        if (fileIn1.exists()) {
            File fileOut1 = new File(destFile + ".data");
            copier.copy(fileIn1, fileOut1);
        }

        File fileIn2 = new File(currentFile + ".script");
        if (fileIn2.exists()) {
            File fileOut2 = new File(destFile + ".script");
            copier.copy(fileIn2, fileOut2);
        }

        File fileIn3 = new File(currentFile + ".properties");
        if (fileIn3.exists()) {
            File fileOut3 = new File(destFile + ".properties");
            copier.copy(fileIn3, fileOut3);
        }

        File fileIn4 = new File(currentFile + ".backup");
        if (fileIn4.exists()) {
            File fileOut4 = new File(destFile + ".backup");
            copier.copy(fileIn4, fileOut4);
        }

        File lobsFile = new File(currentFile + ".lobs");
        if (lobsFile.exists()) {
            File newLobsFile = new File(destFile + ".lobs");
            copier.copy(lobsFile, newLobsFile);
        }

        getDb().open(destFile);
    }

    protected void snapshotSessionDb(String currentFile, String destFile) throws Exception {
        LOGGER.debug("snapshotSessionDb {} -> {}", currentFile, destFile);

        getDb().close(false, false);

        FileCopier copier = new FileCopier();

        File fileIn1 = new File(currentFile + ".data");
        if (fileIn1.exists()) {
            File fileOut1 = new File(destFile + ".data");
            copier.copy(fileIn1, fileOut1);
        }

        File fileIn2 = new File(currentFile + ".script");
        if (fileIn2.exists()) {
            File fileOut2 = new File(destFile + ".script");
            copier.copy(fileIn2, fileOut2);
        }

        File fileIn3 = new File(currentFile + ".properties");
        if (fileIn3.exists()) {
            File fileOut3 = new File(destFile + ".properties");
            copier.copy(fileIn3, fileOut3);
        }

        File fileIn4 = new File(currentFile + ".backup");
        if (fileIn4.exists()) {
            File fileOut4 = new File(destFile + ".backup");
            copier.copy(fileIn4, fileOut4);
        }

        File lobsFile = new File(currentFile + ".lobs");
        if (lobsFile.exists()) {
            File newLobsFile = new File(destFile + ".lobs");
            copier.copy(lobsFile, newLobsFile);
        }

        if (currentFile.length() == 0) {
            LOGGER.debug("snapshotSessionDb using {} -> {}", currentDBNameUntitled, destFile);
            currentFile = currentDBNameUntitled;
        }

        getDb().open(currentFile);
    }

    public void createAndOpenUntitledDb() throws ClassNotFoundException, Exception {

        getDb().close(false, session.isCleanUpRequired());

        File dir = new File(getSession().getSessionFolder());
        File[] listFile =
                dir.listFiles(
                        new FilenameFilter() {
                            @Override
                            public boolean accept(File dir1, String fileName) {
                                if (fileName.startsWith("untitled")) {
                                    return true;
                                }
                                return false;
                            }
                        });
        for (int i = 0; i < listFile.length; i++) {
            if (!listFile[i].delete()) {

                LOGGER.error("Failed to delete file {}", listFile[i].getAbsolutePath());
            }
        }

        currentDBNameUntitled = DBNAME_UNTITLED + DBNAME_COPY;
        FileCopier copier = new FileCopier();
        File fileIn = new File(Constant.getZapInstall(), DBNAME_TEMPLATE + ".data");
        if (fileIn.exists()) {
            File fileOut = new File(currentDBNameUntitled + ".data");
            if (fileOut.exists() && !fileOut.delete()) {

                LOGGER.error("Failed to delete file {}", fileOut.getAbsolutePath());
            }

            copier.copy(fileIn, fileOut);
        }

        fileIn = new File(Constant.getZapInstall(), DBNAME_TEMPLATE + ".properties");
        if (fileIn.exists()) {
            File fileOut = new File(currentDBNameUntitled + ".properties");
            if (fileOut.exists() && !fileOut.delete()) {

                LOGGER.error("Failed to delete file {}", fileOut.getAbsolutePath());
            }

            copier.copy(fileIn, fileOut);
        }

        fileIn = new File(Constant.getZapInstall(), DBNAME_TEMPLATE + ".script");
        if (fileIn.exists()) {
            File fileOut = new File(currentDBNameUntitled + ".script");
            if (fileOut.exists() && !fileOut.delete()) {

                LOGGER.error("Failed to delete file {}", fileOut.getAbsolutePath());
            }

            copier.copy(fileIn, fileOut);
        } else {
            String fallbackResource = "/org/zaproxy/zap/resources/zapdb.script";
            try (InputStream is = Model.class.getResourceAsStream(fallbackResource)) {
                if (is == null) {
                    throw new FileNotFoundException(
                            "Bundled resource not found: " + fallbackResource);
                }
                Files.copy(is, Paths.get(currentDBNameUntitled + ".script"));
            }
        }

        fileIn = new File(currentDBNameUntitled + ".backup");
        if (fileIn.exists()) {
            if (!fileIn.delete()) {

                LOGGER.error("Failed to delete file {}", fileIn.getAbsolutePath());
            }
        }

        fileIn = new File(currentDBNameUntitled + ".lobs");
        if (fileIn.exists()) {
            if (!fileIn.delete()) {
                LOGGER.error("Failed to delete file {}", fileIn.getAbsolutePath());
            }
        }

        getDb().open(currentDBNameUntitled);
        DBNAME_COPY++;
    }

    @Deprecated
    public void addSessionListener(SessionListener listener) {}

    public void addContextDataFactory(ContextDataFactory contextDataFactory) {
        if (contextDataFactory == null) {
            throw new IllegalArgumentException("Parameter contextDataFactory must not be null.");
        }
        this.contextDataFactories.add(contextDataFactory);

        if (postInitialisation) {
            for (Context context : getSession().getContexts()) {
                contextDataFactory.loadContextData(getSession(), context);
            }
        }
    }

    public void removeContextDataFactory(ContextDataFactory contextDataFactory) {
        if (contextDataFactory == null) {
            throw new IllegalArgumentException("Parameter contextDataFactory must not be null.");
        }
        contextDataFactories.remove(contextDataFactory);
    }

    public void loadContext(Context ctx) {
        validateContextNotNull(ctx);

        for (ContextDataFactory cdf : this.contextDataFactories) {
            cdf.loadContextData(getSession(), ctx);
        }
    }

    private static void validateContextNotNull(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("The context must not be null.");
        }
    }

    public void saveContext(Context ctx) {
        validateContextNotNull(ctx);

        for (ContextDataFactory cdf : this.contextDataFactories) {
            cdf.persistContextData(getSession(), ctx);
        }
    }

    public void importContext(Context ctx, Configuration config) throws ConfigurationException {
        validateContextNotNull(ctx);
        validateConfigNotNull(config);

        for (ContextDataFactory cdf : this.contextDataFactories) {
            cdf.importContextData(ctx, config);
        }
    }

    private static void validateConfigNotNull(Configuration config) {
        if (config == null) {
            throw new IllegalArgumentException("The configuration must not be null.");
        }
    }

    public void exportContext(Context ctx, Configuration config) {
        validateContextNotNull(ctx);
        validateConfigNotNull(config);

        for (ContextDataFactory cdf : this.contextDataFactories) {
            cdf.exportContextData(ctx, config);
        }
    }

    public void postInit() {
        postInitialisation = true;
    }

    public VariantFactory getVariantFactory() {
        return this.variantFactory;
    }
}
