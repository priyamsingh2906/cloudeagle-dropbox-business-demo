package com.example;

import java.net.http.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.*;

public class DropboxDemo {
  private static final String TOKEN_URL = "https://api.dropboxapi.com/oauth2/token";
  private static final String TEAM_INFO_URL = "https://api.dropboxapi.com/2/team/get_info";
  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static void main(String[] args) throws Exception {
    String clientId = getenvRequired("DROPBOX_CLIENT_ID");
    String clientSecret = getenvRequired("DROPBOX_CLIENT_SECRET");
    String refreshToken = getenvRequired("DROPBOX_REFRESH_TOKEN");
    String accessToken = fetchAccessToken(clientId, clientSecret, refreshToken);
    String teamJson = callTeamGetInfo(accessToken);
    System.out.println(teamJson);
  }

  private static String getenvRequired(String name) {
    String v = System.getenv(name);
    if (v == null || v.isBlank()) {
      throw new IllegalArgumentException("Missing env var: " + name);
    }
    return v;
  }

  private static String fetchAccessToken(String clientId, String clientSecret, String refreshToken) throws Exception {
    String form = "grant_type=refresh_token"
        + "&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8)
        + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
        + "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8);
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(TOKEN_URL))
        .header("Content-Type", "application/x-www-form-urlencoded")
        .POST(HttpRequest.BodyPublishers.ofString(form))
        .build();
    HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
    if (resp.statusCode() != 200) {
      throw new RuntimeException("Token error: " + resp.statusCode() + " -> " + resp.body());
    }
    JsonNode json = MAPPER.readTree(resp.body());
    return json.get("access_token").asText();
  }

  private static String callTeamGetInfo(String accessToken) throws Exception {
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(TEAM_INFO_URL))
        .header("Authorization", "Bearer " + accessToken)
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("null"))
        .build();
    HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
    if (resp.statusCode() != 200) {
      throw new RuntimeException("team/get_info error: " + resp.statusCode() + " -> " + resp.body());
    }
    return resp.body();
  }
}
