package com.cu.framework.boot.basic.config;

import com.cu.framework.basic.exception.GlobalExceptionHandlerAdvice;
import com.cu.framework.basic.logger.trace.TraceResponseBodyAdvice;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.databind.ext.javatime.deser.LocalDateDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * 请求返回参数解析配置
 *
 * @author kewen
 * @since 2023-04-27
 */
@AutoConfiguration
public class RequestResponseFormatConfig {

    private static final DateTimeFormatter LOCAL_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId SYSTEM_ZONE = ZoneId.systemDefault();

    /**
     * 异常统一返回增强
     * @return 全局异常处理 Advice
     */
    @Bean
    GlobalExceptionHandlerAdvice exceptionHandlerAdvance(){
        return new GlobalExceptionHandlerAdvice();
    }

    /**
     * 链路追踪响应体增强，把 TraceContext 中的流水号信息写入返回的 Result
     * @return 链路追踪 ResponseBodyAdvice
     */
    @Bean
    TraceResponseBodyAdvice trackingLogResponseBodyAdvice(){
        return new TraceResponseBodyAdvice();
    }

    /**
     * 配置 body 序列化 Jackson 全局转换规则
     *
     * @return JsonMapper 自定义器
     */
    @Bean
    public JsonMapperBuilderCustomizer jacksonJsonMapperBuilderCustomizer() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(LocalDate.class, new LocalDateSerializer(LOCAL_DATE_FORMATTER));
        module.addDeserializer(LocalDate.class, new LocalDateDeserializer(LOCAL_DATE_FORMATTER));
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(LOCAL_DATE_TIME_FORMATTER));
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(LOCAL_DATE_TIME_FORMATTER));
        return builder -> builder
                .defaultDateFormat(new DateTimeFormatterDateFormat())
                .addModule(module);
    }

    /**
     * 字符串转 Date 转换器，按 yyyy-MM-dd HH:mm:ss 格式解析
     * @return String 到 Date 的转换器
     */
    @Bean
    public Converter<String, Date> dateConverter() {
        return source -> {
            try {
                LocalDateTime parsed = LocalDateTime.parse(source, LOCAL_DATE_TIME_FORMATTER);
                return Date.from(parsed.atZone(SYSTEM_ZONE).toInstant());
            } catch (DateTimeParseException e) {
                throw new RuntimeException(String.format("Error parsing %s to Date", source));
            }
        };
    }

    /**
     * 字符串转 LocalDate 转换器，按 yyyy-MM-dd 格式解析
     * @return String 到 LocalDate 的转换器
     */
    @Bean
    public Converter<String, LocalDate> localDateConverter() {
        return source -> LocalDate.parse(source, LOCAL_DATE_FORMATTER);
    }

    /**
     * 字符串转 LocalDateTime 转换器，按 yyyy-MM-dd HH:mm:ss 格式解析
     * @return String 到 LocalDateTime 的转换器
     */
    @Bean
    public Converter<String, LocalDateTime> localDateTimeConverter() {
        return source -> LocalDateTime.parse(source, LOCAL_DATE_TIME_FORMATTER);
    }

    /**
     * 基于线程安全 DateTimeFormatter 的 DateFormat 适配器
     */
    private static final class DateTimeFormatterDateFormat extends DateFormat {

        @Override
        public Object clone() {
            return new DateTimeFormatterDateFormat();
        }

        @Override
        public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
            toAppendTo.append(LOCAL_DATE_TIME_FORMATTER.format(date.toInstant().atZone(SYSTEM_ZONE)));
            return toAppendTo;
        }

        @Override
        public Date parse(String source, ParsePosition pos) {
            try {
                LocalDateTime parsed = LocalDateTime.parse(source.substring(pos.getIndex()), LOCAL_DATE_TIME_FORMATTER);
                pos.setIndex(source.length());
                return Date.from(parsed.atZone(SYSTEM_ZONE).toInstant());
            } catch (DateTimeParseException e) {
                pos.setErrorIndex(pos.getIndex());
                return null;
            }
        }
    }
}
