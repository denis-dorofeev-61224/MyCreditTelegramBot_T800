package com.bank.bot.telegram_bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@SpringBootApplication
public class TelegramBotApplication {

	@Value("${telegram.bot.token}")
	private String botToken;

	@Value("${telegram.bot.proxy.host:}")
	private String proxyHost;

	@Value("${telegram.bot.proxy.port:0}")
	private int proxyPort;

	public static void main(String[] args) {
		SpringApplication.run(TelegramBotApplication.class, args);
	}

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Bean
	public Bot bot() {
		DefaultBotOptions botOptions = new DefaultBotOptions();

		if (proxyHost != null && !proxyHost.isEmpty() && proxyPort > 0) {
			botOptions.setProxyHost(proxyHost);
			botOptions.setProxyPort(proxyPort);
			botOptions.setProxyType(DefaultBotOptions.ProxyType.SOCKS5);
			System.out.println("✅ Прокси настроен: " + proxyHost + ":" + proxyPort);
		}

		Bot bot = new Bot(botOptions);
		bot.setBotToken(botToken);  // ← Устанавливаем токен!

		// Регистрация бота
		try {
			TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
			botsApi.registerBot(bot);
			System.out.println("✅ Бот успешно зарегистрирован!");
		} catch (TelegramApiException e) {
			System.out.println("❌ Ошибка регистрации: " + e.getMessage());
		}

		return bot;
	}
}