package org.zaproxy.zap.extension.httppanel.view.hex;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpPanelHexModelUnitTest {

    private HttpPanelHexModel model;

    @BeforeEach
    void setup() {
        model = new HttpPanelHexModel();
    }

    @Test
    void testGetData() {

        model.setData(new byte[] {(byte) 0xa0});

        assertThat(new byte[] {(byte) 0xa0}, is(equalTo(model.getData())));
    }
}
