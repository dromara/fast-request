package io.github.kings1990.plugin.fastrequest.util;

import com.alibaba.fastjson.JSON;
import io.github.kings1990.plugin.fastrequest.model.CollectionConfiguration.CollectionDetail;
import io.github.kings1990.plugin.fastrequest.model.ParamGroupCollection;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import io.github.kings1990.plugin.fastrequest.model.PostmanCollection;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PostmanExportUtilTest {
    private final ParamKeyValue name = new ParamKeyValue("name", "Ada");
    private final ParamKeyValue file = new ParamKeyValue("file", "sample.txt", 2, "File");
    private final ParamKeyValue disabled = new ParamKeyValue("ignored", "value");
    private final CollectionDetail request = new CollectionDetail("1", "upload", 2);

    PostmanExportUtilTest() {
        disabled.setEnabled(false);
        request.setDomain("https://example.com");
        ParamGroupCollection params = request.getParamGroup();
        params.setUrlParamsKeyValueListJson("[]");
        params.setBodyKeyValueListJson("");
    }

    private PostmanCollection.Body export(List<ParamKeyValue> encoded, List<ParamKeyValue> multipart) {
        ParamGroupCollection params = request.getParamGroup();
        params.setUrlEncodedKeyValueListJson(JSON.toJSONString(encoded));
        params.setMultipartKeyValueListJson(JSON.toJSONString(multipart));
        return PostmanExportUtil.getPostmanCollection(List.of(), request, "test")
                .getItem().get(0).getRequest().getBody();
    }

    @Test
    void rawBodyStillTakesPrecedenceOverFormFields() {
        request.getParamGroup().setBodyKeyValueListJson("{}");
        assertEquals("raw", export(List.of(name), List.of(file)).getMode());
    }

    @Test
    void exportsOnlyEnabledUrlEncodedFields() {
        PostmanCollection.Body body = export(List.of(disabled, name), List.of(file));
        assertEquals("urlencoded", body.getMode());
        assertEquals(1, body.getUrlencoded().size());
        assertEquals("name", body.getUrlencoded().get(0).getKey());
    }

    @Test
    void disabledUrlEncodedFieldsDoNotHideMultipartFiles() {
        PostmanCollection.Body body = export(List.of(disabled), List.of(disabled, file));
        assertEquals("formdata", body.getMode());
        assertEquals(1, body.getFormdata().size());
        assertEquals("sample.txt", body.getFormdata().get(0).getSrc());
    }

    @Test
    void leavesBodyModeUnsetWhenAllFieldsAreDisabled() {
        assertNull(export(List.of(disabled), List.of(disabled)).getMode());
    }
}
