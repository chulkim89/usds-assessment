package com.example.ecfr.util;

import java.security.MessageDigest;
import java.util.regex.Pattern;
public class TextUtils {
    // Word = one or more letters/digits/underscore (no \b or \w needed)
    private static final Pattern WORDS = Pattern.compile("[A-Za-z0-9_]+");

    public static long wordCount(String text){
        return WORDS.matcher(text).results().count();
    }

    public static String sha256(String text){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b: dig) sb.append(String.format("%02x", b));
            return sb.toString();
        }catch(Exception e){throw new RuntimeException(e);}
    }

    public static double fleschKincaidApprox(String text){
        // very rough: words/sentences and syllables are approximated
        String[] sentences = text.split("[.!?]+");
        long words = Math.max(1, wordCount(text));
        long sents = Math.max(1, sentences.length);
        long syll = Math.max(1, approximateSyllables(text));
        double ASL = (double) words / sents;
        double ASW = (double) syll / words;
        // Flesch Reading Ease
        return 206.835 - 1.015 * ASL - 84.6 * ASW;
    }

    private static long approximateSyllables(String text){
        String t = normalize(text);
        long count = 0;
        for (String w : t.split("\\s+")){
            count += Math.max(1, w.replaceAll("(?i)[^aeiouy]", "").length()/2);
        }
        return Math.max(1, count);
    }

    public static String normalize(String t){
        return t.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
