package net.kapitencraft;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NetworkTest {
    static final Pattern WEBHOOK_LAYOUT_PROPERTIES_FINDER = Pattern.compile("\\{([a-zA-Z0-9]+)}");

    public static void main(String[] args) throws IOException {
        testWebhook();
    }

    public static void testCurseAPI() {
        String auth = System.getProperty("curseforgeAuth");

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("https://minecraft.curseforge.com/api/game/versions"))
                .header("X-Api-Token", auth);

        try (HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build()) {
            try {
                HttpResponse<String> response = client.send(builder.GET().build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 204)
                    System.out.printf("got response code %s: %s", response.statusCode(), response.body());
                else {
                    System.out.println("successfully read versions: ");
                    System.out.println(response.body());
                }
            } catch (IOException e) {
                System.out.println("unable to send webhook due to IO error: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("unable to send webhook due to interruption: " + e.getMessage());
            }
        }

    }

    public static void testWebhook() throws IOException {
        String dcWebhook = System.getProperty("dcWebhook");
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(dcWebhook));
        builder.header("Content-Type", "application/json;");

        String content = String.join("\n", Files.readAllLines(Path.of("publish/webhookLayout.json")));
        String c = getWebhookContent(content).toString();

        try (HttpClient client = HttpClient.newBuilder()
                .build()) {
            try {
                HttpResponse<String> response = client.send(builder.POST(HttpRequest.BodyPublishers.ofString(c)).build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 204) {
                    System.out.printf("got response code %s: %s", response.statusCode(), response.body());
                    System.out.println(c);
                } else
                    System.out.println("successfully send webhook info.");
            } catch (IOException e) {
                System.out.println("unable to send webhook due to IO error: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("unable to send webhook due to interruption: " + e.getMessage());
            }
        }
    }

    private static @NotNull StringBuilder getWebhookContent(String content) {
        Map<String, String> properties = Map.of(
                "modName", "KapLib",
                "modVersion", "1.33.11",
                "changelog", """
                        # Publish Module
                        
                        added publish/webHookLayout.json file to provide the layout for the webhook automation
                        removed dcWebhook element in publish config in favour of new layout system
                        """.replaceAll("<br>|\n", "\\\\n") + "\\n",
                "mcVersion", "1.21.1",
                "modrinthId", "IrKTRsiH",
                "artifactVersion", "v1.33.11-mc1.21.1",
                "curseforgeId", "1068347",
                "curseforgeVersionId", "10115435"
        );

        Matcher m = WEBHOOK_LAYOUT_PROPERTIES_FINDER.matcher(content);
        StringBuilder contentBuilder = new StringBuilder();

        int j = 0;
        for (; m.find(j); j = m.end()) {
            contentBuilder.append(content, j, m.start());
            String propertyValue = properties.get(m.group(1));
            if (propertyValue != null) {
                contentBuilder.append(propertyValue);
            } else {
                throw new IllegalArgumentException("unknown webhook property: '" + m.group(1) + "'");
            }
        }
        contentBuilder.append(content, j, content.length());
        return contentBuilder;
    }

    public static void testChangelog() {
    }
}
