package com.foodapp.auth.service;

import com.foodapp.common.exception.UnauthorizedException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;

@Service
public class GoogleTokenVerifierService {

    private static final Set<String> VALID_ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private final GoogleIdTokenVerifier verifier;
    private final String clientId;

    public GoogleTokenVerifierService(@Value("${app.google.client-id:}") String clientId) {
        this.clientId = clientId;
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(clientId))
                .build();
    }

    public GoogleUserPayload verify(String idTokenString) {
        if (clientId == null || clientId.isBlank()) {
            throw new UnauthorizedException("Google Sign-In is not configured on the server.");
        }
        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new UnauthorizedException("Invalid or expired Google credential.");
            }
            GoogleIdToken.Payload payload = idToken.getPayload();
            String issuer = payload.getIssuer();
            if (issuer == null || !VALID_ISSUERS.contains(issuer)) {
                throw new UnauthorizedException("Invalid Google token issuer.");
            }
            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new UnauthorizedException("Google email is not verified.");
            }
            String sub = payload.getSubject();
            String email = payload.getEmail() != null ? payload.getEmail().trim().toLowerCase() : null;
            if (sub == null || email == null) {
                throw new UnauthorizedException("Google token missing required identity claims.");
            }
            String name = payload.get("name") != null ? payload.get("name").toString() : email.split("@")[0];
            String picture = payload.get("picture") != null ? payload.get("picture").toString() : null;
            return new GoogleUserPayload(sub, email, name, picture);
        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Failed to verify Google credential.");
        }
    }

    public record GoogleUserPayload(String sub, String email, String fullName, String avatarUrl) {}
}
