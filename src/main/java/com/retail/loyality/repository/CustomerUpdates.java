package com.retail.loyality.repository;

import com.retail.loyality.models.Customer;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;

/** Atomic updates of an existing customer. Each returns {@code false} if there is no such customer. */
public interface CustomerUpdates {

    boolean replaceExisting(Customer customer);

    boolean updateAddress(long customerId, CustomerAddress address);

    boolean updateContactDetails(long customerId, CustomerContactDetails contactDetails);
}
