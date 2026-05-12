package org.zaproxy.zap.tasks.internal;

import java.util.List;

public class RepoData {

    private String cloneUrl;
    private String branch;
    private List<String> projects;

    public String getCloneUrl() {
        return cloneUrl;
    }

    public String getBranch() {
        return branch;
    }

    public List<String> getProjects() {
        return projects;
    }
}
