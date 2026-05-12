package org.zaproxy.zap.extension;

import org.zaproxy.zap.control.AddOn;

public interface AddOnInstallationStatusListener {

    public interface StatusUpdate {

        public enum Status {
            INSTALL,
            INSTALLED,
            SOFT_UNINSTALL,
            SOFT_UNINSTALLED,
            UNINSTALL,
            UNINSTALLED,
        }

        boolean isSuccessful();

        Status getStatus();

        AddOn getAddOn();
    }

    default void update(StatusUpdate statusUpdate) {
        switch (statusUpdate.getStatus()) {
            case INSTALLED:
                addOnInstalled(statusUpdate.getAddOn());
                break;

            case SOFT_UNINSTALLED:
                addOnSoftUninstalled(statusUpdate.getAddOn(), statusUpdate.isSuccessful());
                break;

            case UNINSTALLED:
                addOnUninstalled(statusUpdate.getAddOn(), statusUpdate.isSuccessful());
                break;

            default:
        }
    }

    @Deprecated(since = "2.15.0", forRemoval = true)
    default void addOnInstalled(AddOn addOn) {}

    @Deprecated(since = "2.15.0", forRemoval = true)
    default void addOnSoftUninstalled(AddOn addOn, boolean successfully) {}

    @Deprecated(since = "2.15.0", forRemoval = true)
    default void addOnUninstalled(AddOn addOn, boolean successfully) {}
}
