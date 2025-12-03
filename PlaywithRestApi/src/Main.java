import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class Main{
    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080),0);
        server.createContext("/Hola",new HelloUser());
        server.createContext("/Account", new AccountHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port http://localhost:8080/");
    }
}

class HelloUser implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
        String response = "Hola User!";
        t.sendResponseHeaders(200,response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}

class AccountHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
        String method = t.getRequestMethod();
        String response;

        switch (method) {
            case "POST":
                response = "Account created (POST)";
                break;
            case "GET":
                response = "Account details (GET)";
                break;
            case "PUT":
                response = "Account details (PUT)";
                break;
            case "DELETE":
                response = "Account details (DELETE)";
                break;
            default:
                response = "Method not allowed: " + method;
                t.sendResponseHeaders(405, response.length());
                try (OutputStream os = t.getResponseBody()) {
                    os.write(response.getBytes());
                }
                return;
        }
        t.sendResponseHeaders(200, response.length());
        try (OutputStream os = t.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}

