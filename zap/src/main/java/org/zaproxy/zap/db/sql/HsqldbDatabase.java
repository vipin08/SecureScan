package org.zaproxy.zap.db.sql;

import java.io.File;

public class HsqldbDatabase extends SqlDatabase {

    public HsqldbDatabase() {
        super();
    }

    @Override
    public void deleteSession(String sessionName) {
        super.deleteSession(sessionName);
        getLogger().debug("deleteSession {}", sessionName);

        deleteDbFile(new File(sessionName));
        deleteDbFile(new File(sessionName + ".data"));
        deleteDbFile(new File(sessionName + ".script"));
        deleteDbFile(new File(sessionName + ".properties"));
        deleteDbFile(new File(sessionName + ".backup"));
        deleteDbFile(new File(sessionName + ".lobs"));
    }

    private void deleteDbFile(File file) {
        getLogger().debug("Deleting {}", file.getAbsolutePath());
        if (file.exists()) {
            if (!file.delete()) {
                getLogger().error("Failed to delete {}", file.getAbsolutePath());
            }
        }
    }

    @Override
    protected SqlDatabaseServer createDatabaseServer(String path) throws Exception {
        return new HsqldbDatabaseServer(path);
    }

    @Override
    public void close(boolean compact, boolean cleanup) {
        getLogger().debug("close");
        super.close(compact, cleanup);
        if (this.getDatabaseServer() == null) {
            return;
        }

        try {

            ((HsqldbDatabaseServer) this.getDatabaseServer()).shutdown(compact);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
        }
    }

    @Override
    public boolean isFileBased() {
        return true;
    }
}
