package com.example.upgrade.guard;

/**
 * 当前 Spring Boot 版本低于基座最低基线时抛出的专用异常。
 *
 * <p>携带实际版本与最低要求版本，供 {@link UpgradeSpringBootVersionFailureAnalyzer}
 * 翻译为可读的中文报错与行动建议。</p>
 */
public class UpgradeSpringBootVersionIncompatibleException extends IllegalStateException {

    private final String actualVersion;
    private final String minimumVersion;

    public UpgradeSpringBootVersionIncompatibleException(String actualVersion, String minimumVersion) {
        super("Spring Boot " + actualVersion + " 低于版本基座要求的最低版本 " + minimumVersion);
        this.actualVersion = actualVersion;
        this.minimumVersion = minimumVersion;
    }

    public String getActualVersion() {
        return actualVersion;
    }

    public String getMinimumVersion() {
        return minimumVersion;
    }
}
