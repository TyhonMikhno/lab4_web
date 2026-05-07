package org.example.lab2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jwt.*;
import com.nimbusds.jose.jwk.source.*;
import com.nimbusds.jose.proc.*;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jose.jwk.*;
import java.net.URL;
import org.example.lab2.validateToken;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class Controller {

    @Value("${casdoor.client-id}")
    private String clientId;

    @Value("${casdoor.client-secret}")
    private String clientSecret;

    @Value("${casdoor.auth-url}")
    private String authUrl;

    @Value("${casdoor.token-url}")
    private String tokenUrl;

    @Value("${casdoor.userinfo-url}")
    private String userInfoUrl;

    @Value("${casdoor.redirect-uri}")
    private String redirectUri;

    // старий ендпоінт
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Mikhno Tyhon KP-33";
    }

    // login
    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {
        String url = authUrl +
                "?client_id=" + clientId +
                "&response_type=code" +
                "&redirect_uri=" + redirectUri +
                "&scope=openid%20profile";

        response.sendRedirect(url);
    }

    // callback
    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam String code, HttpServletResponse response) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
        };

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        Map<String, String> body = new HashMap<>();
        body.put("grant_type", "authorization_code");
        body.put("code", code);
        body.put("client_id", clientId);
        body.put("client_secret", clientSecret);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(
                tokenUrl,
                request,
                Map.class
        );

        String idToken = (String) tokenResponse.getBody().get("id_token");

        Cookie cookie = new Cookie("token", idToken);
        cookie.setHttpOnly(false);
        cookie.setSecure(true);
        cookie.setPath("/");

        response.addCookie(cookie);

        response.sendRedirect("/?logged=true");
        return null;
    }

    @GetMapping("/user-info")
    public ResponseEntity<?> userInfo(@CookieValue(value = "token", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        try {
            JWTClaimsSet claims = validateToken.validateToken(token);
            return ResponseEntity.ok(claims.toJSONObject());

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }
}
