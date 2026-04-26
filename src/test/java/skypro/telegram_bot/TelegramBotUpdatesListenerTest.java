package skypro.telegram_bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import pro.sky.telegrambot.listener.TelegramBotUpdatesListener;
import pro.sky.telegrambot.service.NotificationTaskService;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelegramBotUpdatesListenerTest {

    @InjectMocks
    private TelegramBotUpdatesListener listener;

    @Mock
    private TelegramBot bot;

    @Mock
    private NotificationTaskService service;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(listener, "telegramBot", bot);
    }

    @Test
    void shouldHandleStartCommand() {

        Update update = mock(Update.class);
        Message msg = mock(Message.class);
        when(msg.text()).thenReturn("/start");
        when(update.message()).thenReturn(msg);

        listener.process(Collections.singletonList(update));

        verify(bot).execute(any(SendMessage.class));
    }

    @Test
    void shouldHandleReminder() {

        Update update = mock(Update.class);
        Message msg = mock(Message.class);
        when(msg.text()).thenReturn("01.06.2026 15:30 Задача");
        when(update.message()).thenReturn(msg);

        listener.process(Collections.singletonList(update));

        verify(service).parseAndSaveReminder(anyString(), anyLong()); // Должно сохранить задачу
    }
}