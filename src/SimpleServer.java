import java.io.*;
import java.net.*;

public class SimpleServer {

    private static NeuralNetwork nn = new NeuralNetwork(2, 4, 1);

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

            String contentType = "text/plain";
            do {
                line = in.readLine();
                System.out.println(line);
            } while (line != null && !line.isEmpty());
            String status;
            String body = "";
            if (path.equals("/")) {
                status = "200 OK";
                body = "Hello from Java Server!";
            } else if (path.equals("/about")) {
                status = "200 OK";
                body = "Built from scratch in Java!";
            } else if (path.equals("/xor")) {
                double[] n = nn.predict(new double[] { 0, 1 });
                body = "{\"prediction\": " + Main.saveArray(n) + "}";
                status = "200 OK";
                contentType = "application/json";
            } else if (path.startsWith("/predict")) {
                if (!path.contains("?") || !path.contains("=") || !path.contains("x")) {
                    status = "400 Bad Request";
                    body = "400 Bad Request";
                } else {
                    String[] urlParts = path.split("\\?");
                    String[] input = urlParts[1].split("&");
                    if (input.length < 2) {
                        status = "400 Bad Request";
                        body = "400 Bad Request";
                    } else {
                        double a = Double.parseDouble(input[0].split("=")[1]);
                        double b = Double.parseDouble(input[1].split("=")[1]);
                        double[] n = nn.predict(new double[] { a, b });
                        body = "{\"prediction\": " + Main.saveArray(n) + "}";
                        status = "200 OK";
                        contentType = "application/json";
                    }
                }
            } else if (path.equals("/train")) {
                double[] history = trainWithHistory();
                status = "200 OK";
                contentType = "application/json";
                body = "{\"loss\":" + Main.saveArray(history) + "}";
            } else {
                status = "404 Not Found";
                body = "404 - Page Not Found";
            }

            String response = "HTTP/1.1 " + status + "\r\n"
                    + "Content-Type: "
                    + contentType
                    + "\r\n"
                    + "Access-Control-Allow-Origin: *\r\n"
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

    private static synchronized double[] trainWithHistory() {
        double[][] inputs = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
        double[][] targets = { { 0 }, { 1 }, { 1 }, { 0 } };
        nn = new NeuralNetwork(2, 4, 1);
        double[] lossHistory = new double[50];
        for (int i = 0; i < 50; i++) {
            for (int j = 0; j < 1000; j++) {
                int index = (int) (Math.random() * 4);
                nn.train(inputs[index], targets[index]);
            }
            double save = 0;
            for (int j = 0; j <= 3; j++) {
                double diff = targets[j][0] - nn.predict(inputs[j])[0];
                diff *= diff;
                save += diff;
            }
            lossHistory[i] = save / 4;
        }
        return lossHistory;
    }

    public static void main(String[] args) throws IOException {
        System.out.println("Waiting for connection...");
        // double[][] inputs = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
        // le[][] targets = { { 0 }, { 1 }, { 1 }, { 0 } };
        // (int i = 0; i < 50000; i++) {
        // int index = (int) (Math.random() * 4);
        // nn.train(inputs[index], targets[index]);
        // }

        ServerSocket server = new ServerSocket(8080);
        while (true) {
            Socket client = server.accept();
            System.out.println("Client connected!");
            new Thread(() -> handleClient(client)).start();

        }
    }

}