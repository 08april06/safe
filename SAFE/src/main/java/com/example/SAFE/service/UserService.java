package com.example.SAFE.service;

import com.example.SAFE.entity.User;
import com.example.SAFE.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional // 🚨 DB 저장 문제 해결을 위해 트랜잭션 적용
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private static final String LOGIN_USER_SESSION_KEY = "loggedInUser";

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    /**
     * 회원가입 로직
     */
    public boolean registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername()) || userRepository.existsByEmail(user.getEmail())) {
            return false;
        }
        try {
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            // 저장 실패 에러 로깅 (디버그용)
            System.err.println("Database Save Failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * 로그인 로직
     */
    public boolean login(String username, String password, HttpSession session) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(password)) {
                session.setAttribute(LOGIN_USER_SESSION_KEY, user.getUsername());
                return true;
            }
        }
        return false;
    }

    public void logout(HttpSession session) {
        session.removeAttribute(LOGIN_USER_SESSION_KEY);
        session.invalidate();
    }

    public String getLogInUsername(HttpSession session) {
        Object username = session.getAttribute(LOGIN_USER_SESSION_KEY);
        return (username instanceof String) ? (String) username : null;
    }
}