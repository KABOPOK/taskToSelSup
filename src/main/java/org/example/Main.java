package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;

public class Main {

    public static CrptApi api = new CrptApi(TimeUnit.MINUTES,3);

    public static void main(String[] args) throws IOException {
        Config config = Config.getInstance();
        config.httpServer().start();
        System.out.println("Server started on http://localhost:8083/hello");
    }

    static class Config {
        private static final Config INSTANCE = new Config();

        private HttpServer server;
        private HelloController helloController;

        private Config() {}

        public static Config getInstance() {
            return INSTANCE;
        }

        public HttpServer httpServer() throws IOException {
            if (server == null) {
                server = HttpServer.create(new InetSocketAddress(8083), 0);
                server.createContext("/hello", exchange -> {
                    try {
                        helloController().handle(exchange);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            return server;
        }

        public HelloController helloController() {
            if (helloController == null) {
                synchronized (this) {
                    helloController = new HelloController();
                }
            }
            return helloController;
        }
    }

    static class HelloController {
        public void handle(HttpExchange exchange) throws InterruptedException {
            api.createDocument(new CrptApi.Document(), "lalala");
        }
    }

}