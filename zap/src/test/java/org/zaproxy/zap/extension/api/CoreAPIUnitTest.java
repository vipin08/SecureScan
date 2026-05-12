package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

import java.nio.file.Path;
import net.sf.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.utils.I18N;

class CoreAPIUnitTest {

    private ApiImplementor networkApi;
    private CoreAPI coreApi;

    @BeforeEach
    void setUp() {
        Model model = mock(Model.class, withSettings().strictness(Strictness.LENIENT));
        Model.setSingletonForTesting(model);
        Constant.messages = mock(I18N.class, withSettings().strictness(Strictness.LENIENT));
        networkApi = mock(ApiImplementor.class, withSettings().strictness(Strictness.LENIENT));
        given(networkApi.getPrefix()).willReturn("network");
        API.getInstance().registerApiImplementor(networkApi);
        coreApi = new CoreAPI();
    }

    @AfterEach
    void cleanUp() {
        API.getInstance().removeApiImplementor(networkApi);
        Constant.messages = null;
    }

    @Test
    void shouldAddApiElements() {
        assertThat(coreApi.getApiActions(), hasSize(43));
        assertThat(coreApi.getApiViews(), hasSize(41));
        assertThat(coreApi.getApiOthers(), hasSize(13));
    }

    @Test
    void shouldCallNetworkApiWhenGeneratingRootCaCert() throws Exception {

        String name = "generateRootCA";
        JSONObject params = new JSONObject();
        given(networkApi.handleApiAction(any(), any())).willReturn(ApiResponseElement.OK);

        ApiResponse response = coreApi.handleApiAction(name, params);

        verify(networkApi).handleApiAction("generateRootCaCert", params);
        assertThat(response, is(equalTo(ApiResponseElement.OK)));
    }

    @Test
    void shouldCallNetworkApiWhenObtainingRootCaCert() throws Exception {

        String name = "rootcert";
        JSONObject params = new JSONObject();
        HttpMessage message = new HttpMessage();
        given(networkApi.handleApiOther(any(), any(), any())).willReturn(message);

        HttpMessage response = coreApi.handleApiOther(message, name, params);

        verify(networkApi).handleApiOther(message, "rootCaCert", params);
        assertThat(response, is(sameInstance(message)));
    }

    @Test
    void shouldGetOneLevelChildPath() throws Exception {

        String parent = "/tmp/test";
        String child = "file.txt";

        Path childPath = CoreAPI.getChildPath(parent, child);

        assertThat(childPath.toString(), is(equalTo(parent + "/" + child)));
    }

    @Test
    void shouldGetMultiLevelChildPath() throws Exception {

        String parent = "/tmp/test";
        String child = "/a/b/ccc/file.txt";

        Path childPath = CoreAPI.getChildPath(parent, child);

        assertThat(childPath.toString(), is(equalTo(parent + child)));
    }

    @Test
    void shouldDetectPathTraversalInChildPath() throws Exception {

        String parent = "/tmp/test";
        String child = "../file.txt";

        ApiException e =
                assertThrows(ApiException.class, () -> CoreAPI.getChildPath(parent, child));

        assertThat(e.getMessage(), is(equalTo("ILLEGAL_PARAMETER (fileName)")));
    }

    @Test
    void shouldDetectPathTraversalInDeepChildPath() throws Exception {

        String parent = "/tmp/test";
        String child = "aa/bb/../../../file.txt";

        ApiException e =
                assertThrows(ApiException.class, () -> CoreAPI.getChildPath(parent, child));

        assertThat(e.getMessage(), is(equalTo("ILLEGAL_PARAMETER (fileName)")));
    }
}
