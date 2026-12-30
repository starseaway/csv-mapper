package com.xinyi.csvmapper.bind;

import com.xinyi.csvmapper.buffered.writer.CsvWriter;
import com.xinyi.csvmapper.config.CsvWriteConfig;
import com.xinyi.csvmapper.config.HeaderMode;
import com.xinyi.csvmapper.mapper.CsvRowAdapter;

import org.jetbrains.annotations.NotNull;

import java.io.Closeable;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/**
 * CSV 对象写入器
 *
 * <p> 通过 {@link CsvRowAdapter} 将行对象逐个序列化为 CSV 行。</p>
 *
 * @param <T> 源对象类型
 *
 * @author 新一
 * @date 2026/4/23 15:23
 */
public class CsvObjectWriter<T> implements Closeable {

    /**
     * CSV 写入器
     */
    private final CsvWriter mCsvWriter;

    /**
     * 行适配器
     */
    private final CsvRowAdapter<T> mRowAdapter;

    /**
     * 表头及批量写入进度配置
     */
    private final CsvWriteConfig mConfig;

    /**
     * 构造函数
     *
     * @param csvWriter CSV 写入器
     * @param rowAdapter 行适配器
     */
    public CsvObjectWriter(@NotNull CsvWriter csvWriter, @NotNull CsvRowAdapter<T> rowAdapter) {
        this(csvWriter, rowAdapter, CsvWriteConfig.defaultConfig());
    }

    /**
     * 使用指定配置创建对象写入器
     *
     * @param csvWriter CSV 写入器
     * @param rowAdapter 行适配器
     * @param config 写入配置
     */
    public CsvObjectWriter(
            @NotNull CsvWriter csvWriter,
            @NotNull CsvRowAdapter<T> rowAdapter,
            @NotNull CsvWriteConfig config) {
        this.mCsvWriter = csvWriter;
        this.mRowAdapter = rowAdapter;
        this.mConfig = config;
    }

    /**
     * 写入表头
     *
     * <p> 优先使用自定义列名，未指定时由行适配器提供。</p>
     *
     * @throws IOException 写入失败时抛出
     */
    public void writeHeader() throws IOException {
        if (mConfig.getHeaderMode() == HeaderMode.ABSENT) {
            return;
        }

        List<String> header = mConfig.getHeader();
        if (header == null) {
            header = mRowAdapter.header();
        }

        if (header != null) {
            mCsvWriter.writeHeader(header);
        }
    }

    /**
     * 写入一个对象
     *
     * @param object 源对象
     * @throws IOException 写入失败时抛出
     */
    public void writeObject(@NotNull T object) throws IOException {
        mCsvWriter.writeRow(mRowAdapter.toCells(object));
    }

    /**
     * 写入对象列表
     *
     * @param objects 源对象列表
     * @throws IOException 写入失败时抛出
     */
    public void writeAll(@NotNull List<T> objects) throws IOException {
        // 顺序遍历，避免链表按索引取值时反复查找。
        Iterator<T> iterator = objects.iterator();
        writeAll(objects.size(), index -> iterator.next());
    }

    /**
     * 按索引逐行获取数据并写入
     *
     * @param rowCount 数据总行数
     * @param provider 行数据提供器
     * @throws IllegalArgumentException 数据行数为负数时抛出
     * @throws IOException 获取或写入数据失败时抛出
     */
    public void writeAll(int rowCount, @NotNull CsvRowProvider<? extends T> provider) throws IOException {
        if (rowCount < 0) {
            throw new IllegalArgumentException("Row count must not be negative");
        }

        CsvProgressListener listener = mConfig.getProgressListener();
        for (int index = 0; index < rowCount; index++) {
            writeObject(provider.getRow(index));
            if (listener != null) {
                listener.onProgress(index + 1, rowCount);
            }
        }
    }

    @Override
    public void close() throws IOException {
        mCsvWriter.close();
    }
}