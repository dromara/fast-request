/*
 *
 *  * Copyright (C) 2021 WangSheng darkings1990@gmail.com
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU Affero General Public License as published
 *  * by the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU Affero General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU Affero General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *  
 */

package io.github.kings1990.plugin.fastrequest.util;

import cn.hutool.core.net.url.UrlQuery;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;
import org.apache.commons.lang3.StringUtils;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UrlUtil {
    private static final Pattern PATH_PARAM_PATTERN = Pattern.compile("\\{([^}]*)}");
    public static List<String> paramPathParam(String url) {
        List<String> result = new ArrayList<>();
        if(StringUtils.isBlank(url)){
            return result;
        }
        Matcher m = PATH_PARAM_PATTERN.matcher(url);
        while (m.find()) {
            result.add(m.group(1));
        }
        return result;
    }

    public static List<ParamKeyValue> parseParamText(String text) {
        List<ParamKeyValue> params = new ArrayList<>();
        if (StringUtils.isBlank(text)) {
            return params;
        }
        for (String param : text.split("&")) {
            String[] pair = param.split("=", 2);
            String value = pair.length == 2 ? pair[1].replace("\r", "").replace("\n", "") : "";
            params.add(new ParamKeyValue(pair[0], value, 2, TypeUtil.calcTypeByStringValue(value)));
        }
        return params;
    }

    public static String formatParamText(List<ParamKeyValue> rows) {
        return formatParamText(rows, false);
    }

    public static String restoreParamText(String saved, List<ParamKeyValue> rows) {
        // Older collections stored a blank placeholder for each disabled row.
        return formatParamText(rows, true).equals(saved) ? formatParamText(rows) : saved;
    }

    private static String formatParamText(List<ParamKeyValue> rows, boolean includeDisabled) {
        StringJoiner text = new StringJoiner("\n&");
        for (ParamKeyValue row : rows) {
            if (row.getEnabled() || includeDisabled) {
                String key = row.getCustomFlag() == 2 ? row.getKey() + "=" : "";
                text.add(row.getEnabled() ? key + row.getValue() : key);
            }
        }
        return text.toString();
    }

    public static List<ParamKeyValue> applyParamText(String text, List<ParamKeyValue> rows) {
        if (text.equals(formatParamText(rows))) {
            return rows;
        }
        List<ParamKeyValue> edited = parseParamText(text);
        // Disabled rows are hidden in Text but must remain available in Table.
        for (int i = 0; i < rows.size(); i++) {
            ParamKeyValue row = rows.get(i);
            if (!row.getEnabled()) {
                edited.add(Math.min(i, edited.size()), row);
            }
        }
        return edited;
    }

    static String buildQuery(List<ParamKeyValue> params) {
        UrlQuery query = new UrlQuery();
        for (ParamKeyValue param : params) {
            if (param.getEnabled()) {
                query.add(param.getKey(), param.getValue());
            }
        }
        return query.build(StandardCharsets.UTF_8);
    }

    public static String appendQuery(String url, List<ParamKeyValue> params) {
        String query = buildQuery(params);
        if (query.isEmpty()) {
            return url;
        }
        int fragment = url.indexOf('#');
        String base = fragment < 0 ? url : url.substring(0, fragment);
        int start = base.indexOf('?');
        String separator = "?";
        if (start >= 0) {
            separator = start == base.length() - 1 || base.endsWith("&") ? "" : "&";
        }
        return base + separator + query + url.substring(base.length());
    }

    public static boolean isURL(String url) {
        try {
            url = (url.startsWith("http://") || url.startsWith("https://")) ? url : "http://" + url;
            new URL(url).toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
