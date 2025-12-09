import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main{
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080),0);
        server.createContext("/createAccForCustomer", new CustomerHandler());
        server.createContext("/accounts", new AccountHandler());
        server.createContext("/Transactions", new TransactionHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port http://localhost:8080");
    }
}

class CustomerHandler implements HttpHandler {

}
class AccountHandler implements HttpHandler {

}
class TransactionHandler implements HttpHandler {

}