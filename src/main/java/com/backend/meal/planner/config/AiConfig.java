package com.backend.meal.planner.config;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {


    @Bean
    @Qualifier("openAIChatClient")
    public ChatClient openAIChatClient(
            ChatModel openAiChatModel) {

        return ChatClient.builder(openAiChatModel)
                .build();
    }

    /*
      @Bean
    @Qualifier("ollamaChatClient")
    public ChatClient ollamaChatClient(
            ChatModel ollamaChatModel) {

        return ChatClient.builder(ollamaChatModel)
                .build();
    }

    @Bean
    public OpenAPI mealPlannerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Meal Planner API")
                        .description("REST API for the Meal Planner application")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Meal Planner Backend Team")));
    }
    */

}
