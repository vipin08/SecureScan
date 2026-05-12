package org.zaproxy.zap.utils;

public class ZapSizeNumberSpinner extends ZapNumberSpinner {

    private static final long serialVersionUID = -3475263553345335482L;

    private static final int MIN_SIZE = 0;
    private static final int MAX_SIZE = Integer.MAX_VALUE;

    public ZapSizeNumberSpinner(int defaultSize) {
        super(MIN_SIZE, 0, MAX_SIZE);
    }
}
