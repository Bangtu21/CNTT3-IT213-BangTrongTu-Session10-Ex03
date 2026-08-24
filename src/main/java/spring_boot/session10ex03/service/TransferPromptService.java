package spring_boot.session10ex03.service;

import com.langfuse.client.LangfuseClient;
import com.langfuse.client.resources.prompts.requests.GetPromptRequest;
import com.langfuse.client.resources.prompts.types.Prompt;
import com.langfuse.client.resources.prompts.types.TextPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransferPromptService {

    private final LangfuseClient langfuseClient;
    private final ChatClient chatClient;

    public String processTransferRequest(
            String senderName,
            double currentBalance,
            String userInput
    ) {

        GetPromptRequest request = GetPromptRequest.builder()
                .label("production")
                .build();

        Prompt prompt = langfuseClient.prompts()
                .get("rikkeipay-transfer-extraction", request);

        TextPrompt textPrompt = prompt.getText()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Prompt không phải Text Prompt"
                        )
                );

        String renderedPrompt = textPrompt.getPrompt()
                .replace("{{sender_name}}", senderName)
                .replace(
                        "{{current_balance}}",
                        String.valueOf(currentBalance)
                )
                .replace("{{user_input}}", userInput);

        return chatClient
                .prompt()
                .user(renderedPrompt)
                .call()
                .content();
    }
}
