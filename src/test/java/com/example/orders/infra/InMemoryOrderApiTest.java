package com.example.orders.infra;

import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.infra.memory.InMemoryOrderAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The same API, but with the in-memory adapter. Only one property changes:
 * the domain, application and controller are exactly the same.
 */
@SpringBootTest(properties = "orders.persistence=memory")
@AutoConfigureMockMvc
class InMemoryOrderApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository repository;

    @Test
    void uses_the_in_memory_adapter() throws Exception {
        assertThat(repository).isInstanceOf(InMemoryOrderAdapter.class);

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(OrderApiTest.ORDER))
                .andExpect(status().isCreated());
    }
}
