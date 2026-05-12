package org.parosproxy.paros;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Vector;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mock.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parosproxy.paros.extension.CommandLineArgument;
import org.parosproxy.paros.extension.CommandLineListener;
import org.zaproxy.zap.utils.I18N;

@ExtendWith(MockitoExtension.class)
class CommandLineUnitTest {

    private static final Vector<CommandLineArgument[]> NO_EXTENSIONS_CUSTOM_ARGUMENTS =
            new Vector<>();
    private static final Map<String, CommandLineListener> NO_SUPPORTED_FILE_EXTENSIONS =
            Collections.emptyMap();

    @Mock(strictness = Strictness.LENIENT)
    private I18N i18n;

    private CommandLine cmdLine;

    private static final String[][] TEST_CONF_VALUES = {
        {"aaa(0).aaa", "bbb"},
        {"aaa(0).bbb", "ccc"},
        {"aaa(0).ccc", "ddd"},
        {"aaa(0).ddd", "eee"},
        {"aaa(1).aaa", "ddd"},
        {"aaa(1).bbb", "eee"},
        {"aaa(1).ccc", "fff"},
        {"aaa(1).ddd", "ggg"}
    };

    @BeforeEach
    void setUp() throws Exception {
        given(i18n.getString(anyString())).willReturn("");
        given(i18n.getString(anyString(), any())).willReturn("");
        Constant.messages = i18n;
        Constant.setSilent(false);
    }

    @Test
    void shouldAcceptNullArguments() throws Exception {

        String[] args = null;

        assertDoesNotThrow(() -> new CommandLine(args));
    }

