package org.zaproxy.zap.extension.help;

import java.util.Locale;
import javax.help.HelpSet;
import javax.help.Map.ID;
import javax.help.TOCItem;

public class ZapTocItem extends TOCItem {

    private static final long serialVersionUID = -1267310421450082382L;

    private final String tocId;

    public ZapTocItem() {
        super(null, null, null);

        this.tocId = null;
    }

    public ZapTocItem(ID id, ID imageID, Locale locale, String tocId) {
        super(id, imageID, locale);

        this.tocId = tocId;
    }

    public ZapTocItem(ID id, ID imageID, HelpSet hs, Locale locale, String tocId) {
        super(id, imageID, hs, locale);

        this.tocId = tocId;
    }

    public String getTocId() {
        return tocId;
    }
}
