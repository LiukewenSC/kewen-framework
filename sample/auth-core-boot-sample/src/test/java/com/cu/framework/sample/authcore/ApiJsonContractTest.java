package com.cu.framework.sample.authcore;

import com.cu.framework.sample.authcore.entity.Asset;
import com.cu.framework.sample.authcore.entity.AuthDataRow;
import com.cu.framework.sample.authcore.entity.ExecutionLog;
import com.cu.framework.sample.authcore.entity.MenuApiPO;
import com.cu.framework.sample.authcore.entity.TableCount;
import com.cu.framework.sample.authcore.entity.WorkOrder;
import com.cu.framework.sample.authcore.model.AssetResp;
import com.cu.framework.sample.authcore.model.AuthDataRowResp;
import com.cu.framework.sample.authcore.model.ExecutionLogResp;
import com.cu.framework.sample.authcore.model.MenuApiPOResp;
import com.cu.framework.sample.authcore.model.TableCountResp;
import com.cu.framework.sample.authcore.model.WorkOrderResp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;
import java.util.TreeSet;

/**
 * Response model JSON compatibility test.
 *
 * @author kewen
 * @since 2026-12-26
 */
public class ApiJsonContractTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void responseModelsMatchOriginalEntityResponseFields() throws Exception {
        Assertions.assertEquals(fieldNames(new Asset()), fieldNames(new AssetResp()));
        Assertions.assertEquals(fieldNames(new WorkOrder()), fieldNames(new WorkOrderResp()));
        Assertions.assertEquals(fieldNames(new MenuApiPO()), fieldNames(new MenuApiPOResp()));
        Assertions.assertEquals(fieldNames(new AuthDataRow()), fieldNames(new AuthDataRowResp()));
        Assertions.assertEquals(fieldNames(new TableCount()), fieldNames(new TableCountResp()));
        Assertions.assertEquals(fieldNames(new ExecutionLog()), fieldNames(new ExecutionLogResp()));
    }

    private Set<String> fieldNames(Object value) throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(value));
        Set<String> fields = new TreeSet<>();
        fields.addAll(node.propertyNames());
        return fields;
    }
}
