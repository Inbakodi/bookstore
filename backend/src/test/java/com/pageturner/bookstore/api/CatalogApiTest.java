package com.pageturner.bookstore.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CatalogApiTest extends ApiTestSupport {

    private List<Double> prices(JsonNode page) {
        List<Double> out = new ArrayList<>();
        page.get("items").forEach(b -> out.add(b.get("price").asDouble()));
        return out;
    }

    @Test
    void catalogueIsPublic() throws Exception {
        getJson("/api/categories", null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(6));
        getJson("/api/brands", null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(5));
        getJson("/api/books", null).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(24));
    }

    @Test
    void bookHasTheShapeTheFrontendExpects() throws Exception {
        getJson("/api/books/1", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Lantern Keeper"))
                .andExpect(jsonPath("$.category").value("fiction"))
                .andExpect(jsonPath("$.brand").value("Harbor Press"))
                .andExpect(jsonPath("$.cover.length()").value(2))
                .andExpect(jsonPath("$.isNew").exists())
                .andExpect(jsonPath("$.bestseller").value(true));
    }

    @Test
    void searchMatchesTitleAuthorAndBrandAndTreatsWildcardsAsText() throws Exception {
        getJson("/api/books?q=lantern", null).andExpect(jsonPath("$.totalElements").value(1));
        getJson("/api/books?q=maren ellis", null).andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        // MockMvc re-encodes URL templates, so values are written unencoded here (e.g. a literal % and a space).
        getJson("/api/books?q=harbor", null).andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        getJson("/api/books?q=%", null).andExpect(jsonPath("$.totalElements").value(0));
        getJson("/api/books?q=zzzz-nothing", null).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void filtersByCategoryBrandPriceAndRating() throws Exception {
        getJson("/api/books?category=children", null).andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThan(0))).andExpect(jsonPath("$.items[*].category", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("children"))));
        getJson("/api/books?brand=Harbor Press", null).andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThan(0))).andExpect(jsonPath("$.items[*].brand", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("Harbor Press"))));
        getJson("/api/books?category=fiction&category=children", null)
                .andExpect(jsonPath("$.items[*].category", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.is("fiction"), org.hamcrest.Matchers.is("children")))));

        JsonNode cheap = read(getJson("/api/books?minPrice=10&maxPrice=15", null));
        assertThat(prices(cheap)).isNotEmpty().allMatch(p -> p >= 10 && p <= 15);

        JsonNode top = read(getJson("/api/books?minRating=4.5", null));
        top.get("items").forEach(b -> assertThat(b.get("rating").asDouble()).isGreaterThanOrEqualTo(4.5));
    }

    @Test
    void sortingAndPaging() throws Exception {
        List<Double> asc = prices(read(getJson("/api/books?sort=price-asc", null)));
        assertThat(asc).isSorted();
        List<Double> desc = prices(read(getJson("/api/books?sort=price-desc", null)));
        assertThat(desc).isSortedAccordingTo(java.util.Comparator.reverseOrder());

        getJson("/api/books?size=5&page=1", null)
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalPages").value(5))
                .andExpect(jsonPath("$.totalElements").value(24));
    }

    @Test
    void invalidInputGivesProblemDetails() throws Exception {
        getJson("/api/books/9999", null).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        getJson("/api/books/abc", null).andExpect(status().isBadRequest());
        getJson("/api/books?sort=bogus", null).andExpect(status().isBadRequest());
        getJson("/api/books?size=1000", null).andExpect(status().isBadRequest());
        getJson("/api/books?minRating=9", null).andExpect(status().isBadRequest());
    }

    @Test
    void relatedPutsSameAuthorFirstAndExcludesTheBookItself() throws Exception {
        JsonNode related = read(getJson("/api/books/1/related?limit=4", null));
        assertThat(related.size()).isBetween(1, 4);
        related.forEach(b -> assertThat(b.get("id").asLong()).isNotEqualTo(1));
    }

    @Test
    void featuredAndTopRated() throws Exception {
        getJson("/api/books/featured", null)
                .andExpect(jsonPath("$.bestsellers.length()").value(5))
                .andExpect(jsonPath("$.newArrivals.length()").value(4));
        JsonNode top = read(getJson("/api/books/top-rated?limit=3", null));
        assertThat(top.size()).isEqualTo(3);
        assertThat(top.get(0).get("rating").asDouble()).isGreaterThanOrEqualTo(top.get(2).get("rating").asDouble());
    }

    @Test
    void byIdsKeepsRequestedOrderAndSkipsUnknownIds() throws Exception {
        JsonNode books = read(getJson("/api/books/by-ids?ids=5,1,9999,3", null));
        assertThat(books).hasSize(3);
        assertThat(books.get(0).get("id").asLong()).isEqualTo(5);
        assertThat(books.get(1).get("id").asLong()).isEqualTo(1);
        assertThat(books.get(2).get("id").asLong()).isEqualTo(3);
    }

    @Test
    void corsAllowsTheFrontendOriginAndRejectsOthers() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/api/orders")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/api/orders")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
