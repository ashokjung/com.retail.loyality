package com.retail.loyality;

import com.jayway.jsonpath.JsonPath;
import com.retail.loyality.enums.Gender;
import com.retail.loyality.models.Customer;
import com.retail.loyality.models.CustomerContactDetails;
import com.retail.loyality.repository.CustomerRepository;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.mongodb.MongoDBContainer;

import java.time.Instant;
import java.util.Date;

import static com.retail.loyality.TestData.ADDRESS;
import static com.retail.loyality.TestData.CUSTOMER;
import static com.retail.loyality.TestData.CUSTOMER_JSON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Whole application against a real MongoDB. Needs Docker. */
@SpringBootTest(properties = "logging.file.name=")
@AutoConfigureMockMvc
class CustomerApiIT {

    /** As a bean, the container is stopped only after the application has disconnected from it. */
    @TestConfiguration(proxyBeanMethods = false)
    static class MongoContainer {

        @Bean
        @ServiceConnection
        MongoDBContainer mongoDbContainer() {
            return new MongoDBContainer("mongo:8.0");
        }
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CustomerRepository repository;
    @Autowired
    private MongoTemplate mongoTemplate;

    private String token;

    @BeforeEach
    void logIn() throws Exception {
        repository.deleteAll();
        var body = mockMvc.perform(post("/authenticate").contentType(MediaType.APPLICATION_JSON).content("""
                {"username": "clubcardAdminUser", "password": "password"}
                """)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(body, "$.token");
    }

    @Test
    void createdCustomersAreStoredUnderDistinctIds() throws Exception {
        var first = createCustomer();
        var second = createCustomer();

        assertThat(second).isEqualTo(first + 1);
        assertThat(repository.findById(first)).contains(CUSTOMER.toCustomer(first));
    }

    @Test
    void storedDocumentHasUtcDateAndNoClassName() throws Exception {
        var id = createCustomer();

        var document = mongoTemplate.getCollection("Customer").find(new Document("_id", id)).first();

        assertThat(document).doesNotContainKey("_class")
                .containsEntry("dateOfbirth", Date.from(Instant.parse("1990-05-17T00:00:00Z")));
    }

    @Test
    void updateReplacesCustomerAndKeepsId() throws Exception {
        var id = createCustomer();

        send(put("/api/v1/customer/{id}", id), """
                {"firstName": "New", "age": 31}
                """).andExpect(status().isOk());

        assertThat(repository.findAll()).containsExactly(
                new Customer(id, "New", null, 31, null, Gender.UNKNOWN, null, null));
    }

    @Test
    void addressAndContactUpdatesLeaveTheRestAlone() throws Exception {
        var id = createCustomer();
        var newContact = new CustomerContactDetails("1", "2", null);

        send(put("/api/v1/customer/contact/{id}", id), """
                {"mobilePhoneNumber": "1", "daytimePhoneNumber": "2"}
                """).andExpect(status().isOk());

        assertThat(repository.findById(id)).hasValueSatisfying(customer -> {
            assertThat(customer.customerContactDetails()).isEqualTo(newContact);
            assertThat(customer.customerAddress()).isEqualTo(ADDRESS);
            assertThat(customer.firstName()).isEqualTo("FirstName");
        });

        send(put("/api/v1/customer/address/{id}", id), """
                {"addressLine1": "Moved"}
                """).andExpect(status().isOk());

        assertThat(repository.findById(id)).hasValueSatisfying(customer -> {
            assertThat(customer.customerAddress().addressLine1()).isEqualTo("Moved");
            assertThat(customer.customerContactDetails()).isEqualTo(newContact);
        });
    }

    @Test
    void updatesOfUnknownCustomerAreNotFoundAndStoreNothing() throws Exception {
        send(put("/api/v1/customer/999999"), CUSTOMER_JSON).andExpect(status().isNotFound());
        send(put("/api/v1/customer/address/999999"), "{}").andExpect(status().isNotFound());
        send(put("/api/v1/customer/contact/999999"), "{}").andExpect(status().isNotFound());

        assertThat(repository.count()).isZero();
    }

    @Test
    void onlyHarmlessOperationalEndpointsArePublic() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP")).andExpect(jsonPath("$.components").doesNotExist());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.jwtToken.scheme").value("bearer"));
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    private long createCustomer() throws Exception {
        var body = send(post("/api/v1/customer"), CUSTOMER_JSON).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(body, "$.customerId").longValue();
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mockMvc.perform(request.header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
