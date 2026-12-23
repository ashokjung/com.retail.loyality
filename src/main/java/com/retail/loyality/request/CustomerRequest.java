package com.retail.loyality.request;

import com.retail.loyality.enums.Gender;
import com.retail.loyality.models.Customer;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;

import java.time.LocalDate;

/** Customer data sent by clients. The id is never taken from the body. */
public record CustomerRequest(
        String firstName,
        String lastName,
        int age,
        LocalDate dateOfbirth,
        Gender gender,
        CustomerAddress customerAddress,
        CustomerContactDetails customerContactDetails) {

    public Customer toCustomer(long customerId) {
        return new Customer(customerId, firstName, lastName, age, dateOfbirth, gender, customerAddress,
                customerContactDetails);
    }
}
