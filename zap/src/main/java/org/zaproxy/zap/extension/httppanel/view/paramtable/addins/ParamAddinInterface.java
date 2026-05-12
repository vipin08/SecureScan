package org.zaproxy.zap.extension.httppanel.view.paramtable.addins;

import java.io.UnsupportedEncodingException;

public interface ParamAddinInterface {

    String convertData(String data) throws UnsupportedEncodingException;

    String getName();
}
