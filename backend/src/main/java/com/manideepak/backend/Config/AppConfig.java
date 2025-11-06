package com.manideepak.backend.Config;

import java.util.List;

import org.apache.tika.Tika;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.mongodb.atlas.MongoDBAtlasVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.mongodb.client.MongoClients;

@Component
public class AppConfig {

    @Autowired
    JdbcChatMemoryRepository chatMemoryRespository;

    @Autowired
    ChatMemory chatMemory = MessageWindowChatMemory.builder().chatMemoryRepository(chatMemoryRespository)
            .maxMessages(100).build();

    @Bean
    public MongoTemplate mongoTemplate() {
        return new MongoTemplate(MongoClients.create(
                "mongodb+srv://raghavendramani89_db_user:raghavendramani89_db_user@cluster0.0kqepg9.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0"),
                "Vector_DataBase_Practice");
    }

    @Bean
    public Tika tika() {
        return new Tika();
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel, MongoTemplate mongoTemplate) {
        return MongoDBAtlasVectorStore.builder(mongoTemplate, embeddingModel).collectionName("Vector_Embeddings")
                .vectorIndexName("custom_vector_index")
                .pathName("embedding")
                .numCandidates(200)
                .metadataFieldsToFilter(List.of("BookID", "UserID"))
                .initializeSchema(true)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatBuilder) {
        return chatBuilder.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
    }
}
