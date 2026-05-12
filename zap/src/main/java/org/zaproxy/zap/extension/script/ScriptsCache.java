package org.zaproxy.zap.extension.script;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

public class ScriptsCache<T> {

    private final ExtensionScript extensionScript;
    private final Configuration<T> config;
    private final InterfaceProvider<T> interfaceProvider;
    private final Map<ScriptWrapper, CachedScript<T>> cache;

    private List<CachedScript<T>> cachedScripts;

    ScriptsCache(ExtensionScript extensionScript, Configuration<T> config) {
        this.extensionScript = extensionScript;
        this.config = config;
        this.interfaceProvider =
                config.getInterfaceProvider() == null
                        ? createDefaultInterfaceProvider()
                        : config.getInterfaceProvider();
        this.cache = Collections.synchronizedMap(new HashMap<>());
        this.cachedScripts = Collections.emptyList();
    }

    private InterfaceProvider<T> createDefaultInterfaceProvider() {
        return (scriptWrapper, targetInterface) -> {
            T script = extensionScript.getInterface(scriptWrapper, targetInterface);
            if (script == null) {
                extensionScript.handleFailedScriptInterface(
                        scriptWrapper,
                        config.getInterfaceErrorMessageProvider().getErrorMessage(scriptWrapper));
            }
            return script;
        };
    }

    public void refresh() {
        synchronized (cache) {
            List<ScriptWrapper> latestScripts = extensionScript.getScripts(config.getScriptType());
            cache.keySet().retainAll(latestScripts);
            List<CachedScript<T>> latestCachedScripts = new ArrayList<>();
            latestScripts.forEach(
                    scriptWrapper -> refreshScriptImpl(scriptWrapper, latestCachedScripts));

            cachedScripts = Collections.unmodifiableList(latestCachedScripts);
        }
    }

    private void refreshScriptImpl(
            ScriptWrapper scriptWrapper, List<CachedScript<T>> latestCachedScripts) {
        CachedScript<T> cachedScript = cache.computeIfAbsent(scriptWrapper, CachedScript::new);
        if (!cachedScript.isEnabled()) {
            cachedScript.setScript(null);
            return;
        }

        if (!cachedScript.hasChanged()) {
            latestCachedScripts.add(cachedScript);
            return;
        }

        cachedScript.setScript(null);
        try {
            T script = interfaceProvider.getInterface(scriptWrapper, config.getTargetInterface());
            if (script != null) {
                cachedScript.setScript(script);
                latestCachedScripts.add(cachedScript);
            }
        } catch (Exception e) {
            extensionScript.handleScriptException(scriptWrapper, e);
        }
    }

    public void execute(ScriptAction<T> action) {
        cachedScripts.forEach(
                e -> {
                    try {
                        e.execute(
                                () -> {
                                    action.apply(e.getScript());
                                    return null;
                                });
                    } catch (Exception ex) {
                        extensionScript.handleScriptException(e.getScriptWrapper(), ex);
                    }
                });
    }

    public void refreshAndExecute(ScriptAction<T> action) {
        refresh();
        execute(action);
    }

    public void execute(ScriptWrapperAction<T> action) {
        cachedScripts.forEach(
                e -> {
                    ScriptWrapper sw = e.getScriptWrapper();
                    try {
                        ExtensionScript.recordScriptCalledStats(sw);
                        e.execute(
                                () -> {
                                    action.apply(sw, e.getScript());
                                    return null;
                                });
                    } catch (Exception ex) {
                        extensionScript.handleScriptException(sw, ex);
                    }
                });
    }

    public void refreshAndExecute(ScriptWrapperAction<T> action) {
        refresh();
        execute(action);
    }

    public List<CachedScript<T>> getCachedScripts() {
        return cachedScripts;
    }

    public static class CachedScript<T> {

        private final ScriptWrapper scriptWrapper;
        private int currentModCount;
        private T script;

        CachedScript(ScriptWrapper scriptWrapper) {
            this.scriptWrapper = scriptWrapper;
            this.currentModCount = scriptWrapper.getModCount();
        }

