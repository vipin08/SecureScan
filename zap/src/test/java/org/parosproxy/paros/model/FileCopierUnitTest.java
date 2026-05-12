package org.parosproxy.paros.model;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

class FileCopierUnitTest {

    private FileCopier fileCopier;

    @TempDir Path tempFolder;

    @BeforeEach
    void setUp() throws Exception {
        fileCopier = new FileCopier();
    }

    @Test
    void shouldCopyFileViaPreJava7IO() throws Exception {

        File source = Files.createTempFile(tempFolder, "", "").toFile();
        FileUtils.writeStringToFile(source, "Test", StandardCharsets.UTF_8);
        File target = newFile();

        fileCopier.copyLegacy(source, target);

        assertTrue(FileUtils.contentEquals(source, target));
    }

    @Test
    void shouldCopyFileViaNIO() throws Exception {

        File source = newFile();
        FileUtils.writeStringToFile(source, "Test", StandardCharsets.UTF_8);
        File target = newFile();

        fileCopier.copyNIO(source, target);

        assertTrue(FileUtils.contentEquals(source, target));
    }

    @Test
    void shouldFallbackToPreJava7IOIfNIOFails() throws Exception {

        FileCopier fileCopierStub = Mockito.spy(fileCopier);
        doThrow(IOException.class).when(fileCopierStub).copyNIO(any(File.class), any(File.class));
        File source = newFile();
        FileUtils.writeStringToFile(source, "Test", StandardCharsets.UTF_8);
        File target = newFile();

        fileCopierStub.copy(source, target);

        assertTrue(FileUtils.contentEquals(source, target));
    }

    private File newFile() throws IOException {
        return Files.createTempFile(tempFolder, "", "").toFile();
    }
}
