package org.zaproxy.zap.extension.autoupdate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.channels.ClosedByInterruptException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.network.HttpRequestConfig;

class DownloaderUnitTest extends WithConfigsTest {

    private static final String FILE_CONTENTS = "0123456789ABCDEF";
    private static final int FILE_LENGTH = FILE_CONTENTS.length();

    private static final String FILE_PATH = "/file.txt";

    private URL downloadUrl;
    private Downloader downloader;
    private HttpRequestConfig requestConfig;

    @BeforeEach
    void setUp() throws Exception {

        setFileHandler(
                (msg, config, file) -> {
                    requestConfig = config;
                    Files.write(file, FILE_CONTENTS.getBytes(StandardCharsets.US_ASCII));
                });
        downloadUrl = new URI("http:
    }

    void createDowloader(String hash) throws IOException {
        createDowloader(hash, FILE_LENGTH);
    }

    void createDowloader(String hash, long size) throws IOException {
        downloader =
                new Downloader(
                        downloadUrl,
                        Files.createTempFile(tempDir, "download", "").toFile(),
                        size,
                        hash,
                        -1);
    }

    @Test
    void shouldFollowRedirects() throws Exception {

        createDowloader("SHA1:ce27cb141098feb00714e758646be3e99c185b71");

        downloader.start();

        waitDownloadFinish();
        assertThat(requestConfig.isFollowRedirects(), is(equalTo(true)));
    }

    @Test
    void shouldNotNotifyHttpSenderListeners() throws Exception {

        createDowloader("SHA1:ce27cb141098feb00714e758646be3e99c185b71");

        downloader.start();

        waitDownloadFinish();
        assertThat(requestConfig.isNotifyListeners(), is(equalTo(false)));
    }

    @Test
    void shouldValidateDownloadWithEqualSha1Hash() throws Exception {

        String hash = "SHA1:ce27cb141098feb00714e758646be3e99c185b71";
        createDowloader(hash);

        downloader.start();

        waitDownloadFinish();
        assertThat(downloader.isValidated(), is(equalTo(true)));
        assertFileContents();
    }

    @Test
    void shouldNotValidateDownloadWithDifferentSha1Hash() throws Exception {

        String hash = "SHA1:ce27cb";
        createDowloader(hash);

        downloader.start();

        waitDownloadFinish();
        assertThat(downloader.isValidated(), is(equalTo(false)));
    }

    @Test
    void shouldValidateDownloadWithEqualSha256Hash() throws Exception {

        String hash = "SHA-256:2125b2c332b1113aae9bfc5e9f7e3b4c91d828cb942c2df1eeb02502eccae9e9";
        createDowloader(hash);

        downloader.start();

        waitDownloadFinish();
        assertThat(downloader.isValidated(), is(equalTo(true)));
        assertFileContents();
    }

    @Test
    void shouldNotValidateDownloadWithDifferentSha256Hash() throws Exception {

        String hash = "SHA-256:2125bc";
        createDowloader(hash);

        downloader.start();

        waitDownloadFinish();
        assertThat(downloader.isValidated(), is(equalTo(false)));
    }

    @Test
    void shouldNotValidateDownloadWithUnsupportedAlgorithm() throws Exception {

        String hash = "~NotHashAlg~:ce27cb141098feb00714e758646be3e99c185b71";
        createDowloader(hash);

        downloader.start();

        waitDownloadFinish();
        assertThat(downloader.isValidated(), is(equalTo(false)));
    }

    @Test
    @Timeout(5)
    void shouldCancelDownload() throws Exception {

        setFileHandler(
                (msg, config, file) -> {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new ClosedByInterruptException();
                    }
                });
        createDowloader(
                "SHA-256:eb6183addde05c2196ce25e6fa34a4baf20f9bf30d33892f452a9a1e88c9a472",
                Integer.MAX_VALUE);

        downloader.start();
        downloader.cancelDownload();

        waitDownloadFinish();
        assertThat(downloader.getException(), is(instanceOf(ClosedByInterruptException.class)));
        assertThat(downloader.getFinished(), is(not(nullValue())));
        assertThat(downloader.isValidated(), is(equalTo(false)));
        assertThat(Files.notExists(downloader.getTargetFile().toPath()), is(equalTo(true)));
    }

    void assertFileContents() throws IOException {
        Path file = downloader.getTargetFile().toPath();
        String downloadedContents = new String(Files.readAllBytes(file), StandardCharsets.US_ASCII);
        assertThat(downloadedContents, is(equalTo(FILE_CONTENTS)));
    }

    private void waitDownloadFinish() throws InterruptedException {
        int i = 1;
        while (downloader.getFinished() == null) {
            Thread.sleep(50);
            if (i == 200) {
                break;
            }
            i++;
        }
    }
}
