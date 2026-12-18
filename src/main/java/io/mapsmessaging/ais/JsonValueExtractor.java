package io.mapsmessaging.ais;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JsonValueExtractor {

  private JsonValueExtractor() {
  }

  public static String extractMmsi(String json) {

    JsonObject root = JsonParser.parseString(json).getAsJsonObject();

    if (root.has("MetaData")) {
      JsonObject metaData = root.getAsJsonObject("MetaData");
      if (metaData.has("MMSI")) {
        return metaData.get("MMSI").getAsString();
      }
    }

    if (root.has("Message")) {
      JsonObject message = root.getAsJsonObject("Message");

      for (String key : message.keySet()) {
        JsonObject messageType = message.getAsJsonObject(key);

        if (messageType.has("UserID")) {
          return messageType.get("UserID").getAsString();
        }
      }
    }

    return null;
  }

  public static String extractValue(String json, String path) {
    if (json == null || json.isBlank() || path == null || path.isBlank()) {
      return null;
    }

    JsonElement jsonElement = JsonParser.parseString(json);
    if (!jsonElement.isJsonObject()) {
      return null;
    }

    JsonElement currentElement = jsonElement;
    String[] pathParts = path.split("\\.");

    for (String pathPart : pathParts) {
      if (!currentElement.isJsonObject()) {
        return null;
      }

      JsonObject jsonObject = currentElement.getAsJsonObject();
      if (!jsonObject.has(pathPart)) {
        return null;
      }

      currentElement = jsonObject.get(pathPart);
      if (currentElement == null || currentElement instanceof JsonNull) {
        return null;
      }
    }

    if (currentElement.isJsonPrimitive()) {
      return currentElement.getAsString();
    }

    return currentElement.toString();
  }
}
