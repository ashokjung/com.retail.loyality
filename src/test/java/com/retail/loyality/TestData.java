package com.retail.loyality;

import com.retail.loyality.enums.Gender;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;
import com.retail.loyality.request.CustomerRequest;

import java.time.LocalDate;

public final class TestData {

    public static final CustomerAddress ADDRESS =
            new CustomerAddress("Line1", "Line2", "Line3", "Karnataka", "India", "560064");
    public static final CustomerContactDetails CONTACT =
            new CustomerContactDetails("+910000000001", "+910000000002", "+910000000003");
    public static final CustomerRequest CUSTOMER = new CustomerRequest(
            "FirstName", "LastName", 30, LocalDate.of(1990, 5, 17), Gender.MALE, ADDRESS, CONTACT);

    public static final String CUSTOMER_JSON = """
            {
              "firstName": "FirstName",
              "lastName": "LastName",
              "age": 30,
              "dateOfbirth": "1990-05-17",
              "gender": "MALE",
              "customerAddress": {
                "addressLine1": "Line1", "addressLine2": "Line2", "addressLine3": "Line3",
                "state": "Karnataka", "country": "India", "postalCode": "560064"
              },
              "customerContactDetails": {
                "mobilePhoneNumber": "+910000000001",
                "daytimePhoneNumber": "+910000000002",
                "eveningPhoneNumber": "+910000000003"
              }
            }
            """;

    private TestData() {
    }
}
