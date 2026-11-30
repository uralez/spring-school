package com.ayakovlev.springschool.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TelegramAuthService {

    private static final long MAX_AGE_SECONDS = 86400;

    private final byte[] secretKey;
    private final String botUsername;

    public TelegramAuthService(@Value("${telegram.bot.token:}") String token,
                               @Value("${telegram.bot.username:}") String botUsername) throws Exception {
        this.botUsername = botUsername;
        this.secretKey = token.isBlank() ? null
                : MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
    }

    public boolean enabled() {
        return secretKey != null && !botUsername.isBlank();
    }

    public String botUsername() {
        return botUsername;
    }

    public Long verify(Map<String, String> params) {
        if (!enabled()) {
            return null;
        }
        String hash = params.get("hash");
        String authDate = params.get("auth_date");
        String id = params.get("id");
        if (hash == null || authDate == null || id == null) {
            return null;
        }
        try {
            String check = params.entrySet().stream()
                    .filter(e -> !e.getKey().equals("hash"))
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("\n"));
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(check.getBytes(StandardCharsets.UTF_8)));
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    hash.toLowerCase().getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            long age = Instant.now().getEpochSecond() - Long.parseLong(authDate);
            if (age > MAX_AGE_SECONDS || age < -60) {
                return null;
            }
            return Long.parseLong(id);
        } catch (Exception e) {
            return null;
        }
    }
}