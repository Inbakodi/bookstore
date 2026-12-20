package com.pageturner.bookstore.service;

import com.pageturner.bookstore.dto.AuthResponse;
import com.pageturner.bookstore.dto.LoginRequest;
import com.pageturner.bookstore.dto.RegisterRequest;
import com.pageturner.bookstore.entity.PointsTransaction;
import com.pageturner.bookstore.entity.User;
import com.pageturner.bookstore.exception.ConflictException;
import com.pageturner.bookstore.exception.InvalidCredentialsException;
import com.pageturner.bookstore.repository.PointsTransactionRepository;
import com.pageturner.bookstore.repository.UserRepository;
import com.pageturner.bookstore.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    /** Welcome bonus shown on the registration page ("Get 200 welcome gift points"). */
    public static final int WELCOME_POINTS = 200;

    /** A valid BCrypt hash compared against when the email is unknown, to equalise response time. */
    private final String dummyHash;

    private final UserRepository users;
    private final PointsTransactionRepository points;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AccountService account;

    public AuthService(UserRepository users, PointsTransactionRepository points, PasswordEncoder encoder,
                       JwtService jwt, AccountService account) {
        this.users = users;
        this.points = points;
        this.encoder = encoder;
        this.jwt = jwt;
        this.account = account;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        User user;
        try {
            user = users.saveAndFlush(new User(req.name().trim(), email, encoder.encode(req.password()), WELCOME_POINTS));
        } catch (DataIntegrityViolationException race) {
            // unique index on lower(email) caught a concurrent registration
            throw new ConflictException("An account with this email already exists.");
        }
        points.save(new PointsTransaction(user.getId(), null, WELCOME_POINTS, PointsTransaction.Reason.WELCOME_BONUS));
        return respond(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        boolean ok = encoder.matches(req.password(), user != null ? user.getPasswordHash() : dummyHash);
        if (user == null || !ok) {
            throw new InvalidCredentialsException();
        }
        return respond(user);
    }

    private AuthResponse respond(User user) {
        JwtService.IssuedToken t = jwt.issue(user.getId(), user.getEmail());
        return new AuthResponse(t.value(), "Bearer", t.expiresInSeconds(), account.toDto(user));
    }
}
