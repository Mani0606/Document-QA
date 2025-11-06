package com.manideepak.backend.Services;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.manideepak.backend.Models.Books;
import com.manideepak.backend.Models.Users;
import com.manideepak.backend.Repositories.BooksRepo;
import com.manideepak.backend.Repositories.CoversationRepo;
import com.manideepak.backend.Repositories.UserRepo;
import com.manideepak.backend.Models.Coversation;

@Service
public class BooksService {

    @Autowired
    private Tika toTika;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BooksRepo booksRepo;

    @Autowired
    private CoversationRepo coversationRepo;

    private final ChatClient chatClient;

    private final ChatMemory chatMemory;

    public BooksService(ChatClient chatModel, ChatMemory chatMemory) {
        this.chatClient = chatModel;
        this.chatMemory = chatMemory;
    }

    private Prompt givePrompt(String request) {
        PromptTemplate template = new PromptTemplate(
                """
                            Don't give excessive information. Give response in bullet Points. So, that I undersatnd more quckily.
                            {request}
                        """);

        Prompt prompt = template.create(Map.of("request", request));

        return prompt;
    }

    private int userID(String Email) {
        Users user = userRepo.findUserByEmail(Email);
        return user.getId();
    }

    public String save_file(MultipartFile file, String email)
            throws TikaException {
        try (InputStream inputStream = file.getInputStream()) {

            Books book = new Books(file.getOriginalFilename(), userID(email));
            booksRepo.saveAndFlush(book);

            String text = toTika.parseToString(inputStream);
            Map<String, Object> metadata = Map.of(
                    "BookID", book.getId(),
                    "UserID", book.getUser_id());

            TokenTextSplitter textSplitter = new TokenTextSplitter(512, 64, 100, 768, true);
            List<Document> documents = textSplitter.split(new Document(text));
            for (Document doc : documents) {
                doc.getMetadata().putAll(metadata);
            }

            vectorStore.add(documents);
            return "ok";
        } catch (IOException e) {
            return "no";
        }
    }

    public String Coversation(String request, String Email, int BookID, String CovID) {

        FilterExpressionBuilder feb = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op bookOp = feb.eq("BookID", BookID);
        FilterExpressionBuilder.Op userOp = feb.eq("UserID", userID(Email));
        FilterExpressionBuilder.Op filterExpr = feb.and(bookOp, userOp);

        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder().vectorStore(vectorStore)
                .similarityThreshold(0.78)
                .filterExpression(filterExpr.build()).build();

        Advisor advisores = RetrievalAugmentationAdvisor.builder().documentRetriever(documentRetriever).build();

        // ChatResponse response =
        // chatClient.prompt(givePrompt(request)).advisors(advisor).call().chatResponse();
        UserMessage userMessage = new UserMessage(request);
        // chatMemory.add(CovID, userMessage);
        ChatResponse response = chatClient.prompt(givePrompt(request))
                .advisors(advisor -> advisor.param(chatMemory.CONVERSATION_ID, CovID)).advisors(advisores).call()
                .chatResponse();
        AssistantMessage assistantMessage = new AssistantMessage(response.getResult().toString());
        // chatMemory.add(CovID,assistantMessage );
        return response.getResult().getOutput().getText();
    }

    public String NewCoversation(String Email) {
        try {
            int user_id = userID(Email);
            Coversation coversation = new Coversation(user_id);
            coversationRepo.save(coversation);
            return coversation.getCoversation_id();
        } catch (Exception e) {
            return "failed";
        }
    }

}
