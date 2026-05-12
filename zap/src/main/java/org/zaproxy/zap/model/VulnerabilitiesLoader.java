package org.zaproxy.zap.model;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.ConversionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.zaproxy.zap.utils.LocaleUtils;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

@SuppressWarnings("removal")
@Deprecated(since = "2.14.0", forRemoval = true)
public class VulnerabilitiesLoader {

    private static final Logger LOGGER = LogManager.getLogger(VulnerabilitiesLoader.class);

    private final Path directory;
    private final String fileName;
    private final String fileExtension;

    public VulnerabilitiesLoader(Path directory, String fileName, String fileExtension) {
        if (directory == null) {
            throw new IllegalArgumentException("Parameter directory must not be null.");
        }
        validateNotEmpty(fileName, "Parameter fileName must not be null nor empty.");
        validateNotEmpty(fileExtension, "Parameter fileExtension must not be null nor empty.");

        this.directory = directory;
        this.fileName = fileName;
        this.fileExtension = fileExtension;
    }

    private static void validateNotEmpty(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    public List<Vulnerability> load(Locale locale) {
        List<String> filenames = getListOfVulnerabilitiesFiles();

        String extension = fileExtension;
        if (extension.startsWith(".")) {
            extension = extension.substring(1);
        }
        List<Vulnerability> vulnerabilities =
                LocaleUtils.findResource(
                        fileName,
                        extension,
                        locale,
                        candidateFilename -> {
                            if (filenames.contains(candidateFilename)) {
                                LOGGER.debug(
                                        "loading vulnerabilities from {} for locale {}",
                                        candidateFilename,
                                        locale);

                                List<Vulnerability> list =
                                        loadVulnerabilitiesFile(
                                                directory.resolve(candidateFilename));
                                if (list == null) {
                                    return Collections.emptyList();
                                }
                                return Collections.unmodifiableList(list);
                            }
                            return null;
                        });

        if (vulnerabilities == null) {
            return Collections.emptyList();
        }
        return vulnerabilities;
    }

    List<Vulnerability> loadVulnerabilitiesFile(Path file) {
        try (InputStream is = new BufferedInputStream(Files.newInputStream(file))) {
            return loadVulnerabilities(is);
        } catch (IOException e) {
            LOGGER.error(e.getMessage(), e);
            return null;
        }
    }

    static List<Vulnerability> loadVulnerabilities(InputStream is) {
        ZapXmlConfiguration config;
        try {
            config = new ZapXmlConfiguration(is);
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
            return null;
        }

        String[] test;
        try {
            test = config.getStringArray("vuln_items");
        } catch (ConversionException e) {
            LOGGER.error(e.getMessage(), e);
            return null;
        }
        final int numberOfVulns = test.length;

        List<Vulnerability> tempVulns = new ArrayList<>(numberOfVulns);

        String name;
        List<String> references;

        for (String item : test) {
            name = "vuln_item_" + item;
            try {
                references =
                        new ArrayList<>(Arrays.asList(config.getStringArray(name + ".reference")));
            } catch (ConversionException e) {
                LOGGER.error(e.getMessage(), e);
                references = new ArrayList<>(0);
            }

            Vulnerability v =
                    new Vulnerability(
                            item,
                            config.getString(name + ".alert"),
                            config.getString(name + ".desc"),
                            config.getString(name + ".solution"),
                            references);
            tempVulns.add(v);
        }

        return tempVulns;
    }

    List<String> getListOfVulnerabilitiesFiles() {
        if (!Files.exists(directory)) {
            LOGGER.debug(
                    "Skipping read of vulnerabilities, the directory does not exist: {}",
                    directory.toAbsolutePath());
            return Collections.emptyList();
        }

        final Pattern filePattern = LocaleUtils.createResourceFilesPattern(fileName, fileExtension);
        final List<String> fileNames = new ArrayList<>();
        try {
            Files.walkFileTree(
                    directory,
                    Collections.<FileVisitOption>emptySet(),
                    1,
                    new SimpleFileVisitor<Path>() {

                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                                throws IOException {
                            String fileName = file.getFileName().toString();
                            if (filePattern.matcher(fileName).matches()) {
                                fileNames.add(fileName);
                            }
                            return FileVisitResult.CONTINUE;
                        }
                    });
        } catch (IOException e) {
            LOGGER.error("An error occurred while walking directory: {}", directory, e);
        }
        return fileNames;
    }
}
