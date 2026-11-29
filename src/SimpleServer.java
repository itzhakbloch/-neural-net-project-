import java.io.*;
import java.net.*;

public class SimpleServer {

    private static void handleClient(Socket client) {

        try {
            System.out.println("Handled by: " + Thread.currentThread().getName());
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                client.close();
                return;
            }
            System.out.println(requestLine);
            String[] parts = requestLine.split(" ");
            if (parts.length <= 1) {
                client.close();
                return;
            }
            String path = parts[1];
            String method = parts[0];
            String line;
            do {
                line = in.readLine();
                System.out.println(line);
            } while (line != null && !line.isEmpty());
            String status;
            String body;
            if (path.equals("/")) {
                status = "200 OK";
                body = "Hello from Java Server!";
            } else if (path.equals("/about")) {
                status = "200 OK";
                body = "Built from scratch in Java!";
            } else {
                status = "404 Not Found";
                body = "404 - Page Not Found";
            }

            String response = "HTTP/1.1 " + status + "\r\n"
                    + "Content-Type: text/plain\r\n"
                    + "Content-Length: "
                    + body.getBytes().length
                    + "\r\n\r\n"
                    + body;

            OutputStream out = client.getOutputStream();
            out.write(response.getBytes());
            out.flush();

            client.close();
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("Waiting for connection...");
        ServerSocket server = new ServerSocket(8080);
        while (true) {

            Socket client = server.accept();
            System.out.println("Client connected!");
            new Thread(() -> handleClient(client)).start();

        }
    }

}