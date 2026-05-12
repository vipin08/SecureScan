package org.zaproxy.zap.control;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.control.AddOn.BundleData;
import org.zaproxy.zap.utils.I18N;

class AddOnInstallerUnitTest extends AddOnTestUtils {

    @BeforeEach
    void createZapHome() throws Exception {
        Constant.setZapHome(newTempDir("home").toAbsolutePath().toString());
    }

    @AfterEach
    void afterEach() {
        Constant.messages = null;
    }

    @Test
    void shouldReturnAddOnDataDir() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addOnId.zap"));

        Path addOnDataDir = AddOnInstaller.getAddOnDataDir(addOn);

        assertThat(
                Paths.get(Constant.getZapHome()).relativize(addOnDataDir),
                is(equalTo(Paths.get("addOnData/addOnId/1.0.0"))));
    }

    @Test
    void shouldReturnAddOnLibsDir() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addOnId.zap"));

        Path addOnLibsDir = AddOnInstaller.getAddOnLibsDir(addOn);

        assertThat(
                Paths.get(Constant.getZapHome()).relativize(addOnLibsDir),
                is(equalTo(Paths.get("addOnData/addOnId/1.0.0/libs"))));
    }

    @Test
    void shouldDeleteLegacyAddOnLibsDir() throws Exception {

        AddOn addOnA = new AddOn(createAddOnFile("addOnA.zap"));
        Path addOnALibsDir = Paths.get(Constant.getZapHome(), "addOnData/addOnA/libs");
        createFile(addOnALibsDir.resolve("a_a.jar"));
        createFile(addOnALibsDir.resolve("a_b.jar"));
        AddOn addOnB = new AddOn(createAddOnFile("addOnB.zap"));
        Path addOnBLibsDir = Paths.get(Constant.getZapHome(), "addOnData/addOnB/libs");
        createFile(addOnBLibsDir.resolve("b_a.jar"));
        createFile(addOnBLibsDir.resolve("b_b.jar"));
        List<AddOn> addOns = List.of(addOnA, addOnB);

        AddOnInstaller.deleteLegacyAddOnLibsDir(addOns);

        assertThat(Files.notExists(addOnALibsDir), is(equalTo(true)));
        assertThat(Files.notExists(addOnBLibsDir), is(equalTo(true)));
    }

    @Test
    void shouldNotInstallAddOnLibsIfNone() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));

        boolean successfully = AddOnInstaller.installAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertThat(Files.notExists(AddOnInstaller.getAddOnDataDir(addOn)), is(equalTo(true)));
    }

    @Test
    void shouldInstallAddOnLibs() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));

        boolean successfully = AddOnInstaller.installAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertInstalledLibs(addOn, "lib1", "lib2");
    }

    @Test
    void shouldInstallAddOnLibsOverwritingExisting() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        Path lib2 = installLib(addOn, "lib2", "FileContents");

        boolean successfully = AddOnInstaller.installAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertThat(contents(lib2), is(equalTo(DEFAULT_LIB_CONTENTS)));
    }

    @Test
    void shouldInstallMissingAddOnLibs() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        installLib(addOn, "lib2");

        boolean successfully = AddOnInstaller.installMissingAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertInstalledLibs(addOn, "lib1", "lib2");
    }

    @Test
    void shouldInstallMissingAddOnLibsNotOverwritingExisting() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        Path lib2 = installLib(addOn, "lib2", "FileContents");

        boolean successfully = AddOnInstaller.installMissingAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertInstalledLibs(addOn, "lib1", "lib2");
        assertThat(contents(lib2), is(equalTo("FileContents")));
    }

    @Test
    void shouldUninstallAddOnLibsAndRemoveDataDirIfEmpty() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        installLib(addOn, "lib1");
        installLib(addOn, "lib2");

        boolean successfully = AddOnInstaller.uninstallAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertThat(Files.notExists(AddOnInstaller.getAddOnDataDir(addOn)), is(equalTo(true)));
    }

    @Test
    void shouldUninstallAddOnLibsAndKeepDataDirIfNotEmpty() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        Path customFile = createFile(AddOnInstaller.getAddOnDataDir(addOn).resolve("customFile"));

        boolean successfully = AddOnInstaller.uninstallAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertThat(Files.notExists(addOnDataLibsDir(addOn)), is(equalTo(true)));
        assertThat(Files.exists(customFile), is(equalTo(true)));
    }

    @Test
    void shouldUninstallAllAddOnLibsEvenIfSomeNotDeclared() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1", "lib2"));
        installLib(addOn, "lib1");
        installLib(addOn, "lib2");
        installLib(addOn, "libNotDeclared");

        boolean successfully = AddOnInstaller.uninstallAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertThat(Files.notExists(AddOnInstaller.getAddOnDataDir(addOn)), is(equalTo(true)));
    }

    @Test
    void shouldNotUninstallAddOnLibsIfNoneDeclared() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));
        installLib(addOn, "lib1");
        installLib(addOn, "lib2");

        boolean successfully = AddOnInstaller.uninstallAddOnLibs(addOn);

        assertThat(successfully, is(equalTo(true)));
        assertInstalledLibs(addOn, "lib1", "lib2");
    }

    @Test
    void shouldRemoveAddOnResourceBundleOnSoftUninstall() throws Exception {

        Constant.messages = mock(I18N.class);
        var addOn = mock(AddOn.class);
        var bundleData = mock(BundleData.class);
        given(addOn.getBundleData()).willReturn(bundleData);
        var bundlePrefix = "prefix";
        given(bundleData.getPrefix()).willReturn(bundlePrefix);
        var callback = mock(AddOnUninstallationProgressCallback.class);

        boolean successfully = AddOnInstaller.softUninstall(addOn, callback);

        assertThat(successfully, is(equalTo(true)));
        verify(Constant.messages).removeMessageBundle(bundlePrefix);
        verifyNoMoreInteractions(Constant.messages);
    }

    @Test
    void shouldNotRemoveAddOnResourceBundleIfNoneOnSoftUninstall() throws Exception {

        Constant.messages = mock(I18N.class);
        var addOn = mock(AddOn.class);
        var bundleData = mock(BundleData.class);
        given(addOn.getBundleData()).willReturn(bundleData);
        given(bundleData.getPrefix()).willReturn("");
        var callback = mock(AddOnUninstallationProgressCallback.class);

        boolean successfully = AddOnInstaller.softUninstall(addOn, callback);

        assertThat(successfully, is(equalTo(true)));
        verifyNoInteractions(Constant.messages);
    }

    private static void assertInstalledLibs(AddOn addOn, String... fileNames) throws IOException {
        Path addOnLibsDir = addOnDataLibsDir(addOn);

        try (Stream<Path> files = Files.list(addOnLibsDir)) {
            assertThat(
                    files.map(Path::getFileName).map(Path::toString).collect(Collectors.toList()),
                    containsInAnyOrder(fileNames));
        }
    }

    private static String contents(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }
}
