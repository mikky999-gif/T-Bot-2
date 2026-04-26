package skypro.telegram_bot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import skypro.telegram_bot.service.NotificationTaskService;


import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);
    private final TelegramBot telegramBot;
    private final NotificationTaskService notificationTaskService;

    @Autowired
    public TelegramBotUpdatesListener(TelegramBot telegramBot, NotificationTaskService notificationTaskService) {
        this.telegramBot = telegramBot;
        this.notificationTaskService = notificationTaskService;

        this.telegramBot.setUpdatesListener(this);
        logger.info("Бот начал слушать обновления.");
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            if (update.message() != null && update.message().text() != null) {
                String text = update.message().text().trim();
                Long chatId = update.message().chat().id();

                if ("/start".equalsIgnoreCase(text)) {
                    notificationTaskService.sendMessage(chatId, "Привет! Я бот-напоминалка.");
                } else {
                    notificationTaskService.handleIncomingMessage(text, chatId);
                }
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}