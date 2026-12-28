package com.cb.parent.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 上下文启动测试：验证继承 cb-common-starter 父 POM 后应用可正常启动。
 */
@SpringBootTest
class CbCommonDemoApplicationTests {

    @Test
    void contextLoads() {
        // 上下文能启动即说明父 POM 的依赖与插件配置生效
    }
}