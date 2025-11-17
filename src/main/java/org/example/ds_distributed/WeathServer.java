package org.example.ds_distributed;

import org.glassfish.tyrus.server.Server;
public class WeathServer {

    public static Server server = new Server("localhost", 8080, "/ws", null, WeathEnd.class);

    public static void main(String[] args)  {
        try{
            server.start();

            System.out.println("Server Started on ws://localhost:8080/ws/weather");
            new WeatherThread().start();
            Thread.currentThread().join();
        }catch (Exception e){
            e.printStackTrace();
        }
        finally {
            server.stop();
        }
    }


}