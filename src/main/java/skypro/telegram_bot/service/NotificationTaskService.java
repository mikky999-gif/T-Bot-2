package skypro.telegram_bot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skypro.telegram_bot.entity.NotificationTask;
import skypro.telegram_bot.listener.TelegramBotUpdatesListener;
import skypro.telegram_bot.repository.NotificationTaskRepository;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {

    private final TelegramBot telegramBot;
    private final NotificationTaskRepository repository;
    private final TelegramBotUpdatesListener telegramBotUpdatesListener;
    private static final Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final Pattern REMINDER_PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})\\s+(.*)");

    @Autowired
    public NotificationTaskService(NotificationTaskRepository repository,
                                   TelegramBotUpdatesListener telegramBotUpdatesListener,
                                   TelegramBot telegramBot) {
        this.repository = repository;
        this.telegramBotUpdatesListener = telegramBotUpdatesListener;
        this.telegramBot = telegramBot;
    }

    public void parseAndSaveReminder(String incomingMessage, Long chatId) throws Exception {
        Matcher matcher = REMINDER_PATTERN.matcher(incomingMessage.trim());

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Неверный формат даты или текста.");
        }

        String dateStr = matcher.group(1);
        String reminderText = matcher.group(2);

        LocalDateTime sendTime = LocalDateTime.parse(dateStr, DATE_TIME_FORMATTER);

        NotificationTask task = new NotificationTask(chatId, reminderText, sendTime);
        repository.save(task);

        logger.info("Создана новая задача на напоминание для чата {}: {}", chatId, task);
    }

    public void handleIncomingMessage(String text, Long chatId) {
        try {
            parseAndSaveReminder(text, chatId);
            sendMessage(chatId, "Напоминание успешно создано!");
        } catch (Exception e) {
            logger.error("Ошибка от пользователя {}: {}", chatId, e.getMessage());
            sendMessage(chatId, "Ошибка! Неверный формат.\nПример: 01.06.2026 15:30 Текст напоминания");
        }
    }

    public void sendMessage(long chatId, String text) {
        SendMessage request = new SendMessage(chatId, text);
        SendResponse response = this.telegramBot.execute(request);

        if (!response.isOk()) {
            logger.error("Ошибка отправки в чат {}. Код: {}", chatId, response.errorCode());
        }
    }

    @Transactional
    @Scheduled(cron = "0 */1 * * * *")
    public void sendNotifications() {
        LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<NotificationTask> tasksToSend = repository.findBySendTimeAndIsSentFalse(currentMinute);

        if (!tasksToSend.isEmpty()) {
            logger.info("Найдено {} задач для отправки на время {}", tasksToSend.size(), currentMinute);

            for (NotificationTask task : tasksToSend) {
                try {
                    this.sendMessage(task.getChatId(), task.getTaskText());
                    task.setSent(true);
                    task.setSentAt(LocalDateTime.now());
                } catch (Exception e) {
                    logger.error("Не удалось отправить напоминание в чат {}: {}", task.getChatId(), e.getMessage());
                }
            }
            repository.saveAll(tasksToSend);
        }
    }
}