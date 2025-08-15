package com.dev.identity_service.service.impl;

import com.dev.identity_service.dto.request.AuthenticationRequest;
import com.dev.identity_service.dto.request.IntrospectRequest;
import com.dev.identity_service.dto.request.LogoutRequest;
import com.dev.identity_service.dto.request.RefreshRequest;
import com.dev.identity_service.dto.response.AuthenticationResponse;
import com.dev.identity_service.dto.response.IntrospectResponse;
import com.dev.identity_service.entity.InvalidToken;
import com.dev.identity_service.entity.User;
import com.dev.identity_service.exception.AppException;
import com.dev.identity_service.exception.ErrorCode;
import com.dev.identity_service.repository.InvalidTokenRepository;
import com.dev.identity_service.repository.UserRepository;
import com.dev.identity_service.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements AuthenticationService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    InvalidTokenRepository invalidTokenRepository;
    JwtToken jwtToken;
    DateTimeFormatter dateTimeFormatter;

    @Override
    public AuthenticationResponse login(AuthenticationRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!authenticated)
            throw new AppException(ErrorCode.INVALID_PASSWORD);

        String token = jwtToken.generateToken(user);
        String expiryTime = dateTimeFormatter.formatFullDateTime(jwtToken.getExpiryTime());

        return AuthenticationResponse.builder()
                .token(token)
                .expiryTime(expiryTime)
                .build();
    }

    @Override
    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException {
        String token = request.getToken();
        boolean isValid = true;
        SignedJWT jwt = null;
        try {
            jwt = jwtToken.verify(token, false);
        } catch (AppException | JOSEException e) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .userId(Objects.nonNull(jwt) ? jwt.getJWTClaimsSet().getSubject() : null)
                .build();
    }

    @Override
    public String logout(LogoutRequest request) throws ParseException, JOSEException {
        try {
            SignedJWT signToken = jwtToken.verify(request.getToken(), true);

            String jit = signToken.getJWTClaimsSet().getJWTID();
            Instant expiryTime = signToken.getJWTClaimsSet().getExpirationTime().toInstant();
            String userId = signToken.getJWTClaimsSet().getSubject();

            InvalidToken invalidatedToken = InvalidToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();

            invalidTokenRepository.save(invalidatedToken);
            return "Logout successful with user id = " + userId;
        } catch (AppException exception) {
            throw new AppException(ErrorCode.TOKEN_EXPIRED);
        }
    }

    @Override
    public AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        SignedJWT signedJWT = jwtToken.verify(request.getToken(), true);

        String jit = signedJWT.getJWTClaimsSet().getJWTID();
        Instant expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime().toInstant();
        String userId = signedJWT.getJWTClaimsSet().getSubject();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        InvalidToken invalidToken = InvalidToken.builder()
                .id(jit)
                .expiryTime(expiryTime)
                .build();

        invalidTokenRepository.save(invalidToken);

        String newToken = jwtToken.generateToken(user);
        return AuthenticationResponse.builder()
                .token(newToken)
                .expiryTime(dateTimeFormatter.formatFullDateTime(jwtToken.getExpiryTime()))
                .build();
    }
}
