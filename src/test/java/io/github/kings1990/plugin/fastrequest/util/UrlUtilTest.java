package io.github.kings1990.plugin.fastrequest.util;

import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlUtilTest {
    @Test
    void preservesTrailingBase64Padding() {
        assertEquals("YQ==", UrlUtil.parseParamText("data=YQ==").get(0).getValue());
    }

    @Test
    void preservesEmbeddedEqualsSignsAndRepeatedKeys() {
        List<ParamKeyValue> params = UrlUtil.parseParamText("filter=a=b\n&filter=c=d");
        assertEquals(2, params.size());
        assertEquals("filter", params.get(0).getKey());
        assertEquals("a=b", params.get(0).getValue());
        assertEquals("filter", params.get(1).getKey());
        assertEquals("c=d", params.get(1).getValue());
    }

    @Test
    void preservesEmptyValuesAndTypeInference() {
        List<ParamKeyValue> params = UrlUtil.parseParamText("empty=&flag&count=2\r\n&active=true");
        assertEquals("", params.get(0).getValue());
        assertEquals("", params.get(1).getValue());
        assertEquals("Number", params.get(2).getType());
        assertEquals("Boolean", params.get(3).getType());
        assertTrue(UrlUtil.parseParamText("  ").isEmpty());
    }

    @Test
    void acceptsAnEmptyKeyAndValue() {
        ParamKeyValue param = UrlUtil.parseParamText("=").get(0);
        assertEquals("", param.getKey());
        assertEquals("", param.getValue());
    }
}
