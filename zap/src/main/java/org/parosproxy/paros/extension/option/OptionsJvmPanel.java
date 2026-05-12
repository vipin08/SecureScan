package org.parosproxy.paros.extension.option;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.utils.ZapLabel;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.LayoutHelper;
import org.zaproxy.zap.view.renderer.SizeBytesStringValue;

public class OptionsJvmPanel extends AbstractParamPanel {

    private static final long serialVersionUID = -7541236934312940852L;
    private static final Path JVM_PROPERTIES_FILE =
            Paths.get(Constant.getDefaultHomeDirectory(false), ".ZAP_JVM.properties");

    private static final String NAME = Constant.messages.getString("jvm.options.title");

    private static final SizeBytesStringValue sbsv = new SizeBytesStringValue(false);

    private ZapTextField jvmOptionsField = null;

    private ZapLabel sizeMemoryLabel = null;
    private ZapLabel usedMemoryLabel = null;
    private ZapLabel maxMemoryLabel = null;

    public OptionsJvmPanel() {
        super();
        setName(NAME);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());

        int row = 0;
        JLabel jvmOptionsLabel =
                new JLabel(Constant.messages.getString("jvm.options.label.jvmoptions"));
        jvmOptionsLabel.setLabelFor(getJvmOptionsField());

        panel.add(jvmOptionsLabel, LayoutHelper.getGBC(0, row, 1, 2.0));
        panel.add(getJvmOptionsField(), LayoutHelper.getGBC(1, row, 1, 8.0));

        panel.add(
                new JLabel(Constant.messages.getString("jvm.options.warning.restart")),
                LayoutHelper.getGBC(0, ++row, 2, 1.0));

        panel.add(
                new JSeparator(SwingConstants.HORIZONTAL),
                LayoutHelper.getGBC(0, ++row, 2, 0.0D, 0.0D));

        panel.add(getSizeMemoryLabel(), LayoutHelper.getGBC(0, ++row, 2, 1.0));
        panel.add(getUsedMemoryLabel(), LayoutHelper.getGBC(0, ++row, 2, 1.0));
        panel.add(getMaxMemoryLabel(), LayoutHelper.getGBC(0, ++row, 2, 1.0));

        panel.add(new JLabel(), LayoutHelper.getGBC(0, 10, 1, 0.5D, 1.0D)); 

        this.add(panel);
    }

    private ZapTextField getJvmOptionsField() {
        if (jvmOptionsField == null) {
            jvmOptionsField = new ZapTextField();
        }
        return jvmOptionsField;
    }

    private ZapLabel getSizeMemoryLabel() {
        if (sizeMemoryLabel == null) {
            sizeMemoryLabel = new ZapLabel();
        }
        return sizeMemoryLabel;
    }

    private ZapLabel getUsedMemoryLabel() {
        if (usedMemoryLabel == null) {
            usedMemoryLabel = new ZapLabel();
        }
        return usedMemoryLabel;
    }

    private ZapLabel getMaxMemoryLabel() {
        if (maxMemoryLabel == null) {
            maxMemoryLabel = new ZapLabel();
        }
        return maxMemoryLabel;
    }

    private void updateMemoryLabel(ZapLabel labelToUpdate, String key, long value) {
        labelToUpdate.setText(Constant.messages.getString(key, sbsv.getString(value)));
    }

    @Override
    public void initParam(Object obj) {
        long size = Runtime.getRuntime().totalMemory();

        updateMemoryLabel(getSizeMemoryLabel(), "jvm.options.memory.size", size);
        updateMemoryLabel(
                getUsedMemoryLabel(),
                "jvm.options.memory.used",
                size - Runtime.getRuntime().freeMemory());
        updateMemoryLabel(
                getMaxMemoryLabel(), "jvm.options.memory.max", Runtime.getRuntime().maxMemory());
        try {

            if (Files.exists(JVM_PROPERTIES_FILE)) {
                List<String> lines =
                        Files.readAllLines(JVM_PROPERTIES_FILE, StandardCharsets.UTF_8);
                if (lines.size() > 0) {
                    getJvmOptionsField().setText(lines.get(0));
                }
            }
        } catch (IOException e) {

        }
    }

    @Override
    public void reset() {
        getJvmOptionsField().setText("");
        saveJvmFile();
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        saveJvmFile();
    }

    private void saveJvmFile() {
        try {
            String opts = getJvmOptionsField().getText();
            if (opts.length() == 0) {

                Files.deleteIfExists(JVM_PROPERTIES_FILE);
            } else {
                if (!JVM_PROPERTIES_FILE.getParent().toFile().exists()) {

                    JVM_PROPERTIES_FILE.getParent().toFile().mkdirs();
                }

                Files.write(JVM_PROPERTIES_FILE, opts.getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            View.getSingleton()
                    .showWarningDialog(
                            this,
                            Constant.messages.getString(
                                    "jvm.options.error.writing",
                                    JVM_PROPERTIES_FILE.toAbsolutePath(),
                                    e.getMessage()));
        }
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.options.jvm";
    }
}
