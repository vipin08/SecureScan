package org.zaproxy.zap;

import java.io.FileNotFoundException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.CommandLine;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.view.View;

class DaemonBootstrap extends HeadlessBootstrap {

    private static final Logger LOGGER = LogManager.getLogger(DaemonBootstrap.class);

    public DaemonBootstrap(CommandLine cmdLineArgs) {
        super(cmdLineArgs);
    }

    @Override
    public int start() {
        int rc = super.start();
        if (rc != 0) {
            return rc;
        }

        View.setDaemon(true); 

        LOGGER.info(getStartingMessage());

        try {
            initModel();
        } catch (Exception e) {
            if (e instanceof FileNotFoundException) {
                System.out.println(Constant.messages.getString("start.db.error"));
                System.out.println(e.getLocalizedMessage());
            }

            LOGGER.fatal(e.getMessage(), e);
            return 1;
        }

        final Thread t =
                new Thread(
                        new Runnable() {

                            @Override
                            public void run() {
                                Control control;
                                try {
                                    control = initControl();
                                } catch (IllegalStateException e) {
                                    System.err.println("Failed to start ZAP. " + e.getMessage());
                                    return;
                                }

                                warnAddOnsAndExtensionsNoLongerRunnable();

                                if (!handleCmdLineSessionArgsSynchronously(control)) {
                                    return;
                                }

                                HeadlessBootstrap.checkForUpdates();

                                try {

                                    control.getExtensionLoader().hookCommandLineListener(getArgs());
                                    recordStartStats();
                                    control.runCommandLine();
                                } catch (ShutdownRequestedException e) {
                                    control.shutdown(false);
                                    LOGGER.info("{} terminated.", Constant.PROGRAM_TITLE);
                                    return;
                                } catch (Exception e) {
                                    LOGGER.error(e.getMessage(), e);
                                }

                                while (true) {
                                    try {
                                        Thread.sleep(100000);

                                    } catch (InterruptedException e) {

                                    }
                                }
                            }
                        });

        t.setName("ZAP-daemon");
        t.start();

        return 0;
    }

    @Override
    protected Logger getLogger() {
        return LOGGER;
    }
}
