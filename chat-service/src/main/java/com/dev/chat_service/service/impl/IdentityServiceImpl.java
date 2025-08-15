package com.dev.chat_service.service.impl;

import com.dev.chat_service.dto.request.IntrospectRequest;
import com.dev.chat_service.dto.response.IntrospectResponse;
import com.dev.chat_service.repository.httpclient.IdentityClient;
import com.dev.chat_service.service.IdentityService;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IdentityServiceImpl implements IdentityService {
    IdentityClient identityClient;

    @Override
    public IntrospectResponse introspect(IntrospectRequest request) {
        try {
            IntrospectResponse result = identityClient.introspect(request).getResult();
            if (Objects.isNull(result)) {
                return IntrospectResponse.builder()
                        .valid(false)
                        .build();
            }
            return result;
        } catch (FeignException e) {
            log.error("Introspect failed: {}", e.getMessage(), e);
            return IntrospectResponse.builder()
                    .valid(false)
                    .build();
        }
    }
}
