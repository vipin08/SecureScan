package org.parosproxy.paros.extension;

import java.io.File;
import java.util.List;
import org.zaproxy.zap.ShutdownRequestedException;

public interface CommandLineListener {

    void execute(CommandLineArgument[] args);

    default void preExecute(CommandLineArgument[] args) {}

    boolean handleFile(File file);

    List<String> getHandledExtensions();
}
