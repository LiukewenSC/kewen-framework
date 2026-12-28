package com.cu.framework.sample;

import com.cu.framework.sample.model.MeetingRoomResp;
import com.cu.framework.sample.model.MeetingRoomResult;
import com.cu.framework.sample.model.MeetingRoomUpdateReq;
import com.cu.framework.sample.model.SampleBusinessResp;
import com.cu.framework.sample.mp.entity.MeetingRoom;
import com.cu.framework.sample.mp.entity.SampleBusiness;
import org.junit.Assert;
import org.junit.Test;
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
        Assert.assertTrue(MeetingRoomResp.class.isRecord());
        Assert.assertTrue(MeetingRoomResult.class.isRecord());
        Assert.assertTrue(MeetingRoomUpdateReq.class.isRecord());
        Set<String> entityFields = fieldNames(new MeetingRoom());
        Assert.assertEquals(entityFields, fieldNamesOf(MeetingRoomResp.class));
        Set<String> expectedResult = new TreeSet<>(entityFields);
        expectedResult.add("authObject");
        Assert.assertEquals(expectedResult, fieldNamesOf(MeetingRoomResult.class));
        Set<String> expectedUpdate = new TreeSet<>(expectedResult);
        expectedUpdate.add("dataIds");
        Assert.assertEquals(expectedUpdate, fieldNamesOf(MeetingRoomUpdateReq.class));
    }

    @Test
    public void sampleBusinessResponseMatchesOriginalEntityFields() throws Exception {
        Assert.assertTrue(SampleBusinessResp.class.isRecord());
        Set<String> expected = new TreeSet<>(fieldNames(new SampleBusiness()));
        expected.remove("deleted");
        expected.add("isDeleted");
        Assert.assertEquals(expected, fieldNamesOf(SampleBusinessResp.class));
    }

    private Set<String> fieldNames(Object value) throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(value));
        Set<String> fields = new TreeSet<>();
        fields.addAll(node.propertyNames());
        return fields;
    }

    private Set<String> fieldNamesOf(Class<?> type) throws Exception {
        Object value;
        if (type.isRecord()) {
            Class<?>[] componentTypes = java.util.Arrays.stream(type.getRecordComponents())
                    .map(java.lang.reflect.RecordComponent::getType)
                    .toArray(Class<?>[]::new);
            value = type.getDeclaredConstructor(componentTypes).newInstance(new Object[componentTypes.length]);
        } else {
            value = type.getDeclaredConstructor().newInstance();
        }
        return fieldNames(value);
    }
}
