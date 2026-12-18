package com.demo.service;

import com.demo.model.User;
import com.demo.repository.DataStore;

import java.util.regex.Pattern;

public class AuthService {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DataStore dataStore;

    public AuthService() {
        this(DataStore.getInstance());
    }

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        User user = dataStore.findUserByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        if (!user.isActive()) {
            throw new IllegalStateException("Tài khoản đã bị khóa");
        }
        return user;
    }

    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 32) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isWhitespace(c)) {
                return false;
            }
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }

    public User register(String username, String email, String password, String confirmPassword) {
        String trimmedUsername = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(trimmedUsername).matches()) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự (chữ cái, số, dấu gạch dưới)");
        }
        if (dataStore.findUserByUsername(trimmedUsername) != null) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại");
        }

        String trimmedEmail = email == null ? "" : email.trim();
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            throw new IllegalArgumentException("Email không đúng định dạng");
        }
        if (dataStore.findUserByEmail(trimmedEmail) != null) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6–32 ký tự, không chứa khoảng trắng, có ít nhất 1 chữ cái và 1 chữ số");
        }
        if (confirmPassword == null || !password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu không khớp");
        }

        User newUser = new User(0, trimmedUsername, trimmedEmail, password, "USER", true);
        return dataStore.saveUser(newUser);
    }
}
