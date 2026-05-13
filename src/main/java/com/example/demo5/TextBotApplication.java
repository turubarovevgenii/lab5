package com.example.demo5;

import com.example.demo5.TextProcessorBot;
import com.example.demo5.config.BotConfig;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Scanner;

import static com.example.demo5.config.BotConfig.BOT_TOKEN;
public class TextBotApplication {

    public static void main(String[] args) {

        // Настройка SOCKS5 прокси
        System.setProperty("socksProxyHost", "152.53.144.223");
        System.setProperty("socksProxyPort", "1080");


        System.setProperty("jdk.tls.client.protocols", "TLSv1.2");
        System.setProperty("https.protocols", "TLSv1.2");

        System.out.println("🌐 Используется SOCKS5 прокси: 152.53.144.223:1080");

        try {
            TextProcessorBot bot = new TextProcessorBot(BotConfig.BOT_TOKEN);

            TelegramBotsLongPollingApplication app =
                    new TelegramBotsLongPollingApplication();

            app.registerBot(BotConfig.BOT_TOKEN, bot);

            System.out.println("✅ Бот запущен!");
            System.out.println("@" + BotConfig.BOT_USERNAME);

            Thread.currentThread().join();

        } catch (TelegramApiException e) {
            System.err.println("Ошибка Telegram API: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("Бот остановлен");
        }
    }
}