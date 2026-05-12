package org.zaproxy.zap.extension.autoupdate;

import org.apache.commons.lang3.Validate;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.utils.Enableable;

public class AddOnWrapper extends Enableable {

    public enum Status {
        newAddon,
        newVersion
    }

    private AddOn addOn = null;
    private AddOn.InstallationStatus installationStatus;
    private AddOn addOnUpdate;
    private Status status = null;
    private int progress = 0;
    private boolean failed = false;

    private String runningIssues;

    private boolean addOnRunningIssues;

    private String updateIssues;

    private boolean addOnUpdateIssues;

    public AddOnWrapper(AddOn addOn, Status status) {
        this(addOn, status, "");
    }

    public AddOnWrapper(AddOn addOn, Status status, String runningIssues) {
        Validate.notNull(runningIssues, "Parameter runningIssues must not be null.");

        this.addOn = addOn;
        this.installationStatus = addOn.getInstallationStatus();
        this.status = status;
        this.runningIssues = runningIssues;
        this.updateIssues = "";
    }

    public AddOn getAddOn() {
        return addOn;
    }

    public Status getStatus() {
        return status;
    }

    public int getProgress() {
        return progress;
    }

    public void setAddOn(AddOn addOn) {
        this.addOn = addOn;
        this.installationStatus = addOn.getInstallationStatus();
        addOnUpdate = null;
        progress = 0;
        status = null;
        failed = false;
        setEnabled(false);
    }

    public AddOn.InstallationStatus getInstallationStatus() {
        return installationStatus;
    }

    public void setInstallationStatus(AddOn.InstallationStatus installationStatus) {
        this.installationStatus = installationStatus;
    }

    public void setAddOnUpdate(AddOn addOnUpdate) {
        this.addOnUpdate = addOnUpdate;
        setStatus(AddOnWrapper.Status.newVersion);
    }

    public AddOn getAddOnUpdate() {
        return addOnUpdate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public boolean isFailed() {
        return failed;
    }

    public void setFailed(boolean failed) {
        this.failed = failed;
    }

    public boolean isAddOnRunningIssues() {
        return addOnRunningIssues;
    }

    public boolean hasRunningIssues() {
        return !runningIssues.isEmpty();
    }

    public String getRunningIssues() {
        return runningIssues;
    }

    public void setRunningIssues(String runningIssues, boolean addOnIssues) {
        Validate.notNull(runningIssues, "Parameter runningIssues must not be null.");

        this.runningIssues = runningIssues;
        this.addOnRunningIssues = addOnIssues;
    }

    public boolean isAddOnUpdateIssues() {
        return addOnUpdateIssues;
    }

    public boolean hasUpdateIssues() {
        return !updateIssues.isEmpty();
    }

    public String getUpdateIssues() {
        return updateIssues;
    }

    public void setUpdateIssues(String updateIssues, boolean addOnIssues) {
        Validate.notNull(updateIssues, "Parameter updateIssues must not be null.");

        this.updateIssues = updateIssues;
        this.addOnUpdateIssues = addOnIssues;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + ((addOn == null) ? 0 : addOn.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!super.equals(obj)) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        AddOnWrapper other = (AddOnWrapper) obj;
        if (addOn == null) {
            if (other.addOn != null) {
                return false;
            }
        } else if (!addOn.equals(other.addOn)) {
            return false;
        }
        return true;
    }
}
