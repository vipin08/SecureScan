package org.zaproxy.zap.tasks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.commons.io.IOUtils;
import org.gradle.api.DefaultTask;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.TaskAction;
import org.zaproxy.zap.GitHubRepo;
import org.zaproxy.zap.GitHubUser;

public abstract class SendRepositoryDispatch extends DefaultTask {

    private static final int EXPECTED_STATUS_CODE = HttpURLConnection.HTTP_NO_CONTENT;
    private static final int NO_STATUS_CODE = -1;

    @Input
    public abstract Property<GitHubUser> getGitHubUser();

    @Input
    public abstract Property<GitHubRepo> getGitHubRepo();

    @Input
    public abstract Property<String> getEventType();

    @Input
    @Optional
    public abstract MapProperty<String, Object> getClientPayload();

    @TaskAction
    void send() {
        HttpURLConnection connection = createConnection();
        writeRepositoryDispatch(connection);

        int statusCode = getStatusCode(connection);
        if (statusCode == EXPECTED_STATUS_CODE) {
            return;
        }

        if (statusCode == NO_STATUS_CODE) {
            throw new BuildException("Unable to get a response.");
        }

        StringBuilder errorMessage = new StringBuilder();
        errorMessage.append(
                String.format(
                        "Repository dispatch was not successful, expected status code %s received %s.",
                        EXPECTED_STATUS_CODE, statusCode));

        String response = readResponse(connection);
        if (response != null && !response.isEmpty()) {
            errorMessage.append("\nResponse:\n").append(response);
        }
        throw new BuildException(errorMessage.toString());
    }

    private HttpURLConnection createConnection() {
        String url =
                String.format(
                        "https:
                        getGitHubRepo().get().toString());
        HttpURLConnection connection;
        try {
            connection = (HttpURLConnection) new URI(url).toURL().openConnection();
        } catch (Exception e) {
            throw new BuildException("Failed to create the connection:", e);
        }
        connection.setDoOutput(true);
        connection.setUseCaches(false);
        try {
            connection.setRequestMethod("POST");
        } catch (ProtocolException e) {
            throw new BuildException("Failed to create the connection:", e);
        }
        connection.setRequestProperty("Accept", "application/vnd.github.v3+json");
        connection.setRequestProperty("Content-Type", "application/json");

        GitHubUser user = getGitHubUser().get();
        String userName = user.getName();
        String token = user.getAuthToken();
        byte[] usernameAuthToken = (userName + ":" + token).getBytes(StandardCharsets.UTF_8);
        String authorization = "Basic " + Base64.getEncoder().encodeToString(usernameAuthToken);
        connection.setRequestProperty("Authorization", authorization);

        return connection;
    }

    private void writeRepositoryDispatch(HttpURLConnection connection) {
        byte[] repositoryDispatch;
        try {
            repositoryDispatch = createRepositoryDispatch();
        } catch (JsonProcessingException e) {
            throw new BuildException("Failed to create the request body:", e);
        }

        try (OutputStream os = connection.getOutputStream()) {
            os.write(repositoryDispatch);
        } catch (IOException e) {
            throw new BuildException("Failed to write the repository dispatch:", e);
        }
    }

    private byte[] createRepositoryDispatch() throws JsonProcessingException {
        Map<String, Object> repositoryDispatch = new LinkedHashMap<>();
        repositoryDispatch.put("event_type", getEventType().get());

        Map<String, Object> clientPayload = getClientPayload().getOrNull();
        if (clientPayload != null && !clientPayload.isEmpty()) {
            repositoryDispatch.put("client_payload", clientPayload);
        }

        return new ObjectMapper().writeValueAsBytes(repositoryDispatch);
    }

    private int getStatusCode(HttpURLConnection connection) {
        try {
            return connection.getResponseCode();
        } catch (IOException e) {
            getLogger()
                    .warn("Failed to read the repository dispatch status code: " + e.getMessage());
        }
        return NO_STATUS_CODE;
    }

    private String readResponse(HttpURLConnection connection) {
        try {
            return IOUtils.toString(connection.getErrorStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            getLogger().warn("Failed to read the repository dispatch response: " + e.getMessage());
        }
        return null;
    }
}
