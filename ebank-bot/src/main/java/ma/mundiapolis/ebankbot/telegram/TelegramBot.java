package ma.mundiapolis.ebankbot.telegram;

import ma.mundiapolis.ebankbot.agents.EbankAiAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private static final int MAX_MESSAGE_LENGTH = 4000;
    private final String token;
    private final TelegramClient telegramClient;
    private final EbankAiAgent agent;

    public TelegramBot(@Value("${telegram.token}") String token, EbankAiAgent agent) {
        this.token = token;
        this.telegramClient = new OkHttpTelegramClient(token);
        this.agent = agent;
    }

    @Override
    public String getBotToken() { return token; }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() { return this; }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        String query = update.getMessage().getText().trim();
        String chatId = String.valueOf(update.getMessage().getChatId());
        if (query.isBlank()) return;
        if (query.length() > 2000) {
            send(chatId, "Votre message est trop long. Limitez-le à 2 000 caractères.");
            return;
        }

        String userId = update.getMessage().getFrom() == null
                ? chatId : String.valueOf(update.getMessage().getFrom().getId());
        String answer;
        try {
            answer = agent.chat(query, "telegram-" + chatId + "-" + userId);
        } catch (Exception exception) {
            log.warn("Telegram request could not be answered", exception);
            answer = "L'assistant eBank est momentanément indisponible.";
        }
        send(chatId, answer);
    }

    private void send(String chatId, String text) {
        for (String part : split(text)) {
            try {
                telegramClient.execute(SendMessage.builder().chatId(chatId).text(part).build());
            } catch (TelegramApiException exception) {
                log.warn("Could not send eBank response to Telegram", exception);
                return;
            }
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
