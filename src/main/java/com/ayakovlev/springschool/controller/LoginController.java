package com.ayakovlev.springschool.controller;

import com.ayakovlev.springschool.service.TelegramAuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final TelegramAuthService telegram;
    private final String baseUrl;

    public LoginController(TelegramAuthService telegram, @Value("${app.base-url}") String baseUrl) {
        this.telegram = telegram;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("telegramEnabled", telegram.enabled());
        model.addAttribute("botUsername", telegram.botUsername());
        model.addAttribute("telegramUrl", baseUrl + "/login/telegram");
        return "login";
    }
}