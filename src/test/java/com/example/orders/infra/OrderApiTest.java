package com.example.orders.infra;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test through the hexagon: HTTP -> controller -> use case
 * -> domain -> JPA adapter -> H2, and back.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {

    static final String ORDER = """
            {
              "customerId": "c-1",
              "customerName": "Ana",
              "currency": "USD",
              "lines": [
                {"product": "Coffee", "quantity": 2, "unitPrice": 45.50},
                {"product": "Bread",  "quantity": 1, "unitPrice": 20}
              ]
            }
            """;

    @Autowired
    MockMvc mvc;

    String createOrder() throws Exception {
        return mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(ORDER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.total").value(111.00))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void creates_and_gets_an_order() throws Exception {
        var url = createOrder();

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Ana"))
                .andExpect(jsonPath("$.lines.length()").value(2));
    }

    @Test
    void cancelling_a_shipped_order_returns_422_with_problem_details() throws Exception {
        var url = createOrder();
        mvc.perform(post(url + "/ship")).andExpect(status().isOk());

        mvc.perform(post(url + "/cancel"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Business rule violated"))
                .andExpect(jsonPath("$.detail").value("A SHIPPED order cannot be cancelled"));
    }

    @Test
    void an_order_without_lines_returns_400() throws Exception {
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "c-1", "customerName": "Ana", "currency": "USD", "lines": []}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void a_missing_order_returns_404() throws Exception {
        mvc.perform(get("/orders/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }
}
