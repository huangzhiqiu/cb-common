package com.example.upgrade.guard;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量版本号比较工具（包内使用，不引第三方依赖）。
 *
 * <p>约定：按 {@code .} 切分数字前缀逐段比较，缺段补 0，忽略 {@code -SNAPSHOT} / {@code +build}
 * 等后缀；{@link #sameMinor(String, String)} 只比较「主.次」两段。</p>
 */
final class SemVer {

    private static final Pattern DIGITS = Pattern.compile("\\d+");

    private SemVer() {
    }

    /**
     * 比较两个版本号。
     *
     * @return 负数表示 {@code v1} 低于 {@code v2}；0 表示相等；正数表示 {@code v1} 高于 {@code v2}
     */
    static int compare(String v1, String v2) {
        int[] a = parse(v1);
        int[] b = parse(v2);
        int len = Math.max(a.length, b.length);
        for (int i = 0; i < len; i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) {
                return Integer.compare(x, y);
            }
        }
        return 0;
    }

    /**
     * 判断两个版本是否处于同一个「主.次」版本线（例如 4.1.3 与 4.1.5 同线，4.1.x 与 4.2.x 不同线）。
     */
    static boolean sameMinor(String v1, String v2) {
        int[] a = parse(v1);
        int[] b = parse(v2);
        return major(a) == major(b) && minor(a) == minor(b);
    }

    private static int major(int[] segments) {
        return segments.length > 0 ? segments[0] : 0;
    }

    private static int minor(int[] segments) {
        return segments.length > 1 ? segments[1] : 0;
    }

    private static int[] parse(String version) {
        if (version == null || version.isBlank()) {
            return new int[0];
        }
        // 去掉 -SNAPSHOT / +build 等后缀
        String core = version.trim().split("[+-]")[0];
        String[] parts = core.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            Matcher matcher = DIGITS.matcher(parts[i].trim());
            numbers[i] = matcher.find() ? Integer.parseInt(matcher.group()) : 0;
        }
        return numbers;
    }
}
