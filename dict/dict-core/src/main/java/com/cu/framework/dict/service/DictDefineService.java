package com.cu.framework.dict.service;

import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.req.DictDefineUpdateReq;
import com.cu.framework.dict.model.resp.DictDefineResp;

import java.util.List;

/**
 * 数据字典定义管理服务接口：定义列表/分页、新增校验、配置更新与删除级联清值。
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictDefineService {

    /**
     * 查询字典定义列表，可选按类型过滤；按 ID 升序返回，不返回字典值。
     *
     * @param type 字典类型，为空时查询全部
     * @return 字典定义列表
     */
    List<DictDefineResp> list(String type);

    /**
     * 分页查询字典定义，可选按类型过滤。
     *
     * @param pageReq 分页请求
     * @param type    字典类型，为空时查询全部
     * @return 字典定义分页结果
     */
    PageResult<DictDefineResp> page(PageReq pageReq, String type);

    /**
     * 新增字典定义。
     *
     * @param req 新增请求
     * @return 是否新增成功
     */
    boolean add(DictDefineAddReq req);

    /**
     * 修改字典定义，仅允许修改可编辑字段，不回查或改写已有值。
     *
     * @param req 修改请求
     * @return 是否修改成功
     */
    boolean update(DictDefineUpdateReq req);

    /**
     * 删除字典定义，并在同一事务内清理该定义的全部值。
     *
     * @param dictId 字典定义 ID
     * @return 是否删除成功
     */
    boolean delete(Long dictId);
}
