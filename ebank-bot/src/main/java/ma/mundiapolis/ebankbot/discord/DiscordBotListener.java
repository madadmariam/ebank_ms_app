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
    private static final int MAX_MESSAGE_LENGTH = 1900;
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
        for (String part : split(answer)) {
            event.getChannel().sendMessage(part).queue(
                    ignored -> { },
                    error -> log.warn("Could not send eBank response to Discord", error));
        }
    }

    private static java.util.List<String> split(String text) {
        java.util.List<String> parts = new java.util.ArrayList<>();
        String remaining = text == null ? "" : text;
        while (remaining.length() > MAX_MESSAGE_LENGTH) {
            int boundary = remaining.lastIndexOf(' ', MAX_MESSAGE_LENGTH);
            if (boundary < MAX_MESSAGE_LENGTH / 2) boundary = MAX_MESSAGE_LENGTH;
            parts.add(remaining.substring(0, boundary));
            remaining = remaining.substring(boundary).stripLeading();
        }
        if (!remaining.isEmpty()) parts.add(remaining);
        return parts;
    }
}
