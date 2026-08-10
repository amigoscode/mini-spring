package com.amigoscode.framework;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// The embedded HTTP server — equivalent to Spring Boot's embedded Tomcat.
// Uses com.sun.net.httpserver.HttpServer which is built into the JDK (zero dependencies).
public class WebServer {

    private final Router router; // The router that maps requests to controller methods
    private final int port;      // The port to listen on (e.g. 8080)

    public WebServer(Router router, int port) {
        this.router = router;
        this.port = port;
    }

    // Creates and starts the HTTP server.
    // All incoming requests are handled by a single handler that delegates to the Router.
    public void start() throws IOException {
        // Create an HTTP server bound to the specified port
        // The 0 is the backlog (max queued connections) — 0 means use the system default
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Register a catch-all handler for "/" — this handles ALL incoming requests
        server.createContext("/", exchange -> {
            // Extract the HTTP method (GET) and URL path
            String method = exchange.getRequestMethod();          // e.g. "GET"
            String path = exchange.getRequestURI().getPath();     // e.g. "/api/users/1"

            // Delegate to the router — it finds the right controller method and calls it
            Router.Result result = router.handle(method, path);

            // Write the response back to the client
            exchange.getResponseHeaders().set("Content-Type", "application/json"); // Always return JSON
            byte[] responseBytes = result.body().getBytes(StandardCharsets.UTF_8);
            // Send the status code (200, 404, 500) and the content length
            exchange.sendResponseHeaders(result.statusCode(), responseBytes.length);
            // Write the JSON body and close the stream
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        // null executor means requests are handled on the default thread
        server.setExecutor(null);
        // Start listening for requests
        server.start();
    }
}
