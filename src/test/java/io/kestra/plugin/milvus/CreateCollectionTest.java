package io.kestra.plugin.milvus;

import io.kestra.core.junit.annotations.KestraTest;
import io.kestra.core.models.property.Property;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import io.kestra.core.runners.RunContext;
import io.kestra.core.runners.RunContextFactory;

import jakarta.inject.Inject;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * This test will only test the main task, this allow you to send any input
 * parameters to your task and test the returning behaviour easily.
 */
@KestraTest
class CreateCollectionTest {
    @Inject
    private RunContextFactory runContextFactory;

    @Test
    void should_throw_exception_when_cluster_endpoint_not_exist() throws Exception {
        RunContext runContext = runContextFactory.of(Map.of());

        CreateCollection task = CreateCollection.builder()
            .token(Property.ofValue("root:Milvus"))
            .collectionName(Property.ofValue("collection"))
            .collectionName(Property.ofValue("table"))
            .build();

        assertThrows(IllegalArgumentException.class, () -> task.run(runContext));
    }

}
