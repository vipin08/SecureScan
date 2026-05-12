package org.zaproxy.zap.control;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.control.AddOn.BundleData;
import org.zaproxy.zap.control.AddOn.HelpSetData;
import org.zaproxy.zap.control.AddOn.ValidationResult;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class AddOnUnitTest extends AddOnTestUtils {

    private static final File ZAP_VERSIONS_XML =
            getResourcePath("ZapVersions-deps.xml", AddOnUnitTest.class).toFile();

    @Test
    void testAlpha2UpdatesAlpha1() throws Exception {
        AddOn addOnA1 = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        AddOn addOnA2 = new AddOn(createAddOnFile("test-alpha-2.zap", "alpha", "2"));
        assertTrue(addOnA2.isUpdateTo(addOnA1));
    }

    @Test
    void testAlpha1DoesNotUpdateAlpha2() throws Exception {
        AddOn addOnA1 = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        AddOn addOnA2 = new AddOn(createAddOnFile("test-alpha-2.zap", "alpha", "1"));
        assertFalse(addOnA1.isUpdateTo(addOnA2));
    }

    @Test
    void testAlpha2UpdatesBeta1() throws Exception {
        AddOn addOnB1 = new AddOn(createAddOnFile("test-beta-1.zap", "beta", "1"));
        AddOn addOnA2 = new AddOn(createAddOnFile("test-alpha-2.zap", "alpha", "2"));
        assertTrue(addOnA2.isUpdateTo(addOnB1));
    }

    @Test
    void testAlpha2DoesNotUpdateTestyAlpha1() throws Exception {

        AddOn addOnA1 = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        AddOn addOnA2 = new AddOn(createAddOnFile("testy-alpha-2.zap", "alpha", "1"));

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> addOnA2.isUpdateTo(addOnA1));

        assertThat(e.getMessage(), containsString("Different addons"));
    }

    @Test
    void shouldBeUpdateIfSameVersionWithHigherStatus() throws Exception {

        String name = "addon.zap";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, "beta", version));
        AddOn addOnHigherStatus = new AddOn(createAddOnFile(name, "release", version));

        boolean update = addOnHigherStatus.isUpdateTo(addOn);

        assertThat(update, is(equalTo(true)));
    }

    @Test
    void shouldNotBeUpdateIfSameVersionWithLowerStatus() throws Exception {

        String name = "addon.zap";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, "beta", version));
        AddOn addOnHigherStatus = new AddOn(createAddOnFile(name, "release", version));

        boolean update = addOn.isUpdateTo(addOnHigherStatus);

        assertThat(update, is(equalTo(false)));
    }

    @Test
    void shouldBeUpdateIfFileIsNewerWithSameStatusAndVersion() throws Exception {

        String name = "addon.zap";
        String status = "release";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, status, version));
        AddOn newestAddOn = new AddOn(createAddOnFile(name, status, version));
        newestAddOn.getFile().setLastModified(System.currentTimeMillis() + 1000);

        boolean update = newestAddOn.isUpdateTo(addOn);

        assertThat(update, is(equalTo(true)));
    }

    @Test
    void shouldNotBeUpdateIfFileIsOlderWithSameStatusAndVersion() throws Exception {

        String name = "addon.zap";
        String status = "release";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, status, version));
        AddOn newestAddOn = new AddOn(createAddOnFile(name, status, version));
        newestAddOn.getFile().setLastModified(System.currentTimeMillis() + 1000);

        boolean update = addOn.isUpdateTo(newestAddOn);

        assertThat(update, is(equalTo(false)));
    }

    @Test
    void shouldBeUpdateIfOtherAddOnDoesNotHaveFileWithSameStatusAndVersion() throws Exception {

        String name = "addon.zap";
        String status = "release";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, status, version));
        AddOn addOnWithoutFile = new AddOn(createAddOnFile(name, status, version));
        addOnWithoutFile.setFile(null);

        boolean update = addOn.isUpdateTo(addOnWithoutFile);

        assertThat(update, is(equalTo(true)));
    }

    @Test
    void shouldNotBeUpdateIfCurrentAddOnDoesNotHaveFileWithSameStatusAndVersion() throws Exception {

        String name = "addon.zap";
        String status = "release";
        String version = "1.0.0";
        AddOn addOn = new AddOn(createAddOnFile(name, status, version));
        AddOn addOnWithoutFile = new AddOn(createAddOnFile(name, status, version));
        addOnWithoutFile.setFile(null);

        boolean update = addOnWithoutFile.isUpdateTo(addOn);

        assertThat(update, is(equalTo(false)));
    }

    @Test
    void testCanLoadAddOnNotBefore() throws Exception {
        AddOn ao = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        ao.setNotBeforeVersion("2.4.0");
        assertTrue(ao.canLoadInVersion("2.4.0"));

        ao.setNotBeforeVersion("2.4.0");
        assertTrue(ao.canLoadInVersion("2.4.0"));
        assertTrue(ao.canLoadInVersion("2.5.0"));
        assertFalse(ao.canLoadInVersion("1.4.0"));
        assertFalse(ao.canLoadInVersion("2.0.alpha"));
    }

    @Test
    void testCanLoadAddOnNotFrom() throws Exception {
        AddOn ao = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        ao.setNotBeforeVersion("2.4.0");
        ao.setNotFromVersion("2.8.0");
        assertTrue(ao.canLoadInVersion("2.4.0"));
        assertTrue(ao.canLoadInVersion("2.5.0"));
        assertTrue(ao.canLoadInVersion("2.7.0"));
        assertFalse(ao.canLoadInVersion("2.8.0"));
        assertFalse(ao.canLoadInVersion("2.8.0.1"));
        assertFalse(ao.canLoadInVersion("2.9.0"));
    }

    @Test
    void testCanLoadAddOnNotBeforeNotFrom() throws Exception {
        AddOn ao = new AddOn(createAddOnFile("test-alpha-1.zap", "alpha", "1"));
        ao.setNotBeforeVersion("2.4.0");
        assertTrue(ao.canLoadInVersion("2.4.0"));
        ao.setNotFromVersion("2.7.0");
        assertTrue(ao.canLoadInVersion("2.4.0"));
        assertTrue(ao.canLoadInVersion("2.5.0"));
        assertTrue(ao.canLoadInVersion("2.6.0"));
        assertFalse(ao.canLoadInVersion("2.7.0"));
        assertFalse(ao.canLoadInVersion("2.7.0.1"));
        assertFalse(ao.canLoadInVersion("2.8.0"));
    }

    @Test
    void shouldNotBeAddOnFileNameIfNull() throws Exception {

        String fileName = null;

        boolean addOnFileName = AddOn.isAddOnFileName(fileName);

        assertThat(addOnFileName, is(equalTo(false)));
    }

    @Test
    void shouldNotBeAddOnFileNameIfNotEndsWithZapExtension() throws Exception {

        String fileName = "addon.txt";

        boolean addOnFileName = AddOn.isAddOnFileName(fileName);

        assertThat(addOnFileName, is(equalTo(false)));
    }

    @Test
    void shouldBeAddOnFileNameIfEndsWithZapExtension() throws Exception {

        String fileName = "addon.zap";

        boolean addOnFileName = AddOn.isAddOnFileName(fileName);

        assertThat(addOnFileName, is(equalTo(true)));
    }

    @Test
    void shouldBeAddOnFileNameEvenIfZapExtensionIsUpperCase() throws Exception {

        String fileName = "addon.ZAP";

        boolean addOnFileName = AddOn.isAddOnFileName(fileName);

        assertThat(addOnFileName, is(equalTo(true)));
    }

    @Test
    void shouldNotBeAddOnIfPathIsNull() throws Exception {

        Path file = null;

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(false)));
    }

    @Test
    void shouldNotBeAddOnIfPathIsDirectory() throws Exception {

        Path file = Files.createDirectory(newTempDir().resolve("addon.zap"));

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(false)));
    }

    @Test
    void shouldNotBeAddOnIfFileNameNotEndsWithZapExtension() throws Exception {

        Path file = createAddOnFile("addon.txt", "alpha", "1");

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(false)));
    }

    @Test
    void shouldNotBeAddOnIfAddOnDoesNotHaveManifestFile() throws Exception {

        Path file = createEmptyAddOnFile("addon.zap");

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(false)));
    }

    @Test
    void shouldBeAddOnIfPathEndsWithZapExtension() throws Exception {

        Path file = createAddOnFile("addon.zap", "alpha", "1");

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(true)));
    }

    @Test
    void shouldBeAddOnEvenIfZapExtensionIsUpperCase() throws Exception {

        Path file = createAddOnFile("addon.ZAP", "alpha", "1");

        boolean addOnFile = AddOn.isAddOn(file);

        assertThat(addOnFile, is(equalTo(true)));
    }

    @Test
    void shouldNotBeValidAddOnIfPathIsNull() throws Exception {

        Path file = null;

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_PATH)));
    }

    @Test
    void shouldNotBeValidAddOnIfPathHasNoFileName() throws Exception {

        Path file = Paths.get("/");

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_PATH)));
    }

    @Test
    void shouldNotBeValidAddOnIfFileDoesNotHaveZapExtension() throws Exception {

        Path file = Files.createFile(newTempDir().resolve("addon.zip"));

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_FILE_NAME)));
    }

    @Test
    void shouldNotBeValidAddOnIfPathIsDirectory() throws Exception {

        Path file = Files.createDirectory(newTempDir().resolve("addon.zap"));

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.FILE_NOT_READABLE)));
    }

    @Test
    void shouldNotBeValidAddOnIfPathIsNotReadable() throws Exception {

        Path file = createAddOnFile("addon.zap", "alpha", "1");
        assumeTrue(
                Files.getFileStore(file).supportsFileAttributeView(PosixFileAttributeView.class),
                "Test requires support for POSIX file attributes.");
        Set<PosixFilePermission> perms =
                Files.readAttributes(file, PosixFileAttributes.class).permissions();
        perms.remove(PosixFilePermission.OWNER_READ);
        Files.setPosixFilePermissions(file, perms);

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.FILE_NOT_READABLE)));
    }

    @Test
    void shouldNotBeValidAddOnIfNotZipFile() throws Exception {

        Path file = Files.createFile(newTempDir().resolve("addon.zap"));

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(
                result.getValidity(), is(equalTo(ValidationResult.Validity.UNREADABLE_ZIP_FILE)));
        assertThat(result.getException(), is(notNullValue()));
    }

    @Test
    void shouldNotBeValidAddOnIfItHasNoManifest() throws Exception {

        Path file = Files.createFile(newTempDir().resolve("addon.zap"));
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file.toFile()))) {
            zos.putNextEntry(new ZipEntry("Not a manifest"));
            zos.closeEntry();
        }

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.MISSING_MANIFEST)));
    }

    @Test
    void shouldNotBeValidAddOnIfManifestIsMalformed() throws Exception {

        Path file = Files.createFile(newTempDir().resolve("addon.zap"));
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file.toFile()))) {
            zos.putNextEntry(new ZipEntry(AddOn.MANIFEST_FILE_NAME));
            zos.closeEntry();
        }

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_MANIFEST)));
        assertThat(result.getException(), is(notNullValue()));
    }

    @Test
    void shouldNotBeValidAddOnIfHasMissingLib() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest ->
                                manifest.append("<libs>")
                                        .append("<lib>missing.jar</lib>")
                                        .append("</libs>"));

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_LIB)));
    }

    @Test
    void shouldNotBeValidAddOnIfHasLibWithMissingName() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest ->
                                manifest.append("<libs>")
                                        .append("<lib>dir/</lib>")
                                        .append("</libs>"));

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.INVALID_LIB)));
    }

    @Test
    void shouldBeValidAddOnIfValid() throws Exception {

        Path file = createAddOnFile("addon.zap", "release", "1.0.0");

        ValidationResult result = AddOn.isValidAddOn(file);

        assertThat(result.getValidity(), is(equalTo(ValidationResult.Validity.VALID)));
        assertThat(result.getManifest(), is(notNullValue()));
    }

    @Test
    void shouldFailToCreateAddOnFromNullFile() {

        Path file = null;

        IOException e = assertThrows(IOException.class, () -> new AddOn(file));

        assertThat(e.getMessage(), is(AddOn.ValidationResult.Validity.INVALID_PATH.name()));
    }

    @Test
    void shouldFailToCreateAddOnFromFileWithInvalidFileName() throws Exception {

        String invalidFileName = "addon.txt";
        Path file = createAddOnFile(invalidFileName, "alpha", "1");

        IOException e = assertThrows(IOException.class, () -> new AddOn(file));

        assertThat(e.getMessage(), is(AddOn.ValidationResult.Validity.INVALID_FILE_NAME.name()));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldCreateAddOnFromFileAndUseManifestData() throws Exception {

        Path file = createAddOnFile("addon.zap", "beta", "1.6.7");

        AddOn addOn = new AddOn(file);

        assertThat(addOn.getId(), is(equalTo("addon")));
        assertThat(addOn.getStatus(), is(equalTo(AddOn.Status.beta)));
        assertThat(addOn.getVersion().toString(), is(equalTo("1.6.7")));
        assertThat(addOn.getFileVersion(), is(equalTo(1)));
    }

    @Test
    void shouldCreateAddOnWithDotsInId() throws Exception {

        Path file = createAddOnFile("addon.x.zap", "release", "1.0.0");

        AddOn addOn = new AddOn(file);

        assertThat(addOn.getId(), is(equalTo("addon.x")));
        assertThat(addOn.getStatus(), is(equalTo(AddOn.Status.release)));
        assertThat(addOn.getVersion().toString(), is(equalTo("1.0.0")));
    }

    @Test
    void shouldIgnoreStatusInFileNameWhenCreatingAddOnFromFile() throws Exception {

        Path file = createAddOnFile("addon-alpha.zap", "release", "1");

        AddOn addOn = new AddOn(file);

        assertThat(addOn.getStatus(), is(equalTo(AddOn.Status.release)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldIgnoreVersionInFileNameWhenCreatingAddOnFromFile() throws Exception {

        Path file = createAddOnFile("addon-alpha-2.zap", "alpha", "3.2.10");

        AddOn addOn = new AddOn(file);

        assertThat(addOn.getVersion().toString(), is(equalTo("3.2.10")));
        assertThat(addOn.getFileVersion(), is(equalTo(3)));
    }

    @Test
    void shouldReturnNormalisedFileName() throws Exception {

        Path file = createAddOnFile("addon.zap", "alpha", "2.8.1");
        AddOn addOn = new AddOn(file);

        String normalisedFileName = addOn.getNormalisedFileName();

        assertThat(normalisedFileName, is(equalTo("addon-2.8.1.zap")));
    }

    @Test
    void shouldHaveNoReleaseDate() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));

        String releaseDate = addOn.getReleaseDate();

        assertThat(releaseDate, is(nullValue()));
    }

    @Test
    void shouldHaveCorrectSize() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));

        long size = addOn.getSize();

        assertThat(size, is(equalTo(189L)));
    }

    @Test
    void shouldHaveEmptyBundleByDefault() throws Exception {

        Path file = createAddOnFile("addon.zap", "release", "1.0.0");
        AddOn addOn = new AddOn(file);

        BundleData bundleData = addOn.getBundleData();

        assertThat(bundleData, is(notNullValue()));
        assertThat(bundleData.isEmpty(), is(equalTo(true)));
        assertThat(bundleData.getBaseName(), is(equalTo("")));
        assertThat(bundleData.getPrefix(), is(equalTo("")));
    }

    @Test
    void shouldHaveDeclaredBundle() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest -> {
                            manifest.append("<bundle>")
                                    .append("org.zaproxy.Messages")
                                    .append("</bundle>");
                        });
        AddOn addOn = new AddOn(file);

        BundleData bundleData = addOn.getBundleData();

        assertThat(bundleData, is(notNullValue()));
        assertThat(bundleData.isEmpty(), is(equalTo(false)));
        assertThat(bundleData.getBaseName(), is(equalTo("org.zaproxy.Messages")));
        assertThat(bundleData.getPrefix(), is(equalTo("")));
    }

    @Test
    void shouldHaveDeclaredBundleWithPrefix() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest -> {
                            manifest.append("<bundle prefix=\"msgs\">")
                                    .append("org.zaproxy.Messages")
                                    .append("</bundle>");
                        });
        AddOn addOn = new AddOn(file);

        BundleData bundleData = addOn.getBundleData();

        assertThat(bundleData, is(notNullValue()));
        assertThat(bundleData.isEmpty(), is(equalTo(false)));
        assertThat(bundleData.getBaseName(), is(equalTo("org.zaproxy.Messages")));
        assertThat(bundleData.getPrefix(), is(equalTo("msgs")));
    }

    @Test
    void shouldHaveEmptyHelpSetByDefault() throws Exception {

        Path file = createAddOnFile("addon.zap", "release", "1.0.0");
        AddOn addOn = new AddOn(file);

        HelpSetData helpSetData = addOn.getHelpSetData();

        assertThat(helpSetData, is(notNullValue()));
        assertThat(helpSetData.isEmpty(), is(equalTo(true)));
        assertThat(helpSetData.getBaseName(), is(equalTo("")));
        assertThat(helpSetData.getLocaleToken(), is(equalTo("")));
    }

    @Test
    void shouldHaveDeclaredHelpSet() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest -> {
                            manifest.append("<helpset>")
                                    .append("org.zaproxy.help.helpset")
                                    .append("</helpset>");
                        });
        AddOn addOn = new AddOn(file);

        HelpSetData helpSetData = addOn.getHelpSetData();

        assertThat(helpSetData, is(notNullValue()));
        assertThat(helpSetData.isEmpty(), is(equalTo(false)));
        assertThat(helpSetData.getBaseName(), is(equalTo("org.zaproxy.help.helpset")));
        assertThat(helpSetData.getLocaleToken(), is(equalTo("")));
    }

    @Test
    void shouldHaveDeclaredHelpSetWithLocaleToken() throws Exception {

        Path file =
                createAddOnFile(
                        "addon.zap",
                        "release",
                        "1.0.0",
                        manifest -> {
                            manifest.append("<helpset localetoken=\"%LC%\">")
                                    .append("org.zaproxy.help%LC%.helpset")
                                    .append("</helpset>");
                        });
        AddOn addOn = new AddOn(file);

        HelpSetData helpSetData = addOn.getHelpSetData();

        assertThat(helpSetData, is(notNullValue()));
        assertThat(helpSetData.isEmpty(), is(equalTo(false)));
        assertThat(helpSetData.getBaseName(), is(equalTo("org.zaproxy.help%LC%.helpset")));
        assertThat(helpSetData.getLocaleToken(), is(equalTo("%LC%")));
    }

    @Test
    void shouldDependOnDependency() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn dependency = createAddOn("AddOn3", zapVersionsXml);

        boolean depends = addOn.dependsOn(dependency);

        assertThat(depends, is(equalTo(true)));
    }

    @Test
    void shouldNotDependIfNoDependencies() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("AddOn-release-1.zap", "release", "1"));
        AddOn nonDependency = createAddOn("AddOn3", createZapVersionsXml());

        boolean depends = addOn.dependsOn(nonDependency);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldNotDependOnNonDependency() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn9", zapVersionsXml);
        AddOn nonDependency = createAddOn("AddOn3", zapVersionsXml);

        boolean depends = addOn.dependsOn(nonDependency);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldNotDirectlyDependOnNonDirectDependency() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn nonDirectDependency = createAddOn("AddOn8", zapVersionsXml);

        boolean depends = addOn.dependsOn(nonDirectDependency);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldNotDependOnItSelf() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn sameAddOn = createAddOn("AddOn1", zapVersionsXml);

        boolean depends = addOn.dependsOn(sameAddOn);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldDependOnDependencies() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn nonDependency = createAddOn("AddOn9", zapVersionsXml);
        AddOn dependency = createAddOn("AddOn3", zapVersionsXml);
        Collection<AddOn> addOns = Arrays.asList(new AddOn[] {nonDependency, dependency});

        boolean depends = addOn.dependsOn(addOns);

        assertThat(depends, is(equalTo(true)));
    }

    @Test
    void shouldNotDirectlyDependOnNonDirectDependencies() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn nonDependency = createAddOn("AddOn9", zapVersionsXml);
        AddOn nonDirectDependency = createAddOn("AddOn8", zapVersionsXml);
        Collection<AddOn> addOns = Arrays.asList(new AddOn[] {nonDependency, nonDirectDependency});

        boolean depends = addOn.dependsOn(addOns);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldNotDependOnNonDependencies() throws Exception {

        ZapXmlConfiguration zapVersionsXml = createZapVersionsXml();
        AddOn addOn = createAddOn("AddOn1", zapVersionsXml);
        AddOn nonDependency1 = createAddOn("AddOn1", zapVersionsXml);
        AddOn nonDependency2 = createAddOn("AddOn9", zapVersionsXml);
        Collection<AddOn> addOns = Arrays.asList(new AddOn[] {nonDependency1, nonDependency2});

        boolean depends = addOn.dependsOn(addOns);

        assertThat(depends, is(equalTo(false)));
    }

    @Test
    void shouldBeUpdateToOlderVersionIfNewer() throws Exception {

        AddOn olderAddOn = new AddOn(createAddOnFile("addon-2.4.8.zap", "release", "2.4.8"));
        AddOn newerAddOn = new AddOn(createAddOnFile("addon-3.5.9.zap", "release", "3.5.9"));

        boolean update = newerAddOn.isUpdateTo(olderAddOn);

        assertThat(update, is(equalTo(true)));
    }

    @Test
    void shouldNotBeUpdateToNewerVersionIfOlder() throws Exception {

        AddOn olderAddOn = new AddOn(createAddOnFile("addon-2.4.8.zap", "release", "2.4.8"));
        AddOn newerAddOn = new AddOn(createAddOnFile("addon-3.5.9.zap", "release", "3.5.9"));

        boolean update = olderAddOn.isUpdateTo(newerAddOn);

        assertThat(update, is(equalTo(false)));
    }

    @Test
    void shouldBeAbleToRunIfItHasNoMinimumJavaVersion() throws Exception {

        String minimumJavaVersion = null;
        String runningJavaVersion = "1.8";
        AddOn addOn =
                new AddOn(
                        createAddOnFile("addon-2.4.8.zap", "release", "2.4.8", minimumJavaVersion));

        boolean canRun = addOn.canRunInJavaVersion(runningJavaVersion);

        assertThat(canRun, is(equalTo(true)));
    }

    @Test
    void shouldBeAbleToRunInJava9MajorIfMinimumJavaVersionIsMet() throws Exception {

        String minimumJavaVersion = "1.8";
        String runningJavaVersion = "9";
        AddOn addOn =
                new AddOn(
                        createAddOnFile("addon-2.4.8.zap", "release", "2.4.8", minimumJavaVersion));

        boolean canRun = addOn.canRunInJavaVersion(runningJavaVersion);

        assertThat(canRun, is(equalTo(true)));
    }

    @Test
    void shouldBeAbleToRunInJava9MinorIfMinimumJavaVersionIsMet() throws Exception {

        String minimumJavaVersion = "1.8";
        String runningJavaVersion = "9.1.2";
        AddOn addOn =
                new AddOn(
                        createAddOnFile("addon-2.4.8.zap", "release", "2.4.8", minimumJavaVersion));

        boolean canRun = addOn.canRunInJavaVersion(runningJavaVersion);

        assertThat(canRun, is(equalTo(true)));
    }

    @Test
    void shouldNotBeAbleToRunInJava9MajorIfMinimumJavaVersionIsNotMet() throws Exception {

        String minimumJavaVersion = "10";
        String runningJavaVersion = "9";
        AddOn addOn =
                new AddOn(
                        createAddOnFile("addon-2.4.8.zap", "release", "2.4.8", minimumJavaVersion));

        boolean canRun = addOn.canRunInJavaVersion(runningJavaVersion);

        assertThat(canRun, is(equalTo(false)));
    }

    @Test
    void shouldNotBeAbleToRunInJava9MinorIfMinimumJavaVersionIsNotMet() throws Exception {

        String minimumJavaVersion = "10";
        String runningJavaVersion = "9.1.2";
        AddOn addOn =
                new AddOn(
                        createAddOnFile("addon-2.4.8.zap", "release", "2.4.8", minimumJavaVersion));

        boolean canRun = addOn.canRunInJavaVersion(runningJavaVersion);

        assertThat(canRun, is(equalTo(false)));
    }

    @Test
    void shouldReturnLibsInManifest() throws Exception {

        String lib1 = "lib1.jar";
        String lib2 = "dir/lib2.jar";
        Path file = createAddOnWithLibs(lib1, lib2);

        AddOn addOn = new AddOn(file);

        assertThat(addOn.getLibs(), contains(new AddOn.Lib(lib1), new AddOn.Lib(lib2)));
    }

    @Test
    void shouldNotBeRunnableIfLibsAreNotInFileSystem() throws Exception {

        AddOn addOn = new AddOn(createAddOnWithLibs("lib1.jar", "lib2.jar"));

        AddOn.AddOnRunRequirements reqs = addOn.calculateRunRequirements(Collections.emptyList());

        assertThat(reqs.isRunnable(), is(equalTo(false)));
        assertThat(reqs.hasMissingLibs(), is(equalTo(true)));
        assertThat(reqs.getAddOnMissingLibs(), is(equalTo(addOn)));
    }

    @Test
    void shouldBeRunnableIfLibsAreInFileSystem() throws Exception {

        String lib1 = "lib1.jar";
        String lib2 = "lib2.jar";
        AddOn addOn = new AddOn(createAddOnWithLibs(lib1, lib2));
        Path libsDir = newTempDir("libsDir");
        addOn.getLibs().get(0).setFileSystemUrl(libsDir.resolve(lib1).toUri().toURL());
        addOn.getLibs().get(1).setFileSystemUrl(libsDir.resolve(lib2).toUri().toURL());

        AddOn.AddOnRunRequirements reqs = addOn.calculateRunRequirements(Collections.emptyList());

        assertThat(reqs.isRunnable(), is(equalTo(true)));
        assertThat(reqs.hasMissingLibs(), is(equalTo(false)));
        assertThat(reqs.getAddOnMissingLibs(), is(nullValue()));
    }

    @Test
    void shouldCreateAddOnLibFromRootJarPath() throws Exception {

        String jarPath = "lib.jar";

        AddOn.Lib lib = new AddOn.Lib(jarPath);

        assertThat(lib.getJarPath(), is(equalTo(jarPath)));
        assertThat(lib.getName(), is(equalTo(jarPath)));
    }

    @Test
    void shouldCreateAddOnLibFromNonRootJarPath() throws Exception {

        String name = "lib.jar";
        String jarPath = "dir/" + name;

        AddOn.Lib lib = new AddOn.Lib(jarPath);

        assertThat(lib.getJarPath(), is(equalTo(jarPath)));
        assertThat(lib.getName(), is(equalTo(name)));
    }

    @Test
    void shouldNotHaveFileSystemUrlInAddOnLibByDefault() throws Exception {

        AddOn.Lib lib = new AddOn.Lib("lib.jar");

        assertThat(lib.getFileSystemUrl(), is(nullValue()));
    }

    @Test
    void shouldSetFileSystemUrlToAddOnLib() throws Exception {

        AddOn.Lib lib = new AddOn.Lib("lib.jar");
        URL fsUrl = new URI("file:

        lib.setFileSystemUrl(fsUrl);

        assertThat(lib.getFileSystemUrl(), is(equalTo(fsUrl)));
    }

    @Test
    void shouldSetNullFileSystemUrlToAddOnLib() throws Exception {

        AddOn.Lib lib = new AddOn.Lib("lib.jar");
        lib.setFileSystemUrl(new URI("file:

        lib.setFileSystemUrl(null);

        assertThat(lib.getFileSystemUrl(), is(nullValue()));
    }

    @Test
    void shouldReturnNullSbomIfNotPresent() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));

        String sbom = addOn.getSbom();

        assertThat(sbom, is(nullValue()));
    }

    @Test
    void shouldReturnNullSbomIfFileNull() throws Exception {

        AddOn addOn = new AddOn(createAddOnFile("addon.zap"));
        addOn.setFile(null);

        String sbom = addOn.getSbom();

        assertThat(sbom, is(nullValue()));
    }

    @Test
    void shouldReturnSbomIfPresent() throws Exception {

        String bom = "{\"bomFormat\" : \"CycloneDX\"}";
        Path addOnPath = createAddOnFile("addon.zap");

        File f = File.createTempFile("bom", ".json");
        FileUtils.writeStringToFile(f, bom, StandardCharsets.UTF_8);

        try (FileSystem zipfs =
                FileSystems.newFileSystem(URI.create("jar:file:" + addOnPath), new HashMap<>())) {
            Files.copy(f.toPath(), zipfs.getPath(AddOn.BOM_FILE_NAME));
        }

        AddOn addOn = new AddOn(addOnPath);

        String sbom = addOn.getSbom();

        assertThat(sbom, is(bom));
    }

    private static ZapXmlConfiguration createZapVersionsXml() throws Exception {
        ZapXmlConfiguration zapVersionsXml = new ZapXmlConfiguration(ZAP_VERSIONS_XML);
        return zapVersionsXml;
    }
}
