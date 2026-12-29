package com.balu.URL_Shortener.util;

public class Base62 {
    private static final String Alphabet = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int Base = Alphabet.length();

    private Base62() {}

    public static String encode(long size) {
        if (size < 0) throw new IllegalArgumentException("Size cannot be negative: "+size);
        if (size == 0) return "0";

        StringBuilder sb = new StringBuilder();
        while (size > 0) {
            sb.append(Alphabet.charAt((int) (size % Base)));
            size /= Base;
        }

        return sb.reverse().toString();
    }

    public static long decode(String code) {
        if (code == null || code.isEmpty()) throw new IllegalArgumentException("Code cannot be null");

        long result = 0;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            int digit = Alphabet.indexOf(c);

            if (digit == -1) throw new IllegalArgumentException("Invalid Base62 character: '"+c+"'");
            if (result > (Long.MAX_VALUE - digit)/Base) throw new IllegalArgumentException("Base62 value overflows long: "+code);

            result = result * Base + digit;
        }
        return result;
    }
}
