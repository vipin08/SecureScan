package org.zaproxy.zap.extension;

import org.parosproxy.paros.model.SiteNode;

public interface XmlReporterExtension {

    String getXml(SiteNode site);
}
