package com.xinyi.csvmapper.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * CSV 写入专用配置
 *
 * <p> 在 {@link CsvConfig} 基础上扩展了写入行为相关的配置项 </p>
 *
 * @author 新一
 * @date 2026/4/25 10:17
 */
public class CsvWriteConfig extends CsvConfig {

    /**
     * 行分隔符
     */
    private final String lineSeparator;

    /**
     * 是否对所有字段强制加引号
     */
    private final boolean forceQuoteAll;

    /**
     * 是否在 UTF-8 输出开头写入字节序标记
     */
    private final boolean writeBom;

    /**
     * 自定义表头，未指定时使用行适配器提供的列名
     */
    @Nullable
    private final List<String> header;

    /**
     * 构造函数
     *
     * @param builder 写入构建器
     */
    private CsvWriteConfig(WriteBuilder builder) {
        super(builder);
        if (builder.writeBom && !StandardCharsets.UTF_8.equals(getCharset())) {
            throw new IllegalArgumentException("writeBom requires UTF-8");
        }

        this.lineSeparator = builder.lineSeparator;
        this.forceQuoteAll = builder.forceQuoteAll;
        this.writeBom = builder.writeBom;
        this.header = builder.header;
    }

    public String getLineSeparator() {
        return lineSeparator;
    }

    public boolean isForceQuoteAll() {
        return forceQuoteAll;
    }

    public boolean isWriteBom() {
        return writeBom;
    }

    @Nullable
    public List<String> getHeader() {
        return header;
    }

    /**
     * 创建写入配置构建器
     */
    public static WriteBuilder builder() {
        return new WriteBuilder();
    }

    /**
     * 创建默认写入配置
     */
    public static CsvWriteConfig defaultConfig() {
        return builder().build();
    }

    /**
     * 写入配置构建器
     */
    public static class WriteBuilder extends CsvConfig.Builder<WriteBuilder> {

        /// 行分隔符（默认：系统换行符）
        private String lineSeparator = System.lineSeparator();
        /// 是否强制所有字段加引号（默认：false）
        private boolean forceQuoteAll = false;
        /// 是否写入 UTF-8 字节序标记（默认：false）
        private boolean writeBom = false;
        private List<String> header;

        /**
         * 指定序列化时的表头，列名顺序与数据列一致
         *
         * <p> {@link HeaderMode#ABSENT} 模式下省略表头。</p>
         *
         * @param header 列名列表
         * @return 当前构建器
         */
        public WriteBuilder header(@NotNull List<String> header) {
            this.header = Collections.unmodifiableList(new ArrayList<>(header));
            return this;
        }

        /**
         * 设置行分隔符
         */
        public WriteBuilder lineSeparator(String lineSeparator) {
            this.lineSeparator = lineSeparator;
            return this;
        }

        /**
         * 设置是否强制所有字段加引号
         */
        public WriteBuilder forceQuoteAll(boolean forceQuoteAll) {
            this.forceQuoteAll = forceQuoteAll;
            return this;
        }

        /**
         * 设置是否写入 UTF-8 字节序标记，便于表格软件识别文件编码
         *
         * @param writeBom 为 true 时在输出开头写入一次，默认关闭
         * @return 当前构建器
         */
        public WriteBuilder writeBom(boolean writeBom) {
            this.writeBom = writeBom;
            return this;
        }

        /**
         * 构建 {@link CsvWriteConfig}
         *
         * @throws IllegalArgumentException 开启 BOM 且编码为非 UTF-8 时抛出
         */
        @Override
        public CsvWriteConfig build() {
            return new CsvWriteConfig(this);
        }
    }
}