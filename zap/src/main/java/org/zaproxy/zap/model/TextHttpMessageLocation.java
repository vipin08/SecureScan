package org.zaproxy.zap.model;

public interface TextHttpMessageLocation extends HttpMessageLocation {

    int getStart();

    int getEnd();
}
