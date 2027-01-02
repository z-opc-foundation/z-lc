package com.zifang.z.lc.common.utils;

import com.zifang.util.core.resilience.Retry;
import com.zifang.util.core.lang.StringUtil;
import com.zifang.util.core.lang.concurrency.MdcThreadPoolExecutor;
import com.zifang.util.core.time.DateUtil;
import com.zifang.util.core.time.LocalDateUtil;
import com.zifang.util.core.time.LocalDateTimeUtil;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * z-util 1.0.13 收口"尺"——防重复实现的回归锁.
 *
 * <p>2026-09 把 {@code z-lc-common/utils} 与 z-util 1.0.13 逐个方法、逐个边界实测后：
 *
 * <h3>第 1 组（已删本地实现, 本锁保证 z-util 不漂移）</h3>
 * <ul>
 *   <li>{@link StringUtil#isEmpty(String)} / {@code isNotEmpty(String)} —— 顶掉
 *       本地 ZLcStringUtil.isBlank / isNotBlank（两者只判 null 与 "",
 *       与 z-util 的 isBlank（含纯空白）不同名不同义, 所以映射到 isEmpty）</li>
 *   <li>{@link DateUtil} / {@link LocalDateTimeUtil} / {@link LocalDateUtil} —— 顶掉
 *       ZLcTimeUtil 的 7 个转换/格式化方法</li>
 *   <li>{@link MdcThreadPoolExecutor} —— 顶掉本地 ZLcMDCThreadPoolExecutor
 *       （构造参数一致; 池内线程 MDC 传播实测一致; 本地版在 CallerRunsPolicy 下
 *       会把调用线程的 MDC 清掉, z-util 版恢复原值, 只强不弱）</li>
 * </ul>
 *
 * <h3>第 2 组（保留本地实现, 本锁钉住差异, 不许拿 z-util 同名方法直接替换）</h3>
 * 详见各用例注释. 结论汇总在 z-lc 收口报告里.
 *
 * @author zifang
 */
class ZLcUtilDedupEquivalenceTest {

    // ==================================================================
    // 第 1 组：已收口项的等价锁
    // ==================================================================

    /** 顶掉 ZLcStringUtil.isBlank/isNotBlank：null 与 "" 为空, 纯空白不算空. */
    @Test
    void blankCheckEquivalentToStrippedLocalImpl() {
        // 本地语义: isBlank(s) == (s == null || s.isEmpty())
        String[] inputs = {null, "", " ", "  ", "\t", "\n", "hello", " a "};
        for (String s : inputs) {
            boolean localIsBlank = (s == null || s.isEmpty());
            assertThat(StringUtil.isEmpty(s))
                    .as("isEmpty 必须等价于已删的 ZLcStringUtil.isBlank, input=%s", s)
                    .isEqualTo(localIsBlank);
            assertThat(StringUtil.isNotEmpty(s))
                    .as("isNotEmpty 必须等价于已删的 ZLcStringUtil.isNotBlank, input=%s", s)
                    .isEqualTo(!localIsBlank);
        }
        // 反证：不能改成 z-util 的 isBlank —— 它把纯空白也算空
        assertThat(StringUtil.isBlank(" ")).isTrue();
        assertThat(StringUtil.isEmpty(" ")).isFalse();
    }

    /** 顶掉 ZLcTimeUtil 的 7 个方法：含 null 入参逐一对齐. */
    @Test
    void timeConversionsEquivalentToStrippedLocalImpl() {
        LocalDateTime ldt = LocalDateTime.of(2024, 1, 15, 10, 30, 0);
        Date date = new Date(1700000000000L);
        LocalDate ld = LocalDate.of(2024, 1, 15);

        assertThat(DateUtil.fromLocalDateTime(ldt))
                .isEqualTo(Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));
        assertThat(DateUtil.fromLocalDateTime((LocalDateTime) null)).isNull();
        assertThat(DateUtil.toLocalDateTime(date)).isEqualTo(LocalDateTime.ofInstant(
                date.toInstant(), ZoneId.systemDefault()));
        assertThat(DateUtil.toLocalDateTime((Date) null)).isNull();

        // 本地 formatFromDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date)
        assertThat(DateUtil.format(date))
                .isEqualTo(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date));
        assertThat(DateUtil.format((Date) null)).isNull();

        assertThat(LocalDateTimeUtil.format(ldt)).isEqualTo("2024-01-15 10:30:00");
        assertThat(LocalDateTimeUtil.format((LocalDateTime) null)).isNull();
        assertThat(LocalDateUtil.format(ld)).isEqualTo("2024-01-15");
        assertThat(LocalDateUtil.format((LocalDate) null)).isNull();

        long millis = 1700000000123L;
        Date fromEpoch = DateUtil.fromEpochMilli(millis);
        assertThat(DateUtil.format(fromEpoch)).isEqualTo(LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(millis), ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        assertThat(LocalDateUtil.format(fromEpoch.toInstant().atZone(ZoneId.systemDefault())
                .toLocalDate())).isEqualTo(java.time.Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault()).toLocalDate()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }

    /** z-util 的 getTodayStartStr/getTodayEndStr 为当日起止. */
    @Test
    void todayStartEndStrings() {
        assertThat(DateUtil.getTodayStartStr()).endsWith(" 00:00:00");
        assertThat(DateUtil.getTodayEndStr()).endsWith(" 23:59:59");
        assertThat(DateUtil.getTodayStartStr()).isEqualTo(LocalDate.now() + " 00:00:00");
        assertThat(DateUtil.getTodayEndStr()).isEqualTo(LocalDate.now() + " 23:59:59");
    }

    /** 顶掉 ZLcMDCThreadPoolExecutor：构造签名与池内传播一致, 且不再污染调用线程 MDC. */
    @Test
    void mdcThreadPoolExecutorEquivalentAndSafer() throws Exception {
        MdcThreadPoolExecutor executor = new MdcThreadPoolExecutor(
                2, 4, 60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<Runnable>(100),
                new java.util.concurrent.ThreadFactory() {
                    public Thread newThread(Runnable r) {
                        return new Thread(r);
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
        try {
            MDC.clear();
            assertThat(executor).isInstanceOf(ThreadPoolExecutor.class);

            // 原 ZLcMDCThreadPoolExecutorTest 的 4 个行为用例, 逐条在 z-util 实现上复验
            assertThat(runCapturingMdc(executor, "traceId", "test-trace-123")).isEqualTo("test-trace-123");
            assertThat(runCapturingMdc(executor, null, null)).isNull();
            assertThat(runCapturingMdc(executor, "traceId", "test-trace")).isEqualTo("test-trace");
            assertThat(runPlainTask(executor)).isEqualTo("executed");

            // 差异锁：池满 + CallerRunsPolicy 时, 本地版收尾 MDC.clear() 会把调用线程的上下文清掉,
            // z-util 版恢复原值. 这条只许往好的方向走.
            assertThat(callerRunsPreservesMdc()).isEqualTo("CALLER");
            MDC.clear();
        } finally {
            executor.shutdownNow();
        }
    }

    /** 单线程 + 1 格队列 + CallerRunsPolicy, 第三个任务必然在调用线程就地执行. */
    private String callerRunsPreservesMdc() throws Exception {
        MdcThreadPoolExecutor tiny = new MdcThreadPoolExecutor(
                1, 1, 0L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(1),
                new java.util.concurrent.ThreadFactory() {
                    public Thread newThread(Runnable r) {
                        return new Thread(r);
                    }
                }, new ThreadPoolExecutor.CallerRunsPolicy());
        try {
            MDC.clear();
            MDC.put("traceId", "CALLER");
            CountDownLatch blocker = new CountDownLatch(1);
            tiny.execute(runnables(blocker));      // 占住唯一工作线程
            tiny.execute(runnables(null));         // 占满队列
            MDC.put("traceId", "CALLER");
            tiny.execute(new Runnable() {
                public void run() {
                    /* 队列已满 -> 在调用线程就地执行 */
                }
            });
            return MDC.get("traceId");
        } finally {
            // shutdownNow 会中断还在等 latch 的占位任务, 不留悬线程
            tiny.shutdownNow();
            MDC.clear();
        }
    }

    private Runnable runnables(final CountDownLatch latch) {
        return new Runnable() {
            public void run() {
                if (latch != null) {
                    try {
                        latch.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        };
    }

    private String runCapturingMdc(MdcThreadPoolExecutor executor, String key, String value)
            throws Exception {
        MDC.clear();
        if (key != null) {
            MDC.put(key, value);
        }
        final List<String> seen = new ArrayList<String>();
        final CountDownLatch done = new CountDownLatch(1);
        executor.execute(new Runnable() {
            public void run() {
                seen.add(MDC.get("traceId"));
                done.countDown();
            }
        });
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        MDC.clear();
        return seen.get(0);
    }

    private String runPlainTask(MdcThreadPoolExecutor executor) throws Exception {
        MDC.clear();
        final List<String> seen = new ArrayList<String>();
        final CountDownLatch done = new CountDownLatch(1);
        executor.execute(new Runnable() {
            public void run() {
                seen.add("executed");
                done.countDown();
            }
        });
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        return seen.get(0);
    }

    // ==================================================================
    // 第 2 组：保留项的差异锁
    // ==================================================================




    /**
     * ZLcTaskExecutionUtil 两份实现同名不同义, 且都不能直接换成 z-util Retry：
     * utils 那份 ignoreExceptions = "重试这些"（与 Retry.retryOn 同极性, 但会对 cause 解包后再判类型）,
     * aspect 那份 ignoreExceptions = "命中就立刻抛, 不再重试"（极性相反）.
     */
    @Test
    void taskExecutionIgnorePolarityAndCauseUnwrapDifferFromRetry() throws Exception {
        // (1) 重试次数语义一致：3 次尝试、第 3 次成功
        final int[] hits = {0};
        assertThat(ZLcTaskExecutionUtil.execute(new ZLcTaskExecutionUtil.ZLcTask<String>() {
            public String execute() {
                hits[0]++;
                if (hits[0] < 3) {
                    throw new IllegalStateException("x");
                }
                return "ok";
            }
        }, 3, 1L)).isEqualTo("ok");
        assertThat(hits[0]).isEqualTo(3);

        final int[] uHits = {0};
        assertThat(Retry.builder().maxAttempts(3).backoff(new Retry.FixedBackoff(1L)).build()
                .execute(() -> {
                    uHits[0]++;
                    if (uHits[0] < 3) {
                        throw new IllegalStateException("x");
                    }
                    return "ok";
                })).isEqualTo("ok");
        assertThat(uHits[0]).isEqualTo(3);

        // (2) cause 解包：包装成 RuntimeException(cause=ISE) 时, 本地拿 cause 判类型 -> 认为是"可重试",
        //     跑满 2 次后抛原始 RuntimeException; z-util 拿抛出类型判 -> 第 1 次就抛. 重试次数不同.
        final int[] wrapped = {0};
        assertThatThrownBy(new org.assertj.core.api.ThrowableAssert.ThrowingCallable() {
            public void call() {
                ZLcTaskExecutionUtil.execute(new ZLcTaskExecutionUtil.ZLcTask<String>() {
                    public String execute() {
                        wrapped[0]++;
                        throw new RuntimeException(new IllegalStateException("wrapped"));
                    }
                }, 2, 1L, IllegalStateException.class);
            }
        }).isInstanceOf(RuntimeException.class);
        assertThat(wrapped[0]).isEqualTo(2);
        final int[] utilWrapped = {0};
        assertThatThrownBy(new org.assertj.core.api.ThrowableAssert.ThrowingCallable() {
            public void call() throws Exception {
                Retry.builder().maxAttempts(2).backoff(new Retry.FixedBackoff(1L))
                        .retryOn(IllegalStateException.class).build()
                        .execute(() -> {
                            utilWrapped[0]++;
                            throw new RuntimeException(new IllegalStateException("wrapped"));
                        });
            }
        }).isInstanceOf(RuntimeException.class);
        assertThat(utilWrapped[0]).isEqualTo(1);

        // (3) aspect 那份的 ignoreExceptions 是"命中即抛", 与上面相反（ZLcRetryAspect 在用）
        final int[] aspectHits = {0};
        assertThatThrownBy(new org.assertj.core.api.ThrowableAssert.ThrowingCallable() {
            public void call() throws Exception {
                com.zifang.z.lc.common.aspect.ZLcTaskExecutionUtil.execute(
                        new com.zifang.z.lc.common.aspect.ZLcTaskExecutionUtil.ZLcTask<String>() {
                            public String execute() throws Exception {
                                aspectHits[0]++;
                                throw new IllegalArgumentException("bad");
                            }
                        }, 3, 1L, IllegalArgumentException.class);
            }
        }).isInstanceOf(IllegalArgumentException.class);
        assertThat(aspectHits[0]).isEqualTo(1);   // 命中即抛, 一次都不重试

        // (4) attempts=0：本地按 1 次跑, z-util 直接拒绝构造
        final int[] zero = {0};
        ZLcTaskExecutionUtil.execute(new ZLcTaskExecutionUtil.ZLcTask<String>() {
            public String execute() {
                zero[0]++;
                return "done";
            }
        }, 0, 0L);
        assertThat(zero[0]).isEqualTo(1);
        assertThatThrownBy(new org.assertj.core.api.ThrowableAssert.ThrowingCallable() {
            public void call() {
                Retry.builder().maxAttempts(0);
            }
        }).isInstanceOf(IllegalArgumentException.class);
    }

}
