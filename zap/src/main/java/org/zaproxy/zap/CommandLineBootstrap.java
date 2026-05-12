package org.zaproxy.zap;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.FileAlreadyExistsException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.CommandLine;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.utils.ZapSupportUtils;

public class CommandLineBootstrap extends HeadlessBootstrap {

    private static final Logger LOGGER = LogManager.getLogger(CommandLineBootstrap.class);

    public CommandLineBootstrap(CommandLine cmdLineArgs) {
        super(cmdLineArgs);
    }

    @Override
    public int start() {
        int rc = super.start();
        if (rc != 0) {
            return rc;
        }

        if (!getArgs().isNoStdOutLog()) {
            disableStdOutLog();
        }

        LOGGER.info(getStartingMessage());

        try {
            initModel();
        } catch (Exception e) {
            if (e instanceof FileNotFoundException) {
                System.out.println(Constant.messages.getString("start.db.error"));
                System.out.println(e.getLocalizedMessage());
            }

            throw new RuntimeException(e);
        }

        Control control;
        try {
            control = initControl();
        } catch (IllegalStateException e) {
            System.err.println("Failed to start ZAP. " + e.getMessage());
            return 1;
        }

        warnAddOnsAndExtensionsNoLongerRunnable();

        try {
            control.getExtensionLoader().hookCommandLineListener(getArgs());
            File sbomFile = getArgs().getSaveSbomZip();
            if (getArgs().isEnabled(CommandLine.HELP) || getArgs().isEnabled(CommandLine.HELP2)) {
                System.out.println(getArgs().getHelp());

            } else if (getArgs().isReportVersion()) {
                System.out.println(Constant.PROGRAM_VERSION);

            } else if (getArgs().isDisplaySupportInfo()) {
                System.out.println(ZapSupportUtils.getAll(false));

            } else if (sbomFile != null) {
                if (sbomFile.exists()) {
                    throw new FileAlreadyExistsException(
                            sbomFile.getAbsolutePath(), null, "File already exists");
                }

                int count = ZapSupportUtils.saveSbomZip(sbomFile);
                if (count == 0) {
                    System.out.println(
                            Constant.messages.getString("support.savesbom.warn.nosboms"));
                } else {
                    System.out.println(
                            Constant.messages.getString(
                                    "support.savesbom.info.generated",
                                    count,
                                    sbomFile.getAbsolutePath()));
                }

            } else {
                if (handleCmdLineSessionArgsSynchronously(control)) {
                    recordStartStats();
                    control.runCommandLine();

                    try {
                        Thread.sleep(1000);

                    } catch (final InterruptedException e) {
                    }

                } else {
                    rc = 1;
                }
            }
        } catch (ShutdownRequestedException e) {
            rc = 1;
        } catch (final Exception e) {
            LOGGER.error(e.getMessage(), e);
            System.out.println(e.getMessage());
            System.out.println();

            System.out.println(getArgs().getHelp());
            rc = 1;

        } finally {
            control.shutdown(
                    Model.getSingleton().getOptionsParam().getDatabaseParam().isCompactDatabase());
            LOGGER.info("{} terminated.", Constant.PROGRAM_TITLE);
        }
        if (rc == 0) {
            rc = control.getExitStatus();
        }

        return rc;
    }

    @Override
    protected Logger getLogger() {
        return LOGGER;
    }
}
