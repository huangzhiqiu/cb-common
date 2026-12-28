package com.cb.parent.demo.version;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * common 包冒烟测试：确认 7 个受管 common 包都在 classpath 上且可正常调用。
 */
class CommonLibrariesSmokeTest {

    @Test
    void allManagedCommonLibrariesShouldBeUsable() throws Exception {
        // Guava
        assertEquals("a,b", Joiner.on(",").join("a", "b"));
        Preconditions.checkArgument(true);

        // Commons Lang3
        assertEquals("Abc", StringUtils.capitalize("abc"));

        // Hutool
        assertEquals("hi cb", StrUtil.format("hi {}", "cb"));

        // Fastjson2
        JSONObject json = JSON.parseObject("{\"a\":1}");
        assertEquals(1, json.getIntValue("a"));

        // Commons Collections4
        assertTrue(CollectionUtils.isEmpty(Collections.emptyList()));

        // Commons IO
        assertEquals("io", IOUtils.toString(new StringReader("io")));

        // Jsoup
        assertEquals("cb", Jsoup.parse("<p>cb</p>").text());
    }
}