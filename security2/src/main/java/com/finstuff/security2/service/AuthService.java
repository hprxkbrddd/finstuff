package com.finstuff.security2.service;

import com.finstuff.security2.dto.TokenResponseDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**<hr>
 * <h1>Authorization service</h1>
 * <u>Used for:</u>
 * <ul>
 *     <li>getting JWT token</li>
 *     <li>logging in</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /**<hr>
     *
     */
    @Value("${url.keycloak}")
    private String keycloakURL;

    private WebClient webClient;

    @PostConstruct
    public void init(){
        this.webClient = WebClient.builder()
                .baseUrl(keycloakURL)
                .build();
    }
    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;
    @Value("${spring.security.oauth2.client.registration.keycloak.client-secret}")
    private String clientSecret;

    public Mono<TokenResponseDTO> getToken(String username, String password) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "password");
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);
        formData.add("username", username);
        formData.add("password", password);
        formData.add("scope", "openid");

        return webClient.post()
                .uri("/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(formData)
                .retrieve()
                .bodyToMono(TokenResponseDTO.class);
    }
}
