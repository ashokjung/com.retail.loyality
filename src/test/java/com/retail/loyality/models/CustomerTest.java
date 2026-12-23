package com.retail.loyality.models;

import com.retail.loyality.enums.Gender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerTest {

    @Test
    void missingGenderBecomesUnknown() {
        assertThat(withGender(null).gender()).isEqualTo(Gender.UNKNOWN);
    }

    @ParameterizedTest
    @EnumSource(Gender.class)
    void givenGenderIsKept(Gender gender) {
        assertThat(withGender(gender).gender()).isEqualTo(gender);
    }

    private static Customer withGender(Gender gender) {
        return new Customer(1, "FirstName", "LastName", 30, null, gender, null, null);
    }
}
