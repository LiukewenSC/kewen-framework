package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.dict.DictValueService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cu.framework.auth.rbac.model.req.DeptAddReq;
import com.cu.framework.auth.rbac.model.req.DeptUpdateReq;
import com.cu.framework.auth.rbac.model.req.RoleAddReq;
import com.cu.framework.auth.rbac.model.req.RoleUpdateReq;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.req.UserUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DeptBasicResp;
import com.cu.framework.auth.rbac.model.resp.DeptResp;
import com.cu.framework.auth.rbac.model.resp.RoleBasicResp;
import com.cu.framework.auth.rbac.model.resp.RoleResp;
import com.cu.framework.auth.rbac.model.resp.UserBasicResp;
import com.cu.framework.auth.rbac.model.resp.UserDeptResp;
import com.cu.framework.auth.rbac.model.resp.UserResetPasswordResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.auth.rbac.mp.entity.SysUserCredential;
import com.cu.framework.auth.rbac.mp.entity.SysUserDept;
import com.cu.framework.auth.rbac.mp.entity.SysUserRole;
import com.cu.framework.auth.rbac.mp.service.SysDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysRoleMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserCredentialMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserRoleMpService;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.utils.BeanUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 组织机构关联服务：用户-部门、角色-用户的查询与事务性全量保存，列表关联摘要装配，
 * 以及用户/角色删除清理与部门层级、删除守卫
 *
 * @author kewen
 * @since 2026-12-26
 */
public class RbacOrganizationService {

    /** 主要部门标识 */
    private static final int PRIMARY = 1;

    /** 非主要部门标识 */
    private static final int NON_PRIMARY = 0;

    /** 指定密码最小长度 */
    private static final int PASSWORD_MIN_LENGTH = 6;

    /** 指定密码最大长度 */
    private static final int PASSWORD_MAX_LENGTH = 64;

    /** 后台生成密码长度 */
    private static final int GENERATED_PASSWORD_LENGTH = 12;

    /** 后台生成密码字符集：剔除 0/O/o/1/l/I/i 等易混淆字符 */
    static final String GENERATED_PASSWORD_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SysUserMpService sysUserMpService;
    private final SysRoleMpService sysRoleMpService;
    private final SysDeptMpService sysDeptMpService;
    private final SysUserDeptMpService sysUserDeptMpService;
    private final SysUserRoleMpService sysUserRoleMpService;
    private final SysUserCredentialMpService sysUserCredentialMpService;
    private final PasswordEncoder passwordEncoder;
    private final DictValueService dictValueService;

    public RbacOrganizationService(SysUserMpService sysUserMpService,
                                   SysRoleMpService sysRoleMpService,
                                   SysDeptMpService sysDeptMpService,
                                   SysUserDeptMpService sysUserDeptMpService,
                                   SysUserRoleMpService sysUserRoleMpService,
                                   SysUserCredentialMpService sysUserCredentialMpService,
                                   PasswordEncoder passwordEncoder,
                                   DictValueService dictValueService) {
        this.sysUserMpService = sysUserMpService;
        this.sysRoleMpService = sysRoleMpService;
        this.sysDeptMpService = sysDeptMpService;
        this.sysUserDeptMpService = sysUserDeptMpService;
        this.sysUserRoleMpService = sysUserRoleMpService;
        this.sysUserCredentialMpService = sysUserCredentialMpService;
        this.passwordEncoder = passwordEncoder;
        this.dictValueService = dictValueService;
    }

    // ---------------------------------------------------------------------
    // 用户-部门关联
    // ---------------------------------------------------------------------

