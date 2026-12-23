package com.retail.loyality.controller;

import com.retail.loyality.config.Endpoints;
import com.retail.loyality.config.OpenApiConfig;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;
import com.retail.loyality.request.CustomerRequest;
import com.retail.loyality.response.CustomerResponse;
import com.retail.loyality.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = Endpoints.CUSTOMERS, produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Customer", description = "Operations related to customers")
@SecurityRequirement(name = OpenApiConfig.JWT_SCHEME)
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "Add new customer")
    @PostMapping
    public CustomerResponse addCustomer(@RequestBody CustomerRequest request) {
        var customerId = customerService.createCustomer(request);
        return CustomerResponse.success("Customer created Successfully", customerId);
    }

    @Operation(summary = "Update existing customer")
    @PutMapping(Endpoints.CUSTOMER_BY_ID)
    public CustomerResponse updateCustomer(@PathVariable long customerId, @RequestBody CustomerRequest request) {
        customerService.updateCustomer(customerId, request);
        return CustomerResponse.success("Customer Updated Successfully", customerId);
    }

    @Operation(summary = "Update customer address")
    @PutMapping(Endpoints.CUSTOMER_ADDRESS)
    public CustomerResponse updateCustomerAddress(@PathVariable long customerId,
                                                  @RequestBody CustomerAddress address) {
        customerService.updateAddress(customerId, address);
        return CustomerResponse.success("Customer Address Updated Successfully", customerId);
    }

    @Operation(summary = "Update customer contact details")
    @PutMapping(Endpoints.CUSTOMER_CONTACT)
    public CustomerResponse updateCustomerContactDetails(@PathVariable long customerId,
                                                         @RequestBody CustomerContactDetails contactDetails) {
        customerService.updateContactDetails(customerId, contactDetails);
        return CustomerResponse.success("Customer Contact Updated Successfully", customerId);
    }
}
