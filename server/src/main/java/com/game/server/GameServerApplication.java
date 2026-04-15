package com.game.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GameServerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GameServerApplication.class, args);
        System.out.println("========================================");
        System.out.println("  五子棋服务端启动成功!");
        System.out.println("  WebSocket端口: 8080");
        System.out.println("========================================");
    }
}
