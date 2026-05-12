package org.zaproxy.zap.extension.autoupdate;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpSender;
import org.parosproxy.paros.view.View;

public class DownloadManager extends Thread {
    private static final Logger LOGGER = LogManager.getLogger(DownloadManager.class);
    private final int initiator;
    private Collection<Downloader> currentDownloads = new ConcurrentLinkedQueue<>();
    private Collection<Downloader> completedDownloads = new ConcurrentLinkedQueue<>();
    private boolean shutdown = false;
    private boolean cancelDownloads = false;

    @Deprecated
    public DownloadManager(org.parosproxy.paros.network.ConnectionParam connectionParam) {
        this(HttpSender.CHECK_FOR_UPDATES_INITIATOR);
    }

    DownloadManager(int initiator) {
        super("ZAP-DownloadManager");
        setDaemon(true);
        this.initiator = initiator;
    }

    public Downloader downloadFile(URL url, File targetFile, long size, String hash) {
        LOGGER.debug("Download file {} to {}", url, targetFile.getAbsolutePath());

        Downloader dl = new Downloader(url, targetFile, size, hash, initiator);
        dl.start();
        this.currentDownloads.add(dl);
        return dl;
    }

    @Override
    public void run() {
        while (getCurrentDownloadCount() > 0 || !shutdown) {

            List<Downloader> finishedDownloads = new ArrayList<>();
            for (Downloader dl : this.currentDownloads) {
                if (!dl.isAlive()) {
                    if (dl.getException() != null) {
                        LOGGER.debug("Download failed {}", dl.getTargetFile().getAbsolutePath());
                    } else if (dl.isValidated()) {
                        LOGGER.debug("Download finished {}", dl.getTargetFile().getAbsolutePath());
                    } else if (dl.isCancelled()) {
                        LOGGER.debug("Download cancelled {}", dl.getTargetFile().getAbsolutePath());
                    } else {

                        LOGGER.error("Validation failed {}", dl.getTargetFile().getAbsolutePath());
                        dl.cancelDownload();
                        if (View.isInitialised()) {
                            View.getSingleton()
                                    .showWarningDialog(
                                            Constant.messages.getString(
                                                    "cfu.warn.badhash",
                                                    dl.getTargetFile().getName()));
                        }
                    }
                    finishedDownloads.add(dl);
                } else if (this.cancelDownloads) {
                    LOGGER.debug("Cancelling download {}", dl.getTargetFile().getAbsolutePath());
                    dl.cancelDownload();
                } else {
                    LOGGER.debug(
                            "Still downloading {} progress % {}",
                            dl.getTargetFile().getAbsolutePath(), dl.getProgressPercent());
                }
            }
            for (Downloader dl : finishedDownloads) {
                this.completedDownloads.add(dl);
                this.currentDownloads.remove(dl);
            }
            try {
                if (getCurrentDownloadCount() > 0) {
                    sleep(200);
                } else {
                    sleep(1000);
                }
            } catch (InterruptedException e) {

            }
        }
        LOGGER.debug("Shutdown");
    }

    public int getCurrentDownloadCount() {
        return this.currentDownloads.size();
    }

    public void shutdown(boolean cancelDownloads) {
        this.shutdown = true;
        this.cancelDownloads = cancelDownloads;
    }

    public int getProgressPercent(URL url) throws Exception {
        for (Downloader dl : this.currentDownloads) {
            if (dl.getUrl().equals(url)) {
                if (dl.getException() != null) {
                    throw dl.getException();
                }
                return dl.getProgressPercent();
            }
        }
        for (Downloader dl : this.completedDownloads) {
            if (dl.getUrl().equals(url)) {
                if (dl.getException() != null) {
                    throw dl.getException();
                }
                return 100;
            }
        }
        return -1;
    }

    public List<Downloader> getProgress() {
        List<Downloader> allDownloads = new ArrayList<>();
        for (Downloader d : this.currentDownloads) {
            allDownloads.add(d);
        }
        for (Downloader d : this.completedDownloads) {
            allDownloads.add(d);
        }
        return allDownloads;
    }
}
