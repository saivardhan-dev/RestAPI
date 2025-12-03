import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080),0);
        server.createContext("/OpenAccount", new Account());
        server.createContext("/deposit", new Deposit());
        server.createContext("/withdraw", new Withdraw());
        server.createContext("/user",new User());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port http://localhost:8080");
    }
}

class Account implements HttpHandler {
    public void handle(HttpExchange t) throws IOException{
        String response="Opening Account";
        t.sendResponseHeaders(200,response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}

class Deposit implements HttpHandler {
    public void handle(HttpExchange t) throws IOException{
        Scanner sc=new Scanner(System.in);
        int accountOpeningBalance=sc.nextInt();
        int depositedAmount=sc.nextInt();
        int sum=accountOpeningBalance+depositedAmount;
        String response="total balance: "+sum;
        t.sendResponseHeaders(200,response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}

class Withdraw implements HttpHandler {
    public void handle(HttpExchange t) throws IOException{
        String  response="Withdrawing Money";
        t.sendResponseHeaders(200,response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();    }
}

class User implements HttpHandler {
    public void handle(HttpExchange t) throws IOException{
        String response="User";
        t.sendResponseHeaders(200,response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}