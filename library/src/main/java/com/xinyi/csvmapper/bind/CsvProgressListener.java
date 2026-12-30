package com.xinyi.csvmapper.bind;

/**
 * CSV 批量读写进度监听器
 *
 * <p> 每行成功映射或写入缓冲区后，在调用线程回调一次。表头和跳过的空行不计入进度。</p>
 * <p> 回调抛出的异常会中止本次操作并传递给调用方。</p>
 *
 * @author 新一
 * @date 2026/12/30 10:32
 */
@FunctionalInterface
public interface CsvProgressListener {

    /**
     * 读取时逐行解析，总行数未知
     */
    int UNKNOWN_TOTAL = -1;

    /**
     * 通知当前批次的处理进度
     *
     * @param completedRows 已完成的数据行数，从 1 开始
     * @param totalRows 写入时为数据总行数，读取时为 {@link #UNKNOWN_TOTAL}
     */
    void onProgress(int completedRows, int totalRows);
}