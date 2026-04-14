package web;

import net.MyServer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.DefaultHandler;
import org.eclipse.jetty.server.handler.HandlerList;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;

import java.io.File;

public class WebServer {
    private static final int PORT = 9999;

    public static void main(String[] args) throws Exception {
        try {
            MyServer.getMyServer().startListen();
            System.out.println("游戏服务器启动成功 (端口: 8888)");
        } catch (Exception e) {
            System.out.println("游戏服务器端口8888已被占用");
        }
        
        Server server = new Server(PORT);
        
        String webDir = findWebDir();
        System.out.println("Web目录: " + webDir);
        
        ResourceHandler resourceHandler = new ResourceHandler();
        resourceHandler.setDirectoriesListed(true);
        resourceHandler.setWelcomeFiles(new String[]{"index.html"});
        resourceHandler.setResourceBase(webDir);
        resourceHandler.setDirAllowed(true);
        
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setResourceBase(webDir);
        
        ServletHolder wsHolder = new ServletHolder(new WebSocketServlet() {
            @Override
            public void configure(WebSocketServletFactory factory) {
                factory.getPolicy().setIdleTimeout(600000);
                factory.register(ChessWebSocket.class);
            }
        });
        context.addServlet(wsHolder, "/ws");
        
        HandlerList handlers = new HandlerList();
        handlers.addHandler(resourceHandler);
        handlers.addHandler(context);
        handlers.addHandler(new DefaultHandler());
        
        server.setHandler(handlers);
        
        server.start();
        System.out.println("========================================");
        System.out.println("  五子棋Web服务器启动成功!");
        System.out.println("  访问地址: http://localhost:" + PORT);
        System.out.println("  WebSocket: ws://localhost:" + PORT + "/ws");
        System.out.println("========================================");
        
        server.join();
    }
    
    private static String findWebDir() {
        String[] paths = {
            "web",
            "./web",
            "target/classes/web",
            "./target/classes/web"
        };
        
        for (String path : paths) {
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                File index = new File(dir, "index.html");
                if (index.exists()) {
                    return path;
                }
            }
        }
        
        String userDir = System.getProperty("user.dir");
        File webDir = new File(userDir, "web");
        if (webDir.exists()) {
            return webDir.getAbsolutePath();
        }
        
        return "web";
    }
}
