package org.zaproxy.zap.view.panels;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.scan.BaseScannerThread;
import org.zaproxy.zap.scan.BaseScannerThreadManager;
import org.zaproxy.zap.scan.ScanListener;
import org.zaproxy.zap.scan.ScanStartOptions;
import org.zaproxy.zap.utils.ThreadUtils;
import org.zaproxy.zap.view.LayoutHelper;
import org.zaproxy.zap.view.ScanPanel;
import org.zaproxy.zap.view.ZapToggleButton;

@SuppressWarnings("serial")
public abstract class AbstractScanToolbarStatusPanel extends AbstractContextSelectToolbarStatusPanel
        implements ScanListener {

    private static final long serialVersionUID = -2351280081989616482L;
    private static final Logger LOGGER = LogManager.getLogger(AbstractScanToolbarStatusPanel.class);

    protected static final short TOOLBAR_LOCATION_AFTER_BUTTONS = 10;

    protected static final short TOOLBAR_LOCATION_AFTER_PROGRESS_BAR = 11;

    private JButton startScanButton;
    private JButton stopScanButton;
    private ZapToggleButton pauseScanButton;
    private JProgressBar progressBar;

    private Mode mode;
    private BaseScannerThreadManager<?> threadManager;

    public AbstractScanToolbarStatusPanel(
            String prefix, ImageIcon icon, BaseScannerThreadManager<?> threadManager) {
        super(prefix, icon);

        mode = Control.getSingleton().getMode();
        this.threadManager = threadManager;
    }

    @Override
    protected void setupToolbarElements(JToolBar toolbar) {

        int x = 0;
        Insets insets = new Insets(0, 4, 0, 2);

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_START, x);

        toolbar.add(
                new JLabel(Constant.messages.getString(panelPrefix + ".toolbar.context.label")),
                LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        toolbar.add(getContextSelectComboBox(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_AFTER_CONTEXTS_SELECT, x);

        toolbar.add(getStartScanButton(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        toolbar.add(getPauseScanButton(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        toolbar.add(getStopScanButton(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_AFTER_BUTTONS, x);

        toolbar.add(getProgressBar(), LayoutHelper.getGBC(x++, 0, 1, 1, insets));

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_AFTER_PROGRESS_BAR, x);

        toolbar.add(new JLabel(), LayoutHelper.getGBC(x++, 0, 1, 1.0)); 
        if (hasOptions()) {
            toolbar.add(getOptionsButton(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        }

        this.addToolBarElements(toolbar, TOOLBAR_LOCATION_END, x);
    }

    private JButton getStartScanButton() {
        if (startScanButton == null) {
            startScanButton = new JButton();
            startScanButton.setToolTipText(
                    Constant.messages.getString(panelPrefix + ".toolbar.button.start"));
            startScanButton.setIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/131.png")));
            startScanButton.setEnabled(false);
            startScanButton.addActionListener(
                    new ActionListener() {

                        @Override
                        public void actionPerformed(ActionEvent e) {
                            startScan(getSelectedContext());
                        }
                    });
        }
        return startScanButton;
    }

    private JButton getStopScanButton() {
        if (stopScanButton == null) {
            stopScanButton = new JButton();
            stopScanButton.setToolTipText(
                    Constant.messages.getString(panelPrefix + ".toolbar.button.stop"));
            stopScanButton.setIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/142.png")));
            stopScanButton.setEnabled(false);
            stopScanButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            stopScan(getSelectedContext());
                        }
                    });
        }
        return stopScanButton;
    }

    private JToggleButton getPauseScanButton() {
        if (pauseScanButton == null) {
            pauseScanButton = new ZapToggleButton();
            pauseScanButton.setToolTipText(
                    Constant.messages.getString(panelPrefix + ".toolbar.button.pause"));
            pauseScanButton.setSelectedToolTipText(
                    Constant.messages.getString(panelPrefix + ".toolbar.button.unpause"));
            pauseScanButton.setIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/141.png")));
            pauseScanButton.setRolloverIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/141.png")));
            pauseScanButton.setSelectedIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/131.png")));
            pauseScanButton.setRolloverSelectedIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/131.png")));
            pauseScanButton.setEnabled(false);
            pauseScanButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if (isScanPaused(getSelectedContext())) {
                                resumeScan(getSelectedContext());
                            } else {
                                pauseScan(getSelectedContext());
                            }
                        }
                    });
        }
        return pauseScanButton;
    }

    private JProgressBar getProgressBar() {
        if (progressBar == null) {
            progressBar = new JProgressBar(0, 100);
            progressBar.setValue(0);
            progressBar.setSize(new Dimension(80, 20));
            progressBar.setStringPainted(true);
            progressBar.setEnabled(false);
        }
        return progressBar;
    }

    @Override
    protected void contextSelected(Context context) {
        if (context == null) {
            resetScanButtonsAndProgressBarStates(false);
            super.contextSelected(context);
            return;
        }

        if (Mode.safe.equals(this.mode)) {
            super.contextSelected(context);
            return;
        }

        if (Mode.protect.equals(this.mode) && !context.isInScope()) {
            resetScanButtonsAndProgressBarStates(false);
            super.contextSelected(context);
            return;
        }

        if (isScanStarted(context)) {
            getStartScanButton().setEnabled(false);
            getStopScanButton().setEnabled(true);
            getPauseScanButton().setEnabled(true);
            getPauseScanButton().setSelected(isScanPaused(context));
            getProgressBar().setEnabled(true);
        } else {
            resetScanButtonsAndProgressBarStates(true);
        }

        getProgressBar().setValue(getScanProgress(context));
        getProgressBar().setMaximum(getScanMaximumProgress(context));

        super.contextSelected(context);
    }

    private void resetScanButtonsAndProgressBarStates(boolean allowStartScan) {
        setScanButtonsAndProgressBarStates(false, false, allowStartScan);
        getProgressBar().setValue(0);
    }

    private void setScanButtonsAndProgressBarStates(
            boolean isStarted, boolean isPaused, boolean allowStartScan) {
        if (isStarted) {
            getStartScanButton().setEnabled(false);
            getPauseScanButton().setEnabled(true);
            getPauseScanButton().setSelected(isPaused);
            getStopScanButton().setEnabled(true);
            getProgressBar().setEnabled(true);
        } else {
            getStartScanButton().setEnabled(allowStartScan);
            getStopScanButton().setEnabled(false);
            getPauseScanButton().setEnabled(false);
            getPauseScanButton().setSelected(false);
            getProgressBar().setEnabled(false);
        }
    }

    public void sessionModeChanged(Mode mode) {
        this.mode = mode;
        switch (mode) {
            case attack:
            case standard:
            case protect:

                getContextSelectComboBox().setEnabled(true);
                if (getSelectedContext() != null) {
                    this.contextSelected(getSelectedContext());
                }
                break;
            case safe:

                resetScanButtonsAndProgressBarStates(false);
                getContextSelectComboBox().setEnabled(false);
        }
    }

    protected void pauseScan(Context context) {
        LOGGER.debug("Access Control pause on Context: {}", context);
        threadManager.getScannerThread(context.getId()).pauseScan();
    }

    protected void resumeScan(Context context) {
        LOGGER.debug("Access Control resume on Context: {}", context);
        threadManager.getScannerThread(context.getId()).resumeScan();
    }

    protected void stopScan(Context context) {
        LOGGER.debug("Access Control stop on Context: {}", context);
        threadManager.getScannerThread(context.getId()).stopScan();
    }

    protected boolean isScanStarted(Context context) {
        return threadManager.getScannerThread(context.getId()).isRunning();
    }

    protected boolean isScanPaused(Context context) {
        return threadManager.getScannerThread(context.getId()).isPaused();
    }

    protected int getScanProgress(Context context) {
        return threadManager.getScannerThread(context.getId()).getScanProgress();
    }

    protected int getScanMaximumProgress(Context context) {
        return threadManager.getScannerThread(context.getId()).getScanMaximumProgress();
    }

    @Override
    public void scanStarted(final int contextId) {
        Runnable handler =
                new Runnable() {
                    @Override
                    public void run() {
                        LOGGER.debug("ScanStarted {} on context {}", panelPrefix, contextId);
                        if (getSelectedContext() != null
                                && contextId == getSelectedContext().getId()) {
                            setScanButtonsAndProgressBarStates(true, false, false);
                            getProgressBar().setValue(0);
                        }
                    }
                };

        try {
            ThreadUtils.invokeAndWait(handler);
        } catch (InvocationTargetException | InterruptedException e) {
            LOGGER.error("Error while starting scan: {}", e.getMessage(), e);
        }
    }

    @Override
    public void scanFinished(final int contextId) {
        Runnable handler =
                new Runnable() {
                    @Override
                    public void run() {
                        LOGGER.debug("ScanFinished {} on context {}", panelPrefix, contextId);
                        if (getSelectedContext() != null
                                && contextId == getSelectedContext().getId()) {
                            setScanButtonsAndProgressBarStates(false, false, true);
                        }
                    }
                };

        try {
            ThreadUtils.invokeAndWait(handler);
        } catch (InvocationTargetException | InterruptedException e) {
            LOGGER.error("Error while finishing scan: {}", e.getMessage(), e);
        }
    }

    @Override
    public void scanProgress(final int contextId, final int progress, final int maximum) {
        Runnable handler =
                new Runnable() {
                    @Override
                    public void run() {
                        LOGGER.debug(
                                "scanProgress {} on context {} {}",
                                panelPrefix,
                                contextId,
                                progress);
                        if (getSelectedContext() != null
                                && contextId == getSelectedContext().getId()) {
                            getProgressBar().setValue(progress);
                            getProgressBar().setMaximum(maximum);
                        }
                    }
                };

        try {
            ThreadUtils.invokeAndWait(handler);
        } catch (InvocationTargetException | InterruptedException e) {
            LOGGER.error("Error while updating progress: {}", e.getMessage(), e);
        }
    }

    protected abstract void startScan(Context context);
}
