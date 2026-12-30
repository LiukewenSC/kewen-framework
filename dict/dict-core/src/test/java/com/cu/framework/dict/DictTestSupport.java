package com.cu.framework.dict;

import com.cu.framework.dict.service.impl.DictTypeServiceImpl;
import com.cu.framework.dict.service.impl.DictMaskServiceImpl;

import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.value.DictValueStrategy;
import com.cu.framework.dict.strategy.type.AbstractDictTypeStrategy;
import com.cu.framework.dict.strategy.type.NoDisplayDictTypeStrategy;
import com.cu.framework.dict.strategy.mask.CustomMaskStrategy;
import com.cu.framework.dict.strategy.mask.EmailMaskStrategy;
import com.cu.framework.dict.strategy.mask.IdCardMaskStrategy;
import com.cu.framework.dict.strategy.mask.NameMaskStrategy;
import com.cu.framework.dict.strategy.mask.PhoneMaskStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.DictValueType;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
import com.cu.framework.dict.mp.service.SysDictValueMpService;
import com.cu.framework.basic.exception.BizException;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通用字典测试辅助：初始化 MyBatis-Plus 表元信息，并提供内存版 MpService 代理与记录型策略
 *
 * @author kewen
 * @since 2026-12-29
 */
final class DictTestSupport {

    private static final Pattern SET_PATTERN =
            Pattern.compile("(\\w+)\\s*=\\s*#\\{ew\\.paramNameValuePairs\\.(\\w+)}");

    private DictTestSupport() {
    }

    static void initTableInfo() {
        for (Class<?> type : new Class<?>[]{SysDictDefine.class, SysDictValue.class}) {
            if (TableInfoHelper.getTableInfo(type) == null) {
                TableInfoHelper.initTableInfo(
                        new MapperBuilderAssistant(new MybatisConfiguration(), ""), type);
            }
        }
    }

    @FunctionalInterface
    interface CallHandler {
        Object call(String method, Object[] args) throws Throwable;
    }

