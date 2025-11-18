package org.example.ds_distributed;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


@ServerEndpoint("/weather")
public class WeathEnd {
    private static Map<Session,String> clients = new ConcurrentHashMap<>();
    private static Map<Session,String> clients_c = new ConcurrentHashMap<>();
    @OnOpen
    public void onOpen(Session session) {
        String clienId = UUID.randomUUID().toString();
        clients.put(session,clienId);
        System.out.println("Connect clienId:"+clienId);
    }
    @OnClose
    public void onClose(Session session) {
        String clienId = clients.remove(session);
        clients_c.remove(session);
        System.out.println("Disconnect clienId:"+clienId);
        broadcast("Disconnected from client"+ clienId);
    }
    @OnMessage
    public static void onMessage(String city, Session session) {
        String clienId = clients.get(session);
        clients_c.put(session,city);
        System.out.println("Message from clienId:" + clienId + "city:"+city);
        sendToClient(session, "City updated to " + city);
    }
    public static Map<Session, String> getClientCities(){
        return clients_c;
    }

    public static void sendToClient(Session session, String message){
        try{
            if(session.isOpen()){
                session.getBasicRemote().sendText(message);
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    public static void broadcast(String message){
        for(Map.Entry<Session, String> entry: clients.entrySet()){
            try{
                entry.getKey().getBasicRemote().sendText(message);
            }
            catch(Exception e){
                e.printStackTrace();
            }
        }
    }

}