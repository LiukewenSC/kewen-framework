package controller;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cu.framework.auth.rbac.mp.entity.SysMenuRoute;
import java.util.List;

/**
 * <p>
 * 菜单表
 * </p>
 *
 * @author kewen
 * @since 2024-05-10
 */
@TableName("sys_menu")
public class SysMenuTemplate extends SysMenuRoute {
    private List<SysMenuTemplate> children;
    public List<SysMenuTemplate> getChildren() {
        return this.children;
    }

    /**
     * @return {@code this}.
     */
    public SysMenuTemplate setChildren(final List<SysMenuTemplate> children) {
        this.children = children;
        return this;
    }
}
