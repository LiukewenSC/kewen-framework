package com.cu.framework.auth.sample;

import com.cu.framework.auth.sample.model.MeetingRoomResp;
import com.cu.framework.auth.sample.model.MeetingRoomResult;
import com.cu.framework.auth.sample.model.MeetingRoomUpdateReq;
import com.cu.framework.auth.sample.model.TestauthAnnotationBusinessResp;
import com.cu.framework.auth.sample.mp.entity.MeetingRoom;
import com.cu.framework.auth.sample.mp.entity.TestauthAnnotationBusiness;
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
    public void meetingRoomModelsMatchOriginalResponseFields() throws Exception {
        Set<String> entityFields = fieldNames(new MeetingRoom());
        Assertions.assertEquals(entityFields, fieldNames(new MeetingRoomResp()));
        Set<String> expectedResult = new TreeSet<>(entityFields);
        expectedResult.add("authObject");
        Assertions.assertEquals(expectedResult, fieldNames(new MeetingRoomResult()));
        Set<String> expectedUpdate = new TreeSet<>(expectedResult);
        expectedUpdate.add("dataIds");
        Assertions.assertEquals(expectedUpdate, fieldNames(new MeetingRoomUpdateReq()));
    }

    @Test
    public void businessResponseMatchesOriginalEntityFields() throws Exception {
        Set<String> expected = new TreeSet<>(fieldNames(new TestauthAnnotationBusiness()));
        expected.remove("deleted");
        expected.add("isDeleted");
        Assertions.assertEquals(expected, fieldNames(new TestauthAnnotationBusinessResp()));
    }

    private Set<String> fieldNames(Object value) throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(value));
        Set<String> fields = new TreeSet<>();
        fields.addAll(node.propertyNames());
        return fields;
    }
}
