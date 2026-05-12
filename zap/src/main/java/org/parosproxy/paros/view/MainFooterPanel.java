package org.parosproxy.paros.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;

public class MainFooterPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private JToolBar footerToolbarLeft = null;
    private JToolBar footerToolbarRight = null;
    private JLabel alertHigh = null;
    private JLabel alertMedium = null;
    private JLabel alertLow = null;
    private JLabel alertInfo = null;

    public MainFooterPanel() {
        super();
        initialise();
    }

    public void initialise() {
        setLayout(new GridBagLayout());
        setPreferredSize(DisplayUtils.getScaledDimension(getMaximumSize().width, 20));
        setMaximumSize(DisplayUtils.getScaledDimension(getMaximumSize().width, 20));

        this.setBorder(BorderFactory.createEtchedBorder());

        GridBagConstraints gbcToolbarLeft = new GridBagConstraints();
        GridBagConstraints gbcToolbarRight = new GridBagConstraints();
        GridBagConstraints gbcDummyToFillSpace = new GridBagConstraints();

        gbcToolbarLeft.gridx = 0;
        gbcToolbarLeft.gridy = 0;
        gbcToolbarLeft.insets = new Insets(0, 5, 0, 0);
        gbcToolbarLeft.anchor = GridBagConstraints.WEST;

        gbcDummyToFillSpace.gridx = 1;
        gbcDummyToFillSpace.gridy = 0;
        gbcDummyToFillSpace.weightx = 1.0;
        gbcDummyToFillSpace.weighty = 1.0;
        gbcDummyToFillSpace.anchor = GridBagConstraints.EAST;
        gbcDummyToFillSpace.fill = GridBagConstraints.HORIZONTAL;

        gbcToolbarRight.gridx = 2;
        gbcToolbarRight.gridy = 0;
        gbcToolbarRight.insets = new Insets(0, 5, 0, 0);
        gbcToolbarRight.anchor = GridBagConstraints.EAST;

        JLabel dummyLabel = new JLabel();

        add(getToolbarLeft(), gbcToolbarLeft);
        add(dummyLabel, gbcDummyToFillSpace);
        add(getToolbarRight(), gbcToolbarRight);

        footerToolbarLeft.add(new ZapHtmlLabel(Constant.messages.getString("footer.alerts.label")));

        footerToolbarLeft.add(getAlertHigh());

        footerToolbarLeft.add(getAlertMedium());

        footerToolbarLeft.add(getAlertLow());

        footerToolbarLeft.add(getAlertInfo());

        footerToolbarRight.add(new JLabel(Constant.messages.getString("footer.status.label")));
    }

    private JToolBar getToolbarLeft() {
        if (footerToolbarLeft == null) {
            footerToolbarLeft = new JToolBar();
            footerToolbarLeft.setEnabled(true);
            footerToolbarLeft.setFloatable(false);
            footerToolbarLeft.setRollover(true);
            footerToolbarLeft.setName("Footer Toolbar Left");
            footerToolbarLeft.setBorder(BorderFactory.createEmptyBorder());
        }
        return footerToolbarLeft;
    }

    private JToolBar getToolbarRight() {
        if (footerToolbarRight == null) {
            footerToolbarRight = new JToolBar();
            footerToolbarRight.setEnabled(true);
            footerToolbarRight.setFloatable(false);
            footerToolbarRight.setRollover(true);
            footerToolbarRight.setName("Footer Toolbar Right");
            footerToolbarRight.setBorder(BorderFactory.createEmptyBorder());
        }
        return footerToolbarRight;
    }

    public void addAlertFlag(JButton button) {
        getToolbarLeft().add(button);
    }

    public void addSeparator() {
        getToolbarLeft().addSeparator();
    }

    private JLabel getAlertHigh() {
        if (alertHigh == null) {
            alertHigh =
                    createAlertLabel(
                            Constant.messages.getString("footer.alerts.high.tooltip"),
                            Constant.HIGH_FLAG_IMAGE_URL); 
        }
        return alertHigh;
    }

    public void setAlertHigh(int alert) {
        getAlertHigh().setText(Integer.toString(alert));
    }

    private JLabel getAlertMedium() {
        if (alertMedium == null) {
            alertMedium =
                    createAlertLabel(
                            Constant.messages.getString("footer.alerts.medium.tooltip"),
                            Constant.MED_FLAG_IMAGE_URL); 
        }
        return alertMedium;
    }

    public void setAlertMedium(int alert) {
        getAlertMedium().setText(Integer.toString(alert));
    }

    private JLabel getAlertLow() {
        if (alertLow == null) {
            alertLow =
                    createAlertLabel(
                            Constant.messages.getString("footer.alerts.low.tooltip"),
                            Constant.LOW_FLAG_IMAGE_URL); 
        }
        return alertLow;
    }

    public void setAlertLow(int alert) {
        getAlertLow().setText(Integer.toString(alert));
    }

    private JLabel getAlertInfo() {
        if (alertInfo == null) {
            alertInfo =
                    createAlertLabel(
                            Constant.messages.getString("footer.alerts.info.tooltip"),
                            Constant.INFO_FLAG_IMAGE_URL); 
        }
        return alertInfo;
    }

    public void setAlertInfo(int alert) {
        getAlertInfo().setText(Integer.toString(alert));
    }

    private JLabel createAlertLabel(String toolTipText, URL imageUrl) throws NullPointerException {
        JLabel label =
                new JLabel(
                        "0", DisplayUtils.getScaledIcon(new ImageIcon(imageUrl)), JLabel.LEADING);
        label.setToolTipText(toolTipText);
        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

        return label;
    }

    public void addFooterToolbarRightLabel(JLabel label) {
        DisplayUtils.scaleIcon(label);
        this.footerToolbarRight.add(label);
        this.validate();
    }

    public void removeFooterToolbarRightLabel(JLabel label) {
        this.footerToolbarRight.remove(label);
        this.validate();
    }

    public void addFooterToolbarRightComponent(JComponent comp) {
        if (comp instanceof JLabel) {
            DisplayUtils.scaleIcon((JLabel) comp);
        } else if (comp instanceof JButton) {
            DisplayUtils.scaleIcon((JButton) comp);
        }
        this.footerToolbarRight.add(comp);
        this.validate();
    }

    public void removeFooterToolbarRightComponent(JComponent comp) {
        this.footerToolbarRight.remove(comp);
        this.validate();
    }

    public void addFooterToolbarLeftComponent(JComponent comp) {
        if (comp instanceof JLabel) {
            DisplayUtils.scaleIcon((JLabel) comp);
        } else if (comp instanceof JButton) {
            DisplayUtils.scaleIcon((JButton) comp);
        }
        this.footerToolbarLeft.add(comp);
        this.validate();
    }

    public void removeFooterToolbarLeftComponent(JComponent comp) {
        this.footerToolbarLeft.remove(comp);
        this.validate();
    }

    public void removeFooterToolbarLeftLabel(JLabel label) {
        this.footerToolbarLeft.remove(label);
        this.validate();
    }

    public void addFooterSeparator() {
        this.footerToolbarRight.addSeparator();
    }
}
