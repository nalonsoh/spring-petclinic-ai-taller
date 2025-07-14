package org.springframework.samples.petclinic.rest.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.client.DefaultChatClient.DefaultChatClientRequestSpec;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.samples.petclinic.config.AITools;
import org.springframework.stereotype.Component;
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
	private AiConfigProperties properties;
	private AITools tools;
	private VectorStore vectorStore;
	
	public AIRestController(
			ChatClient chatClient,
			ChatMemory chatMemory,
			AiConfigProperties properties,
			AITools tools,
			VectorStore vectorStore) {
		super();
		this.chatClient = chatClient;
		this.chatMemory = chatMemory;
		this.properties = properties;
		this.tools = tools;
		this.vectorStore = vectorStore;
	}

	@GetMapping("/chat")
	public Map<String, String> chatCompletion(@RequestParam String message) {
		
		ChatClientRequestSpec chatClientRequestSpec = this.chatClient.prompt()
				.user(message);
		
		return Map.of(
				"completion", chatClientRequestSpec.call().content());
	}
	
	@PostMapping("/chat")
	public Map<String, String> chatCompletion(@RequestBody AIRequest aiRequest) {
		
		DefaultChatClientRequestSpec chatClientRequestSpec = (DefaultChatClientRequestSpec) this.chatClient.prompt()
//				.advisors(new SimpleLoggerAdvisor())
				.user(aiRequest.message());
		
		if (Boolean.parseBoolean(aiRequest.useChatMemory())) {
			chatClientRequestSpec = (DefaultChatClientRequestSpec) chatClientRequestSpec.advisors(MessageChatMemoryAdvisor.builder(chatMemory).build());
			chatClientRequestSpec = (DefaultChatClientRequestSpec) chatClientRequestSpec.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, aiRequest.cid()));
		}
		
		if ("app-control".equalsIgnoreCase(aiRequest.mode())) {
			
			// Añadimos las Tools
			chatClientRequestSpec.tools(this.tools);
			
			// Configuramos el prompt del systema
			String systemMessage = this.properties.getSystemMessages().get("app-control");
			chatClientRequestSpec.system(systemMessage);
		}
		
		
		if ("api-info".equalsIgnoreCase(aiRequest.mode())) {
			
			// Añadimos la base de datos del API
			QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(this.vectorStore).build();
			chatClientRequestSpec.advisors(questionAnswerAdvisor);
			chatClientRequestSpec.system("En tu contexto tienes dos tipos de informacion: un manual de usuario y un API rest. Por defecto si no te especifican nada asume que te preguntan por el manual de usuario.");
		}
		
		return Map.of(
				"completion", chatClientRequestSpec.call().content());
	}

}

record AIRequest (String message, String useChatMemory, String cid, String mode) {}

@Component
@ConfigurationProperties("ai")
class AiConfigProperties {

	private Map<String, String> systemMessages;

	public Map<String, String> getSystemMessages() {
		return systemMessages;
	}

	public void setSystemMessages(Map<String, String> systemMessages) {
		this.systemMessages = systemMessages;
	}
	
}