    @SuppressWarnings("unchecked")
    static <T> T proxy(Class<T> iface, CallHandler handler) {
        InvocationHandler invocationHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "toString":
                    return iface.getSimpleName() + "Proxy";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return handler.call(method.getName(), args == null ? new Object[0] : args);
            }
        };
        return (T) Proxy.newProxyInstance(
                DictTestSupport.class.getClassLoader(), new Class<?>[]{iface}, invocationHandler);
    }

    static List<Object> wrapperParams(Wrapper<?> wrapper) {
        List<Object> values = new ArrayList<>();
        if (wrapper instanceof AbstractWrapper<?, ?, ?> abstractWrapper) {
            for (Object value : abstractWrapper.getParamNameValuePairs().values()) {
                if (value == null) {
                    continue;
                }
                if (value instanceof Collection<?> collection) {
                    values.addAll(collection);
                } else if (value instanceof Object[] array) {
                    values.addAll(Arrays.asList(array));
                } else {
                    values.add(value);
                }
            }
        }
        return values;
    }

    static Map<String, Object> parseSet(LambdaUpdateWrapper<?> wrapper) {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> params = ((AbstractWrapper<?, ?, ?>) wrapper).getParamNameValuePairs();
        String sqlSet = wrapper.getSqlSet();
        if (sqlSet == null) {
            return result;
        }
        Matcher matcher = SET_PATTERN.matcher(sqlSet);
        while (matcher.find()) {
            result.put(matcher.group(1), params.get(matcher.group(2)));
        }
        return result;
    }

    static List<Long> longParams(List<Object> params) {
        List<Long> ids = new ArrayList<>();
        for (Object value : params) {
            if (value instanceof Number number) {
                ids.add(number.longValue());
            }
        }
        return ids;
    }

    static List<String> stringParams(List<Object> params) {
        List<String> values = new ArrayList<>();
        for (Object value : params) {
            if (value instanceof String text) {
                values.add(text);
            }
        }
        return values;
    }

    // ---------------- 通用测试类型策略 ----------------

    static DictMaskService maskService() {
        return new DictMaskServiceImpl(Arrays.asList(
                new PhoneMaskStrategy(),
                new EmailMaskStrategy(),
                new NameMaskStrategy(),
                new IdCardMaskStrategy(),
                new CustomMaskStrategy()));
    }

    static DictTypeService typeService(DictMaskService maskService) {
        return new DictTypeServiceImpl(Arrays.asList(
                new AllowTextNumberDisplayStrategy("USER", maskService),
                new DenyDisplayStrategy("DEPT", maskService),
                new DenyDisplayStrategy("ROLE", maskService)), maskService);
    }

    /**
     * 测试用可开启展示加密的类型策略：仅允许 TEXT/NUMBER，语义与 RBAC 的 USER 策略一致
     */
    private static final class AllowTextNumberDisplayStrategy extends AbstractDictTypeStrategy {

        private final String type;

        private AllowTextNumberDisplayStrategy(String type, DictMaskService dictMaskService) {
            super(dictMaskService);
            this.type = type;
        }

        @Override
        public String type() {
            return type;
        }

        @Override
        public boolean supportsDisplayEncryption(String valueType) {
            return DictValueType.TEXT.equals(valueType) || DictValueType.NUMBER.equals(valueType);
        }

        @Override
        public DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted,
                                                     DictMaskConfig maskConfig) {
            if (!displayEncrypted) {
                return null;
            }
            if (!supportsDisplayEncryption(valueType)) {
                throw new BizException("仅TEXT与NUMBER类型支持展示加密");
            }
            if (maskConfig == null) {
                throw new BizException("展示加密必须配置脱敏规则");
            }
            if (dictMaskService() == null) {
                throw new BizException("脱敏服务未配置");
            }
            return dictMaskService().normalize(maskConfig);
        }
    }

    /**
     * 测试用禁止展示加密的类型策略
     */
    private static final class DenyDisplayStrategy extends NoDisplayDictTypeStrategy {

        private final String type;

        private DenyDisplayStrategy(String type, DictMaskService dictMaskService) {
            super(dictMaskService);
            this.type = type;
        }

        @Override
        public String type() {
            return type;
        }
    }

    // ---------------- 字典定义内存服务 ----------------

    static SysDictDefineMpService defineService(List<SysDictDefine> defines) {
        return proxy(SysDictDefineMpService.class, (name, args) -> switch (name) {
            case "list" -> filterDefines(defines, (Wrapper<?>) args[0]);
            case "count" -> (long) filterDefines(defines, (Wrapper<?>) args[0]).size();
            case "getById" -> findDefineById(defines, (Long) args[0]);
            case "save" -> {
                SysDictDefine define = (SysDictDefine) args[0];
                if (define.getId() == null) {
                    define.setId(nextDefineId(defines));
                }
                defines.add(define);
                yield true;
            }
            case "update" -> updateDefine(defines, (LambdaUpdateWrapper<SysDictDefine>) args[0]);
            case "removeById" -> defines.removeIf(define -> Objects.equals(define.getId(), args[0]));
            case "page" -> pageDefines(defines, (Page<SysDictDefine>) args[0], (Wrapper<?>) args[1]);
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysDictDefine findDefineById(List<SysDictDefine> defines, Long id) {
        for (SysDictDefine define : defines) {
            if (Objects.equals(define.getId(), id)) {
                return define;
            }
        }
        return null;
    }

    private static long nextDefineId(List<SysDictDefine> defines) {
        long max = 0;
        for (SysDictDefine define : defines) {
            if (define.getId() != null && define.getId() > max) {
                max = define.getId();
            }
        }
        return max + 1;
    }

    private static List<SysDictDefine> filterDefines(List<SysDictDefine> defines, Wrapper<?> wrapper) {
        String segment = wrapper == null ? "" : wrapper.getSqlSegment();
        List<Object> params = wrapper == null ? List.of() : wrapperParams(wrapper);
        List<String> strings = stringParams(params);
        boolean hasType = segment.contains("type");
        boolean hasCode = segment.contains("code");
        List<SysDictDefine> result = new ArrayList<>();
        for (SysDictDefine define : defines) {
            if (hasType && !strings.contains(define.getType())) {
                continue;
            }
            if (hasCode && !strings.contains(define.getCode())) {
                continue;
            }
            result.add(define);
        }
        result.sort(Comparator.comparing(SysDictDefine::getId, Comparator.nullsLast(Long::compareTo)));
        return result;
    }

    private static boolean updateDefine(List<SysDictDefine> defines, LambdaUpdateWrapper<SysDictDefine> wrapper) {
        wrapper.getSqlSegment();
        Map<String, Object> sets = parseSet(wrapper);
        List<Long> ids = longParams(wrapperParams(wrapper));
        SysDictDefine target = null;
        for (SysDictDefine define : defines) {
            if (define.getId() != null && ids.contains(define.getId())) {
                target = define;
                break;
            }
        }
        if (target == null) {
            return false;
        }
        for (Map.Entry<String, Object> entry : sets.entrySet()) {
            switch (entry.getKey()) {
                case "name" -> target.setName((String) entry.getValue());
                case "remark" -> target.setRemark((String) entry.getValue());
                case "max_length" -> target.setMaxLength((Integer) entry.getValue());
                case "max_value" -> target.setMaxValue((String) entry.getValue());
                case "list_options" -> target.setListOptions((String) entry.getValue());
                case "display_encrypted" -> target.setDisplayEncrypted((Boolean) entry.getValue());
                case "mask_config" -> target.setMaskConfig((String) entry.getValue());
                case "default_value" -> target.setDefaultValue((String) entry.getValue());
                default -> throw new UnsupportedOperationException(entry.getKey());
            }
        }
        return true;
    }

    private static Page<SysDictDefine> pageDefines(List<SysDictDefine> defines,
                                                   Page<SysDictDefine> page,
                                                   Wrapper<?> wrapper) {
        List<SysDictDefine> filtered = filterDefines(defines, wrapper);
        page.setTotal(filtered.size());
        page.setRecords(filtered);
        return page;
    }

    // ---------------- 字典值内存服务 ----------------

    static SysDictValueMpService valueService(List<SysDictValue> rows) {
        return proxy(SysDictValueMpService.class, (name, args) -> switch (name) {
            case "list" -> filterValues(rows, (Wrapper<?>) args[0]);
            case "getOne" -> {
                List<SysDictValue> matches = filterValues(rows, (Wrapper<?>) args[0]);
                yield matches.isEmpty() ? null : matches.get(0);
            }
            case "save" -> {
                SysDictValue row = (SysDictValue) args[0];
                if (row.getId() == null) {
                    row.setId(nextValueId(rows));
                }
                rows.add(row);
                yield true;
            }
            case "update" -> updateValue(rows, (LambdaUpdateWrapper<SysDictValue>) args[0]);
            case "remove" -> {
                List<SysDictValue> matches = filterValues(rows, (Wrapper<?>) args[0]);
                rows.removeAll(matches);
                yield !matches.isEmpty();
            }
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static long nextValueId(List<SysDictValue> rows) {
        long max = 0;
        for (SysDictValue row : rows) {
            if (row.getId() != null && row.getId() > max) {
                max = row.getId();
            }
        }
        return max + 1;
    }

    private static List<SysDictValue> filterValues(List<SysDictValue> rows, Wrapper<?> wrapper) {
        String segment = wrapper == null ? "" : wrapper.getSqlSegment();
        List<Object> params = wrapper == null ? List.of() : wrapperParams(wrapper);
        List<Long> longs = longParams(params);
        boolean hasDict = segment.contains("dict_id");
        boolean hasTarget = segment.contains("target_id");
        List<SysDictValue> result = new ArrayList<>();
        for (SysDictValue row : rows) {
            if (hasDict && (row.getDictId() == null || !longs.contains(row.getDictId()))) {
                continue;
            }
            if (hasTarget && (row.getTargetId() == null || !longs.contains(row.getTargetId()))) {
                continue;
            }
            result.add(row);
        }
        return result;
    }

    private static boolean updateValue(List<SysDictValue> rows, LambdaUpdateWrapper<SysDictValue> wrapper) {
        wrapper.getSqlSegment();
        Map<String, Object> sets = parseSet(wrapper);
        List<Long> ids = longParams(wrapperParams(wrapper));
        for (SysDictValue row : rows) {
            if (row.getId() != null && ids.contains(row.getId())) {
                if (sets.containsKey("target_value")) {
                    row.setTargetValue((String) sets.get("target_value"));
                }
                return true;
            }
        }
        return false;
    }

    // ---------------- 记录型策略实现 ----------------

    static class RecordingStrategy implements DictValueStrategy {

        final Set<String> supportedTypes = new HashSet<>();
        final Map<Long, Map<Long, String>> values = new LinkedHashMap<>();
        final List<String> calls = new ArrayList<>();
        int saveCount;
        int deleteCount;
        int deleteByDictCount;
        int deleteByTargetCount;

        RecordingStrategy(String... types) {
            supportedTypes.addAll(Arrays.asList(types));
        }

        @Override
        public boolean supports(String type) {
            return supportedTypes.contains(type);
        }

        @Override
        public Map<Long, Map<Long, String>> listValues(Collection<Long> dictIds, Collection<Long> targetIds) {
            calls.add("list");
            Map<Long, Map<Long, String>> result = new LinkedHashMap<>();
            for (Map.Entry<Long, Map<Long, String>> targetEntry : values.entrySet()) {
                if (targetIds != null && !targetIds.contains(targetEntry.getKey())) {
                    continue;
                }
                Map<Long, String> filtered = new LinkedHashMap<>();
                for (Map.Entry<Long, String> valueEntry : targetEntry.getValue().entrySet()) {
                    if (dictIds == null || dictIds.contains(valueEntry.getKey())) {
                        filtered.put(valueEntry.getKey(), valueEntry.getValue());
                    }
                }
                if (!filtered.isEmpty()) {
                    result.put(targetEntry.getKey(), filtered);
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
            calls.add("save:" + dictId + ":" + targetId);
            saveCount++;
            values.computeIfAbsent(targetId, key -> new LinkedHashMap<>()).put(dictId, value);
        }

        @Override
        public void delete(Long dictId, Long targetId) {
            calls.add("delete:" + dictId + ":" + targetId);
            deleteCount++;
            Map<Long, String> targetValues = values.get(targetId);
            if (targetValues != null) {
                targetValues.remove(dictId);
                if (targetValues.isEmpty()) {
                    values.remove(targetId);
                }
            }
        }

        @Override
        public void deleteByDict(Long dictId) {
            calls.add("deleteByDict:" + dictId);
            deleteByDictCount++;
            for (Map<Long, String> targetValues : values.values()) {
                targetValues.remove(dictId);
            }
            values.values().removeIf(Map::isEmpty);
        }

        @Override
        public void deleteByTarget(Long targetId) {
            calls.add("deleteByTarget:" + targetId);
            deleteByTargetCount++;
            values.remove(targetId);
        }
    }
}
