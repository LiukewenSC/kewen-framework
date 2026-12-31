package com.cu.framework.boot.dict.config;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.mask.DictMaskStrategy;
import com.cu.framework.dict.service.DictPlainValueService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.strategy.value.DictValueStrategy;
import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
import com.cu.framework.dict.mp.service.SysDictValueMpService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 字典 starter 装配测试：无 auth、无 TextCipher 可启动；不注册管理 Controller；扩展 Bean 生效
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictAutoConfigurationTest {

    private static final Pattern SET_PATTERN =
            Pattern.compile("(\\w+)\\s*=\\s*#\\{ew\\.paramNameValuePairs\\.(\\w+)}");

    @BeforeAll
    public static void initTableInfo() {
        for (Class<?> type : new Class<?>[]{SysDictDefine.class, SysDictValue.class}) {
            if (TableInfoHelper.getTableInfo(type) == null) {
                TableInfoHelper.initTableInfo(
                        new MapperBuilderAssistant(new MybatisConfiguration(), ""), type);
            }
        }
    }

    private static ApplicationContextRunner runner(InMemoryDictStore store) {
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(DictAutoConfiguration.class))
                .withBean(SysDictDefineMpService.class, store::defineService)
                .withBean(SysDictValueMpService.class, store::valueService);
    }

    @Test
    public void startsWithoutAuthOrCipherAndProvidesServicesWithoutController() {
        InMemoryDictStore store = new InMemoryDictStore();
        runner(store).run(context -> {
            assertNullStartupFailure(context.getStartupFailure());
            assertNotNull(context.getBean(DictDefineService.class));
            assertNotNull(context.getBean(DictValueService.class));
            assertNotNull(context.getBean(DictMaskService.class));
            assertNotNull(context.getBean(DictTypeService.class));
            assertNotNull(context.getBean(DictPlainValueService.class));
            assertFalse(context.containsBean("textCipher"), "未引入 basic starter 时不应强制提供 TextCipher");
            assertTrue(context.getBeansWithAnnotation(RestController.class).isEmpty());
            assertTrue(context.getBeansWithAnnotation(Controller.class).isEmpty());

            DictDefineService defines = context.getBean(DictDefineService.class);
            DictValueService values = context.getBean(DictValueService.class);
            assertTrue(defines.add(new DictDefineAddReq("ORDER", "channel", "订单渠道", "TEXT", 32,
                    null, null, null, null, null, null, null)));
            values.replaceValues("ORDER", 101L, Map.of("channel", "ONLINE"));
            assertEquals("ONLINE", values.mapValuesByTarget("ORDER", 101L, List.of("channel"))
                    .get("channel"));
            assertEquals("ONLINE", context.getBean(DictPlainValueService.class)
                    .mapPlainValuesByTarget("ORDER", 101L, List.of("channel")).get("channel"));
        });
    }

    @Test
    public void builtInPasswordMaskRuleIsRegistered() {
        InMemoryDictStore store = new InMemoryDictStore();
        runner(store).run(context -> {
            assertNullStartupFailure(context.getStartupFailure());
            DictMaskService masks = context.getBean(DictMaskService.class);
            DictMaskConfig passwordConfig = masks.normalize(new DictMaskConfig(" password ", null, null));
            assertEquals(new DictMaskConfig("PASSWORD", null, null), passwordConfig);
            assertEquals("******", masks.mask(passwordConfig, "abc123"));
            assertThrows(BizException.class,
                    () -> masks.normalize(new DictMaskConfig("PASSWORD", 1, null)));
        });
    }

    @Test
    public void missingCipherFailsClosedOnlyForEncryptedOperations() {
        InMemoryDictStore store = new InMemoryDictStore();
        runner(store).run(context -> {
            assertNullStartupFailure(context.getStartupFailure());
            DictDefineService defines = context.getBean(DictDefineService.class);
            DictValueService values = context.getBean(DictValueService.class);

            assertTrue(defines.add(new DictDefineAddReq("ORDER", "note", "备注", "TEXT", 32,
                    null, null, null, null, null, null, null)));
            values.replaceValues("ORDER", 1L, Map.of("note", "plain"));
            assertEquals("plain", values.mapValuesByTarget("ORDER", 1L, List.of("note")).get("note"));

            assertTrue(defines.add(new DictDefineAddReq("ORDER", "secret", "密文", "TEXT", 32,
                    null, null, true, null, null, null, null)));
            BizException ex = assertThrows(BizException.class,
                    () -> values.replaceValues("ORDER", 1L, Map.of("secret", "sensitive")));
            assertTrue(ex.getMessage().contains("加密服务未配置"));
        });
    }

    @Test
    public void customStrategyCipherAndMaskRuleBeansAreCollected() {
        InMemoryDictStore store = new InMemoryDictStore();
        AtomicInteger customSaves = new AtomicInteger();
        DictValueStrategy customOrderStrategy = new DictValueStrategy() {
            private final Map<Long, Map<Long, String>> values = new LinkedHashMap<>();

            @Override
            public boolean supports(String type) {
                return "ORDER".equals(type);
            }

            @Override
            public Map<Long, Map<Long, String>> listValues(Collection<Long> dictIds, Collection<Long> targetIds) {
                Map<Long, Map<Long, String>> result = new LinkedHashMap<>();
                for (Long targetId : targetIds) {
                    Map<Long, String> targetValues = values.get(targetId);
                    if (targetValues == null) {
                        continue;
                    }
                    Map<Long, String> filtered = new LinkedHashMap<>();
                    for (Map.Entry<Long, String> entry : targetValues.entrySet()) {
                        if (dictIds == null || dictIds.contains(entry.getKey())) {
                            filtered.put(entry.getKey(), entry.getValue());
                        }
                    }
                    if (!filtered.isEmpty()) {
                        result.put(targetId, filtered);
                    }
                }
                return result;
            }

            @Override
            public String getValue(Long dictId, Long targetId) {
                Map<Long, String> targetValues = values.get(targetId);
                return targetValues == null ? null : targetValues.get(dictId);
            }

            @Override
            public void save(Long dictId, Long targetId, String value) {
                customSaves.incrementAndGet();
                values.computeIfAbsent(targetId, key -> new LinkedHashMap<>()).put(dictId, value);
            }

            @Override
            public void delete(Long dictId, Long targetId) {
                Map<Long, String> targetValues = values.get(targetId);
                if (targetValues != null) {
                    targetValues.remove(dictId);
                }
            }

            @Override
            public void deleteByDict(Long dictId) {
                for (Map<Long, String> targetValues : values.values()) {
                    targetValues.remove(dictId);
                }
            }

            @Override
            public void deleteByTarget(Long targetId) {
                values.remove(targetId);
            }
        };
        TextCipher customCipher = new TextCipher() {
            @Override
            public String encrypt(String plaintext) {
                return "cipher:" + plaintext;
            }

            @Override
            public String decrypt(String ciphertext) {
                return ciphertext.substring("cipher:".length());
            }
        };
        DictMaskStrategy bankCardStrategy = new DictMaskStrategy() {
            @Override
            public String type() {
                return "BANK_CARD";
            }

            @Override
            public DictMaskConfig normalize(DictMaskConfig maskConfig) {
                return new DictMaskConfig(type(), null, null);
            }

            @Override
            public String mask(DictMaskConfig maskConfig, String value) {
                return "****" + value.substring(value.length() - 4);
            }
        };
        runner(store)
                .withBean(TextCipher.class, () -> customCipher)
                .withBean("customOrderStrategy", DictValueStrategy.class, () -> customOrderStrategy)
                .withBean("bankCardMaskStrategy", DictMaskStrategy.class, () -> bankCardStrategy)
                .run(context -> {
                    assertNullStartupFailure(context.getStartupFailure());
                    DictDefineService defines = context.getBean(DictDefineService.class);
                    DictValueService values = context.getBean(DictValueService.class);
                    DictMaskService masks = context.getBean(DictMaskService.class);
                    assertEquals(1, context.getBeansOfType(DefaultDictValueStrategy.class).size());

                    DictMaskConfig bankCardConfig = masks.normalize(new DictMaskConfig(" bank_card ", null, null));
                    assertEquals(new DictMaskConfig("BANK_CARD", null, null), bankCardConfig);
                    assertEquals("****1234", masks.mask(bankCardConfig, "6222021234561234"));

                    assertTrue(defines.add(new DictDefineAddReq("ORDER", "channel", "订单渠道", "TEXT", 32,
                            null, null, false, null, null, null, null)));
                    values.replaceValues("ORDER", 9L, Map.of("channel", "ONLINE"));
                    assertEquals(1, customSaves.get());
                    assertEquals("ONLINE", values.mapValuesByTarget("ORDER", 9L, List.of("channel"))
                            .get("channel"));

                    assertTrue(defines.add(new DictDefineAddReq("ORDER", "secret", "密文", "TEXT", 32,
                            null, null, true, null, null, "secret-default", null)));
                    assertEquals("cipher:secret-default", store.defines.get(1).getDefaultValue());
                    assertEquals("secret-default", defines.list("ORDER").get(1).defaultValue());
                });
    }

    @Test
    public void scanConfigScansOnlyDictionaryPersistencePackagesAndImportsFileListsConfigs()
            throws Exception {
        MapperScan mapperScan = DictScanConfig.class.getAnnotation(MapperScan.class);
        assertNotNull(mapperScan);
        assertEquals(List.of("com.cu.framework.dict.mp.mapper"), List.of(mapperScan.value()));
        ComponentScan componentScan = DictScanConfig.class.getAnnotation(ComponentScan.class);
        assertNotNull(componentScan);
        assertEquals(List.of("com.cu.framework.dict.mp.service.impl"), List.of(componentScan.value()));
        assertNotNull(DictScanConfig.class.getAnnotation(org.springframework.boot.autoconfigure.AutoConfiguration.class));
        assertNotNull(DictAutoConfiguration.class.getAnnotation(org.springframework.boot.autoconfigure.AutoConfiguration.class));

        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream("META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports")) {
            assertNotNull(in);
            String imports = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(imports.contains(DictScanConfig.class.getName()));
            assertTrue(imports.contains(DictAutoConfiguration.class.getName()));
        }
    }

    private static void assertNullStartupFailure(Throwable failure) {
        if (failure != null) {
            throw new AssertionError("上下文启动失败", failure);
        }
    }

    private static final class InMemoryDictStore {

        private final List<SysDictDefine> defines = new ArrayList<>();
        private final List<SysDictValue> values = new ArrayList<>();

        private SysDictDefineMpService defineService() {
            return (SysDictDefineMpService) Proxy.newProxyInstance(
                    getClass().getClassLoader(), new Class<?>[]{SysDictDefineMpService.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "count" -> (long) filterDefines((Wrapper<?>) args[0]).size();
                        case "list" -> filterDefines((Wrapper<?>) args[0]);
                        case "getById" -> defines.stream().filter(d -> Objects.equals(d.getId(), args[0]))
                                .findFirst().orElse(null);
                        case "save" -> {
                            SysDictDefine define = (SysDictDefine) args[0];
                            if (define.getId() == null) {
                                define.setId((long) defines.size() + 1);
                            }
                            defines.add(define);
                            yield true;
                        }
                        case "removeById" -> defines.removeIf(d -> Objects.equals(d.getId(), args[0]));
                        case "toString" -> "InMemoryDictDefineMpService";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }

        private List<SysDictDefine> filterDefines(Wrapper<?> wrapper) {
            String segment = wrapper == null ? "" : wrapper.getSqlSegment();
            List<Object> params = wrapperParams(wrapper);
            List<String> strings = params.stream().filter(String.class::isInstance)
                    .map(String.class::cast).toList();
            List<SysDictDefine> result = new ArrayList<>();
            for (SysDictDefine define : defines) {
                if (segment.contains("type") && !strings.contains(define.getType())) {
                    continue;
                }
                if (segment.contains("code") && !strings.contains(define.getCode())) {
                    continue;
                }
                result.add(define);
            }
            return result;
        }

        private SysDictValueMpService valueService() {
            return (SysDictValueMpService) Proxy.newProxyInstance(
                    getClass().getClassLoader(), new Class<?>[]{SysDictValueMpService.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "list" -> filterValues((Wrapper<?>) args[0]);
                        case "getOne" -> filterValues((Wrapper<?>) args[0]).stream().findFirst().orElse(null);
                        case "save" -> {
                            SysDictValue row = (SysDictValue) args[0];
                            if (row.getId() == null) {
                                row.setId((long) values.size() + 1);
                            }
                            values.add(row);
                            yield true;
                        }
                        case "update" -> updateValue((LambdaUpdateWrapper<SysDictValue>) args[0]);
                        case "remove" -> {
                            List<SysDictValue> matches = filterValues((Wrapper<?>) args[0]);
                            values.removeAll(matches);
                            yield !matches.isEmpty();
                        }
                        case "toString" -> "InMemoryDictValueMpService";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }

        private List<SysDictValue> filterValues(Wrapper<?> wrapper) {
            String segment = wrapper == null ? "" : wrapper.getSqlSegment();
            List<Object> params = wrapperParams(wrapper);
            List<Long> longs = params.stream().filter(Number.class::isInstance)
                    .map(v -> ((Number) v).longValue()).toList();
            List<SysDictValue> result = new ArrayList<>();
            for (SysDictValue row : values) {
                if (segment.contains("dict_id") && !longs.contains(row.getDictId())) {
                    continue;
                }
                if (segment.contains("target_id") && !longs.contains(row.getTargetId())) {
                    continue;
                }
                result.add(row);
            }
            return result;
        }

        private boolean updateValue(LambdaUpdateWrapper<SysDictValue> wrapper) {
            wrapper.getSqlSegment();
            Map<String, Object> params = ((AbstractWrapper<?, ?, ?>) wrapper).getParamNameValuePairs();
            Map<String, Object> sets = new LinkedHashMap<>();
            String sqlSet = wrapper.getSqlSet();
            if (sqlSet != null) {
                Matcher matcher = SET_PATTERN.matcher(sqlSet);
                while (matcher.find()) {
                    sets.put(matcher.group(1), params.get(matcher.group(2)));
                }
            }
            List<Long> ids = wrapperParams(wrapper).stream().filter(Number.class::isInstance)
                    .map(v -> ((Number) v).longValue()).toList();
            for (SysDictValue row : values) {
                if (ids.contains(row.getId())) {
                    if (sets.containsKey("target_value")) {
                        row.setTargetValue((String) sets.get("target_value"));
                    }
                    return true;
                }
            }
            return false;
        }

        private static List<Object> wrapperParams(Wrapper<?> wrapper) {
            if (!(wrapper instanceof AbstractWrapper<?, ?, ?> abstractWrapper)) {
                return List.of();
            }
            List<Object> result = new ArrayList<>();
            for (Object value : abstractWrapper.getParamNameValuePairs().values()) {
                if (value instanceof Collection<?> collection) {
                    result.addAll(collection);
                } else if (value != null) {
                    result.add(value);
                }
            }
            return result;
        }
    }
}
