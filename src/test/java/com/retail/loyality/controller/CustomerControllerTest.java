package com.retail.loyality.controller;

import com.retail.loyality.exception.CustomerNotFoundException;
import com.retail.loyality.request.CustomerRequest;
import com.retail.loyality.security.JwtTokenService;
import com.retail.loyality.security.config.JwtConfig;
import com.retail.loyality.security.config.WebSecurityConfig;
import com.retail.loyality.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.retail.loyality.TestData.ADDRESS;
import static com.retail.loyality.TestData.CONTACT;
import static com.retail.loyality.TestData.CUSTOMER;
import static com.retail.loyality.TestData.CUSTOMER_JSON;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The handler logs the stack trace of the error that one test provokes on purpose; keep it out of the build output.
@WebMvcTest(properties = "logging.level.com.retail.loyality.exception.ApiExceptionHandler=off")
@Import({WebSecurityConfig.class, JwtConfig.class, JwtTokenService.class})
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtTokenService tokenService;
    @MockitoBean
    private CustomerService customerService;

    @Test
    void addCustomerReturnsGeneratedId() throws Exception {
        when(customerService.createCustomer(CUSTOMER)).thenReturn(7L);

        mockMvc.perform(authorized(post("/api/v1/customer"), CUSTOMER_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.customerId").value(7));
    }

    @Test
    void addCustomerAcceptsPartialData() throws Exception {
        mockMvc.perform(authorized(post("/api/v1/customer"), """
                {"firstName": "Only"}
                """)).andExpect(status().isOk());

        verify(customerService).createCustomer(new CustomerRequest("Only", null, 0, null, null, null, null));
    }

    @Test
    void updateCustomer() throws Exception {
        mockMvc.perform(authorized(put("/api/v1/customer/7"), CUSTOMER_JSON)).andExpect(status().isOk());

        verify(customerService).updateCustomer(7, CUSTOMER);
    }

    @Test
    void updateAddress() throws Exception {
        mockMvc.perform(authorized(put("/api/v1/customer/address/7"), """
                {"addressLine1": "Line1", "addressLine2": "Line2", "addressLine3": "Line3",
                 "state": "Karnataka", "country": "India", "postalCode": "560064"}
                """)).andExpect(status().isOk());

        verify(customerService).updateAddress(7, ADDRESS);
    }

    @Test
    void updateContactDetails() throws Exception {
        mockMvc.perform(authorized(put("/api/v1/customer/contact/7"), """
                {"mobilePhoneNumber": "+910000000001", "daytimePhoneNumber": "+910000000002",
                 "eveningPhoneNumber": "+910000000003"}
                """)).andExpect(status().isOk());

        verify(customerService).updateContactDetails(7, CONTACT);
    }

    @Test
    void unknownCustomerIsNotFound() throws Exception {
        doThrow(new CustomerNotFoundException(7)).when(customerService).updateCustomer(7, CUSTOMER);

        mockMvc.perform(authorized(put("/api/v1/customer/7"), CUSTOMER_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("failure"));
    }

    @Test
    void unexpectedErrorDoesNotLeakDetails() throws Exception {
        when(customerService.createCustomer(CUSTOMER)).thenThrow(new IllegalStateException("db password is x"));

        mockMvc.perform(authorized(post("/api/v1/customer"), CUSTOMER_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    void malformedJsonIsBadRequest() throws Exception {
        mockMvc.perform(authorized(post("/api/v1/customer"), "{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("failure"));
    }

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/customer").contentType(MediaType.APPLICATION_JSON).content(CUSTOMER_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(customerService);
    }

    @Test
    void requestWithInvalidTokenIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/customer").header("Authorization", "Bearer not-a-token")
                        .contentType(MediaType.APPLICATION_JSON).content(CUSTOMER_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(customerService);
    }

    @Test
    void correctCredentialsGiveToken() throws Exception {
        authenticate("clubcardAdminUser", "password")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        authenticate("clubcardAdminUser", "wrong")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("INVALID_CREDENTIALS"));
    }

    @Test
    void unknownUserIsUnauthorized() throws Exception {
        authenticate("nobody", "password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("INVALID_CREDENTIALS"));
    }

    private ResultActions authenticate(String user, String password)
            throws Exception {
        return mockMvc.perform(post("/authenticate").contentType(MediaType.APPLICATION_JSON).content("""
                {"username": "%s", "password": "%s"}
                """.formatted(user, password)));
    }

    private MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder request, String json) {
        return request.header("Authorization", "Bearer " + tokenService.generateToken("clubcardAdminUser"))
                .contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
