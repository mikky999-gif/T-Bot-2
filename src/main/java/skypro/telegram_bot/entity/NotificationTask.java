package skypro.telegram_bot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity(name = "notification_task")
@Table(name = "notification_task")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "task_text", nullable = false, length = 1024)
    private String taskText;

    @Column(name = "send_time", nullable = false)
    private LocalDateTime sendTime;

    @Column(name = "is_sent", nullable = false)
    private boolean sent = false;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    public NotificationTask(Long chatId, String taskText, LocalDateTime sendTime) {
        this.chatId = chatId;
        this.taskText = taskText;
        this.sendTime = sendTime;
    }
}