    @Test
    void shouldParseNullArguments() throws Exception {

        String[] args = {null, null};
        cmdLine = new CommandLine(args);

        assertDoesNotThrow(
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS));
    }

    @Test
    void emptyCommandLine() throws Exception {
        cmdLine = new CommandLine(new String[] {});
        cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS);
        assertTrue(cmdLine.isGUI());
        assertFalse(cmdLine.isDaemon());
        assertFalse(cmdLine.isReportVersion());
    }

    @Test
    void daemonFlag() throws Exception {
        cmdLine = new CommandLine(new String[] {CommandLine.DAEMON});
        cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS);
        assertFalse(cmdLine.isGUI());
        assertTrue(cmdLine.isDaemon());
        assertFalse(cmdLine.isReportVersion());
    }

    @Test
    void shouldReportNonDaemonNorGuiIfSetCommandLineArgument() throws Exception {

        cmdLine = new CommandLine(new String[] {CommandLine.CMD});

        assertThat(cmdLine.isDaemon(), is(equalTo(false)));
        assertThat(cmdLine.isGUI(), is(equalTo(false)));
    }

    @Test
    void shouldFailIfDaemonAndCommandLineArgumentsAreSet() throws Exception {

        String[] args = {CommandLine.CMD, CommandLine.DAEMON};

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new CommandLine(args));

        assertThat(e.getMessage(), containsString("used at the same time"));
    }

    @Test
    void shouldFailIfSessionArgumentDoesNotHaveValue() throws Exception {

        String[] args = {CommandLine.SESSION};

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> new CommandLine(args));
    }

    @Test
    void shouldAcceptSessionArgument() throws Exception {

        String argumentValue = "/Dummy/Session/Path";

        cmdLine = new CommandLine(new String[] {CommandLine.SESSION, argumentValue});

        assertThat(cmdLine.getArgument(CommandLine.SESSION), is(equalTo(argumentValue)));
    }

    @Test
    void shouldFailIfNewSessionArgumentDoesNotHaveValue() throws Exception {

        String[] args = {CommandLine.NEW_SESSION};

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> new CommandLine(args));
    }

    @Test
    void shouldAcceptNewSessionArgument() throws Exception {

        String argumentValue = "/Dummy/Session/Path";

        cmdLine = new CommandLine(new String[] {CommandLine.NEW_SESSION, argumentValue});

        assertThat(cmdLine.getArgument(CommandLine.NEW_SESSION), is(equalTo(argumentValue)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldNotParsePortArgument() throws Exception {

        int port = 8080;

        cmdLine = new CommandLine(new String[] {CommandLine.PORT, Integer.toString(port)});

        assertThat(cmdLine.getPort(), is(equalTo(-1)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldNotParseHostArgument() throws Exception {

        String hostname = "127.0.0.1";

        cmdLine = new CommandLine(new String[] {CommandLine.HOST, hostname});

        assertThat(cmdLine.getHost(), is(nullValue()));
    }

    @Test
    void shouldHaveNoStdOutArgumentDisabledByDefault() throws Exception {

        cmdLine = new CommandLine(new String[] {});

        assertThat(cmdLine.isNoStdOutLog(), is(equalTo(false)));
    }

    @Test
    void shouldParseNoStdOutArgument() throws Exception {

        cmdLine = new CommandLine(new String[] {CommandLine.NOSTDOUT});

        assertThat(cmdLine.isNoStdOutLog(), is(equalTo(true)));
    }

    @Test
    void shouldHaveSilentArgumentDisabledByDefault() throws Exception {

        cmdLine = new CommandLine(new String[] {});

        assertThat(cmdLine.isSilent(), is(equalTo(false)));
        assertThat(Constant.isSilent(), is(equalTo(false)));
    }

    @Test
    void shouldParseSilentArgument() throws Exception {

        cmdLine = new CommandLine(new String[] {CommandLine.SILENT});

        assertThat(cmdLine.isSilent(), is(equalTo(true)));
        assertThat(Constant.isSilent(), is(equalTo(true)));
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"1", "0", "true", "false"})
    void shouldReadSilentEnvVar(String value) throws Exception {

        UnaryOperator<String> env =
                name -> {
                    if (CommandLine.SILENT_ENV_VAR.equals(name)) {
                        return value;
                    }
                    return null;
                };

        cmdLine = new CommandLine(new String[] {}, env);

        assertThat(cmdLine.isSilent(), is(equalTo(true)));
        assertThat(Constant.isSilent(), is(equalTo(true)));
    }

    @Test
    void shouldGetNullFromNonGivenArgument() throws Exception {

        cmdLine = new CommandLine(new String[] {});

        cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS);

        assertThat(cmdLine.getArgument("-NonGivenArgument"), is(equalTo(null)));
    }

    @Test
    void shouldGetNullValueFromNonBuiltInArgument() throws Exception {

        String argName = "-arg";
        Vector<CommandLineArgument[]> supportedArguments = new Vector<>();
        supportedArguments.add(new CommandLineArgument[] {new CommandLineArgument(argName, 1)});
        cmdLine = new CommandLine(new String[] {argName, "value"});

        cmdLine.parse(supportedArguments, NO_SUPPORTED_FILE_EXTENSIONS);

        assertThat(cmdLine.getArgument(argName), is(equalTo(null)));
    }

    @Test
    void shouldFailIfGivenUnsupportedArgument() throws Exception {

        cmdLine = new CommandLine(new String[] {"-unsupported"});

        assertThrows(
                Exception.class,
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS));
    }

    @Test
    void shouldNotFailIfGivenUnsupportedArgumentAndNotReportUnsupported() throws Exception {

        cmdLine = new CommandLine(new String[] {"-unsupported"});

        assertDoesNotThrow(
                () ->
                        cmdLine.parse(
                                NO_EXTENSIONS_CUSTOM_ARGUMENTS,
                                NO_SUPPORTED_FILE_EXTENSIONS,
                                false));
    }

    @Test
    void claWithoutArgs() throws Exception {
        cmdLine = new CommandLine(new String[] {"-a", "-b"});
        Vector<CommandLineArgument[]> customArguments = new Vector<>();
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-a", 0, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-b", 0, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-c", 0, null, null, null)});
        cmdLine.parse(customArguments, NO_SUPPORTED_FILE_EXTENSIONS);

        assertTrue(customArguments.get(0)[0].isEnabled());
        assertTrue(customArguments.get(1)[0].isEnabled());
        assertFalse(customArguments.get(2)[0].isEnabled());
    }

    @Test
    void claWithArgs() throws Exception {
        cmdLine = new CommandLine(new String[] {"-a", "aaa", "-b", "bbb", "BBB"});
        Vector<CommandLineArgument[]> customArguments = new Vector<>();
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-a", 1, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-b", 2, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-c", 3, null, null, null)});
        cmdLine.parse(customArguments, NO_SUPPORTED_FILE_EXTENSIONS);

        assertTrue(customArguments.get(0)[0].isEnabled());
        assertThat(customArguments.get(0)[0].getArguments(), hasSize(1));
        assertThat(customArguments.get(0)[0].getArguments(), hasItem("aaa"));
        assertFalse(customArguments.get(0)[0].getArguments().contains("bbb"));

        assertTrue(customArguments.get(1)[0].isEnabled());
        assertThat(customArguments.get(1)[0].getArguments(), hasSize(2));
        assertFalse(customArguments.get(1)[0].getArguments().contains("aaa"));
        assertThat(customArguments.get(1)[0].getArguments(), hasItem("bbb"));
        assertThat(customArguments.get(1)[0].getArguments(), hasItem("BBB"));

        assertFalse(customArguments.get(2)[0].isEnabled());
    }

    @Test
    void claWithMissingArgs() throws Exception {
        cmdLine = new CommandLine(new String[] {"-a", "aaa", "-b", "bbb"});
        Vector<CommandLineArgument[]> customArguments = new Vector<>();
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-a", 1, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-b", 2, null, null, null)});
        customArguments.add(
                new CommandLineArgument[] {new CommandLineArgument("-c", 3, null, null, null)});
        assertThrows(
                Exception.class,
                () -> cmdLine.parse(customArguments, NO_SUPPORTED_FILE_EXTENSIONS));
    }

    @Test
    void claWithPattern() throws Exception {
        cmdLine = new CommandLine(new String[] {"-script", "aaa", "bbb", "ccc"});
        Vector<CommandLineArgument[]> customArguments = new Vector<>();
        customArguments.add(
                new CommandLineArgument[] {
                    new CommandLineArgument("-script", -1, ".*", null, null)
                });
        cmdLine.parse(customArguments, NO_SUPPORTED_FILE_EXTENSIONS);
        assertTrue(customArguments.get(0)[0].isEnabled());
        assertThat(customArguments.get(0)[0].getArguments().size(), is(equalTo(3)));
    }

    @Test
    void shouldFailTheParseIfArgumentIsNotSupportedArgumentNorFile() throws Exception {

        String notAFile = "NotAFile" + new Random().nextInt();
        cmdLine = new CommandLine(new String[] {notAFile});

        assertThrows(
                Exception.class,
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS));
    }

    @Test
    void shouldFailTheParseIfArgumentIsNotSupportedArgumentNorSupportedFileWithExtension()
            throws Exception {

        cmdLine = new CommandLine(new String[] {"notsupported.test"});

        assertThrows(
                Exception.class,
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, NO_SUPPORTED_FILE_EXTENSIONS));
    }

    @Test
    void shouldAcceptFileArgumentIfHasSupportedFileExtension(@TempDir Path folder)
            throws Exception {

        String fileExtension = "test";
        File testFile = Files.createFile(folder.resolve("aaa." + fileExtension)).toFile();
        Map<String, CommandLineListener> supportedExtensions = new HashMap<>();
        supportedExtensions.put(fileExtension, new AcceptAllFilesCommandLineListener());
        cmdLine = new CommandLine(new String[] {testFile.toString()});

        assertDoesNotThrow(
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, supportedExtensions));
    }

    @Test
    void shouldNotAcceptFileArgumentIfRejectedBySupportedFileExtension(@TempDir Path folder)
            throws Exception {

        String fileExtension = "test";
        File testFile = Files.createFile(folder.resolve("aaa." + fileExtension)).toFile();
        Map<String, CommandLineListener> supportedExtensions = new HashMap<>();
        supportedExtensions.put(fileExtension, new RejectAllFilesCommandLineListener());
        cmdLine = new CommandLine(new String[] {testFile.toString()});

        assertThrows(
                Exception.class,
                () -> cmdLine.parse(NO_EXTENSIONS_CUSTOM_ARGUMENTS, supportedExtensions));
    }

    private static class AcceptAllFilesCommandLineListener implements CommandLineListener {

        @Override
        public boolean handleFile(File file) {
            return true;
        }

        @Override
        public List<String> getHandledExtensions() {
            return null;
        }

        @Override
        public void execute(CommandLineArgument[] args) {}
    }

    private static class RejectAllFilesCommandLineListener implements CommandLineListener {

        @Override
        public boolean handleFile(File file) {
            return false;
        }

        @Override
        public List<String> getHandledExtensions() {
            return null;
        }

        @Override
        public void execute(CommandLineArgument[] args) {}
    }

    @Test
    void shouldMaintainConfigOrder() throws Exception {
        List<String> list = new ArrayList<>();
        for (String[] kv : TEST_CONF_VALUES) {
            list.add("-config");
            list.add(kv[0] + "=" + kv[1]);
        }
        String[] cl = new String[list.size()];
        cl = list.toArray(cl);
        cmdLine = new CommandLine(cl);
        Map<String, String> map = cmdLine.getOrderedConfigs();
        assertThat(map.size(), is(equalTo(8)));
        Iterator<Entry<String, String>> iter = map.entrySet().iterator();
        Entry<String, String> entry;
        for (String[] kv : TEST_CONF_VALUES) {
            entry = iter.next();
            assertThat(entry.getKey(), is(equalTo(kv[0])));
            assertThat(entry.getValue(), is(equalTo(kv[1])));
        }
    }

    @Test
    void shouldMaintainConfigfileOrder(@TempDir Path folder) throws Exception {
        File testFile = Files.createFile(folder.resolve("text.conf")).toFile();
        PrintWriter pw = new PrintWriter(testFile);
        for (String[] kv : TEST_CONF_VALUES) {
            pw.println(kv[0] + "=" + kv[1]);
        }
        pw.close();
        cmdLine = new CommandLine(new String[] {"-configfile", testFile.toString()});
        Map<String, String> map = cmdLine.getOrderedConfigs();
        assertThat(map.size(), is(equalTo(8)));
        Iterator<Entry<String, String>> iter = map.entrySet().iterator();
        Entry<String, String> entry;
        for (String[] kv : TEST_CONF_VALUES) {
            entry = iter.next();
            assertThat(entry.getKey(), is(equalTo(kv[0])));
            assertThat(entry.getValue(), is(equalTo(kv[1])));
        }
    }
}
