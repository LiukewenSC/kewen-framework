package com.cu.framework.auth.rbac.dict;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.auth.rbac.mp.entity.SysDictValue;
import com.cu.framework.auth.rbac.mp.service.SysDictValueMpService;
import com.cu.framework.basic.exception.BizException;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 默认字典值策略：读写 sys_dict_value，支持框架内置的 USER / DEPT / ROLE 类型
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DefaultDictValueStrategy implements DictValueStrategy {

    private final SysDictValueMpService sysDictValueMpService;

    public DefaultDictValueStrategy(SysDictValueMpService sysDictValueMpService) {
        this.sysDictValueMpService = sysDictValueMpService;
    }

    @Override
    public boolean supports(String type) {
        return DictTypeConstant.USER.equals(type)
                || DictTypeConstant.DEPT.equals(type)
                || DictTypeConstant.ROLE.equals(type);
    }

    /**
     * 一次批量查询多个定义、多个目标的值，按目标 ID 分组返回；
     * 只做原始字符串存取，不判断是否加密，也不填充默认值。
     */
    @Override
    public Map<Long, Map<Long, String>> listValues(Collection<Long> dictIds, Collection<Long> targetIds) {
        if (dictIds == null || dictIds.isEmpty() || targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysDictValue> rows = sysDictValueMpService.list(
                new LambdaQueryWrapper<SysDictValue>()
                        .in(SysDictValue::getDictId, dictIds)
                        .in(SysDictValue::getTargetId, targetIds));
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Map<Long, String>> result = new LinkedHashMap<>();
        for (SysDictValue row : rows) {
            if (row == null || row.getTargetId() == null || row.getDictId() == null) {
                continue;
            }
            // 结构：targetId -> (dictId -> target_value)，保持查询返回顺序
            result.computeIfAbsent(row.getTargetId(), key -> new LinkedHashMap<>())
                    .put(row.getDictId(), row.getTargetValue());
        }
        return result;
    }

    @Override
    public String getValue(Long dictId, Long targetId) {
        if (dictId == null || targetId == null) {
            return null;
        }
        SysDictValue row = sysDictValueMpService.getOne(
                new LambdaQueryWrapper<SysDictValue>()
                        .eq(SysDictValue::getDictId, dictId)
                        .eq(SysDictValue::getTargetId, targetId));
        return row == null ? null : row.getTargetValue();
    }

    /**
     * 按 (dict_id, target_id) 唯一键执行 upsert：不存在则插入，存在则只更新 target_value。
     * 这里写入的是调用方已决定好的原始字符串（明文或密文），本策略不感知加密。
     */
    @Override
    public void save(Long dictId, Long targetId, String value) {
        if (dictId == null || targetId == null) {
            throw new BizException("字典ID与目标ID不能为空");
        }
        SysDictValue existing = sysDictValueMpService.getOne(
                new LambdaQueryWrapper<SysDictValue>()
                        .eq(SysDictValue::getDictId, dictId)
                        .eq(SysDictValue::getTargetId, targetId));
        if (existing == null) {
            boolean saved = sysDictValueMpService.save(
                    new SysDictValue().setDictId(dictId).setTargetId(targetId).setTargetValue(value));
            if (!saved) {
                throw new BizException("保存字典值失败");
            }
            return;
        }
        boolean updated = sysDictValueMpService.update(
                new LambdaUpdateWrapper<SysDictValue>()
                        .eq(SysDictValue::getId, existing.getId())
                        .set(SysDictValue::getTargetValue, value));
        if (!updated) {
            throw new BizException("保存字典值失败");
        }
    }

    /**
     * 删除单个 (dict_id, target_id) 值，不存在时静默成功
     */
    @Override
    public void delete(Long dictId, Long targetId) {
        if (dictId == null || targetId == null) {
            return;
        }
        sysDictValueMpService.remove(
                new LambdaQueryWrapper<SysDictValue>()
                        .eq(SysDictValue::getDictId, dictId)
                        .eq(SysDictValue::getTargetId, targetId));
    }

    /**
     * 删除某个字典定义对应的全部值（用于删除字典定义时级联清理）
     */
    @Override
    public void deleteByDict(Long dictId) {
        if (dictId == null) {
            return;
        }
        sysDictValueMpService.remove(
                new LambdaQueryWrapper<SysDictValue>().eq(SysDictValue::getDictId, dictId));
    }

    /**
     * 删除某个目标对象在 USER/DEPT/ROLE 所有定义下的值（用于删除业务对象时级联清理）
     */
    @Override
    public void deleteByTarget(Long targetId) {
        if (targetId == null) {
            return;
        }
        sysDictValueMpService.remove(
                new LambdaQueryWrapper<SysDictValue>().eq(SysDictValue::getTargetId, targetId));
    }
}
