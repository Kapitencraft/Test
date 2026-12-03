package net.kapitencraft;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class NetworkTest {

    public static void main(String[] args) {
        testCurseAPI();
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

    public static void testWebhook() {
        String dcWebhook = System.getProperty("dcWebhook");
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(dcWebhook));
        builder.header("Content-Type", "application/json;");
        String v = """
        # Changelog<br><br>
        # Point1
        
        # Point2
        """;

        String s = "%s".formatted(v.replaceAll("\n|<br>", "\\\\n"));

        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append("""
                {
                    "content": "<@&%s> a new version got published!",
                    "embeds": [
                        {
                            "title": "%s version %s released!",
                            "description": "**Changelog**\\n%s",
                            "color": %s,
                            "fields": [
                """.formatted(
                1019977448978403438L,
                "KapLib", "1.33.3",
                s, 5300//necessary to escape line feed to ensure the json parser doesn't have a mental breakdown

        ));

        contentBuilder.append("""
                                    {
                                        "name": "%s Modrinth",
                                        "value": "https://www.modrinth.com/mod/%s/version/%s",
                                        "inline": true
                                    }
                    """.formatted(
                "<:modrinth:1575264773631639644>",
                "kap_lib",
                "v1.33.3-mc1.21.1"
        ));

        contentBuilder.append("""
                ]}],
                "allowed_mentions": {
                    "roles": ["%s"]
                }}
                """.formatted(1019977448978403438L));

        try (HttpClient client = HttpClient.newBuilder()
                .build()) {
            try {
                HttpResponse<String> response = client.send(builder.POST(HttpRequest.BodyPublishers.ofString(contentBuilder.toString())).build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 204)
                    System.out.printf("got response code %s: %s", response.statusCode(), response.body());
                else
                    System.out.println("successfully send webhook info.");
            } catch (IOException e) {
                System.out.println("unable to send webhook due to IO error: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("unable to send webhook due to interruption: " + e.getMessage());
            }
        }
    }

    public static void testChangelog() {
    }
}
