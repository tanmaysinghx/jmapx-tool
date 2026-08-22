package io.jmapx.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.core.export.GraphSchemaV1Exporter;
import io.jmapx.core.graph.ApplicationGraphCompiler;
import io.jmapx.core.graph.model.ApplicationGraph;
import io.jmapx.core.graph.model.GraphNode;
import io.jmapx.server.util.BrowserLauncher;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;

public class JMapXServer {

    private final Path artifactPath;
    private final int port;
    private final boolean openBrowser;
    private HttpServer server;
    private ApplicationGraph applicationGraph;
    private String graphJson;

    public JMapXServer(Path artifactPath, int port, boolean openBrowser) {
        this.artifactPath = artifactPath;
        this.port = port <= 0 ? 8080 : port;
        this.openBrowser = openBrowser;
    }

    public void start() throws IOException {
        System.out.println("[JMapX Server] Analyzing artifact: " + artifactPath.getFileName());
        ApplicationModel model = JMapX.analyze(artifactPath);
        ApplicationGraphCompiler compiler = new ApplicationGraphCompiler();
        this.applicationGraph = compiler.compile(model);

        GraphSchemaV1Exporter exporter = new GraphSchemaV1Exporter();
        this.graphJson = exporter.exportToJson(applicationGraph);

        this.server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        // REST API & Static Web UI Endpoints
        server.createContext("/api/v1/graph", new GraphHandler());
        server.createContext("/api/v1/nodes/", new NodeDetailHandler());
        server.createContext("/", new StaticWebHandler());

        server.setExecutor(null);
        server.start();

        String serverUrl = "http://localhost:" + port;
        System.out.println("==================================================");
        System.out.println("   JMapX Interactive Server Started Successfully");
        System.out.println("   Access Web UI at: " + serverUrl);
        System.out.println("   Graph REST API:   " + serverUrl + "/api/v1/graph");
        System.out.println("==================================================");

        if (openBrowser) {
            BrowserLauncher.openBrowser(serverUrl);
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private class GraphHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            byte[] bytes = graphJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private class NodeDetailHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String nodeId = path.substring("/api/v1/nodes/".length());

            Optional<GraphNode> node = applicationGraph.nodes().stream()
                    .filter(n -> n.id().equals(nodeId))
                    .findFirst();

            if (node.isPresent()) {
                String json = "{\"id\":\"" + node.get().id() + "\",\"type\":\"" + node.get().type() + "\",\"label\":\"" + node.get().label() + "\"}";
                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        }
    }

    private class StaticWebHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            String resourcePath = "/web" + path;
            InputStream is = getClass().getResourceAsStream(resourcePath);

            if (is == null) {
                // Fallback to index.html for SPA routing
                resourcePath = "/web/index.html";
                is = getClass().getResourceAsStream(resourcePath);
            }

            if (is != null) {
                byte[] bytes = is.readAllBytes();
                String contentType = determineContentType(resourcePath);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        }

        private String determineContentType(String path) {
            if (path.endsWith(".html")) return "text/html; charset=utf-8";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".json")) return "application/json";
            return "application/octet-stream";
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}
