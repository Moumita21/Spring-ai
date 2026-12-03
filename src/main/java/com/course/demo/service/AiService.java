
package com.course.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Service;

import com.course.demo.DTO.AiResponse;

import reactor.core.publisher.Flux;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final ChatClient recipeClient;
    public AiService(ChatClient.Builder builder) {
//    	ChatClient.Builder originalBuilder=builder.defaultSystem("Act as a java developre");
//        this.chatClient = originalBuilder.build();
//        
//        
//        ChatClient.Builder recipeBuilder=builder.clone();
//        this.recipeClient=recipeBuilder.defaultSystem("You are a cook").build();
        
        
    	   this.chatClient=builder.defaultSystem("Act as a java developre").build();
        
        
    	   this.recipeClient=builder.clone().defaultSystem("You are a cook").defaultAdvisors(new SimpleLoggerAdvisor()).build();
    }
    
    

    public Flux<AiResponse> ask(String language, String code) {
//    	PromptTemplate promptTemplate=new PromptTemplate("Write a sort {language} code snippet"+" that demonstrate {code}"+" Include comments explaining each step");
//    	
//    	Prompt prompt= promptTemplate.create(Map.of("language",language,
//    			"code",code));
		String expert= chatClient.prompt().user(u -> u.text("write a short {language} code snippet that demostrate {code}").
				param("language",language).param("code",code)).call().content();
		
		Flux<AiResponse> ans=recipeClient.prompt().user(u->u.text("If you understood then explain what is happening here"
				+expert)).stream().content().map(text-> new AiResponse(expert, text));
		return ans;
		
    
					
       
    }
}
