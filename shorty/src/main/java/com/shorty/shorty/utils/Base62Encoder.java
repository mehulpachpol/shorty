package com.shorty.shorty.utils;

public class Base62Encoder {
	public static final String BASE62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	public static String encode(long n) {
		if (n == 0) {
			return String.valueOf(BASE62_CHARS.charAt(0));
		}
		StringBuilder sb = new StringBuilder();
		while (n > 0) {
			sb.append(BASE62_CHARS.charAt((int) (n % 62)));
			n /= 62;
		}
		return sb.reverse().toString();
	}
}
