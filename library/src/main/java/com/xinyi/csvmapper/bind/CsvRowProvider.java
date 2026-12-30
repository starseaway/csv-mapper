package com.xinyi.csvmapper.bind;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * CSV 行数据提供器
 *
 * <p> 按写入顺序逐行提供数据，适合在写入时生成行内容。</p>
 *
 * @param <T> 行数据类型
 *
 * @author 新一
 * @date 2026/12/30 10:39
 */
@FunctionalInterface
public interface CsvRowProvider<T> {

    /**
     * 获取指定行的数据
     *
     * @param index 数据行索引，从 0 开始
     * @return 对应行的对象、数组、集合或单值
     * @throws IOException 读取源数据失败时抛出
     */
    @NotNull
    T getRow(int index) throws IOException;
}