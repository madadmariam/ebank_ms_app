package ma.mundiapolis.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class EbankAiAgent {
    private final ChatClient chatClient;

    public EbankAiAgent(ChatClient.Builder builder, ToolCallbackProvider mcpTools, SessionService sessionService) {
        this.chatClient = builder
                .defaultSystem("Tu es l'assistant de consultation de eBank. Réponds en français. " +
                        "Utilise uniquement les outils MCP disponibles pour répondre aux questions sur les clients et leurs comptes. " +
                        "Tu peux lire les données, mais tu ne peux ni créer, ni modifier, ni supprimer de données, ni effectuer de paiement. " +
                        "Ne demande jamais de mot de passe, code secret ou numéro de carte. " +
                        "Pour toute question sans rapport avec eBank ou impossible à résoudre avec les outils, réponds exactement : JE NE SAIS PAS.")
                .defaultTools(mcpTools.getToolCallbacks())
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    public String chat(String query, String sessionId) {
        String answer = chatClient.prompt()
                .user(query)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
        return answer == null ? "Je n'ai pas pu préparer une réponse." : answer;
    }
}
