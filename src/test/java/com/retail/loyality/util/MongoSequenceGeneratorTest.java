package com.retail.loyality.util;

import com.retail.loyality.vo.DatabaseSequence;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MongoSequenceGeneratorTest {

    @Mock
    private MongoOperations mongoOperations;
    @InjectMocks
    private MongoSequenceGenerator generator;

    @Test
    void returnsNextValue() {
        when(mongoOperations.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class),
                eq(DatabaseSequence.class))).thenReturn(new DatabaseSequence("seq", 42));

        assertThat(generator.generateSequence("seq")).isEqualTo(42);
    }

    @Test
    void failsRatherThanReusingAnIdWhenThereIsNoValue() {
        assertThatIllegalStateException().isThrownBy(() -> generator.generateSequence("seq"));
    }
}
