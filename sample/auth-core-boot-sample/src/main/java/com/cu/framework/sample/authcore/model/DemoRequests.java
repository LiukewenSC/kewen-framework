package com.cu.framework.sample.authcore.model;

import com.cu.framework.auth.core.data.edit.DataIdCarrier;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 示例的请求体集合。
 * <p>
 * 每个都实现 {@link DataIdCarrier}，把本次调用涉及的<b>全部</b>业务数据ID交出去——
 * 判定单位是ID而不是调用，所以单值场景交出一个元素的集合，批量场景交出整批。
 * 各种交出方式（单值、集合、空集合、含 null、整型短形态、原样字符串）正是行级判定要覆盖的形态
 *
 * @author kewen
 * @since 2026-10-20
 */
public final class DemoRequests {

    private DemoRequests() {
    }

    /**
     * 单条工单的写请求：交出一个ID
     */
    public record OrderEditReq(Long id, String title) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return id == null ? Collections.<Long>emptyList() : Collections.singletonList(id);
        }
    }

    /**
     * 批量工单写请求：一次交出整批ID
     */
    public record OrderBatchReq(List<Long> ids) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return ids == null ? Collections.emptyList() : ids;
        }
    }

    /**
     * 单条资产写请求，交出 Long 形态
     */
    public record AssetEditReq(Long assetId, String name) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return assetId == null ? Collections.<Long>emptyList() : Collections.singletonList(assetId);
        }
    }

    /**
     * 同一条资产写请求，但把主键装成 Integer 形态：
     * 权限表里存的是 BIGINT，读回是 Long，判定要按字符串归一化才不会误判
     */
    public record AssetEditShortFormReq(Integer assetId) implements DataIdCarrier<Integer> {
        @Override
        public Collection<Integer> getDataIds() {
            return assetId == null ? Collections.<Integer>emptyList() : Collections.singletonList(assetId);
        }
    }

    /**
     * 交出空集合：属于用法错误，不是"没有要判定的数据所以放行"
     */
    public record EmptyIdsReq(List<Long> ids) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return ids == null ? Collections.emptyList() : ids;
        }
    }

    /**
     * 交出含 null 的集合：同样属于用法错误
     */
    public record NullIdReq(List<Long> ids) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return ids == null ? Collections.emptyList() : ids;
        }
    }

    /**
     * 一次交出 N 个ID，用来压上限：100 正常判定，101 直接失败且不打库
     */
    public record BulkIdsReq(List<Long> ids) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return ids == null ? Collections.emptyList() : ids;
        }
    }

    /**
     * 分散承载：一个直接ID、一个集合、一个数组，三类都要被收集到
     */
    public record ScatteredReq(AssetEditReq primary, List<AssetEditReq> many, List<AssetEditReq> more) {

        /**
         * 把 more 摊成数组，配合一个集合与一个散参，构造成"ID分散在多个实参与集合、数组元素中"
         *
         * @return 数组形态的载体
         */
        public AssetEditReq[] moreArray() {
            return more == null ? new AssetEditReq[0] : more.toArray(new AssetEditReq[0]);
        }
    }

    /**
     * 原样交出字符串ID：用来验证载荷里含引号时按整值比对，不会因为被拆成语句片段而匹配到别的行
     */
    public record RawIdReq(String rawId) implements DataIdCarrier<Object> {
        @Override
        public Collection<Object> getDataIds() {
            return rawId == null ? Collections.emptyList() : Collections.<Object>singletonList(rawId);
        }
    }

    /**
     * 管理动作自身的载体：权限维护接口靠它接受行级判定，与被维护的目标数据分开
     */
    public record AdminTargetReq(Long adminId) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return adminId == null ? Collections.<Long>emptyList() : Collections.singletonList(adminId);
        }
    }

    /**
     * 授权请求：把某条目标数据的某个槽位设成给定的权限集合（整槽替换，与框架的 diff 语义一致）。
     * <p>
     * 它同时是管理动作自己的承载对象：交出的是被管辖的<b>管理槽位</b>数据ID，
     * 而不是被维护的目标数据ID——框架注释里那条警告说的就是这里，
     * 维护权限的权限必须与目标数据自己的权限分开声明
     */
    public record GrantReq(
            String bizModule,
            Long bizDataId,
            String action,
            String authStr,
            String authDesc,
            Long adminId) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return adminId == null ? Collections.<Long>emptyList() : Collections.singletonList(adminId);
        }
    }

    /**
     * 清空请求：按业务功能与数据ID清除该数据的全部权限，同样交出管理槽位的ID接受判定
     */
    public record RemoveReq(String bizModule, Long bizDataId, Long adminId) implements DataIdCarrier<Long> {
        @Override
        public Collection<Long> getDataIds() {
            return adminId == null ? Collections.<Long>emptyList() : Collections.singletonList(adminId);
        }
    }

    /**
     * 权限透视的只读预检请求：一次问一批菜单路径与行级槽位，
     * 由服务端用与拦截器/切面相同的处理器回答，不执行任何业务方法
     */
    public record PermissionViewReq(List<String> menuPaths, List<PermissionDataCheck> dataChecks) {
    }

    /**
     * 一个行级槽位检查：业务功能 + 操作类型 + 一组业务数据ID
     */
    public record PermissionDataCheck(String businessFunction, String operate, List<Long> ids) {
    }
}
