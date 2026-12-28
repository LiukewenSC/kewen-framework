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
        Assertions.assertTrue(AssetResp.class.isRecord());
        Assertions.assertEquals(fieldNames(new Asset()), recordFields(AssetResp.class));
        Assertions.assertEquals(fieldNames(new WorkOrder()), recordFields(WorkOrderResp.class));
        Assertions.assertEquals(fieldNames(new MenuApiPO()), recordFields(MenuApiPOResp.class));
        Assertions.assertEquals(fieldNames(new AuthDataRow()), recordFields(AuthDataRowResp.class));
        Assertions.assertEquals(fieldNames(new TableCount()), recordFields(TableCountResp.class));
        Assertions.assertEquals(fieldNames(new ExecutionLog()), recordFields(ExecutionLogResp.class));
    }

    private Set<String> fieldNames(Object value) throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(value));
        Set<String> fields = new TreeSet<>();
        fields.addAll(node.propertyNames());
        return fields;
    }

    private Set<String> recordFields(Class<?> type) {
        Set<String> fields = new TreeSet<>();
        for (java.lang.reflect.RecordComponent component : type.getRecordComponents()) {
            fields.add(component.getName());
        }
        return fields;
    }
}
