package org.zaproxy.zap.model;

import javax.swing.ListModel;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.users.User;

public interface GenericScanner extends Runnable {

    void stopScan();

    boolean isStopped();

    String getSite();

    int getProgress();

    int getMaximum();

    void pauseScan();

    void resumeScan();

    boolean isPaused();

    boolean isRunning();

    void start();

    SiteNode getStartNode();

    void setStartNode(SiteNode startNode);

    void setJustScanInScope(boolean scanInScope);

    boolean getJustScanInScope();

    ListModel<?> getList();

    void reset();

    void setScanChildren(boolean scanChildren);

    void setScanContext(Context context);

    void setScanAsUser(User user);

    void setTechSet(TechSet techSet);
}
