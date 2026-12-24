package io.github.kings1990.plugin.fastrequest.util;

import io.github.kings1990.plugin.fastrequest.model.DataMapping;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;

import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.stream.Stream;

public class CurlUtil {
    public static String build(String method, String url, List<DataMapping> headers, List<DataMapping> globalHeaders,
                               String json, List<ParamKeyValue> form, List<ParamKeyValue> multipart) {
        StringJoiner command = new StringJoiner(" \\\n");
        command.add("curl -X " + quote(method) + " " + quote(url));
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Stream.concat(headers.stream(), globalHeaders.stream()).filter(DataMapping::getEnabled).forEach(header -> {
            if (names.add(header.getType())) {
                command.add("-H " + quote(header.getType() + ": " + header.getValue()));
            }
        });

        if (!json.isEmpty()) {
            if (names.stream().noneMatch("Content-Type"::equalsIgnoreCase)) {
                command.add("-H 'Content-Type: application/json'");
            }
            command.add("--data-raw " + quote(json));
            return command.toString();
        }

        String encoded = UrlUtil.buildQuery(form);
        if (!encoded.isEmpty()) {
            command.add("--data-raw " + quote(encoded));
            return command.toString();
        }

        for (ParamKeyValue param : multipart) {
            if (!param.getEnabled()) {
                continue;
            }
            if (param.getKey().contains("=")) {
                throw new IllegalArgumentException("cURL multipart field names cannot contain '='.");
            }
            if (!TypeUtil.Type.File.name().equals(param.getType())) {
                command.add("--form-string " + quote(param.getKey() + "=" + param.getValue()));
                continue;
            }
            Object value = param.getValue();
            if (value != null && !value.toString().isBlank()) {
                // Escape the path for cURL's form syntax before quoting the whole shell argument.
                String path = value.toString().replace("\\", "\\\\").replace("\"", "\\\"");
                command.add("-F " + quote(param.getKey() + "=@\"" + path + "\""));
            }
        }
        return command.toString();
    }

    private static String quote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
