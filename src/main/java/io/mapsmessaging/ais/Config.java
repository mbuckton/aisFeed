package io.mapsmessaging.ais;


import java.io.InputStream;
import java.util.Properties;

public class Config {

  private final String apiKey;
  private final String mqttBrokerUrl;
  private final String aisUrl;
  private final String mqttTopic;

  public Config() throws Exception {
    Properties properties = new Properties();

    try (InputStream inputStream =
             getClass().getClassLoader().getResourceAsStream("app.properties")) {

      if (inputStream == null) {
        throw new RuntimeException("app.properties not found");
      }

      properties.load(inputStream);
    }

    apiKey = properties.getProperty("apiKey");
    mqttBrokerUrl = properties.getProperty("mqttBrokerUrl");
    aisUrl = properties.getProperty("aisUrl");
    mqttTopic = properties.getProperty("mqttTopic");
  }

  public String getApiKey() {
    return apiKey;
  }

  public String getMqttBrokerUrl() {
    return mqttBrokerUrl;
  }

  public String getAisUrl() {
    return aisUrl;
  }

  public String getMqttTopic() {
    return mqttTopic;
  }
}