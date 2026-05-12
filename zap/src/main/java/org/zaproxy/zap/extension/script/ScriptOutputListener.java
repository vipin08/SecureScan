package org.zaproxy.zap.extension.script;

@FunctionalInterface
public interface ScriptOutputListener {

    void output(ScriptWrapper script, String output);
}
