package com.retail.loyality.models;

import com.retail.loyality.enums.Gender;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "Customer")
public record Customer(
        @Id long customerId,
        String firstName,
        String lastName,
        int age,
        LocalDate dateOfbirth,
        Gender gender,
        CustomerAddress customerAddress,
        CustomerContactDetails customerContactDetails) {

    public static final String SEQUENCE_NAME = "users_sequence";

    public Customer {
        gender = gender == null ? Gender.UNKNOWN : gender;
    }
}
