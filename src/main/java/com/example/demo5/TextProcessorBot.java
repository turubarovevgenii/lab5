package com.example.demo5;

import com.example.demo5.proceror.TextProcessor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import com.example.demo5.config.BotConfig;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;
    private final TextProcessor textProcessor = new TextProcessor();

    public TextProcessorBot(String botToken) {
        OkHttpClient okHttpClient = createOkHttpClientWithSocks5Proxy();
        this.telegramClient = new OkHttpTelegramClient(okHttpClient, botToken);
    }

    private OkHttpClient createOkHttpClientWithSocks5Proxy() {
        try {
            Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("152.53.144.223", 1080));

            X509TrustManager trustAllCerts = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(null, new TrustManager[]{trustAllCerts}, new SecureRandom());

            return new OkHttpClient.Builder()
                    .proxy(proxy)
                    .sslSocketFactory(sslContext.getSocketFactory(), trustAllCerts)
                    .hostnameVerifier((hostname, session) -> true)
                    .protocols(Arrays.asList(Protocol.HTTP_1_1, Protocol.HTTP_2))
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();

        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            System.err.println("Ошибка при настройке SSL: " + e.getMessage());
            e.printStackTrace();
            Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("206.123.156.202", 7040));
            return new OkHttpClient.Builder()
                    .proxy(proxy)
                    .protocols(Arrays.asList(Protocol.HTTP_1_1, Protocol.HTTP_2))
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .build();
        }
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            String answerText;

            if (userMessageText.equals("/start")) {
                answerText = "Генератор аббревиатур.\nОтправь текст.";
            } else if (userMessageText.equals("/help")) {
                answerText = "/start - Генерация аббревиатур.\n /date - Текущая дата.\n Пример: Объектно Ориентированное Программирование → ООП\n ";
            } else if (userMessageText.equals("/date")) {
                answerText = textProcessor.getDate();
            } else {
                answerText = textProcessor.process(userMessageText);
            }

            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text(answerText)
                    .build();

            try {
                telegramClient.execute(message);
                System.out.println("✅ Отправлено сообщение в чат " + chatId);
            } catch (TelegramApiException e) {
                System.err.println("❌ Ошибка при отправке сообщения: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}