package org.zaproxy.zap.extension.pscan;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

@SuppressWarnings("removal")
class PassiveScanParamUnitTest {

    private PassiveScanParam param;
    private ZapXmlConfiguration configuration;

    @BeforeAll
    static void beforeAll() {
        Constant.messages = mock(I18N.class);
    }

    @AfterAll
    static void afterAll() {
        Constant.messages = null;
    }

    @BeforeEach
    void setUp() {
        param = new PassiveScanParam();
        configuration = new ZapXmlConfiguration();
        param.load(configuration);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void shouldLoadThreadsFromConfig(int threads) {

        configuration.setProperty("pscans.threads", threads);

        param.load(configuration);

        assertThat(param.getPassiveScanThreads(), is(equalTo(threads)));
    }

    @Test
    void shouldDefaultThreads() {

        param.load(configuration);

        assertThat(
                param.getPassiveScanThreads(), is(equalTo(Constant.getDefaultThreadCount() / 2)));
    }
}
