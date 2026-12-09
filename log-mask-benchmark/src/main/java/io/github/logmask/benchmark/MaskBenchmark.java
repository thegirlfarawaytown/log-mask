package io.github.logmask.benchmark;

import io.github.logmask.core.MaskEngine;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

/**
 * 性能基准：量化脱敏开销。
 *
 * <p>运行方式见 README「性能基准」一节；结果贴到 README 作为「低开销」的数据支撑。</p>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class MaskBenchmark {

    private final MaskEngine engine = MaskEngine.defaults();

    private final String plain = "用户登录 user=zhangsan amount=100 操作成功";
    private final String sensitive = "用户登录 phone=13812345678 password=123456 idCard=110101199001011234";

    /** 对照基准：不脱敏 */
    @Benchmark
    public String baselineNoMask() {
        return sensitive;
    }

    /** 脱敏纯敏感日志 */
    @Benchmark
    public String maskSensitive() {
        return engine.mask(sensitive);
    }

    /** 脱敏不含敏感信息的普通日志（验证快速拒绝路径） */
    @Benchmark
    public String maskPlain() {
        return engine.mask(plain);
    }
}