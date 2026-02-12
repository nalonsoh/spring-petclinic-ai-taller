package org.springframework.samples.petclinic.rest.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AIRestController {
	
	private ChatClient chatClient;
	private ChatMemory chatMemory;
	
	public AIRestController(ChatClient chatClient, ChatMemory chatMemory) {
		super();
		this.chatClient = chatClient;
		this.chatMemory = chatMemory;
	}

	@GetMapping("/chat")
	public Map<String, String> chatCompletion(@RequestParam String message) {
		
		ChatClientRequestSpec chatClientRequestSpec = this.chatClient.prompt()
				.user(message);
		
		return Map.of(
				"completion", chatClientRequestSpec.call().content());
	}
	
	@PostMapping("/chat")
	public Map<String, String> chatCompletion(@RequestBody AIRequest request) {
		
		// Determinamos si se debe usar memoria basado en el campo useChatMemory
        boolean activarMemoria = "true".equalsIgnoreCase(request.useChatMemory());
        String conversationId = (request.cid() != null) ? request.cid() : "default";

        ChatClientRequestSpec spec = chatClient.prompt().user(request.message());

        if (activarMemoria) {
            // El MessageChatMemoryAdvisor maneja el historial usando el cid
            spec.advisors(MessageChatMemoryAdvisor.builder(chatMemory).conversationId(conversationId).build());
        }

        String respuestaIA = spec.call().content();

        return Map.of("completion", respuestaIA != null ? respuestaIA : "");
	}

}

record AIRequest (String message, String useChatMemory, String cid) {}
