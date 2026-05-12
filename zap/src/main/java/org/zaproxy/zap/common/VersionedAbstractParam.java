package org.zaproxy.zap.common;

import org.apache.commons.configuration.ConversionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;

public abstract class VersionedAbstractParam extends AbstractParam {

    private final Logger logger = LogManager.getLogger(this.getClass());

    protected static final String VERSION_ATTRIBUTE = "[@version]";

    protected static final int NO_CONFIG_VERSION = -1;

    protected static final int ERROR_READING_CONFIG_VERSION = -2;

    @Override
    protected void parse() {
        updateConfigFile();
        parseImpl();
    }

    protected abstract void parseImpl();

    protected void updateConfigFile() {
        int configVersion = readConfigFileVersion();

        if (!isLatestConfigVersion(configVersion)) {
            updateConfigsFromVersion(configVersion);
        }
    }

    protected int readConfigFileVersion() {
        try {
            return getConfig().getInt(getConfigVersionKey(), NO_CONFIG_VERSION);
        } catch (ConversionException e) {
            logger.error(
                    "Error while getting the version of the configurations: {}", e.getMessage(), e);
            return ERROR_READING_CONFIG_VERSION;
        }
    }

    protected abstract String getConfigVersionKey();

    protected boolean isLatestConfigVersion(int version) {
        return version == getCurrentVersion();
    }

    protected abstract int getCurrentVersion();

    protected void updateConfigsFromVersion(int fileVersion) {
        if (isLatestConfigVersion(fileVersion)) {
            return;
        }

        if (fileVersion == ERROR_READING_CONFIG_VERSION) {

            logger.warn("Configurations might not be in expected state, errors might happen...");
            return;
        }

        if (fileVersion != NO_CONFIG_VERSION) {
            if (fileVersion > getCurrentVersion()) {
                logger.warn(
                        "Configurations will not be updated, file version (v{}) is greater than the version of running code (v{}), errors might happen...",
                        fileVersion,
                        getCurrentVersion());
                return;
            }
            logger.info(
                    "Updating configurations from v{} to v{}", fileVersion, getCurrentVersion());
        }

        updateConfigsImpl(fileVersion);

        getConfig().setProperty(getConfigVersionKey(), getCurrentVersion());
    }

    protected abstract void updateConfigsImpl(int fileVersion);
}
