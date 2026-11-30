package com.ayakovlev.springschool.controller;

import com.ayakovlev.springschool.entity.AppUser;
import com.ayakovlev.springschool.repository.AppUserRepository;
import com.ayakovlev.springschool.service.TelegramAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class TelegramLoginController {

    private final TelegramAuthService telegramAuthService;
    private final AppUserRepository appUserRepository;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @GetMapping("/login/telegram")
    @Transactional(readOnly = true)
    public String login(@RequestParam Map<String, String> params,
                        HttpServletRequest request, HttpServletResponse response) {
        Long telegramId = telegramAuthService.verify(params);
        if (telegramId == null) {
            return "redirect:/login?telegramError";
        }
        Optional<AppUser> found = appUserRepository.findByTelegramId(telegramId);
        if (found.isEmpty()) {
            return "redirect:/login?telegramUnknown";
        }
        AppUser user = found.get();
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
        UserDetails details = new User(user.getUsername(), "", authorities);
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(details, null, authorities);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        request.getSession(true);
        securityContextRepository.saveContext(context, request, response);
        return "redirect:/";
    }

    @GetMapping("/account/telegram/{state}")
    @Transactional
    public String link(@PathVariable String state, @RequestParam Map<String, String> params,
                       Authentication authentication, HttpServletRequest request) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        Object expected = session == null ? null : session.getAttribute("telegramLinkState");
        if (authentication == null || expected == null || !expected.equals(state)) {
            return "redirect:/account?telegramError";
        }
        session.removeAttribute("telegramLinkState");
        Long telegramId = telegramAuthService.verify(params);
        if (telegramId == null) {
            return "redirect:/account?telegramError";
        }
        if (appUserRepository.findByTelegramId(telegramId).isPresent()) {
            return "redirect:/account?telegramTaken";
        }
        AppUser user = appUserRepository.findByUsername(authentication.getName()).orElseThrow();
        user.setTelegramId(telegramId);
        return "redirect:/account?telegramLinked";
    }
}