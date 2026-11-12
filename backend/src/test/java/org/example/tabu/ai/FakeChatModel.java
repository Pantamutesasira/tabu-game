package org.example.tabu.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.function.Function;

/**
 * Scripted {@link ChatModel} for unit tests. Every chat call, whatever overload was used, ends up in
 * {@link #doChat}; the user message text is passed to {@code responder}, and the system message (if
 * any) is remembered for assertions. A responder that throws simulates an unavailable model.
 */
final class FakeChatModel implements ChatModel {

    private final Function<String, String> responder;
    String lastSystemText;
    String lastUserText;

    FakeChatModel(Function<String, String> responder) {
        this.responder = responder;
    }

    @Override
    public ChatResponse doChat(ChatRequest request) {
        lastSystemText = null;
        for (ChatMessage message : request.messages()) {
            if (message instanceof SystemMessage system) {
                lastSystemText = system.text();
            } else if (message instanceof UserMessage user) {
                lastUserText = user.singleText();
            }
        }
        return ChatResponse.builder().aiMessage(AiMessage.from(responder.apply(lastUserText))).build();
    }
}
