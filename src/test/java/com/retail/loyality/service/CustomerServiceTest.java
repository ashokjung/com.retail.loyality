package com.retail.loyality.service;

import com.retail.loyality.exception.CustomerNotFoundException;
import com.retail.loyality.models.Customer;
import com.retail.loyality.repository.CustomerRepository;
import com.retail.loyality.util.MongoSequenceGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.retail.loyality.TestData.ADDRESS;
import static com.retail.loyality.TestData.CONTACT;
import static com.retail.loyality.TestData.CUSTOMER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final long ID = 123L;

    @Mock
    private CustomerRepository repository;
    @Mock
    private MongoSequenceGenerator sequenceGenerator;
    @InjectMocks
    private CustomerService service;

    @Test
    void createStoresCustomerUnderGeneratedId() {
        when(sequenceGenerator.generateSequence(Customer.SEQUENCE_NAME)).thenReturn(ID);

        assertThat(service.createCustomer(CUSTOMER)).isEqualTo(ID);

        verify(repository).insert(CUSTOMER.toCustomer(ID));
    }

    @Test
    void updatesSucceedForExistingCustomer() {
        when(repository.replaceExisting(CUSTOMER.toCustomer(ID))).thenReturn(true);
        when(repository.updateAddress(ID, ADDRESS)).thenReturn(true);
        when(repository.updateContactDetails(ID, CONTACT)).thenReturn(true);

        assertThatNoException().isThrownBy(() -> {
            service.updateCustomer(ID, CUSTOMER);
            service.updateAddress(ID, ADDRESS);
            service.updateContactDetails(ID, CONTACT);
        });
    }

    @Test
    void updateOfUnknownCustomerFails() {
        assertThatExceptionOfType(CustomerNotFoundException.class)
                .isThrownBy(() -> service.updateCustomer(ID, CUSTOMER)).withMessageContaining("123");
    }

    @Test
    void addressUpdateOfUnknownCustomerFails() {
        assertThatExceptionOfType(CustomerNotFoundException.class)
                .isThrownBy(() -> service.updateAddress(ID, ADDRESS));
    }

    @Test
    void contactUpdateOfUnknownCustomerFails() {
        assertThatExceptionOfType(CustomerNotFoundException.class)
                .isThrownBy(() -> service.updateContactDetails(ID, CONTACT));
    }
}
