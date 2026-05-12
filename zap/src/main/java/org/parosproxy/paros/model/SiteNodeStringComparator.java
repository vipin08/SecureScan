package org.parosproxy.paros.model;

import java.util.Comparator;

class SiteNodeStringComparator implements Comparator<SiteNode> {

    @Override
    public int compare(SiteNode sn1, SiteNode sn2) {
        int result = sn1.getName().compareTo(sn2.getName());
        if (result != 0) {
            return result;
        }
        return sn1.getNodeName().compareTo(sn2.getNodeName());
    }
}
