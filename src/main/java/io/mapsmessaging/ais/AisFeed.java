package io.mapsmessaging.ais;

import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Queue;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

/**
 * This example demonstrates how to create a websocket connection to a server. Only the most
 * important callbacks are overloaded.
 */
public class AisFeed extends WebSocketClient {

  private final String apiKey;
  private final Queue<String> messages;

  public AisFeed(URI serverURI, String apiKey, Queue<String> messages) {
    super(serverURI);
    this.messages = messages;
    this.apiKey = apiKey;
  }

  @Override
  public void onOpen(ServerHandshake handshakedata) {
    String json = "{\"APIKey\":\""+apiKey+"\",\"BoundingBoxes\":[[[50.0, -4.5], [66.5, 30.5]]]}";
    System.out.println(json);
    send(json);
  }


  @Override
  public void onMessage(ByteBuffer message) {
    String jsonString = StandardCharsets.UTF_8.decode(message).toString();
    synchronized (messages) {
      messages.add(jsonString);
    }
  }

  @Override
  public void onMessage(String message) {
    // unused as aisstream.io returns messages as byte buffers
  }

  @Override
  public void onClose(int code, String reason, boolean remote) {
    System.out.println("Connection closed by " + (remote ? "remote peer" : "us") + " Code: " + code + " Reason: " + reason);
  }

  @Override
  public void onError(Exception ex) {
    ex.printStackTrace();
  }
}