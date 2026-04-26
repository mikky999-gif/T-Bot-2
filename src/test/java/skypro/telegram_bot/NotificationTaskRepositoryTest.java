package skypro.telegram_bot;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;
import pro.sky.telegrambot.config.PostgresTestConfig;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ContextConfiguration(classes = PostgresTestConfig.class)
class NotificationTaskRepositoryTest {

    @Autowired
    private NotificationTaskRepository repo;

    @Autowired
    private TestEntityManager em;

    @BeforeEach
    void setup() {

        em.clear();
    }

    @AfterEach
    void cleanup() {

        em.clear();
    }

    @Test
    void shouldSaveTask() {

        NotificationTask task = new NotificationTask(
                123L, "Купить кофе", LocalDateTime.now());

        repo.save(task);

        assertThat(repo.findById(task.getId())).isPresent();
    }

    @Test
    void shouldFindTasksForSending() {

        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        NotificationTask task1 = new NotificationTask(123L, "Задача 1", now);
        NotificationTask task2 = new NotificationTask(456L, "Задача 2", now.plusMinutes(1));

        em.persist(task1);
        em.persist(task2);

        List<NotificationTask> found = repo.findBySendTimeAndIsSentFalse(now);

        assertThat(found).containsExactlyInAnyOrder(task1);
    }
}