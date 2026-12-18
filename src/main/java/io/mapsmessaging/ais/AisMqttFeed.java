package io.mapsmessaging.ais;

import java.net.URI;
import java.util.LinkedList;
import java.util.Queue;

public class AisMqttFeed {
  private final Queue<String> messages;
  private final AisFeed aisFeed;
  private final MqttFeed mqttFeed;

  public AisMqttFeed() throws Exception {
    Config config = new Config();
    messages = new LinkedList<>();
    URI aisServerUri = URI.create(config.getAisUrl());
    aisFeed = new AisFeed(aisServerUri, config.getApiKey(), messages);
    mqttFeed = new MqttFeed(config.getMqttBrokerUrl(), config.getMqttTopic(), messages);
    aisFeed.connect();
  }

  public int size(){
    return messages.size();
  }

  public static void main(String[] args) throws Exception {
    AisMqttFeed feed = new AisMqttFeed();
    while(true){
      Thread.sleep(1000);
    }
  }
}
