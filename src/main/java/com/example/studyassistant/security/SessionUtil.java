package com.example.studyassistant.security;

import com.example.studyassistant.dto.UserSessionDto;
import jakarta.servlet.http.HttpSession;

public class SessionUtil {

    public static final String LOGIN_USER = "loginUser";

    private SessionUtil() {
    }

    public static void login(HttpSession session, UserSessionDto user) {
        session.setAttribute(LOGIN_USER, user);
    }

    public static UserSessionDto getLoginUser(HttpSession session) {
        Object value = session.getAttribute(LOGIN_USER);

        if (value instanceof UserSessionDto userSessionDto) {
            return userSessionDto;
        }

        return null;
    }

    public static boolean isLoggedIn(HttpSession session) {
        return getLoginUser(session) != null;
    }

    public static boolean isAdmin(HttpSession session) {
        UserSessionDto user = getLoginUser(session);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }

    public static void logout(HttpSession session) {
        session.invalidate();
    }
}