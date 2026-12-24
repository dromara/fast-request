package io.github.kings1990.plugin.fastrequest.util;

import io.github.kings1990.plugin.fastrequest.model.DataMapping;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurlUtilTest {
    private final ParamKeyValue disabled = new ParamKeyValue("ignored", "omit", 2, "File", "", false);
    private final ParamKeyValue file = new ParamKeyValue("file", "/tmp/a b;1,2.txt", 2, "File");

    @Test
    void filtersDisabledFieldsAndQuotesMultipartFilePaths() {
        String curl = CurlUtil.build("POST", "https://example.com/upload",
                List.of(new DataMapping("X-Disabled", "omit", false), new DataMapping("X-Mode", "local")),
                List.of(new DataMapping("X-Mode", "global"), new DataMapping("X-Extra", "extra")),
                "", List.of(disabled), List.of(disabled, file, new ParamKeyValue("note", "@O'Brien")));
        assertFalse(curl.contains("omit"));
        assertFalse(curl.contains("ignored"));
        assertFalse(curl.contains("global"));
        assertTrue(curl.contains("-H 'X-Mode: local'"));
        assertTrue(curl.contains("-H 'X-Extra: extra'"));
        assertTrue(curl.contains("-F 'file=@\"/tmp/a b;1,2.txt\"'"));
        assertTrue(curl.contains("--form-string 'note=@O'\\''Brien'"));
    }

    @Test
    void enabledFormTakesPrecedenceOverMultipart() {
        String curl = CurlUtil.build("POST", "https://example.com", List.of(), List.of(), "",
                List.of(disabled, new ParamKeyValue("name", "A&B")), List.of(file));
        assertTrue(curl.contains("--data-raw 'name=A%26B'"));
        assertFalse(curl.contains("ignored"));
        assertFalse(curl.contains("-F "));
    }

    @Test
    void enabledLocalHeaderOverridesGlobalHeaderIgnoringCase() {
        String curl = CurlUtil.build("GET", "https://example.com",
                List.of(new DataMapping("authorization", "local")),
                List.of(new DataMapping("Authorization", "global"),
                        new DataMapping("X-Extra", "extra")),
                "", List.of(), List.of());
        assertTrue(curl.contains("-H 'authorization: local'"));
        assertTrue(curl.contains("-H 'X-Extra: extra'"));
        assertFalse(curl.contains("Authorization: global"));
    }

    @Test
    void jsonDoesNotIncludeInactiveFileOrFormData() {
        String curl = CurlUtil.build("POST", "https://example.com", List.of(), List.of(), "{}",
                List.of(new ParamKeyValue("name", "Ada")), List.of(file));
        assertTrue(curl.contains("--data-raw '{}'"));
        assertFalse(curl.contains("name="));
        assertFalse(curl.contains("-F "));
    }

    @Test
    void rejectsAmbiguousMultipartNamesBeforeCopying() {
        file.setKey("file=other");
        assertThrows(IllegalArgumentException.class, () -> CurlUtil.build("POST", "https://example.com",
                List.of(), List.of(), "", List.of(), List.of(file)));
    }
}
