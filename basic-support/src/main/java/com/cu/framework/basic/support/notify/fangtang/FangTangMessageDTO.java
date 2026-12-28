package com.cu.framework.basic.support.notify.fangtang;

/**
 * 方糖（Server 酱）消息推送的请求参数，字段与方糖 send 接口的入参一一对应。
 *
 * @param title     消息标题，必填。最大长度为 32
 * @param desp      消息内容，选填。支持 Markdown 语法，最大长度为 32KB
 * @param shortDesp 消息卡片内容，选填。最大长度 64；不指定时由 desp 截取生成
 * @param noip      是否隐藏调用 IP，选填。为 1 则隐藏
 * @param channel   动态指定本次推送使用的消息通道，选填。多个通道用竖线隔开
 * @param openid    消息抄送的 openid，选填。多个 openid 用逗号隔开
 * @author kewen
 * @since 2024-08-30
 */
public record FangTangMessageDTO(
        String title,
        String desp,
        String shortDesp,
        String noip,
        String channel,
        String openid) {

    public FangTangMessageDTO(String title, String desp, String shortDesp) {
        this(title, desp, shortDesp, null, null, null);
    }
}
