package io.mapsmessaging.ais;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;

import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class MqttFeed {

  private final AtomicBoolean closed = new AtomicBoolean(false);
  private final String topic;
  private final Queue<String> messages;
  private final Gson gson;
  private final MqttClient client;

  public MqttFeed(String mqttServer, String topic, Queue<String> messages) throws MqttException {
    this.topic = topic;
    this.messages = messages;
    this.gson = new Gson();

    MqttConnectionOptions options = new MqttConnectionOptions();
    options.setReceiveMaximum(100);
    options.setTopicAliasMaximum(8192);

    client = new MqttClient(mqttServer, UUID.randomUUID().toString(), new MemoryPersistence());
    client.connect(options);

    Thread thread = new Thread(this::handleMessages);
    thread.setDaemon(true);
    thread.start();
  }

  public void stop() {
    closed.set(true);
    try {
      if (client.isConnected()) {
        client.disconnect();
      }
      client.close();
    } catch (MqttException mqttException) {
      mqttException.printStackTrace();
    }
  }

  public void handleMessages() {
    while (!closed.get()) {
      String rawMessage;
      synchronized (messages) {
        rawMessage = messages.poll();
      }

      if (rawMessage == null) {
        try {
          Thread.sleep(100);
        } catch (InterruptedException interruptedException) {
          Thread.currentThread().interrupt();
          return;
        }
      } else {
        JsonObject normalisedMessage = normaliseAisMessage(rawMessage);
        if (normalisedMessage != null) {
          publish(normalisedMessage);
        }
      }
    }
  }

  private void publish(JsonObject normalisedMessage) {
    System.err.println("Publishing message: " + normalisedMessage.toString());
    byte[] payload = gson.toJson(normalisedMessage).getBytes(StandardCharsets.UTF_8);
    MqttMessage mqttMessage = new MqttMessage(payload);
    mqttMessage.setRetained(false);
    mqttMessage.setQos(0);

    try {
      client.publish(topic, mqttMessage);
    } catch (MqttException mqttException) {
      mqttException.printStackTrace();
    }
  }

  private JsonObject normaliseAisMessage(String rawMessage) {
    try {
      JsonObject rootObject = JsonParser.parseString(rawMessage).getAsJsonObject();

      JsonObject metaDataObject = getObject(rootObject, "MetaData");
      JsonObject messageObject = getObject(rootObject, "Message");
      JsonObject positionReportObject = getObject(messageObject, "PositionReport");

      if (metaDataObject == null || positionReportObject == null) {
        return null;
      }

      Long mmsi = getLong(metaDataObject, "MMSI");
      Double latitude = getDouble(metaDataObject, "latitude");
      Double longitude = getDouble(metaDataObject, "longitude");

      if (mmsi == null || latitude == null || longitude == null) {
        return null;
      }

      JsonObject normalisedObject = new JsonObject();
      normalisedObject.addProperty("mmsi", mmsi);

      String shipName = trimToNull(getString(metaDataObject, "ShipName"));
      if (shipName != null) {
        normalisedObject.addProperty("name", shipName);
      }

      normalisedObject.addProperty("latitude", latitude);
      normalisedObject.addProperty("longitude", longitude);

      Integer courseOverGround = getInteger(positionReportObject, "Cog");
      Integer speedOverGround = getInteger(positionReportObject, "Sog");
      Integer heading = getInteger(positionReportObject, "TrueHeading");
      String timestamp = getString(metaDataObject, "time_utc");

      if (courseOverGround != null) {
        normalisedObject.addProperty("cog", courseOverGround);
      }

      if (speedOverGround != null) {
        normalisedObject.addProperty("sog", speedOverGround);
      }

      if (heading != null) {
        normalisedObject.addProperty("heading", heading);
      }

      if (timestamp != null) {
        normalisedObject.addProperty("timestamp", timestamp);
      }

      return normalisedObject;
    } catch (Exception exception) {
      exception.printStackTrace();
      return null;
    }
  }

  private JsonObject getObject(JsonObject parentObject, String memberName) {
    if (parentObject == null || !parentObject.has(memberName) || parentObject.get(memberName).isJsonNull()) {
      return null;
    }
    return parentObject.getAsJsonObject(memberName);
  }

  private String getString(JsonObject jsonObject, String memberName) {
    if (jsonObject == null || !jsonObject.has(memberName) || jsonObject.get(memberName).isJsonNull()) {
      return null;
    }
    return jsonObject.get(memberName).getAsString();
  }

  private Integer getInteger(JsonObject jsonObject, String memberName) {
    if (jsonObject == null || !jsonObject.has(memberName) || jsonObject.get(memberName).isJsonNull()) {
      return null;
    }
    return jsonObject.get(memberName).getAsInt();
  }

  private Long getLong(JsonObject jsonObject, String memberName) {
    if (jsonObject == null || !jsonObject.has(memberName) || jsonObject.get(memberName).isJsonNull()) {
      return null;
    }
    return jsonObject.get(memberName).getAsLong();
  }

  private Double getDouble(JsonObject jsonObject, String memberName) {
    if (jsonObject == null || !jsonObject.has(memberName) || jsonObject.get(memberName).isJsonNull()) {
      return null;
    }
    return jsonObject.get(memberName).getAsDouble();
  }

  private String trimToNull(String value) {
    if (value == null) {
      return null;
    }

    String trimmedValue = value.trim();
    if (trimmedValue.isEmpty()) {
      return null;
    }

    return trimmedValue;
  }
}