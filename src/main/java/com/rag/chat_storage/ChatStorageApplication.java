package com.rag.chat_storage;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;


@OpenAPIDefinition(
        info = @Info(
                title = " RAG CHAT Storage Service API",
                version = "1.0.0",
                description = "API for chat storage services."
        )
)

@SpringBootApplication
@EnableCaching
public class ChatStorageApplication {

	public static void main(String[] args) {
        SpringApplication.run(ChatStorageApplication.class, args);
	}

}
