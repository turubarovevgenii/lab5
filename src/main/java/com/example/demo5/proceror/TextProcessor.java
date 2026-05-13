package com.example.demo5.proceror;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TextProcessor {

    public String process(String input){
        if (input == null || input.isEmpty()) {
            return "";
        }

        String[] words = input.split(" ");
        StringBuilder abbreviation = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                abbreviation.append(word.charAt(0));
            }
        }

        return abbreviation.toString().toUpperCase();
    }

    public String getDate(){
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return "🕐 *Текущее время:* " + now.format(formatter);
    }
}
