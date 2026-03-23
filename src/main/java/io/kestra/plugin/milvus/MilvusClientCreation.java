package io.kestra.plugin.milvus;

import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;

public class MilvusClientCreation {

    public static MilvusClientV2 create(String uri, String token) {
        ConnectConfig config = ConnectConfig.builder()
            .uri(uri)
            .token(token)
            .build();

        return new MilvusClientV2(config);
    }
}
