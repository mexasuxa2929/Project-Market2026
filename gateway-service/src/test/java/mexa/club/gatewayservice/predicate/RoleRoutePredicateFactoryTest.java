package mexa.club.gatewayservice.predicate;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RoleRoute predicate — gateway darajasidagi rol/ruxsat gate'i.
 */
class RoleRoutePredicateFactoryTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef";

    private final RoleRoutePredicateFactory factory = new RoleRoutePredicateFactory(SECRET);

    @Test
    void matchingRole_isAllowed() {
        String token = token(List.of("ROLE_ADMIN"), List.of());
        Predicate<ServerWebExchange> predicate = factory.apply(config("ROLE_ADMIN"));

        assertTrue(predicate.test(exchange(token)));
    }

    @Test
    void matchingPermission_isAllowed() {
        String token = token(List.of("ROLE_USER"), List.of("PRODUCT_MANAGE"));
        Predicate<ServerWebExchange> predicate = factory.apply(config("perm:PRODUCT_MANAGE"));

        assertTrue(predicate.test(exchange(token)));
    }

    @Test
    void missingRole_isRejected() {
        String token = token(List.of("ROLE_USER"), List.of("ORDER_VIEW"));
        Predicate<ServerWebExchange> predicate = factory.apply(config("ROLE_ADMIN"));

        assertFalse(predicate.test(exchange(token)));
    }

    @Test
    void tokenSignedWithAnotherSecret_isRejected() {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "another-secret-another-secret-1234".getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .claim("roles", List.of("ROLE_ADMIN"))
                .signWith(otherKey)
                .compact();

        Predicate<ServerWebExchange> predicate = factory.apply(config("ROLE_ADMIN"));

        assertFalse(predicate.test(exchange(token)));
    }

    @Test
    void missingAuthorizationHeader_isRejected() {
        Predicate<ServerWebExchange> predicate = factory.apply(config("ROLE_ADMIN"));

        ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/admin/orders").build());

        assertFalse(predicate.test(exchange));
    }

    private static String token(List<String> roles, List<String> permissions) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claim("roles", roles)
                .claim("permissions", permissions)
                .signWith(key)
                .compact();
    }

    private static ServerWebExchange exchange(String token) {
        return MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/admin/orders")
                .header("Authorization", "Bearer " + token)
                .build());
    }

    private static RoleRoutePredicateFactory.Config config(String... values) {
        RoleRoutePredicateFactory.Config config = new RoleRoutePredicateFactory.Config();
        config.setRoles(List.of(values));
        return config;
    }
}
