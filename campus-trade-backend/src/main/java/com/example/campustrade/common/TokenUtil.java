package com.example.campustrade.common;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TokenUtil {

    private static final Map<String, UserContext.LoginUser> TOKEN_STORE = new ConcurrentHashMap<>();

    private TokenUtil() {
    }

    public static String createToken(Integer userId, String role) {
        String token = UUID.randomUUID().toString().replace("-", "");
        TOKEN_STORE.put(token, new UserContext.LoginUser(userId, role));
        return token;
    }

    public static UserContext.LoginUser getLoginUser(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return TOKEN_STORE.get(token);
    }

    public static void removeToken(String token) {
        if (token != null) {
            TOKEN_STORE.remove(token);
        }
    }

    public static String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        String token = request.getHeader("token");
        if (token != null && !token.isEmpty()) {
            return token.trim();
        }
        return null;
    }
}
