package com.techinsight;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * TechInsight AI Platform - Main Application
 *
 * @author TechInsight Team
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.techinsight.repository")
public class TechInsightApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechInsightApplication.class, args);
        System.out.println("""

                ╔══════════════════════════════════════════════════════════════╗
                ║                    TechInsight AI Platform                   ║
                ║                                                              ║
                ║  🚀 Backend service started successfully!                    ║
                ║                                                              ║
                ║  📡 API Documentation: http://localhost:8080/doc.html        ║
                ║  ❤️  Health Check: http://localhost:8080/actuator/health     ║
                ╚══════════════════════════════════════════════════════════════╝
                """);
    }
}
