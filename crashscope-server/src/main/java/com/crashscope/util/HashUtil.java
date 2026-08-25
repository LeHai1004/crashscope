package com.crashscope.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {
    public static String generateGroupHash(String exceptionType, String stackTrace) {
        if (exceptionType == null) exceptionType = "UnknownException";
        
        String firstLineOfStack = "";
        if (stackTrace != null && !stackTrace.isEmpty()) {
            String[] lines = stackTrace.split("\n");
            for (String line : lines) {
                if (line.trim().startsWith("at ")) {
                    firstLineOfStack = line.trim();
                    break;
                }
            }
        }
        
        String raw = exceptionType + "|" + firstLineOfStack;
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(raw.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 not available", e);
        }
    }
}
