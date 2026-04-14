package web;

import net.MyServer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.DefaultHandler;
import org.eclipse.jetty.server.handler.HandlerList;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.websocket.server.WebSocketHandler;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;

public class WebServer {
    private static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        try {
            MyServer.getMyServer().startListen();
            System.out.println("游戏服务器启动成功 (端口: 8888)");
        } catch (Exception e) {
            System.out.println("游戏服务器端口8888已被占用");
        }
        
        Server server = new Server(PORT);
        
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setResourceBase("web");
        
        WebSocketHandler wsHandler = new WebSocketHandler() {
            @Override
            public void configure(WebSocketServletFactory factory) {
                factory.getPolicy().setIdleTimeout(600000);
                factory.register(ChessWebSocket.class);
            }
        };
        
        context.insertHandler(wsHandler);
        
        HandlerList handlers = new HandlerList();
        handlers.addHandler(context);
        handlers.addHandler(new DefaultHandler());
        
        server.setHandler(handlers);
        
        server.start();
        System.out.println("========================================");
        System.out.println("  五子棋Web服务器启动成功!");
        System.out.println("  访问地址: http://localhost:" + PORT);
        System.out.println("========================================");
        
        server.join();
    }
}
