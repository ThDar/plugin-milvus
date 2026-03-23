package io.kestra.plugin.milvus;

import io.kestra.core.models.annotations.Plugin;
import io.kestra.core.models.property.Property;
import io.kestra.core.models.tasks.VoidOutput;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import io.milvus.v2.service.collection.request.AddFieldReq;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.GetLoadStateReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.StringUtils;
import io.kestra.core.models.tasks.RunnableTask;
import io.kestra.core.models.tasks.Task;
import io.kestra.core.runners.RunContext;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

@SuperBuilder
@ToString
@EqualsAndHashCode
@Getter
@NoArgsConstructor
@Schema(
    title = "Create Collection",
    description = "Full description of this task"
)
@Plugin(
    examples = {
        @io.kestra.core.models.annotations.Example(
            title = "Create Collection"
        )
    }
)
public class CreateCollection extends Task implements RunnableTask<VoidOutput> {
    @Schema(
        title = "End point de cluster"
    )
    private Property<String> clusterEndpoint;
    @Schema(title = "token")
    private Property<String> token;
    @Schema(title = "list des noms des champs")
    private Property<List<String>> fieldsNames;
    @Schema(title = "nom de la collection")
    private Property<String> collectionName;

    @Override
    public VoidOutput run(RunContext runContext) throws Exception {
        Logger logger = runContext.logger();

        String cluster = runContext.render(clusterEndpoint).as(String.class).orElseThrow(() -> new IllegalArgumentException("le champ clusterEndpoint est obligatoire"));
        String tokenValue = runContext.render(token).as(String.class).orElseThrow(() -> new IllegalArgumentException("le champ token est obligatoire"));
        String collection = runContext.render(collectionName).as(String.class).orElseThrow(() -> new IllegalArgumentException("le champ collectionName est obligatoire"));
        List<String> fields = runContext.render(fieldsNames).asList(String.class);
        try {
            MilvusClientV2 client = MilvusClientCreation.create(cluster, tokenValue);

            CreateCollectionReq.CollectionSchema schema = client.createSchema();

            schema.addField(AddFieldReq.builder()
                .fieldName("my_id")
                .dataType(DataType.Int64)
                .isPrimaryKey(true)
                .autoID(false)
                .build());

            if (!fields.isEmpty()) {
                for (String name : fields) {
                    schema.addField(AddFieldReq.builder()
                        .fieldName(name)
                        .dataType(DataType.VarChar)
                        .maxLength(512)
                        .build());
                }
            }
            IndexParam indexParamForIdField = IndexParam.builder()
                .fieldName("my_id")
                .indexType(IndexParam.IndexType.AUTOINDEX)
                .build();

            List<IndexParam> indexParams = new ArrayList<>();
            indexParams.add(indexParamForIdField);

            CreateCollectionReq customizedSetupReq1 = CreateCollectionReq.builder()
                .collectionName(collection)
                .collectionSchema(schema)
                .indexParams(indexParams)
                .build();

            client.createCollection(customizedSetupReq1);
            logger.info("collection created");
        } catch (Exception e) {
            logger.error(e.getMessage());
        }

        return null;
    }

    /**
     * Input or Output can be nested as you need
     */
    @Builder
    @Getter
    public static class Output implements io.kestra.core.models.tasks.Output {
        @Schema(title = "Message descriptif sur l'etat de la collection")
        private final String child;
    }

}
