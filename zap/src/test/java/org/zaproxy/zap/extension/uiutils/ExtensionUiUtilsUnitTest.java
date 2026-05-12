package org.zaproxy.zap.extension.uiutils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.ViewDelegate;

class ExtensionUiUtilsUnitTest {

    private ExtensionUiUtils extension;

    @BeforeEach
    void setup() {
        extension = new ExtensionUiUtils();
    }

    @Test
    void shouldNotHaveViewByDefault() {

        ViewDelegate view = extension.getView();

        assertThat(view, is(nullValue()));
    }
}
