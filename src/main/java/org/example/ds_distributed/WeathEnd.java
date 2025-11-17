package org.example.ds_distributed;

import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.OnOpen;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/weather")
public class WeathEnd {
    private static final Map<Session, String> clients = new ConcurrentHashMap<>();
    private static final Map<Session, String> client_C = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session) {
        String clientid = UUID.randomUUID().toString();
        clients.put(session, clientid);
        System.out.println("Conected to the client" + clientid);
    }

    @OnClose
    public void onClose(Session session){
        String clientid = clients.remove(session);
        client_C.remove(session);
        System.out.println("Disconnected" + clientid);
        broadcast("Discnnected" + clientid);
    }

    @OnMessage
    public static void onMessage(String city, Session session) {
        String clientid = clients.get(session);
        client_C.put(session, city);
        System.out.println("Client: " + clientid + "City: " + city);
        sendToClient(session, "city is now" + city);
    }

}
