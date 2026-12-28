package com.cu.framework.sample.basic.req;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 校验示例请求
 *
 * @param id     ID，必填
 * @param name   名称，不能为空串
 * @param age    年龄，必填
 * @param enable 开关项，@AssertTrue 要求值必须为 true 才通过校验
 * @param roles  角色名列表，不能为空
 * @author kewen
 * @since 2023-04-26
 */
public record ValidatedReq(
        @NotNull Long id,
        @NotEmpty String name,
        @NotNull(message = "年龄不能为空") Integer age,
        @AssertTrue Boolean enable,
        @NotEmpty List<String> roles) {
}
