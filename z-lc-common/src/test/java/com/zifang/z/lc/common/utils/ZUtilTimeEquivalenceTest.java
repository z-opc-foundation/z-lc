package com.zifang.z.lc.common.utils;

import com.zifang.util.core.time.DateUtil;
import com.zifang.util.core.time.LocalDateUtil;
import com.zifang.util.core.time.LocalDateTimeUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * z-util 时间工具的等价性回归（原 ZLcTimeUtil 的用例，断言对象已全部是 z-util）。
 *
 * <p>2026-09 收口：原 ZLcTimeUtil 的 7 个日期转换/格式化方法与 z-util 逐输入实测等价（含 null），
 * 本地实现已删除。2026-12-05 二次收口：z-util 1.2.13 修好了
 * {@code getTodayStartStr}/{@code getTodayEndStr}（此前两者都返回"当前时刻"），
 * 本地那两个方法随之删除 —— 本类保留原用例的期望值，断言对象全部是 z-util。
 *
 * @author zifang
 */
class ZUtilTimeEquivalenceTest {

    @Test
    void shouldReturnNullForNullLocalDateTimeToDate() {
        assertThat(DateUtil.fromLocalDateTime((LocalDateTime) null)).isNull();
    }

    @Test
    void shouldConvertLocalDateTimeToDate() {
        LocalDateTime ldt = LocalDateTime.of(2024, 1, 15, 10, 30, 0);
        Date date = DateUtil.fromLocalDateTime(ldt);
        assertThat(date).isNotNull();
    }

    @Test
    void shouldReturnNullForNullDateToLocalDateTime() {
        assertThat(DateUtil.toLocalDateTime((Date) null)).isNull();
    }

    @Test
    void shouldConvertDateToLocalDateTime() {
        Date date = new Date();
        LocalDateTime ldt = DateUtil.toLocalDateTime(date);
        assertThat(ldt).isNotNull();
    }

    @Test
    void shouldReturnNullForNullFormatFromDate() {
        assertThat(DateUtil.format((Date) null)).isNull();
    }

    @Test
    void shouldFormatDate() {
        Date date = new Date(0);
        String result = DateUtil.format(date);
        assertThat(result).isNotNull();
        assertThat(result).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
    }

    @Test
    void shouldReturnNullForNullFormatFromLocalDateTime() {
        assertThat(LocalDateTimeUtil.format((LocalDateTime) null)).isNull();
    }

    @Test
    void shouldFormatLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2024, 1, 15, 10, 30, 0);
        String result = LocalDateTimeUtil.format(ldt);
        assertThat(result).isEqualTo("2024-01-15 10:30:00");
    }

    @Test
    void shouldReturnNullForNullFormatDateFromLocalDate() {
        assertThat(LocalDateUtil.format((LocalDate) null)).isNull();
    }

    @Test
    void shouldFormatLocalDate() {
        LocalDate ld = LocalDate.of(2024, 1, 15);
        String result = LocalDateUtil.format(ld);
        assertThat(result).isEqualTo("2024-01-15");
    }

    @Test
    void shouldFormatFromEpochMillis() {
        long millis = 0L;
        String result = DateUtil.format(DateUtil.fromEpochMilli(millis));
        assertThat(result).isNotNull();
        assertThat(result).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
    }

    @Test
    void shouldFormatDateFromEpochMillis() {
        long millis = 0L;
        LocalDate day = DateUtil.fromEpochMilli(millis).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        String result = LocalDateUtil.format(day);
        assertThat(result).isNotNull();
        assertThat(result).matches("\\d{4}-\\d{2}-\\d{2}");
    }

    @Test
    void shouldReturnTodayStart() {
        // z-util 1.2.13 起返回真当天 00:00:00（此前返回"当前时刻"）
        assertThat(DateUtil.getTodayStartStr()).matches("\\d{4}-\\d{2}-\\d{2} 00:00:00");
    }

    @Test
    void shouldReturnTodayEnd() {
        assertThat(DateUtil.getTodayEndStr()).matches("\\d{4}-\\d{2}-\\d{2} 23:59:59");
    }
}
