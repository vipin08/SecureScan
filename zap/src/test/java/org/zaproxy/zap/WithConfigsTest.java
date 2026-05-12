package org.zaproxy.zap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionLoader;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.testutils.TestUtils;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

@ExtendWith(MockitoExtension.class)
public abstract class WithConfigsTest extends TestUtils {

    @TempDir protected static Path tempDir;

    protected Model model;

    protected ExtensionLoader extensionLoader;

    private static String zapInstallDir;
    private static String zapHomeDir;

    @BeforeAll
    static void beforeClass() throws Exception {
        zapInstallDir =
                Files.createDirectories(tempDir.resolve("install")).toAbsolutePath().toString();
        zapHomeDir = Files.createDirectories(tempDir.resolve("home")).toAbsolutePath().toString();

        try (InputStream in =
                WithConfigsTest.class.getResourceAsStream("/log4j2-test.properties")) {
            Files.copy(in, Paths.get(zapHomeDir, "log4j2.properties"));
        }
    }

    @BeforeEach
    void setUpZap() throws Exception {
        Constant.setZapInstall(zapInstallDir);
        Constant.setZapHome(zapHomeDir);

        model = mock(Model.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
        Model.setSingletonForTesting(model);

        extensionLoader =
                mock(ExtensionLoader.class, withSettings().strictness(Strictness.LENIENT));

        Constant.getInstance();
        setUpConstantMessages();
        Control.initSingletonForTesting(Model.getSingleton(), extensionLoader);
        Model.getSingleton().getOptionsParam().load(new ZapXmlConfiguration());
    }

    @AfterEach
    void cleanUp() {
        Constant.messages = null;
    }

    public static void setUpConstantMessages() {
        I18N i18n = Mockito.mock(I18N.class, withSettings().strictness(Strictness.LENIENT));
        given(i18n.getString(anyString())).willReturn("");
        given(i18n.getString(anyString(), any())).willReturn("");
        given(i18n.getLocal()).willReturn(Locale.getDefault());
        Constant.messages = i18n;
    }
}
