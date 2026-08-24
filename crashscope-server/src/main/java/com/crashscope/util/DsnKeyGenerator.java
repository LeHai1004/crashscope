package com.crashscope.util;

import java.security.SecureRandom;
import java.util.Base64;

public class DsnKeyGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateDsnKey() {
        byte[] randomBytes = new byte[24];
        secureRandom.nextBytes(randomBytes);
        String base64String = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        return "cs_live_" + base64String;
    }
}
