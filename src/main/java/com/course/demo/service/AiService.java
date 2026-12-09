
package com.course.demo.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import com.course.demo.DTO.AiResponse;

import reactor.core.publisher.Flux;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final ChatClient recipeClient;
    public AiService(ChatClient.Builder builder,ChatMemory chatMemory) {
//    	ChatClient.Builder originalBuilder=builder.defaultSystem("Act as a java developer");
//        this.chatClient = originalBuilder.build();
//        
    	
//        
//        ChatClient.Builder recipeBuilder=builder.clone();
//        this.recipeClient=recipeBuilder.defaultSystem("You are a cook").build();
        
        
//    	   this.chatClient=builder.defaultSystem("Act as a java developre")
//    			   .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
    	
    	SafeGuardAdvisor safeGuard=SafeGuardAdvisor.builder().sensitiveWords(List.of("Password","credit card")).failureResponse("Sorry, I cann't help you with that")
    			.build();
    	this.chatClient=builder.defaultSystem("Act as a java developer").defaultAdvisors(safeGuard,
    			MessageChatMemoryAdvisor.builder(chatMemory).build(),new SimpleLoggerAdvisor()).build();
        
        
    	   this.recipeClient=builder.clone().defaultSystem("You are a cook").defaultAdvisors(new SimpleLoggerAdvisor()).build();
    }
    
    

    public Flux<AiResponse> ask(String language, String code,String conversionId) {
//    	PromptTemplate promptTemplate=new PromptTemplate("Write a sort {language} code snippet"+" that demonstrate {code}"+" Include comments explaining each step");
//    	
//    	Prompt prompt= promptTemplate.create(Map.of("language",language,
//    			"code",code));
		String expert= chatClient.prompt().user(u -> u.text("write a short {language} code snippet that demostrate {code}").
				param("language",language).param("code",code)).advisors(a->a.param(ChatMemory.CONVERSATION_ID, conversionId)).call().content();
		
		Flux<AiResponse> ans=recipeClient.prompt().user(u->u.text("If you understood then explain what is happening here"
				+expert)).stream().content().map(text-> new AiResponse(expert, text));
		return ans;
		
    
				//testing git stash	
       
    }
}
