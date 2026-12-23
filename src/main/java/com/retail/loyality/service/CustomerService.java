package com.retail.loyality.service;

import com.retail.loyality.exception.CustomerNotFoundException;
import com.retail.loyality.models.Customer;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;
import com.retail.loyality.repository.CustomerRepository;
import com.retail.loyality.request.CustomerRequest;
import com.retail.loyality.util.MongoSequenceGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final MongoSequenceGenerator sequenceGenerator;

    public CustomerService(CustomerRepository customerRepository, MongoSequenceGenerator sequenceGenerator) {
        this.customerRepository = customerRepository;
        this.sequenceGenerator = sequenceGenerator;
    }

    /** Creates the customer and returns its generated id. */
    public long createCustomer(CustomerRequest request) {
        var customerId = sequenceGenerator.generateSequence(Customer.SEQUENCE_NAME);
        customerRepository.insert(request.toCustomer(customerId));
        LOG.info("Created customer {}", customerId);
        return customerId;
    }

    public void updateCustomer(long customerId, CustomerRequest request) {
        requireFound(customerRepository.replaceExisting(request.toCustomer(customerId)), customerId);
        LOG.info("Updated customer {}", customerId);
    }

    public void updateAddress(long customerId, CustomerAddress address) {
        requireFound(customerRepository.updateAddress(customerId, address), customerId);
        LOG.info("Updated address of customer {}", customerId);
    }

    public void updateContactDetails(long customerId, CustomerContactDetails contactDetails) {
        requireFound(customerRepository.updateContactDetails(customerId, contactDetails), customerId);
        LOG.info("Updated contact details of customer {}", customerId);
    }

    private static void requireFound(boolean found, long customerId) {
        if (!found) {
            throw new CustomerNotFoundException(customerId);
        }
    }
}