    /**
     * 查询用户的部门归属，主要部门排首位
     */
    public List<UserDeptResp> listUserDepts(Long userId) {
        requireUser(userId);
        List<SysUserDept> rows = sysUserDeptMpService.list(
                new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getUserId, userId));
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, SysDept> deptMap = loadDepts(rows.stream()
                .map(SysUserDept::getDeptId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        return buildUserDeptResps(rows, deptMap::get);
    }

    /**
     * 全量替换用户的部门归属：必须有且只有一个主要部门，兼任部门可空
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveUserDepts(Long userId, Long primaryDeptId, List<Long> extraDeptIds) {
        requireUser(userId);
        UserDeptAssignment assignment = normalizeUserDeptAssignment(primaryDeptId, extraDeptIds);
        requireDeptsExist(assignment.allDeptIds());
        replaceUserDepts(userId, assignment);
    }

    /**
     * 新增用户并在同一事务内写入部门归属
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addUserWithDepts(UserAddReq req) {
        if (req == null) {
            throw new BizException("用户信息不能为空");
        }
        UserDeptAssignment assignment = normalizeUserDeptAssignment(req.primaryDeptId(), req.extraDeptIds());
        requireDeptsExist(assignment.allDeptIds());
        SysUser user = BeanUtil.toBean(req, SysUser.class);
        boolean saved = sysUserMpService.save(user);
        if (!saved || user.getId() == null) {
            throw new BizException("新增用户失败");
        }
        replaceUserDepts(user.getId(), assignment);
        // 新增路径不启用脱敏回写保护：此时不存在“之前展示给管理员的脱敏值”，提交即按新明文处理
        dictValueService.replaceValues(DictTypeConstant.USER, user.getId(), req.dicts());
        return true;
    }

    // ---------------------------------------------------------------------
    // 用户凭证与密码重置
    // ---------------------------------------------------------------------

    /**
     * 管理员重置用户密码：指定密码校验长度，空白密码由后台生成；
     * 凭证不存在则新建（enabled=1），存在则仅更新密码字段
     *
     * @param userId   用户 ID
     * @param password 可选的新密码，null 或空白时后台生成
     * @return 是否后台生成及生成的一次性明文密码
     */
    @Transactional(rollbackFor = Exception.class)
    public UserResetPasswordResp resetPassword(Long userId, String password) {
        requireUser(userId);
        boolean generated = isBlankPassword(password);
        String plainPassword = generated ? generatePassword() : validateSpecifiedPassword(password);
        String encodedPassword = passwordEncoder.encode(plainPassword);
        SysUserCredential existing = sysUserCredentialMpService.getOne(
                new LambdaQueryWrapper<SysUserCredential>().eq(SysUserCredential::getUserId, userId));
        if (existing == null) {
            SysUserCredential credential = new SysUserCredential()
                    .setUserId(userId)
                    .setPassword(encodedPassword)
                    .setEnabled(Boolean.TRUE);
            if (!sysUserCredentialMpService.save(credential)) {
                throw new BizException("重置密码失败");
            }
        } else {
            boolean updated = sysUserCredentialMpService.update(
                    new LambdaUpdateWrapper<SysUserCredential>()
                            .eq(SysUserCredential::getUserId, userId)
                            .set(SysUserCredential::getPassword, encodedPassword));
            if (!updated) {
                throw new BizException("重置密码失败");
            }
        }
        return new UserResetPasswordResp(generated, generated ? plainPassword : null);
    }

    /**
     * 密码是否未指定：null 或 trim 后为空
     */
    static boolean isBlankPassword(String password) {
        return password == null || password.trim().isEmpty();
    }

    /**
     * 校验管理员指定的密码长度：6-64 位，原样返回不做 trim
     */
    static String validateSpecifiedPassword(String password) {
        if (password.length() < PASSWORD_MIN_LENGTH || password.length() > PASSWORD_MAX_LENGTH) {
            throw new BizException("密码长度需为 6-64 位");
        }
        return password;
    }

    /**
     * 后台生成 12 位无易混淆字符的随机密码
     */
    static String generatePassword() {
        StringBuilder builder = new StringBuilder(GENERATED_PASSWORD_LENGTH);
        for (int i = 0; i < GENERATED_PASSWORD_LENGTH; i++) {
            builder.append(GENERATED_PASSWORD_ALPHABET.charAt(
                    SECURE_RANDOM.nextInt(GENERATED_PASSWORD_ALPHABET.length())));
        }
        return builder.toString();
    }

    // ---------------------------------------------------------------------
    // 角色-用户关联
    // ---------------------------------------------------------------------

    /**
     * 全量替换角色的关联用户，允许空集合
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRoleUsers(Long roleId, List<Long> userIds) {
        requireRole(roleId);
        List<Long> normalizedUserIds = normalizeRoleUserIds(userIds);
        requireUsersExist(normalizedUserIds);
        sysUserRoleMpService.remove(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
        List<SysUserRole> rows = buildUserRoleRows(roleId, normalizedUserIds);
        if (!rows.isEmpty()) {
            sysUserRoleMpService.saveBatch(rows);
        }
    }

    /**
     * 查询角色关联的用户（带部门与角色摘要）
     */
    public List<UserResp> listRoleUsers(Long roleId) {
        requireRole(roleId);
        List<Long> userIds = sysUserRoleMpService.list(
                        new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId))
                .stream()
                .map(SysUserRole::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        return loadUserResps(userIds);
    }

    /**
     * 查询直属成员（主要或兼任部门）为该部门的用户（带部门与角色摘要）
     */
    public List<UserResp> listDeptUsers(Long deptId) {
        requireDept(deptId);
        List<Long> userIds = sysUserDeptMpService.list(
                        new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getDeptId, deptId))
                .stream()
                .map(SysUserDept::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        return loadUserResps(userIds);
    }

    // ---------------------------------------------------------------------
    // 列表摘要装配
    // ---------------------------------------------------------------------

    /**
     * 批量装配用户摘要（部门集合 + 角色集合），按传入顺序返回
     */
    /**
     * 批量装配用户轻量响应
     */
    public List<UserBasicResp> toUserBasicResps(List<SysUser> users) {
        return BeanUtil.toList(users, UserBasicResp.class);
    }

    /**
     * 批量装配角色轻量响应
     */
    public List<RoleBasicResp> toRoleBasicResps(List<SysRole> roles) {
        return BeanUtil.toList(roles, RoleBasicResp.class);
    }

    /**
     * 批量装配部门轻量响应
     */
    public List<DeptBasicResp> toDeptBasicResps(List<SysDept> depts) {
        return BeanUtil.toList(depts, DeptBasicResp.class);
    }

    /**
     * 修改用户基础资料
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(UserUpdateReq req) {
        if (req == null || req.id() == null) {
            throw new BizException("用户ID为空");
        }
        SysUser user = BeanUtil.toBean(req, SysUser.class);
        boolean updated = sysUserMpService.updateById(user);
        if (updated) {
            // 修改路径启用脱敏回写保护：管理端把详情返回的脱敏值原样提交时按未修改处理，保留原值
            dictValueService.replaceValuesOnUpdate(DictTypeConstant.USER, req.id(), req.dicts());
        }
        return updated;
    }

    /**
     * 新增角色
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addRole(RoleAddReq req) {
        if (req == null) {
            throw new BizException("角色信息不能为空");
        }
        SysRole role = BeanUtil.toBean(req, SysRole.class);
        boolean saved = sysRoleMpService.save(role);
        if (saved && role.getId() != null) {
            // ROLE 类型不支持展示加密，直接按全量替换写入字典值（同事务）
            dictValueService.replaceValues(DictTypeConstant.ROLE, role.getId(), req.dicts());
        }
        return saved;
    }

    /**
     * 修改角色
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(RoleUpdateReq req) {
        if (req == null || req.id() == null) {
            throw new BizException("角色ID为空");
        }
        boolean updated = sysRoleMpService.updateById(BeanUtil.toBean(req, SysRole.class));
        if (updated) {
            // ROLE 无展示加密/脱敏回写保护；dicts 为 null 时保持不变，传映射时全量替换
            dictValueService.replaceValues(DictTypeConstant.ROLE, req.id(), req.dicts());
        }
        return updated;
    }

    public List<UserResp> toUserResps(List<SysUser> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = users.stream()
                .map(SysUser::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, List<SysUserDept>> deptsByUser = new HashMap<>();
        Map<Long, SysDept> deptMap = Collections.emptyMap();
        Map<Long, List<SysUserRole>> rolesByUser = new HashMap<>();
        Map<Long, SysRole> roleMap = Collections.emptyMap();
        if (!userIds.isEmpty()) {
            List<SysUserDept> userDepts = sysUserDeptMpService.list(
                    new LambdaQueryWrapper<SysUserDept>().in(SysUserDept::getUserId, userIds));
            deptsByUser = userDepts.stream()
                    .filter(row -> row.getUserId() != null)
                    .collect(Collectors.groupingBy(SysUserDept::getUserId));
            deptMap = loadDepts(userDepts.stream()
                    .map(SysUserDept::getDeptId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
            List<SysUserRole> userRoles = sysUserRoleMpService.list(
                    new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, userIds));
            rolesByUser = userRoles.stream()
                    .filter(row -> row.getUserId() != null)
                    .collect(Collectors.groupingBy(SysUserRole::getUserId));
            roleMap = loadRoles(userRoles.stream()
                    .map(SysUserRole::getRoleId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
        final Map<Long, List<SysUserDept>> finalDeptsByUser = deptsByUser;
        final Map<Long, SysDept> finalDeptMap = deptMap;
        final Map<Long, List<SysUserRole>> finalRolesByUser = rolesByUser;
        final Map<Long, SysRole> finalRoleMap = roleMap;
        // 批量装配 USER 字典值：走通用读取入口，展示加密定义会在此按类型策略脱敏（含默认值），
        // 管理员与目标用户本人查看详情结果一致；明文只能通过 /currentUser/dicts 获取
        Map<Long, Map<String, String>> dictsByUser =
                dictValueService.mapValuesByTargets(DictTypeConstant.USER, userIds);
        List<UserResp> result = new ArrayList<>(users.size());
        for (SysUser user : users) {
            List<SysUserDept> deptRows = finalDeptsByUser.getOrDefault(user.getId(), Collections.emptyList());
            UserResp resp = UserResp.from(user).withDepts(buildUserDeptResps(deptRows, finalDeptMap::get));
            List<RoleBasicResp> roles = new ArrayList<>();
            Set<Long> seenRoleIds = new HashSet<>();
            for (SysUserRole userRole : finalRolesByUser.getOrDefault(user.getId(), Collections.emptyList())) {
                SysRole role = finalRoleMap.get(userRole.getRoleId());
                if (role != null && seenRoleIds.add(role.getId())) {
                    roles.add(RoleBasicResp.from(role));
                }
            }
            roles.sort(Comparator.comparing(RoleBasicResp::id, Comparator.nullsLast(Long::compareTo)));
            result.add(resp.withRoles(roles)
                    .withDicts(dictsByUser.getOrDefault(user.getId(), Collections.emptyMap())));
        }
        return result;
    }

    /**
     * 批量装配角色摘要（关联用户数）
     */
    public List<RoleResp> toRoleResps(List<SysRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = roles.stream()
                .map(SysRole::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Integer> userCounts = roleIds.isEmpty()
                ? Collections.emptyMap()
                : countDistinctUsersByRole(sysUserRoleMpService.list(
                new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getRoleId, roleIds)));
        // 批量装配 ROLE 字典值：ROLE 类型策略不支持展示加密，按原值返回
        Map<Long, Map<String, String>> dictsByRole =
                dictValueService.mapValuesByTargets(DictTypeConstant.ROLE, roleIds);
        List<RoleResp> result = new ArrayList<>(roles.size());
        for (SysRole role : roles) {
            RoleResp resp = RoleResp.from(role);
            result.add(resp.withUserCount(userCounts.getOrDefault(role.getId(), 0))
                    .withDicts(dictsByRole.getOrDefault(role.getId(), Collections.emptyMap())));
        }
        return result;
    }

    /**
     * 批量装配部门摘要（直属成员数）
     */
    public List<DeptResp> toDeptResps(List<SysDept> depts) {
        if (depts == null || depts.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> deptIds = depts.stream()
                .map(SysDept::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Integer> userCounts = deptIds.isEmpty()
                ? Collections.emptyMap()
                : countDistinctUsersByDept(sysUserDeptMpService.list(
                new LambdaQueryWrapper<SysUserDept>().in(SysUserDept::getDeptId, deptIds)));
        // 批量装配 DEPT 字典值：DEPT 类型策略不支持展示加密，按原值返回
        Map<Long, Map<String, String>> dictsByDept =
                dictValueService.mapValuesByTargets(DictTypeConstant.DEPT, deptIds);
        List<DeptResp> result = new ArrayList<>(depts.size());
        for (SysDept dept : depts) {
            DeptResp resp = DeptResp.from(dept);
            result.add(resp.withUserCount(userCounts.getOrDefault(dept.getId(), 0))
                    .withDicts(dictsByDept.getOrDefault(dept.getId(), Collections.emptyMap())));
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // 删除与部门层级守卫
    // ---------------------------------------------------------------------

    /**
     * 删除用户并清理其部门、角色、凭证关联
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        sysUserDeptMpService.remove(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getUserId, userId));
        sysUserRoleMpService.remove(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        sysUserCredentialMpService.remove(
                new LambdaQueryWrapper<SysUserCredential>().eq(SysUserCredential::getUserId, userId));
        boolean removed = sysUserMpService.removeById(userId);
        // 同一事务内清理该用户的全部 USER 字典值；其它用户与字典定义不受影响
        dictValueService.deleteByTarget(DictTypeConstant.USER, userId);
        return removed;
    }

    /**
     * 删除角色并清理其用户关联与字典值
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long roleId) {
        if (roleId == null) {
            throw new BizException("角色ID不能为空");
        }
        sysUserRoleMpService.remove(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
        boolean removed = sysRoleMpService.removeById(roleId);
        // 同一事务内清理该角色的全部 ROLE 字典值
        dictValueService.deleteByTarget(DictTypeConstant.ROLE, roleId);
        return removed;
    }

    /**
     * 新增部门：上级为空按根部门（0）处理，非根校验上级存在
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addDept(DeptAddReq req) {
        if (req == null) {
            throw new BizException("部门信息不能为空");
        }
        SysDept dept = BeanUtil.toBean(req, SysDept.class);
        Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
        validateDeptParentChange(null, parentId, this::findDept);
        ensureSingleRootAllowed(parentId, countOtherRootDepts(null));
        dept.setParentId(parentId);
        boolean saved = sysDeptMpService.save(dept);
        if (saved && dept.getId() != null) {
            // DEPT 类型不支持展示加密，直接按全量替换写入字典值（同事务，失败回滚部门新增）
            dictValueService.replaceValues(DictTypeConstant.DEPT, dept.getId(), req.dicts());
        }
        return saved;
    }

    /**
     * 修改部门：校验上级存在且不能为自己或自己的后代
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDept(DeptUpdateReq req) {
        if (req == null || req.id() == null) {
            throw new BizException("部门ID为空");
        }
        SysDept dept = BeanUtil.toBean(req, SysDept.class);
        SysDept existing = requireDept(dept.getId());
        Long parentId = dept.getParentId() == null ? existing.getParentId() : dept.getParentId();
        if (parentId == null) {
            parentId = 0L;
        }
        validateDeptParentChange(dept.getId(), parentId, this::findDept);
        ensureSingleRootAllowed(parentId, countOtherRootDepts(dept.getId()));
        dept.setParentId(parentId);
        boolean updated = sysDeptMpService.updateById(dept);
        if (updated) {
            // DEPT 无展示加密/脱敏回写保护；dicts 为 null 时保持不变，传映射时全量替换
            dictValueService.replaceValues(DictTypeConstant.DEPT, dept.getId(), req.dicts());
        }
        return updated;
    }

    /**
     * 删除部门：有子部门或任何用户归属时拒绝；删除成功时一并清理部门字典值
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDept(Long deptId) {
        if (deptId == null) {
            throw new BizException("部门ID不能为空");
        }
        long childCount = sysDeptMpService.count(
                new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, deptId));
        long memberCount = sysUserDeptMpService.count(
                new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getDeptId, deptId));
        ensureDeptDeletable(childCount, memberCount);
        boolean removed = sysDeptMpService.removeById(deptId);
        if (removed) {
            // 部门删除成功后才清理 DEPT 字典值；前置守卫失败时不会走到这里
            dictValueService.deleteByTarget(DictTypeConstant.DEPT, deptId);
        }
        return removed;
    }

    // ---------------------------------------------------------------------
    // 纯校验/装配函数（可脱离数据库测试）
    // ---------------------------------------------------------------------

    /**
     * 归一化用户部门归属：主要部门必填，兼任部门去重并剔除主要部门
     */
    static UserDeptAssignment normalizeUserDeptAssignment(Long primaryDeptId, List<Long> extraDeptIds) {
        if (primaryDeptId == null) {
            throw new BizException("主要部门不能为空");
        }
        LinkedHashSet<Long> extras = new LinkedHashSet<>();
        if (extraDeptIds != null) {
            for (Long deptId : extraDeptIds) {
                if (deptId == null) {
                    throw new BizException("兼任部门ID不能为空");
                }
                if (!deptId.equals(primaryDeptId)) {
                    extras.add(deptId);
                }
            }
        }
        return new UserDeptAssignment(primaryDeptId, new ArrayList<>(extras));
    }

    /**
     * 归一化角色关联用户：允许空集合，去重并拒绝空元素
     */
    static List<Long> normalizeRoleUserIds(List<Long> userIds) {
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        if (userIds != null) {
            for (Long userId : userIds) {
                if (userId == null) {
                    throw new BizException("用户ID不能为空");
                }
                ids.add(userId);
            }
        }
        return new ArrayList<>(ids);
    }

    /**
     * 生成用户部门关联行：主要部门一条 is_primary=1，其余为 0
     */
    static List<SysUserDept> buildUserDeptRows(Long userId, UserDeptAssignment assignment) {
        List<SysUserDept> rows = new ArrayList<>();
        rows.add(new SysUserDept().setUserId(userId).setDeptId(assignment.getPrimaryDeptId()).setIsPrimary(PRIMARY));
        for (Long extraDeptId : assignment.getExtraDeptIds()) {
            rows.add(new SysUserDept().setUserId(userId).setDeptId(extraDeptId).setIsPrimary(NON_PRIMARY));
        }
        return rows;
    }

    /**
     * 生成角色用户关联行
     */
    static List<SysUserRole> buildUserRoleRows(Long roleId, List<Long> userIds) {
        List<SysUserRole> rows = new ArrayList<>(userIds.size());
        for (Long userId : userIds) {
            rows.add(new SysUserRole().setRoleId(roleId).setUserId(userId));
        }
        return rows;
    }

    /**
     * 将部门关联行装配为响应：主要部门排首位；重复部门合并，取主要标记最大值；引用不存在的部门忽略
     */
    static List<UserDeptResp> buildUserDeptResps(List<SysUserDept> rows, Function<Long, SysDept> deptLookup) {
        Map<Long, Integer> primaryByDept = new LinkedHashMap<>();
        if (rows != null) {
            for (SysUserDept row : rows) {
                if (row == null || row.getDeptId() == null) {
                    continue;
                }
                int isPrimary = row.getIsPrimary() == null ? NON_PRIMARY : row.getIsPrimary();
                primaryByDept.merge(row.getDeptId(), isPrimary, Math::max);
            }
        }
        List<UserDeptResp> result = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : primaryByDept.entrySet()) {
            SysDept dept = deptLookup.apply(entry.getKey());
            if (dept == null) {
                continue;
            }
            result.add(new UserDeptResp(dept.getId(), dept.getName(), dept.getParentId(), entry.getValue()));
        }
        result.sort(Comparator
                .comparing((UserDeptResp r) -> !Objects.equals(r.isPrimary(), PRIMARY))
                .thenComparing(UserDeptResp::deptId, Comparator.nullsLast(Long::compareTo)));
        return result;
    }

    /**
     * 统计每个部门的去重用户数
     */
    static Map<Long, Integer> countDistinctUsersByDept(List<SysUserDept> rows) {
        Map<Long, Set<Long>> usersByDept = new HashMap<>();
        if (rows != null) {
            for (SysUserDept row : rows) {
                if (row == null || row.getDeptId() == null || row.getUserId() == null) {
                    continue;
                }
                usersByDept.computeIfAbsent(row.getDeptId(), key -> new HashSet<>()).add(row.getUserId());
            }
        }
        Map<Long, Integer> counts = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : usersByDept.entrySet()) {
            counts.put(entry.getKey(), entry.getValue().size());
        }
        return counts;
    }

    /**
     * 统计每个角色的去重关联用户数
     */
    static Map<Long, Integer> countDistinctUsersByRole(List<SysUserRole> rows) {
        Map<Long, Set<Long>> usersByRole = new HashMap<>();
        if (rows != null) {
            for (SysUserRole row : rows) {
                if (row == null || row.getRoleId() == null || row.getUserId() == null) {
                    continue;
                }
                usersByRole.computeIfAbsent(row.getRoleId(), key -> new HashSet<>()).add(row.getUserId());
            }
        }
        Map<Long, Integer> counts = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : usersByRole.entrySet()) {
            counts.put(entry.getKey(), entry.getValue().size());
        }
        return counts;
    }

    /**
     * 校验部门上级变更：上级必须存在（0 表示根），且不能是自身或自身后代
     */
    static void validateDeptParentChange(Long deptId, Long parentId, Function<Long, SysDept> deptLookup) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (parentId.equals(deptId)) {
            throw new BizException("上级部门不能是自己");
        }
        SysDept parent = deptLookup.apply(parentId);
        if (parent == null) {
            throw new BizException("上级部门不存在");
        }
        if (deptId == null) {
            return;
        }
        Set<Long> visited = new HashSet<>();
        Long currentId = parentId;
        while (currentId != null && currentId != 0L && visited.add(currentId)) {
            if (currentId.equals(deptId)) {
                throw new BizException("上级部门不能是自己或自己的下级部门");
            }
            SysDept current = deptLookup.apply(currentId);
            if (current == null) {
                break;
            }
            currentId = current.getParentId();
        }
    }

    /**
     * 校验部门可删除：不允许有子部门或直属成员
     */
    static void ensureDeptDeletable(long childCount, long memberCount) {
        if (childCount > 0) {
            throw new BizException("存在子部门，无法删除");
        }
        if (memberCount > 0) {
            throw new BizException("部门下存在用户，请先调整用户部门");
        }
    }

    /**
     * 校验部门树只保留一个根部门：目标上级为根（0 或空）且已存在其他根部门时拒绝
     */
    static void ensureSingleRootAllowed(Long parentId, long otherRootCount) {
        if (parentId != null && parentId != 0L) {
            return;
        }
        if (otherRootCount > 0) {
            throw new BizException("只能保留一个根部门，请选择上级部门");
        }
    }

    /**
     * 统计除指定部门（新增时为 null）以外的根部门数量
     */
    private long countOtherRootDepts(Long selfDeptId) {
        if (selfDeptId == null) {
            return sysDeptMpService.count(
                    new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, 0L));
        }
        return sysDeptMpService.count(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getParentId, 0L)
                        .ne(SysDept::getId, selfDeptId));
    }

    // ---------------------------------------------------------------------
    // 内部辅助
    // ---------------------------------------------------------------------

    private void replaceUserDepts(Long userId, UserDeptAssignment assignment) {
        sysUserDeptMpService.remove(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getUserId, userId));
        sysUserDeptMpService.saveBatch(buildUserDeptRows(userId, assignment));
    }

    private List<UserResp> loadUserResps(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<SysUser> users = sysUserMpService.list(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getId, userIds));
        return toUserResps(users);
    }

    private SysUser requireUser(Long userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        SysUser user = sysUserMpService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    private SysRole requireRole(Long roleId) {
        if (roleId == null) {
            throw new BizException("角色ID不能为空");
        }
        SysRole role = sysRoleMpService.getById(roleId);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        return role;
    }

    private SysDept requireDept(Long deptId) {
        if (deptId == null) {
            throw new BizException("部门ID不能为空");
        }
        SysDept dept = sysDeptMpService.getById(deptId);
        if (dept == null) {
            throw new BizException("部门不存在");
        }
        return dept;
    }

    private SysDept findDept(Long deptId) {
        if (deptId == null || deptId == 0L) {
            return null;
        }
        return sysDeptMpService.getById(deptId);
    }

    private void requireDeptsExist(Collection<Long> deptIds) {
        List<SysDept> existing = sysDeptMpService.list(
                new LambdaQueryWrapper<SysDept>().in(SysDept::getId, deptIds));
        Set<Long> found = existing.stream().map(SysDept::getId).collect(Collectors.toSet());
        List<Long> missing = deptIds.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
        if (!missing.isEmpty()) {
            throw new BizException("所选部门不存在: " + missing);
        }
    }

    private void requireUsersExist(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        List<SysUser> existing = sysUserMpService.list(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getId, userIds));
        Set<Long> found = existing.stream().map(SysUser::getId).collect(Collectors.toSet());
        List<Long> missing = userIds.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
        if (!missing.isEmpty()) {
            throw new BizException("所选用户不存在: " + missing);
        }
    }

    private Map<Long, SysDept> loadDepts(Collection<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysDept> depts = sysDeptMpService.list(
                new LambdaQueryWrapper<SysDept>().in(SysDept::getId, deptIds));
        Map<Long, SysDept> map = new HashMap<>();
        for (SysDept dept : depts) {
            map.put(dept.getId(), dept);
        }
        return map;
    }

    private Map<Long, SysRole> loadRoles(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysRole> roles = sysRoleMpService.list(
                new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds));
        Map<Long, SysRole> map = new HashMap<>();
        for (SysRole role : roles) {
            map.put(role.getId(), role);
        }
        return map;
    }

    /**
     * 用户部门归属方案：一个主要部门 + 已去重且不含主要部门的兼任部门
     */
    static final class UserDeptAssignment {

        private final Long primaryDeptId;
        private final List<Long> extraDeptIds;

        UserDeptAssignment(Long primaryDeptId, List<Long> extraDeptIds) {
            this.primaryDeptId = primaryDeptId;
            this.extraDeptIds = extraDeptIds;
        }

        Long getPrimaryDeptId() {
            return primaryDeptId;
        }

        List<Long> getExtraDeptIds() {
            return extraDeptIds;
        }

        List<Long> allDeptIds() {
            List<Long> all = new ArrayList<>(1 + extraDeptIds.size());
            all.add(primaryDeptId);
            all.addAll(extraDeptIds);
            return all;
        }
    }
}
