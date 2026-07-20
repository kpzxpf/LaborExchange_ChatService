-- Demo conversations between candidates and employers.

INSERT INTO conversations (id, user1_id, user2_id, created_at)
VALUES
    (100, 101, 121, NOW() - INTERVAL '8 days'),
    (101, 102, 121, NOW() - INTERVAL '7 days'),
    (102, 103, 122, NOW() - INTERVAL '6 days'),
    (103, 104, 123, NOW() - INTERVAL '5 days'),
    (104, 105, 121, NOW() - INTERVAL '4 days'),
    (105, 102, 125, NOW() - INTERVAL '2 days')
ON CONFLICT (user1_id, user2_id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, content, created_at, is_read)
VALUES
    (100, 100, 101, 'Здравствуйте! Я откликнулся на Senior Java/Kafka Backend Developer и готов обсудить опыт с Kafka и Redis.', NOW() - INTERVAL '8 days', TRUE),
    (101, 100, 121, 'Александр, спасибо за отклик. Можем завтра провести техническое интервью?', NOW() - INTERVAL '7 days 22 hours', TRUE),
    (102, 100, 101, 'Да, завтра после 15:00 удобно. Пришлю ссылки на проекты заранее.', NOW() - INTERVAL '7 days 20 hours', FALSE),
    (103, 101, 121, 'Мария, добрый день! Ваш профиль по Next.js нам подходит, предлагаем финальное интервью.', NOW() - INTERVAL '2 days', FALSE),
    (104, 101, 102, 'Добрый день! Спасибо, готова встретиться сегодня или завтра.', NOW() - INTERVAL '1 day 23 hours', TRUE),
    (105, 102, 103, 'Здравствуйте! По вакансии Data Engineer могу подробнее рассказать про Airflow и ClickHouse.', NOW() - INTERVAL '6 days', TRUE),
    (106, 102, 122, 'Иван, отлично. Пришлем тестовый датасет и описание задачи.', NOW() - INTERVAL '5 days 20 hours', FALSE),
    (107, 103, 104, 'Добрый день! Я приложила резюме QA Automation Engineer и примеры e2e-тестов.', NOW() - INTERVAL '5 days', TRUE),
    (108, 103, 123, 'Ольга, спасибо. Особенно интересен опыт со стабильностью Playwright-тестов.', NOW() - INTERVAL '4 days 22 hours', FALSE),
    (109, 104, 105, 'Здравствуйте! Готов обсудить SRE-задачи и текущие SLO вашей платформы.', NOW() - INTERVAL '4 days', TRUE),
    (110, 104, 121, 'Никита, давайте созвонимся в пятницу. Расскажем про кластеры и incident process.', NOW() - INTERVAL '3 days 18 hours', FALSE),
    (111, 105, 125, 'Мария, поздравляем: по HR Tech Project Manager решение положительное.', NOW() - INTERVAL '12 hours', FALSE)
ON CONFLICT (id) DO UPDATE SET
    conversation_id = EXCLUDED.conversation_id,
    sender_id = EXCLUDED.sender_id,
    content = EXCLUDED.content,
    created_at = EXCLUDED.created_at,
    is_read = EXCLUDED.is_read;

SELECT setval(pg_get_serial_sequence('conversations', 'id'), COALESCE((SELECT MAX(id) FROM conversations), 1), TRUE);
SELECT setval(pg_get_serial_sequence('messages', 'id'), COALESCE((SELECT MAX(id) FROM messages), 1), TRUE);
