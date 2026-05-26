package com.projectmanager.common.captcha;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class CaptchaManager {

    private static final Map<String, Integer> CAPTCHA_STORE = new ConcurrentHashMap<>();
    private static final Random RANDOM = new Random();
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "captcha-cleaner");
        t.setDaemon(true);
        return t;
    });

    public CaptchaVO generate() {
        int a = RANDOM.nextInt(10) + 1;
        int b = RANDOM.nextInt(10) + 1;
        boolean plus = RANDOM.nextBoolean();
        int result;
        String question;
        if (plus) {
            result = a + b;
            question = a + " + " + b + " = ?";
        } else {
            if (a < b) { int tmp = a; a = b; b = tmp; }
            result = a - b;
            question = a + " - " + b + " = ?";
        }
        String captchaId = java.util.UUID.randomUUID().toString().substring(0, 8);
        CAPTCHA_STORE.put(captchaId, result);
        SCHEDULER.schedule(() -> CAPTCHA_STORE.remove(captchaId), 120, TimeUnit.SECONDS);
        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setQuestion(question);
        return vo;
    }

    public boolean verify(String captchaId, int answer) {
        Integer expected = CAPTCHA_STORE.remove(captchaId);
        return expected != null && expected.equals(answer);
    }
}
