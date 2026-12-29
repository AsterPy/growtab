package com.mylian.growtab.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mylian.growtab.common.exception.ApiException;
import com.mylian.growtab.common.exception.ErrorCode;
import io.micrometer.common.util.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GoogleOAuthClient {

    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";

    private final GoogleOAuthProperties properties;
    private final RestClient restClient;

    public GoogleOAuthClient(GoogleOAuthProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.create();
    }

    public GoogleUserInfo exchangeCodeForUserInfo(String code, String codeVerifier) {
        String googleAccessToken = exchangeCodeForToken(code, codeVerifier);
        return fetchUserInfo(googleAccessToken);
    }

    private String exchangeCodeForToken(String code, String codeVerifier) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("code", code);
        formData.add("client_id", properties.clientId());
        formData.add("client_secret", properties.clientSecret());
        formData.add("redirect_uri", properties.redirectUri());
        formData.add("grant_type", "authorization_code");
        if (StringUtils.isNotBlank(codeVerifier)) {
            formData.add("code_verifier", codeVerifier);
        }
        try {
            GoogleTokenResponse response = restClient.post()
                    .uri(TOKEN_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(GoogleTokenResponse.class);

            if (response == null || response.accessToken() == null) {
                throw new ApiException(ErrorCode.INVALID_GOOGLE_CODE, "Failed to obtain token from Google");
            }
            return response.accessToken();
        } catch (RestClientException ex) {
            throw new ApiException(ErrorCode.INVALID_GOOGLE_CODE, "Invalid Google authorization code");
        }
    }

    private record GoogleTokenResponse(@JsonProperty("access_token") String accessToken) {
    }

    private GoogleUserInfo fetchUserInfo(String googleAccessToken) {
        try {
            GoogleUserInfoResponse response = restClient.get()
                    .uri(USERINFO_URL)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + googleAccessToken)
                    .retrieve()
                    .body(GoogleUserInfoResponse.class);

            if (response == null || response.sub() == null || response.email() == null) {
                throw new ApiException(
                        ErrorCode.INVALID_GOOGLE_CODE, "Failed to fetch user info from Google"
                );
            }

            return new GoogleUserInfo(
                    response.sub(),
                    response.email(),
                    response.name()
            );
        } catch (RestClientException ex) {
            throw new ApiException(
                    ErrorCode.INVALID_GOOGLE_CODE, "Failed to verify Google user"
            );
        }
    }

    private record GoogleUserInfoResponse(
            String sub,
            String email,
            String name
    ) {
    }


}