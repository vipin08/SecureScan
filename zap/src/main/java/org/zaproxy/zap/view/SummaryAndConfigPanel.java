package org.zaproxy.zap.view;

import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import org.apache.logging.log4j.LogManager;

public class SummaryAndConfigPanel extends JPanel {

    private static final long serialVersionUID = 622131593103359244L;

    private JEditorPane summaryArea;

    private String summaryTitleText;

    private JButton configButton;

    public SummaryAndConfigPanel(
            String summaryTitleText,
            String configButtonText,
            ActionListener configButtonActionListener) {

        super(new GridBagLayout());

        this.summaryTitleText = summaryTitleText;

        configButton = new JButton(configButtonText);
        configButton.setIcon(
                new ImageIcon(
                        SummaryAndConfigPanel.class.getResource("/resource/icon/16/041.png")));
        configButton.addActionListener(configButtonActionListener);
        this.add(configButton, LayoutHelper.getGBC(1, 0, 1, 1, 0.0D, 0.0D));

        summaryArea = new JEditorPane();
        summaryArea.setContentType("text/html");
        summaryArea.setEnabled(false);
        setSummaryContent("");
        this.add(summaryArea, LayoutHelper.getGBC(0, 0, 1, 2, 1.0D, new Insets(3, 3, 3, 3)));
    }

    public void setSummaryContent(String content) {
        LogManager.getRootLogger().info("New summary: {}", content);
        summaryArea.setText(
                "<html><b>" + summaryTitleText + "</b><br/><br/>" + content + "</html>");
    }

    public void setConfigButtonEnabled(boolean enabled) {
        this.configButton.setEnabled(enabled);
    }
}
