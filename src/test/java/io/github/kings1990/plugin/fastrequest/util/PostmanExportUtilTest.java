package io.github.kings1990.plugin.fastrequest.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import io.github.kings1990.plugin.fastrequest.model.CollectionConfiguration.CollectionDetail;
import io.github.kings1990.plugin.fastrequest.model.DataMapping;
import io.github.kings1990.plugin.fastrequest.model.ParamGroupCollection;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import io.github.kings1990.plugin.fastrequest.model.PostmanCollection;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        params.setUrlEncodedKeyValueListJson("[]");
        params.setMultipartKeyValueListJson("[]");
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

    @Test
    void failedExportDoesNotLeaveHostsOrHeadersInNextCollection() {
        CollectionDetail folder = new CollectionDetail("0", "folder", 1);
        CollectionDetail broken = new CollectionDetail("2", "broken", 2);
        broken.getParamGroup().setUrlParamsKeyValueListJson("[");
        folder.setChildList(List.of(request, broken));
        List<DataMapping> headers = List.of(new DataMapping("X-First", "first"));
        assertThrows(JSONException.class, () -> PostmanExportUtil.getPostmanCollection(headers, folder, "first"));

        request.setDomain("https://second.example");
        PostmanCollection next = PostmanExportUtil.getPostmanCollection(List.of(), request, "second");
        assertEquals(1, next.getVariable().size());
        assertEquals("host", next.getVariable().get(0).getKey());
        assertEquals("https://second.example", next.getVariable().get(0).getValue());
        assertEquals(List.of("{{host}}"), next.getItem().get(0).getRequest().getUrl().getHost());
    }

    @Test
    void mergesGlobalHeadersWithoutChangingTheEditorsHeaders() {
        List<DataMapping> local = List.of(new DataMapping("X-Mode", "local"));
        List<DataMapping> global = List.of(new DataMapping("X-Mode", "global"), new DataMapping("X-Extra", "extra"));
        PostmanCollection collection = PostmanExportUtil.getPostmanCollection(local, global, request, "test");
        List<PostmanCollection.Variable> vars = collection.getVariable();
        assertEquals(3, vars.size());
        assertEquals("local", vars.get(1).getValue());
        assertEquals("extra", vars.get(2).getValue());
    }

    @Test
    void enabledLocalHeaderOverridesGlobalHeaderIgnoringCase() {
        PostmanCollection collection = PostmanExportUtil.getPostmanCollection(
                List.of(new DataMapping("authorization", "local")),
                List.of(new DataMapping("Authorization", "global")),
                request, "test");
        assertEquals(1, collection.getItem().get(0).getRequest().getHeader().size());
        PostmanCollection.Variable variable = collection.getVariable().stream()
                .filter(item -> "authorization".equals(item.getKey()))
                .findFirst().orElseThrow();
        assertEquals("local", variable.getValue());
    }

    @Test
    void disabledLocalHeaderDoesNotSuppressEnabledGlobalHeader() {
        PostmanCollection collection = PostmanExportUtil.getPostmanCollection(
                List.of(new DataMapping("authorization", "local", false)),
                List.of(new DataMapping("Authorization", "global")),
                request, "test");
        List<PostmanCollection.Header> headers = collection.getItem().get(0).getRequest().getHeader();
        assertEquals(2, headers.size());
        assertEquals("Authorization", headers.get(1).getKey());
        assertFalse(headers.get(1).getDisabled());
        PostmanCollection.Variable variable = collection.getVariable().stream()
                .filter(item -> "Authorization".equals(item.getKey()))
                .findFirst().orElseThrow();
        assertEquals("global", variable.getValue());
    }
}
