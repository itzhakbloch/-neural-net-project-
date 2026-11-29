import java.io.*;
import java.net.*;

public class SimpleServer {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Waiting for connection...");
        Socket client = server.accept();
        System.out.println("Client connected!");
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
        String line = in.readLine();
        while (line != null && !line.isEmpty()) {
            System.out.println(line);
            line = in.readLine();
        }

        String body = "Hello from Java Server!";
        String response = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: text/plain\r\n"
                + "Content-Length: "
                + body.getBytes().length + "\r\n\r\n";

        OutputStream out = client.getOutputStream();
        out.write(response.getBytes());
        out.flush();

        client.close();
        server.close();
    }

}