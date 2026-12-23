package com.retail.loyality.util;

import com.retail.loyality.vo.DatabaseSequence;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import static org.springframework.data.mongodb.core.FindAndModifyOptions.options;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Component
public class MongoSequenceGenerator {

    private final MongoOperations mongoOperations;

    public MongoSequenceGenerator(MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    public long generateSequence(String name) {
        var counter = mongoOperations.findAndModify(query(where("_id").is(name)), new Update().inc("seq", 1),
                options().returnNew(true).upsert(true), DatabaseSequence.class);
        if (counter == null) {
            throw new IllegalStateException("MongoDB returned no value for sequence " + name);
        }
        return counter.seq();
    }
}
