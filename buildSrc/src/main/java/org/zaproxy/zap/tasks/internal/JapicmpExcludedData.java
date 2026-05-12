package org.zaproxy.zap.tasks.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class JapicmpExcludedData {

    private final List<String> packageExcludes = List.of();
    private final List<String> fieldExcludes = List.of();
    private final List<String> classExcludes = List.of();
    private final List<String> methodExcludes = List.of();

    public List<String> getPackageExcludes() {
        return packageExcludes;
    }

    public List<String> getFieldExcludes() {
        return fieldExcludes;
    }

    public List<String> getClassExcludes() {
        return classExcludes;
    }

    public List<String> getMethodExcludes() {
        return methodExcludes;
    }

    public static JapicmpExcludedData from(String file) throws IOException {
        try (Reader reader = Files.newBufferedReader(Paths.get(file))) {
            return new ObjectMapper(new YAMLFactory()).readValue(reader, JapicmpExcludedData.class);
        }
    }
}
