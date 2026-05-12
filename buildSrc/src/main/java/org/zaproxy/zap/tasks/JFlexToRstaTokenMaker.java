package org.zaproxy.zap.tasks;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.javadoc.JavadocBlockTag;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileVisitDetails;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.SourceTask;
import org.gradle.api.tasks.TaskAction;

public class JFlexToRstaTokenMaker extends SourceTask {

    private final DirectoryProperty outputDirectory;

    public JFlexToRstaTokenMaker() {
        this.outputDirectory = getProject().getObjects().directoryProperty();

        include("**/*.java");
    }

    @OutputDirectory
    public DirectoryProperty getOutputDirectory() {
        return outputDirectory;
    }

    @TaskAction
    public void process() {
        Path outputDir = outputDirectory.getAsFile().get().toPath();
        getSource().visit(source -> processSource(source, outputDir));
    }

    private void processSource(FileVisitDetails source, Path outputDir) {
        if (source.isDirectory()) {
            return;
        }

        CompilationUnit compilationUnit = parseJavaSource(source.getFile());
        TypeDeclaration<?> type = compilationUnit.getType(0);

        type.addConstructor(Modifier.Keyword.PUBLIC);

        removeMethod(type, "zzRefill", "yyreset", "yyResetPosition");

        type.getFieldByName("zzBuffer").ifPresent(JFlexToRstaTokenMaker::removeInitialisation);
        type.getFieldByName("ZZ_BUFFERSIZE").ifPresent(Node::remove);

        type.getMethodsByName("yylex")
                .forEach(
                        method -> {
                            removeThrowsIoException(method);

                            method.addSingleMemberAnnotation(
                                    SuppressWarnings.class, "\"fallthrough\"");
                        });

        addOverrideAnnotation(type, "addToken", "getTokenList", "yybegin", "yycharat", "yyclose", "yylength", "yypushback", "yystate", "yytext");

        Path outputFile = outputDir.resolve(source.getRelativePath().getPathString());
        try {
            Files.createDirectories(outputFile.getParent());
            Files.write(outputFile, compilationUnit.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new BuildException("Failed to save the processed source: " + e.getMessage(), e);
        }
    }

    private static CompilationUnit parseJavaSource(File file) {
        try {
            return StaticJavaParser.parse(file);
        } catch (FileNotFoundException e) {
            throw new BuildException("File not found: " + file, e);
        }
    }

    private static void addOverrideAnnotation(TypeDeclaration<?> type, String... names) {
        if (names == null || names.length == 0) {
            return;
        }

        Stream.of(names)
                .map(type::getMethodsByName)
                .flatMap(List::stream)
                .filter(MethodDeclaration::isPublic)
                .forEach(method -> method.addMarkerAnnotation(Override.class));
    }

    private static void removeInitialisation(FieldDeclaration field) {
        field.getVariables().forEach(variable -> variable.getInitializer().ifPresent(Node::remove));
    }

    private static void removeThrowsIoException(MethodDeclaration method) {
        method.getThrownExceptions().clear();
        method.getJavadoc()
                .ifPresent(
                        javadoc -> {
                            javadoc.getBlockTags().removeIf(JFlexToRstaTokenMaker::isException);
                            method.setJavadocComment(javadoc);
                        });
    }

    private static boolean isException(JavadocBlockTag blockTag) {
        return JavadocBlockTag.Type.EXCEPTION == blockTag.getType();
    }

    private static void removeMethod(TypeDeclaration<?> type, String... names) {
        if (names == null || names.length == 0) {
            return;
        }

        for (String name : names) {
            List<MethodDeclaration> methods = type.getMethodsByName(name);
            MethodDeclaration method = methods.get(methods.size() - 1);
            method.getJavadocComment().ifPresent(Node::remove);
            method.remove();
        }
    }
}
