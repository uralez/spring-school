package com.ayakovlev.springschool.controller;

import com.ayakovlev.springschool.entity.AppUser;
import com.ayakovlev.springschool.repository.AppUserRepository;
import com.ayakovlev.springschool.service.TelegramAuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.UUID;

@Controller
public class AccountController {

    private final AppUserRepository users;
    private final TelegramAuthService telegram;
    private final String baseUrl;

    public AccountController(AppUserRepository users, TelegramAuthService telegram,
                             @Value("${app.base-url}") String baseUrl) {
        this.users = users;
        this.telegram = telegram;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/account")
    @Transactional(readOnly = true)
    public String account(Authentication authentication, HttpSession session, Model model) {
        AppUser user = users.findByUsername(authentication.getName()).orElseThrow();
        String state = UUID.randomUUID().toString();
        session.setAttribute("telegramLinkState", state);
        model.addAttribute("accountName", user.getFullName() != null ? user.getFullName() : user.getUsername());
        model.addAttribute("telegramLinked", user.getTelegramId() != null);
        model.addAttribute("telegramEnabled", telegram.enabled());
        model.addAttribute("botUsername", telegram.botUsername());
        model.addAttribute("telegramUrl", baseUrl + "/account/telegram/" + state);
        return "account";
    }

    @PostMapping("/account/telegram/unlink")
    @Transactional
    public String unlink(Authentication authentication) {
        AppUser user = users.findByUsername(authentication.getName()).orElseThrow();
        if (user.getPasswordHash() == null) {
            return "redirect:/account?cannotUnlink";
        }
        user.setTelegramId(null);
        return "redirect:/account";
    }
}