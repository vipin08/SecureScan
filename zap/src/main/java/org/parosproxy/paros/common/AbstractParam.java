package org.parosproxy.paros.common;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.configuration.ConfigurationUtils;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.zaproxy.zap.control.ControlOverrides;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public abstract class AbstractParam implements Cloneable {

    private static final Logger LOGGER = LogManager.getLogger(AbstractParam.class);

    private FileConfiguration config = null;

    public void load(FileConfiguration config) {
        this.config = config;

        try {
            parse();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void load(String filePath) {
        this.load(filePath, null);
    }

    public void load(String filePath, ControlOverrides overrides) {
        try {
            config = new ZapXmlConfiguration(filePath);
            if (overrides != null) {
                for (Entry<String, String> entry : overrides.getOrderedConfigs().entrySet()) {
                    LOGGER.info(
                            "Setting config {} = {} was {}",
                            entry.getKey(),
                            entry.getValue(),
                            config.getString(entry.getKey()));
                    config.setProperty(entry.getKey(), entry.getValue());
                }
            }
            parse();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    @Override
    public AbstractParam clone() {
        try {
            AbstractParam clone = (AbstractParam) super.clone();
            clone.load((FileConfiguration) ConfigurationUtils.cloneConfiguration(config));
            return clone;
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        return null;
    }

    protected abstract void parse();

    public void reset() {

    }

    protected String getString(String key, String defaultValue) {
        try {
            return getConfig().getString(key, defaultValue);
        } catch (ConversionException e) {
            logConversionException(key, e);
        }
        return defaultValue;
    }

    protected static void logConversionException(String key, ConversionException e) {
        LOGGER.warn("Failed to read '{}'", key, e);
    }

    protected boolean getBoolean(String key, boolean defaultValue) {
        try {
            return getConfig().getBoolean(key, defaultValue);
        } catch (ConversionException e) {
            logConversionException(key, e);
        }
        return defaultValue;
    }

    protected int getInt(String key, int defaultValue) {
        try {
            return getConfig().getInt(key, defaultValue);
        } catch (ConversionException e) {
            logConversionException(key, e);
        }
        return defaultValue;
    }

    protected Integer getInteger(String key, Integer defaultValue) {
        try {
            return getConfig().getInteger(key, defaultValue);
        } catch (ConversionException e) {
            logConversionException(key, e);
        }
        return defaultValue;
    }

    protected <T extends Enum<T>> T getEnum(String key, T defaultValue) {
        String value = getString(key, defaultValue.name());
        @SuppressWarnings("unchecked")
        Class<T> enumType = (Class<T>) defaultValue.getClass();
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException e) {
            LOGGER.warn(
                    "Failed to create enum for '{}' using '{}'. Valid values: {}",
                    key,
                    value,
                    getValues(enumType));
        }
        return defaultValue;
    }

    private static <T extends Enum<T>> List<String> getValues(Class<T> enumType) {
        try {
            Method valuesMethod = enumType.getDeclaredMethod("values");
            @SuppressWarnings("unchecked")
            T[] values = (T[]) valuesMethod.invoke(enumType);
            return Stream.of(values).map(Enum::name).collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Error getting enum values:", e);
        }
        return List.of();
    }
}
