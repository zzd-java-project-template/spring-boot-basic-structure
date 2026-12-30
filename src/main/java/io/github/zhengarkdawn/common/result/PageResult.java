package io.github.zhengarkdawn.common.result;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 分页响应，页码从 1 开始。超出末页时保留查询总数。
 *
 * @param total    满足条件的记录总数
 * @param list     当前页数据
 * @param pageNum  当前页码
 * @param pageSize 每页条数
 * @param <T>      记录类型
 */
public record PageResult<T>(long total, List<T> list, long pageNum, long pageSize) {

    public PageResult {
        if (list == null) {
            list = List.of();
        }
    }

    public static <T> PageResult<T> fromPage(IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
    }
}
