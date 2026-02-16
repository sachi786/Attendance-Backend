package com.example.demo.security;

import com.example.demo.entities.Provider;
import com.example.demo.entities.RefreshToken;
import com.example.demo.entities.User;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final Logger logger = LoggerFactory.getLogger(OAuth2SuccessHandler.class);
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CookieService cookieService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.auth.frontend.success-redirect}")
    private String frontEndSuccessUrl;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        if (response.isCommitted()) {
            logger.debug("Response has already been committed. Unable to redirect.");
            return;
        }

        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = authToken.getPrincipal();
        String registrationId = authToken.getAuthorizedClientRegistrationId();

        // 1. Precise Attribute Extraction
        String email = extractEmail(oAuth2User, registrationId);
        String name = extractName(oAuth2User, registrationId);
        String image = extractImage(oAuth2User, registrationId);

        // 2. Business Logic: Sync User
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            logger.info("Registering new OAuth2 user: {}", email);
            return userRepository.save(User.builder()
                    .email(email)
                    .name(name)
                    .image(image)
                    .enable(true)
                    .provider(Provider.valueOf(registrationId.toUpperCase()))
                    .build());
        });

        // 3. Security: Token Rotation (Delete old tokens)
        refreshTokenRepository.deleteByUser(user);

        // 4. Persistence: Create Refresh Token Entity
        String jti = UUID.randomUUID().toString();
        RefreshToken refreshTokenOb = RefreshToken.builder()
                .jti(jti)
                .user(user)
                .revoked(false)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .build();
        refreshTokenRepository.save(refreshTokenOb);

        // 5. JWT Generation
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user, jti);

        // 6. Response Management
        cookieService.attachRefreshCookie(response, refreshToken, (int) jwtService.getRefreshTtlSeconds());

        // UriComponentsBuilder ensures the URL is properly formatted and encoded
        String targetUrl = UriComponentsBuilder.fromUriString(frontEndSuccessUrl)
                .queryParam("token", accessToken)
                .build().toUriString();

        logger.info("Successfully authenticated {}. Redirecting to frontend.", email);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String extractEmail(OAuth2User user, String provider) {
        String email = user.getAttribute("email");
        if (email == null && "github".equals(provider)) {
            email = user.getAttribute("login") + "@github.com";
        }
        return email;
    }

    private String extractName(OAuth2User user, String provider) {
        return user.getAttribute("name") != null ? user.getAttribute("name") : user.getAttribute("login");
    }

    private String extractImage(OAuth2User user, String provider) {
        return user.getAttribute("picture") != null ? user.getAttribute("picture") : user.getAttribute("avatar_url");
    }
}
