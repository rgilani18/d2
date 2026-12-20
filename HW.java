import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class HW {

    private static final String MESSAGE =
            "Hello, World - for jenkins- for example-333";

    public static void main(String[] args) throws IOException {

        String mode = System.getenv("APP_MODE");

        if ("server".equalsIgnoreCase(mode)) {
            startServer();
        } else {
            System.out.println(MESSAGE);
        }
    }

    private static void startServer() throws IOException {

        try (ServerSocket server = new ServerSocket(8080)) {

            System.out.println("Java web server running on port 8080");

            while (true) {
                try (Socket client = server.accept()) {

                    String html =
                            "<html><body>" +
                            "<h1>Java CI/CD Application</h1>" +
                            "<h2>" + MESSAGE + "</h2>" +
                            "<p>Successfully deployed using Jenkins and Docker!</p>" +
                            "</body></html>";

                    byte[] body = html.getBytes(StandardCharsets.UTF_8);

                    String headers =
                            "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: text/html; charset=UTF-8\r\n" +
                            "Content-Length: " + body.length + "\r\n" +
                            "Connection: close\r\n\r\n";

                    OutputStream output = client.getOutputStream();
                    output.write(headers.getBytes(StandardCharsets.ISO_8859_1));
                    output.write(body);
                    output.flush();

                } catch (IOException e) {
                    System.err.println("Request error: " + e.getMessage());
                }
            }
        }
    }
}
