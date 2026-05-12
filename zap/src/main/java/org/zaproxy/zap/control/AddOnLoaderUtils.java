package org.zaproxy.zap.control;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.core.scanner.AbstractPlugin;

final class AddOnLoaderUtils {

    private static final Logger LOGGER = LogManager.getLogger(AddOnLoaderUtils.class);

    private AddOnLoaderUtils() {}

    public static <T> T loadAndInstantiateClass(
            AddOnClassLoader addOnClassLoader, String classname, Class<T> clazz, String type) {
        validateNotNull(addOnClassLoader, "addOnClassLoader");
        validateNotNull(classname, "classname");
        validateNotNull(clazz, "clazz");
        validateNotNull(type, "type");

        return loadAndInstantiateClassImpl(addOnClassLoader, classname, clazz, type);
    }

    private static <T> T loadAndInstantiateClassImpl(
            AddOnClassLoader addOnClassLoader, String classname, Class<T> clazz, String type) {
        Class<?> cls;
        try {
            cls = addOnClassLoader.loadClass(classname);
        } catch (ClassNotFoundException e) {
            LOGGER.error("Declared \"{}\" was not found: {}", type, classname, e);
            return null;
        } catch (LinkageError e) {
            LOGGER.error("Declared \"{}\" could not be loaded: {}", type, classname, e);
            return null;
        }

        if (Modifier.isAbstract(cls.getModifiers()) || Modifier.isInterface(cls.getModifiers())) {
            LOGGER.error("Declared \"{}\" is abstract or an interface: {}", type, classname);
            return null;
        }

        if (!clazz.isAssignableFrom(cls)) {
            LOGGER.error(
                    "Declared \"{}\" is not of type \"{}\": {}", type, clazz.getName(), classname);
            return null;
        }

        try {
            @SuppressWarnings("unchecked")
            Constructor<T> c = (Constructor<T>) cls.getConstructor();
            return c.newInstance();
        } catch (LinkageError | Exception e) {
            LOGGER.error("Failed to initialise: {}", classname, e);
        }
        return null;
    }

    public static <T> List<T> loadDeclaredClasses(
            AddOnClassLoader addOnClassLoader,
            List<String> classnames,
            Class<T> clazz,
            String type) {
        validateNotNull(addOnClassLoader, "addOnClassLoader");
        validateNotNull(classnames, "classnames");
        validateNotNull(clazz, "clazz");
        validateNotNull(type, "type");

        if (classnames.isEmpty()) {
            return Collections.emptyList();
        }

        ArrayList<T> instances = new ArrayList<>(classnames.size());
        for (String classname : classnames) {
            T instance = loadAndInstantiateClassImpl(addOnClassLoader, classname, clazz, type);
            if (instance != null) {
                instances.add(instance);
            }
        }
        instances.trimToSize();
        return Collections.unmodifiableList(instances);
    }

    public static List<AbstractPlugin> getActiveScanRules(
            AddOn addOn, AddOnClassLoader addOnClassLoader) {
        validateNotNull(addOn, "addOn");
        validateNotNull(addOnClassLoader, "addOnClassLoader");

        synchronized (addOn) {
            if (addOn.isLoadedAscanrulesSet()) {
                return addOn.getLoadedAscanrules();
            }

            List<AbstractPlugin> ascanrules =
                    loadDeclaredClasses(
                            addOnClassLoader,
                            addOn.getAscanrules(),
                            AbstractPlugin.class,
                            "ascanrule");
            addOn.setLoadedAscanrules(ascanrules);
            addOn.setLoadedAscanrulesSet(true);
            return Collections.unmodifiableList(ascanrules);
        }
    }

    private static void validateNotNull(Object object, String name) {
        if (object == null) {
            throw new IllegalArgumentException("Parameter " + name + " must not be null.");
        }
    }
}
