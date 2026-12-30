package com.cu.framework.dict;

import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;

import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.dict.mp.service.SysDictValueMpService;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 默认字典值策略测试：开放类型支持、upsert 覆盖语义、批量查询与各维度删除
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DefaultDictValueStrategyTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    private static DefaultDictValueStrategy strategy(List<SysDictValue> rows) {
        SysDictValueMpService valueService = DictTestSupport.valueService(rows);
        return new DefaultDictValueStrategy(valueService);
    }

    @Test
    public void supportsAnyNonBlankType() {
        DefaultDictValueStrategy strategy = strategy(new ArrayList<>());
        Assert.assertTrue(strategy.supports("USER"));
        Assert.assertTrue(strategy.supports("DEPT"));
        Assert.assertTrue(strategy.supports("ROLE"));
        Assert.assertTrue("开放类型：任意非空类型由默认策略处理", strategy.supports("ORDER"));
        Assert.assertTrue(strategy.supports("PROJECT"));
        Assert.assertFalse(strategy.supports(" "));
        Assert.assertFalse(strategy.supports(null));
    }

    @Test
    public void saveInsertsThenUpdatesSameDictTargetPair() {
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy strategy = strategy(rows);

        strategy.save(1L, 100L, "A001");
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("A001", rows.get(0).getTargetValue());
        Assert.assertEquals("A001", strategy.getValue(1L, 100L));

        strategy.save(1L, 100L, "A002");
        Assert.assertEquals("同一 (dict_id, target_id) 只保留一行", 1, rows.size());
        Assert.assertEquals("A002", rows.get(0).getTargetValue());
        Assert.assertEquals("A002", strategy.getValue(1L, 100L));
        Assert.assertNull(strategy.getValue(2L, 100L));
    }

    @Test
    public void listValuesReturnsNestedTargetThenDictMapping() {
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy strategy = strategy(rows);
        strategy.save(1L, 100L, "A");
        strategy.save(2L, 100L, "B");
        strategy.save(1L, 200L, "C");

        Map<Long, Map<Long, String>> all = strategy.listValues(Arrays.asList(1L, 2L), Arrays.asList(100L, 200L));
        Assert.assertEquals(2, all.size());
        Assert.assertEquals("A", all.get(100L).get(1L));
        Assert.assertEquals("B", all.get(100L).get(2L));
        Assert.assertEquals("C", all.get(200L).get(1L));

        Map<Long, Map<Long, String>> partial = strategy.listValues(Collections.singletonList(1L), Collections.singletonList(200L));
        Assert.assertEquals(1, partial.size());
        Assert.assertEquals(Collections.singletonMap(1L, "C"), partial.get(200L));
        Assert.assertTrue(strategy.listValues(null, Collections.singletonList(100L)).isEmpty());
        Assert.assertTrue(strategy.listValues(Collections.singletonList(1L), Collections.emptyList()).isEmpty());
    }

    @Test
    public void deleteRemovesSinglePairByDictAndByTarget() {
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy strategy = strategy(rows);
        strategy.save(1L, 100L, "A");
        strategy.save(2L, 100L, "B");
        strategy.save(1L, 200L, "C");

        strategy.delete(1L, 100L);
        Assert.assertEquals(2, rows.size());
        Assert.assertNull(strategy.getValue(1L, 100L));
        Assert.assertEquals("B", strategy.getValue(2L, 100L));

        strategy.deleteByDict(2L);
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("C", rows.get(0).getTargetValue());

        strategy.deleteByTarget(200L);
        Assert.assertTrue(rows.isEmpty());
    }

    @Test
    public void deleteWithNullIdsIsNoOp() {
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy strategy = strategy(rows);
        strategy.save(1L, 100L, "A");

        strategy.delete(null, 100L);
        strategy.delete(1L, null);
        strategy.deleteByDict(null);
        strategy.deleteByTarget(null);

        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());
    }
}
