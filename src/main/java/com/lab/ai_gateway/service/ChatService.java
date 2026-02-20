package com.lab.ai_gateway.service;
import com.lab.ai_gateway.client.OllamaClient;
import com.lab.ai_gateway.model.ChatRequest;
import com.lab.ai_gateway.model.ChatResponse;
import com.lab.ai_gateway.model.OllamaRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ChatService {
    private final OllamaClient ollamaClient;

    @Value("${ai.engine.model}")
    private String defaultModel;

    public ChatService(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Process a chat request and return the AI response.
     *
     * @param request the validated request from the controller
     * @return a Mono carrying the ChatResponse
     */
    public Mono<ChatResponse> chat(ChatRequest request) {
        long start = System.currentTimeMillis();
        // Decide which model to use.
        // If request.model() is not null/blank, use it; otherwise use defaultModel.
        String model = (request.getModel() != null && !request.getModel().isBlank())
                ? request.getModel()
                : defaultModel;
        
        // Build an OllamaRequest using the chosen model and the prompt.
        OllamaRequest ollamaRequest = new OllamaRequest(model, request.getPrompt(), false);
        
        // Call ollamaClient.generate(ollamaRequest)
        // and map the String result to a ChatResponse using ChatResponse.of()
        // Calculate durationMs = System.currentTimeMillis() - start
        return ollamaClient.generate(ollamaRequest)
                .map(response -> ChatResponse.of(response, model, System.currentTimeMillis() - start));
    }
}
