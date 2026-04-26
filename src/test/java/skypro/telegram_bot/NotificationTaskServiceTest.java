package skypro.telegram_bot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.listener.TelegramBotUpdatesListener;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.service.NotificationTaskService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationTaskServiceTest {

    @InjectMocks
    private NotificationTaskService service;

    @Mock
    private TelegramBotUpdatesListener listener;

    @Mock
    private NotificationTaskRepository repo;

    @Test
    void shouldParseValidReminder() throws Exception {

        String input = "01.06.2026 15:30 Купить молоко";
        Long chatId = 123L;

        service.parseAndSaveReminder(input, chatId);

        verify(repo).save(any(NotificationTask.class));
    }

    @Test
    void shouldThrowOnInvalidFormat() {
        assertThatThrownBy(() ->
                service.parseAndSaveReminder("Некорректный формат", 123L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Неверный формат даты или текста.");
    }

    @Test
    void shouldSendReminders() {

        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        NotificationTask task = new NotificationTask(
                123L, "Купить хлеб", now.minusMinutes(1));

        when(repo.findBySendTimeAndIsSentFalse(now)).thenReturn(Collections.singletonList(task));

        service.sendNotifications();

        verify(listener).sendMessage(eq(123L), eq("Купить хлеб"));
        verify(repo).saveAll(anyList());
    }
}