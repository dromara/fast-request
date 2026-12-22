package io.github.kings1990.plugin.fastrequest.util;

import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @Test
    void appendsRepeatedParametersInOrderBeforeFragment() {
        List<ParamKeyValue> params = UrlUtil.parseParamText("tag=red&skip=no&x=a b&tag=blue&tag=blue");
        params.get(1).setEnabled(false);
        assertEquals("/items?lang=zh&tag=red&x=a%20b&tag=blue&tag=blue#top",
                UrlUtil.appendQuery("/items?lang=zh#top", params));
    }

    @Test
    void handlesEmptyQueriesAndTrailingSeparators() {
        List<ParamKeyValue> params = UrlUtil.parseParamText("page=2");
        assertEquals("/items?page=2", UrlUtil.appendQuery("/items", params));
        assertEquals("/items?page=2", UrlUtil.appendQuery("/items?", params));
        assertEquals("/items?a=1&page=2", UrlUtil.appendQuery("/items?a=1&", params));
        assertEquals("/items?page=2#?", UrlUtil.appendQuery("/items#?", params));
        params.get(0).setEnabled(false);
        assertEquals("/items?a=1#top", UrlUtil.appendQuery("/items?a=1#top", params));
    }

    @Test
    void editingTextKeepsDisabledRowsOutOfRequestsButAvailableInTable() {
        List<ParamKeyValue> rows = UrlUtil.parseParamText("skip=hidden&page=1");
        rows.get(0).setEnabled(false);
        String text = UrlUtil.restoreParamText("skip=\n&page=1", rows);
        assertEquals("page=1", text);
        assertSame(rows, UrlUtil.applyParamText(text, rows));
        List<ParamKeyValue> edited = UrlUtil.applyParamText("page=2", rows);
        assertSame(rows.get(0), edited.get(0));
        assertEquals("page=2", UrlUtil.buildQuery(edited));
        assertEquals("page=2", UrlUtil.restoreParamText("page=2", rows));
    }
}
