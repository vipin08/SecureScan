package org.zaproxy.zap.model;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.parosproxy.paros.Constant;

class SessionUtilsUnitTest {

    @TempDir Path tempFolder;

    @Test
    void shouldRetrieveExistingSessionFileFromAbsolutePath() throws Exception {

        Path path = newFile("test.session");
        String session = path.toString();

        Path sessionPath = SessionUtils.getSessionPath(session);

        assertThat(sessionPath, is(equalTo(path)));
    }

    @Test
    void shouldAppendSessionFiletypeAndRetrieveSessionFileFromAbsolutePath() throws Exception {

        Path path = newFile("test.session");
        String session = path.toString().replace(".session$", "");

        Path sessionPath = SessionUtils.getSessionPath(session);

        assertThat(sessionPath, is(equalTo(path)));
    }

    @Test
    void shouldRetrieveExistingSessionFileFromRelativePath() throws Exception {

        String zapHome = createZapHome();
        String session = "test.session";

        Path sessionPath = SessionUtils.getSessionPath(session);

        assertThat(
                sessionPath,
                is(equalTo(pathWith(zapHome, Constant.FOLDER_SESSION_DEFAULT, "test.session"))));
    }

    @Test
    void shouldAppendSessionFiletypeAndRetrieveSessionFileFromRelativePath() throws Exception {

        String zapHome = createZapHome();
        String session = "test";

        Path sessionPath = SessionUtils.getSessionPath(session);

        assertThat(
                sessionPath,
                is(equalTo(pathWith(zapHome, Constant.FOLDER_SESSION_DEFAULT, "test.session"))));
    }

    @Test
    void shouldFailOnNullForSessionInput() throws Exception {
        assertThrows(NullPointerException.class, () -> SessionUtils.getSessionPath(null));
    }

    private Path newFile(String name) throws IOException {
        return Files.createFile(tempFolder.resolve(name));
    }

    private static Path pathWith(String baseDir, String... paths) {
        return Paths.get(baseDir, paths);
    }

    private String createZapHome() throws IOException {
        String zapHome = Files.createDirectories(tempFolder.resolve("zap")).toString();
        Constant.setZapHome(zapHome);
        return zapHome;
    }
}
