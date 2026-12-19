package com.zifang.z.lc.common.utils;

import com.zifang.util.core.time.DateUtil;

/**
 * 时间工具 — 历史公开 API 兼容层（实现已全部收口到 z-util）.
 *
 * <p>本类原有的 Date / LocalDateTime / LocalDate / epoch 互转与格式化方法
 * 已与 {@code com.zifang.util.core.time.DateUtil} /
 * {@link com.zifang.util.core.time.LocalDateTimeUtil} /
 * {@link com.zifang.util.core.time.LocalDateUtil} 逐输入实测等价
 * （含 null 入参），已于 2026-09 收口时删除, 调用点直指 z-util：
 * <table border="1">
 *   <caption>被删除方法与 z-util 对应实现</caption>
 *   <tr><th>原方法</th><th>z-util 对应</th></tr>
 *   <tr><td>fromDate(LocalDateTime)</td><td>DateUtil.fromLocalDateTime</td></tr>
 *   <tr><td>fromDate(Date)</td><td>DateUtil.toLocalDateTime</td></tr>
 *   <tr><td>formatFromDate(Date)</td><td>DateUtil.format</td></tr>
 *   <tr><td>formatFromLocalDateTime</td><td>LocalDateTimeUtil.format</td></tr>
 *   <tr><td>formatDateFromLocalDate</td><td>LocalDateUtil.format</td></tr>
 *   <tr><td>formatFromEpochMillis</td><td>DateUtil.format(DateUtil.fromEpochMilli(..))</td></tr>
 *   <tr><td>formatDateFromEpochMillis</td><td>LocalDateUtil.format(..toLocalDate())</td></tr>
 * </table>
 *
 * <p>下面两个方法保留为本类公开 API 的薄委托：z-util 的
 * {@code DateUtil.getTodayStartStr()} / {@code getTodayEndStr()} 已修正为真正的
 * 当日起止（00:00:00 / 23:59:59）, 与本类原先实现逐输入等价；保留方法仅为兼容
 * 已发布调用方, 新代码请直接使用 {@code DateUtil}.
 *
 * @author zifang
 */
public final class ZLcTimeUtil {

    private ZLcTimeUtil() {
    }

    /**
     * 今天 00:00:00 字符串 (yyyy-MM-dd HH:mm:ss).
     */
    public static String todayStart() {
        return DateUtil.getTodayStartStr();
    }

    /**
     * 今天 23:59:59 字符串 (yyyy-MM-dd HH:mm:ss).
     */
    public static String todayEnd() {
        return DateUtil.getTodayEndStr();
    }
}
