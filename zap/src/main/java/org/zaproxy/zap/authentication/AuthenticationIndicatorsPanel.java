package org.zaproxy.zap.authentication;

public interface AuthenticationIndicatorsPanel {

    String getLoggedInIndicatorPattern();

    void setLoggedInIndicatorPattern(String loggedInIndicatorPattern);

    void setLoggedInIndicatorEnabled(boolean enabled);

    void setLoggedInIndicatorToolTip(String toolTip);

    String getLoggedOutIndicatorPattern();

    void setLoggedOutIndicatorPattern(String loggedOutIndicatorPattern);

    void setLoggedOutIndicatorEnabled(boolean enabled);

    void setLoggedOutIndicatorToolTip(String toolTip);
}
