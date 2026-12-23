package com.retail.loyality.repository;

import com.retail.loyality.models.Customer;
import com.retail.loyality.models.CustomerAddress;
import com.retail.loyality.models.CustomerContactDetails;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

class CustomerUpdatesImpl implements CustomerUpdates {

    private final MongoOperations mongoOperations;

    CustomerUpdatesImpl(MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    @Override
    public boolean replaceExisting(Customer customer) {
        return mongoOperations.replace(byId(customer.customerId()), customer).getMatchedCount() > 0;
    }

    @Override
    public boolean updateAddress(long customerId, CustomerAddress address) {
        return set(customerId, "customerAddress", address);
    }

    @Override
    public boolean updateContactDetails(long customerId, CustomerContactDetails contactDetails) {
        return set(customerId, "customerContactDetails", contactDetails);
    }

    private boolean set(long customerId, String field, Object value) {
        return mongoOperations.updateFirst(byId(customerId), Update.update(field, value), Customer.class)
                .getMatchedCount() > 0;
    }

    private static Query byId(long customerId) {
        return query(where("_id").is(customerId));
    }
}
