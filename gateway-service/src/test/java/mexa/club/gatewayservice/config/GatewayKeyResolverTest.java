package mexa.club.gatewayservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.web.server.ServerWebExchange;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * O-18: rate-limit kaliti — JWT bo'lsa token hash'i, aks holda
 * X-Forwarded-For'dagi birinchi (real) IP, u ham bo'lmasa socket IP.
 */
class GatewayKeyResolverTest {

    private final KeyResolver resolver = new GatewayConfig().userOrIpKeyResolver();

    @Test
    void bearerToken_producesStableJwtKey() throws Exception {
        String token = "header.payload.signature";
        ServerWebExchange exchange = exchange(MockServerHttpRequest.get("/api/products")
                .header("Authorization", "Bearer " + token));

        String key = resolve(exchange);

        assertTrue(key.startsWith("jwt:"));
        assertEquals("jwt:" + sha256(token), key);
    }

    @Test
    void forwardedFor_usesFirstClientIp() {
        ServerWebExchange exchange = exchange(MockServerHttpRequest.get("/api/products")
                .header("X-Forwarded-For", "203.0.113.7, 10.0.0.1, 10.0.0.2")
                .remoteAddress(new InetSocketAddress("10.0.0.1", 12345)));

        assertEquals("ip:203.0.113.7", resolve(exchange));
    }

    @Test
    void noHeaders_fallsBackToSocketAddress() {
        ServerWebExchange exchange = exchange(MockServerHttpRequest.get("/api/products")
                .remoteAddress(new InetSocketAddress("198.51.100.23", 12345)));

        assertEquals("ip:198.51.100.23", resolve(exchange));
    }

    private String resolve(ServerWebExchange exchange) {
        return Objects.requireNonNull(resolver.resolve(exchange).block());
    }

    private static ServerWebExchange exchange(MockServerHttpRequest.BaseBuilder<?> request) {
        return MockServerWebExchange.from(request.build());
    }

    private static String sha256(String value) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return new String(Hex.encode(digest.digest(value.getBytes(StandardCharsets.UTF_8))));
    }
}
