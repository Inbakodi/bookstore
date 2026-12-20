package com.pageturner.bookstore.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

class AuthAndAccountApiTest extends ApiTestSupport {

    @Test
    void registerCreatesAccountWithWelcomePointsAndNeverReturnsPassword() throws Exception {
        var res = postJson("/api/auth/register", null,
                "{\"name\":\"New Reader\",\"email\":\"new@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.giftPoints").value(200))
                .andExpect(jsonPath("$.user.addresses").isEmpty());
        String body = res.andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("password").doesNotContain("$2a$");

        String stored = jdbc.queryForObject("select password_hash from users where email = 'new@example.com'", String.class);
        assertThat(stored).startsWith("$2").isNotEqualTo("password123");
        assertThat(jdbc.queryForObject("select count(*) from points_transactions where reason = 'WELCOME_BONUS'", Integer.class)).isEqualTo(1);
    }

    @Test
    void duplicateEmailIsRejectedCaseInsensitively() throws Exception {
        postJson("/api/auth/register", null, "{\"name\":\"A\",\"email\":\"dup@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isCreated());
        postJson("/api/auth/register", null, "{\"name\":\"B\",\"email\":\"DUP@Example.com\",\"password\":\"password123\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void registerValidatesFieldsAndReportsThemPerField() throws Exception {
        postJson("/api/auth/register", null, "{\"name\":\"\",\"email\":\"not-an-email\",\"password\":\"short\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void loginWorksCaseInsensitivelyAndGivesTheSameErrorForWrongPasswordAndUnknownEmail() throws Exception {
        postJson("/api/auth/login", null, "{\"email\":\"ALEX@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(ALEX_EMAIL))
                .andExpect(jsonPath("$.user.giftPoints").value(1250));

        String wrongPassword = postJson("/api/auth/login", null, "{\"email\":\"alex@example.com\",\"password\":\"nope-nope\"}")
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        String unknownEmail = postJson("/api/auth/login", null, "{\"email\":\"ghost@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(wrongPassword).get("detail")).isEqualTo(json.readTree(unknownEmail).get("detail"));
    }

    @Test
    void protectedEndpointsNeedAValidToken() throws Exception {
        getJson("/api/me", null).andExpect(status().isUnauthorized());
        getJson("/api/orders", null).andExpect(status().isUnauthorized());
        getJson("/api/me", new Session("garbage.token.value", 1)).andExpect(status().isUnauthorized());
        getJson("/api/me", loginAlex()).andExpect(status().isOk());
    }

    @Test
    void meReturnsProfileWithAddresses() throws Exception {
        getJson("/api/me", loginAlex())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.addresses.length()").value(2));
    }

    @Test
    void addressCrudIsScopedToItsOwner() throws Exception {
        Session alex = loginAlex();
        Session other = register("Other", "other@example.com", "password123");

        long id = addAddress(other);
        getJson("/api/me/addresses", other).andExpect(jsonPath("$.length()").value(1));

        // Alex must not be able to see, change or delete another customer's address.
        getJson("/api/me/addresses", alex).andExpect(jsonPath("$.length()").value(2));
        deleteJson("/api/me/addresses/" + id, alex).andExpect(status().isNotFound());
        mvc.perform(authed(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/me/addresses/" + id), alex)
                .contentType("application/json")
                .content("{\"label\":\"x\",\"fullName\":\"x\",\"line1\":\"x\",\"city\":\"x\",\"state\":\"x\",\"postalCode\":\"1\"}"))
                .andExpect(status().isNotFound());

        // The owner can.
        deleteJson("/api/me/addresses/" + id, other).andExpect(status().isNoContent());
        getJson("/api/me/addresses", other).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void addressValidationAndDefaults() throws Exception {
        Session s = register("Addr", "addr@example.com", "password123");
        postJson("/api/me/addresses", s, "{\"fullName\":\"\",\"line1\":\"\"}").andExpect(status().isBadRequest());

        JsonNode saved = read(postJson("/api/me/addresses", s,
                "{\"fullName\":\"A B\",\"line1\":\"1 St\",\"city\":\"C\",\"state\":\"S\",\"postalCode\":\"12345\"}")
                .andExpect(status().isCreated()));
        assertThat(saved.get("label").asText()).isEqualTo("Address");
        assertThat(saved.get("country").asText()).isEqualTo("USA");
    }

    @Test
    void repeatedWrongPasswordsLockLoginWith429AndRetryAfter() throws Exception {
        String wrong = "{\"email\":\"alex@example.com\",\"password\":\"wrong-password\"}";
        for (int i = 0; i < 5; i++) {
            postJson("/api/auth/login", null, wrong).andExpect(status().isUnauthorized());
        }
        // locked now - even the correct password is refused until the lock expires
        postJson("/api/auth/login", null, "{\"email\":\"alex@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isTooManyRequests())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().exists("Retry-After"));
        // a different account from the same address is unaffected
        postJson("/api/auth/register", null, "{\"name\":\"B\",\"email\":\"b@example.com\",\"password\":\"password123\"}")
                .andExpect(status().isCreated());
        postJson("/api/auth/login", null, "{\"email\":\"b@example.com\",\"password\":\"password123\"}").andExpect(status().isOk());
    }

    @Test
    void successfulLoginResetsTheFailureCount() throws Exception {
        String wrong = "{\"email\":\"alex@example.com\",\"password\":\"wrong-password\"}";
        for (int i = 0; i < 4; i++) {
            postJson("/api/auth/login", null, wrong).andExpect(status().isUnauthorized());
        }
        postJson("/api/auth/login", null, "{\"email\":\"alex@example.com\",\"password\":\"password123\"}").andExpect(status().isOk());
        for (int i = 0; i < 4; i++) {
            postJson("/api/auth/login", null, wrong).andExpect(status().isUnauthorized());
        }
    }
}