        public ScriptWrapper getScriptWrapper() {
            return scriptWrapper;
        }

        public T getScript() {
            return script;
        }

        void setScript(T script) {
            this.script = script;
        }

        <R> R execute(Callable<R> action) throws Exception {
            if (isSyncAccess()) {
                synchronized (this) {
                    return action.call();
                }
            }
            return action.call();
        }

        private boolean isSyncAccess() {
            ScriptEngineWrapper engine = scriptWrapper.getEngine();
            return engine != null && engine.isSingleThreaded();
        }

        boolean hasChanged() {
            if (script == null) {
                return true;
            }

            int previousModCount = currentModCount;
            currentModCount = scriptWrapper.getModCount();
            return previousModCount != currentModCount;
        }

        boolean isEnabled() {
            return scriptWrapper.isEnabled();
        }
    }

    public static class Configuration<T> {

        private final String scriptType;
        private final Class<T> targetInterface;
        private final InterfaceProvider<T> interfaceProvider;
        private final InterfaceErrorMessageProvider interfaceErrorMessageProvider;

        private Configuration(
                String scriptType,
                Class<T> targetInterface,
                InterfaceProvider<T> interfaceProvider,
                InterfaceErrorMessageProvider interfaceErrorMessageProvider) {
            this.scriptType = scriptType;
            this.targetInterface = targetInterface;
            this.interfaceProvider = interfaceProvider;
            this.interfaceErrorMessageProvider = interfaceErrorMessageProvider;
        }

        public String getScriptType() {
            return scriptType;
        }

        public Class<T> getTargetInterface() {
            return targetInterface;
        }

        public InterfaceProvider<T> getInterfaceProvider() {
            return interfaceProvider;
        }

        public InterfaceErrorMessageProvider getInterfaceErrorMessageProvider() {
            return interfaceErrorMessageProvider;
        }

        public static <T1> Builder<T1> builder() {
            return new Builder<>();
        }

        public static class Builder<T> {

            private String scriptType;
            private Class<T> targetInterface;
            private InterfaceProvider<T> interfaceProvider;
            private InterfaceErrorMessageProvider interfaceErrorMessageProvider;

            private Builder() {}

            public Builder<T> setScriptType(String scriptType) {
                this.scriptType = scriptType;
                return this;
            }

            public Builder<T> setTargetInterface(Class<T> targetInterface) {
                this.targetInterface = targetInterface;
                return this;
            }

            public Builder<T> setInterfaceProvider(InterfaceProvider<T> interfaceProvider) {
                this.interfaceProvider = interfaceProvider;
                return this;
            }

            public Builder<T> setInterfaceErrorMessageProvider(
                    InterfaceErrorMessageProvider interfaceErrorMessageProvider) {
                this.interfaceErrorMessageProvider = interfaceErrorMessageProvider;
                return this;
            }

            public final Configuration<T> build() {
                if (scriptType == null || scriptType.isEmpty()) {
                    throw new IllegalStateException("The script type must be set.");
                }
                if (targetInterface == null) {
                    throw new IllegalStateException("The target interface must be set.");
                }

                if (interfaceProvider != null && interfaceErrorMessageProvider != null) {
                    throw new IllegalStateException(
                            "The interface error message provider must not be set if using an interface provider.");
                }

                return new Configuration<>(
                        scriptType,
                        targetInterface,
                        interfaceProvider,
                        interfaceErrorMessageProvider);
            }
        }
    }

    public interface ScriptAction<T> {

        void apply(T script) throws Exception;
    }

    public interface ScriptWrapperAction<T> {

        void apply(ScriptWrapper wrapper, T script) throws Exception;
    }

    public interface InterfaceProvider<T> {

        T getInterface(ScriptWrapper scriptWrapper, Class<T> targetInterface) throws Exception;
    }

    public interface InterfaceErrorMessageProvider {

        String getErrorMessage(ScriptWrapper scriptWrapper);
    }
}
