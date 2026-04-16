package com.bank.bot.telegram_bot;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Основной класс Telegram-бота.
 * Наследуется от TelegramLongPollingBot — обеспечивает получение обновлений
 * (сообщений) от Telegram в реальном времени.
 */
public class Bot extends TelegramLongPollingBot {

    /**
     * Токен бота, полученный от @BotFather.
     * Значение подставляется из application.properties (telegram.bot.token).
     */
    @Value("${telegram.bot.token}")
    private String botToken;

    /**
     * RestTemplate для отправки HTTP-запросов к серверу рекомендаций.
     * Автоматически создаётся через @Bean в главном классе приложения.
     */
    @Autowired
    private RestTemplate restTemplate;

    /**
     * URL эндпоинта сервера, который возвращает текст рекомендаций.
     * Сервер должен быть запущен на порту 8080.
     */
    private final String SERVER_URL = "http://localhost:8080/recommendation/recommend";

    /**
     * Конструктор по умолчанию (без прокси)
     */
    public Bot() {
        super();
    }

    /**
     * Конструктор с настройками прокси
     *
     * @param options настройки прокси для подключения к Telegram API
     */
    public Bot(DefaultBotOptions options) {
        super(options);
    }

    /**
     * Этот метод вызывается каждый раз, когда бот получает новое сообщение.
     *
     * @param update объект, содержащий всю информацию о полученном обновлении
     *               (текст сообщения, чат, отправитель и т.д.)
     */
    @Override
    public void onUpdateReceived(Update update) {
        // Проверяем, что в обновлении есть сообщение и оно содержит текст
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();   // текст сообщения
            long chatId = update.getMessage().getChatId(); // ID чата, чтобы ответить туда же

            // Обработка команды /recommend
            if (text.startsWith("/recommend")) {
                // Извлекаем имя пользователя (всё, что идёт после "/recommend")
                String name = text.replace("/recommend", "").trim();

                // Если имя не введено — просим пользователя ввести его правильно
                if (name.isEmpty()) {
                    sendMessage(chatId, "Используйте: /recommend Имя");
                    return;
                }

                try {
                    // Отправляем GET-запрос к серверу рекомендаций
                    // Например: http://localhost:8080/recommendation/recommend?name=Иван
                    String response = restTemplate.getForObject(SERVER_URL + "?name=" + name, String.class);

                    // Отправляем полученный от сервера ответ обратно пользователю
                    sendMessage(chatId, response);
                } catch (Exception e) {
                    // Если сервер недоступен или произошла ошибка — сообщаем пользователю
                    sendMessage(chatId, "Ошибка: сервер рекомендаций не отвечает");
                }
            } else {
                // Если прислали не /recommend — выводим приветствие и справку
                sendMessage(chatId, "Привет! Я бот для кредитных рекомендаций.\nИспользуй команду:\n/recommend Имя");
            }
        }
    }

    /**
     * Вспомогательный метод для отправки текстового сообщения в чат.
     *
     * @param chatId идентификатор чата (куда отправлять)
     * @param text   текст сообщения
     */
    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        try {
            // Отправляем сообщение через Telegram API
            execute(message);
        } catch (TelegramApiException e) {
            // Если не удалось отправить — печатаем стек ошибки в консоль
            e.printStackTrace();
        }
    }

    /**
     * Возвращает username бота (то, что заканчивается на _bot).
     * Используется Telegram для идентификации бота.
     *
     * @return username бота (строка)
     */
    @Override
    public String getBotUsername() {
        // Замени на свой username, если нужно
        return "MyCreditBotT800_bot";
    }

    /**
     * Возвращает токен бота.
     * Telegram использует его для проверки прав при отправке сообщений.
     *
     * @return токен бота (строка)
     */
    @Override
    public String getBotToken() {
        return botToken;
    }

    /**
     * Устанавливает токен бота (используется при создании бота через Spring Bean)
     *
     * @param token токен бота
     */
    public void setBotToken(String token) {
        this.botToken = token;
    }
}