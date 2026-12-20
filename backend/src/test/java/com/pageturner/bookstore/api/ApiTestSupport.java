package com.pageturner.bookstore.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Full-stack API tests: real Spring context, real security filter chain, real PostgreSQL.
 * Before every test the schema is wiped and re-created by Flyway (V1-V4 incl. the demo seed data), so tests
 * are independent of each other and of the order they run in.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {

    protected static final String ALEX_EMAIL = "alex@example.com";
    protected static final String ALEX_PASSWORD = "password123";
    protected static final String VISA = "{\"method\":\"credit\",\"brand\":\"Visa\",\"last4\":\"4242\"}";

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired private Flyway flyway;
    @Autowired private com.pageturner.bookstore.security.LoginAttemptLimiter loginLimiter;
    @Value("${spring.datasource.url}") private String datasourceUrl;

    @BeforeEach
    void freshDatabase() {
        // Safety net: clean() drops everything, so never let this run against the development database.
        assertThat(datasourceUrl).as("integration tests wipe the schema and may only use a *_test database").contains("_test");
        flyway.clean();
        flyway.migrate();
        loginLimiter.reset(); // failed-login counters are in memory and would leak between tests
    }

    /** A signed-in user: bearer token plus the user's id. */
    protected record Session(String token, long userId) {
    }

    protected JsonNode read(ResultActions result) throws Exception {
        return read(result.andReturn());
    }

    protected JsonNode read(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        return body.isBlank() ? json.nullNode() : json.readTree(body);
    }

    protected MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder request, Session s) {
        return s == null ? request : request.header("Authorization", "Bearer " + s.token());
    }

    protected ResultActions getJson(String url, Session s) throws Exception {
        return mvc.perform(authed(get(url), s));
    }

    protected ResultActions postJson(String url, Session s, String body) throws Exception {
        return mvc.perform(authed(post(url), s).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected ResultActions deleteJson(String url, Session s) throws Exception {
        return mvc.perform(authed(delete(url), s));
    }

    protected Session register(String name, String email, String password) throws Exception {
        JsonNode res = read(postJson("/api/auth/register", null,
                "{\"name\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(name, email, password)));
        return new Session(res.get("token").asText(), res.get("user").get("id").asLong());
    }

    protected Session loginAlex() throws Exception {
        JsonNode res = read(postJson("/api/auth/login", null,
                "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(ALEX_EMAIL, ALEX_PASSWORD)));
        return new Session(res.get("token").asText(), res.get("user").get("id").asLong());
    }

    protected long addAddress(Session s) throws Exception {
        String address = """
                {"label":"Home","fullName":"Test Reader","line1":"1 Main Street","city":"Austin","state":"TX","postalCode":"73301","country":"USA","phone":""}""";
        return read(postJson("/api/me/addresses", s, address)).get("id").asLong();
    }

    protected long firstAddressId(Session s) throws Exception {
        return read(getJson("/api/me", s)).get("addresses").get(0).get("id").asLong();
    }

    protected int giftPoints(Session s) throws Exception {
        return read(getJson("/api/me", s)).get("giftPoints").asInt();
    }

    protected int stock(long bookId) {
        return jdbc.queryForObject("select stock from books where id = ?", Integer.class, bookId);
    }

    protected int ledgerSum(long userId) {
        return jdbc.queryForObject("select coalesce(sum(points), 0) from points_transactions where user_id = ?", Integer.class, userId);
    }

    protected int orderCount() {
        return jdbc.queryForObject("select count(*) from orders", Integer.class);
    }

    /** Builds [{"bookId":1,"quantity":2}, ...] from alternating bookId, quantity arguments. */
    protected static String lines(long... bookIdAndQty) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < bookIdAndQty.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{\"bookId\":").append(bookIdAndQty[i]).append(",\"quantity\":").append(bookIdAndQty[i + 1]).append('}');
        }
        return sb.append(']').toString();
    }

    protected static String orderJson(long addressId, int points, String items, String payment) {
        return "{\"items\":%s,\"addressId\":%d,\"pointsToRedeem\":%d,\"payment\":%s}".formatted(items, addressId, points, payment);
    }
}
