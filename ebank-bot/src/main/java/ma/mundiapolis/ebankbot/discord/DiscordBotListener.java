package ma.mundiapolis.ebankbot.discord;

import ma.mundiapolis.ebankbot.agents.EbankAiAgent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DiscordBotListener extends ListenerAdapter {
    private static final Logger log = LoggerFactory.getLogger(DiscordBotListener.class);
    private final EbankAiAgent agent;

    public DiscordBotListener(EbankAiAgent agent) { this.agent = agent; }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        if (event.isFromGuild() && !event.getMessage().getMentions().isMentioned(event.getJDA().getSelfUser())) return;

        String botMention = "<@!?" + event.getJDA().getSelfUser().getId() + ">";
        String query = event.getMessage().getContentRaw().replaceAll(botMention, "").trim();
        if (query.isBlank()) return;

        String sessionId = "discord-" + event.getChannel().getId() + "-" + event.getAuthor().getId();
        String answer;
        try {
            answer = agent.chat(query, sessionId);
        } catch (Exception exception) {
            log.warn("Discord request could not be answered", exception);
            answer = "L'assistant eBank est momentanément indisponible.";
        }
        event.getChannel().sendMessage(answer).queue(
                ignored -> { },
                error -> log.warn("Could not send eBank response to Discord", error));
    }
}
