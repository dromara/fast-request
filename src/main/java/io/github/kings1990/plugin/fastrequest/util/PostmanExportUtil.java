package io.github.kings1990.plugin.fastrequest.util;

import cn.hutool.core.util.URLUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import io.github.kings1990.plugin.fastrequest.model.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

public class PostmanExportUtil {

    /**
     * Node type used by {@link CollectionConfiguration.CollectionDetail}
     * for a saved request. Folder nodes use type {@code 1}.
     */
    private static final int REQUEST_NODE_TYPE = 2;

    private final List<String> hostList = new ArrayList<>();
    private final LinkedHashMap<String, String> headerMap = new LinkedHashMap<>();
    private final List<DataMapping> headers;

    public PostmanExportUtil() {
        this(List.of());
    }

    private PostmanExportUtil(List<DataMapping> headers) {
        this.headers = headers;
    }

    public static PostmanCollection getPostmanCollection(
            List<DataMapping> headers,
            List<DataMapping> globalHeaders,
            CollectionConfiguration.CollectionDetail rootDetail,
            String projectName) {

        List<DataMapping> merged = new ArrayList<>(headers);
        for (DataMapping global : globalHeaders) {
            if (headers.stream().noneMatch(
                    header -> header.getEnabled()
                            && header.getType().equalsIgnoreCase(global.getType()))) {
                merged.add(global);
            }
        }

        return getPostmanCollection(merged, rootDetail, projectName);
    }

    public static PostmanCollection getPostmanCollection(
            List<DataMapping> headers,
            CollectionConfiguration.CollectionDetail rootDetail,
            String projectName) {

        return new PostmanExportUtil(headers).export(rootDetail, projectName);
    }

    private PostmanCollection export(
            CollectionConfiguration.CollectionDetail rootDetail,
            String projectName) {

        List<PostmanCollection.Item> item = collectItems(rootDetail, new ArrayList<>());

        PostmanCollection postmanCollection = new PostmanCollection();
        postmanCollection.setItem(item);

        PostmanCollection.Info info = new PostmanCollection.Info();
        info.setName("FastRequest(" + projectName + ")");
        postmanCollection.setInfo(info);

        List<PostmanCollection.Variable> variableList = new ArrayList<>();
        for (int i = 0; i < hostList.size(); i++) {
            PostmanCollection.Variable variable = new PostmanCollection.Variable();
            variable.setKey("host" + (i == 0 ? "" : i));
            variable.setValue(hostList.get(i));
            variableList.add(variable);
        }

        headerMap.forEach((k, v) -> {
            PostmanCollection.Variable variable = new PostmanCollection.Variable();
            variable.setKey(k);
            variable.setValue(v);
            variableList.add(variable);
        });

        postmanCollection.setVariable(variableList);
        return postmanCollection;
    }

    public static List<PostmanCollection.Item> getItem(
            CollectionConfiguration.CollectionDetail node,
            List<PostmanCollection.Item> itemList) {

        return new PostmanExportUtil().collectItems(node, itemList);
    }

    private List<PostmanCollection.Item> collectItems(
            CollectionConfiguration.CollectionDetail node,
            List<PostmanCollection.Item> itemList) {

        Integer type = node.getType();
        if (type == REQUEST_NODE_TYPE) {
            parseRequest(node, itemList);
        } else {
            PostmanCollection.Item item = new PostmanCollection.Item();
            item.setName(node.getName());

            List<PostmanCollection.Item> childItem = new ArrayList<>();
            List<CollectionConfiguration.CollectionDetail> childList = node.getChildList();
            for (CollectionConfiguration.CollectionDetail childNode : childList) {
                collectItems(childNode, childItem);
            }

            item.setItem(childItem);
            itemList.add(item);
        }

        return itemList;
    }

    private List<PostmanCollection.Item> parseRequest(
            CollectionConfiguration.CollectionDetail node,
            List<PostmanCollection.Item> itemList) {

        PostmanCollection.Item item = new PostmanCollection.Item();
        PostmanCollection.Request request = new PostmanCollection.Request();
        item.setName(node.getName());

        ParamGroupCollection paramGroup = node.getParamGroup();

        String urlParamsKeyValueListJson = paramGroup.getUrlParamsKeyValueListJson();
        String urlEncodedKeyValueListJson = paramGroup.getUrlEncodedKeyValueListJson();
        String multipartKeyValueListJson = paramGroup.getMultipartKeyValueListJson();
        String bodyKeyValueListJson = paramGroup.getBodyKeyValueListJson();

        List<ParamKeyValue> urlParamsKeyValueList = JSON.parseObject(
                urlParamsKeyValueListJson,
                new TypeReference<List<ParamKeyValue>>() {
                });

        List<ParamKeyValue> urlEncodedKeyValueList = JSON.parseObject(
                urlEncodedKeyValueListJson,
                new TypeReference<List<ParamKeyValue>>() {
                });

        List<ParamKeyValue> multipartKeyValueList = JSON.parseObject(
                multipartKeyValueListJson,
                new TypeReference<List<ParamKeyValue>>() {
                });

        request.setMethod(paramGroup.getMethodType());
        request.setHeader(convertToHeader(headers));
        request.setUrl(convertToUrl(
                node.getDomain(),
                paramGroup.getUrl(),
                urlParamsKeyValueList));
        request.setBody(convertToBody(
                urlEncodedKeyValueList,
                multipartKeyValueList,
                bodyKeyValueListJson));

        item.setRequest(request);
        itemList.add(item);
        return itemList;
    }

    private static PostmanCollection.Body convertToBody(
            List<ParamKeyValue> urlEncodedKeyValueList,
            List<ParamKeyValue> multipartKeyValueList,
            String bodyKeyValueListJson) {

        PostmanCollection.Body result = new PostmanCollection.Body();

        if (!bodyKeyValueListJson.isBlank()) {
            // Raw JSON takes precedence over URL-encoded and multipart form fields.
            result.setMode("raw");
            result.setRaw(bodyKeyValueListJson);
            result.setOptions(PostmanCollection.options);
            return result;
        }

        urlEncodedKeyValueList.removeIf(param -> !param.getEnabled());
        if (!urlEncodedKeyValueList.isEmpty()) {
            result.setMode("urlencoded");

            List<PostmanCollection.Urlencoded> urlencodedList =
                    urlEncodedKeyValueList.stream().map(q -> {
                        PostmanCollection.Urlencoded urlencoded =
                                new PostmanCollection.Urlencoded();
                        urlencoded.setKey(q.getKey());
                        urlencoded.setValue(q.getValue().toString());
                        urlencoded.setType("text");
                        return urlencoded;
                    }).collect(Collectors.toList());

            result.setUrlencoded(urlencodedList);
            return result;
        }

        multipartKeyValueList.removeIf(param -> !param.getEnabled());
        if (!multipartKeyValueList.isEmpty()) {
            result.setMode("formdata");

            List<PostmanCollection.Formdata> formdataList =
                    multipartKeyValueList.stream().map(q -> {
                        PostmanCollection.Formdata formdata =
                                new PostmanCollection.Formdata();
                        formdata.setKey(q.getKey());

                        if (TypeUtil.Type.File.name().equals(q.getType())) {
                            formdata.setSrc(q.getValue().toString());
                            formdata.setType("file");
                        } else {
                            formdata.setValue(q.getValue().toString());
                            formdata.setType("text");
                        }

                        return formdata;
                    }).collect(Collectors.toList());

            result.setFormdata(formdataList);
        }

        return result;
    }

    private PostmanCollection.Url convertToUrl(
            String domain,
            String rawUrl,
            List<ParamKeyValue> urlParamsKeyValueList) {

        PostmanCollection.Url result = new PostmanCollection.Url();
        String completeUrl = domain + rawUrl;

        URL url = URLUtil.url(completeUrl);

        // The host variable already contains the full domain (including protocol),
        // so no separate protocol is set.
        int idx = hostList.indexOf(domain);
        if (idx == -1) {
            hostList.add(domain);
            idx = hostList.size() - 1;
        }
        String host = idx == 0 ? "{{host}}" : "{{host" + idx + "}}";

        result.setHost(List.of(host));
        result.setPort(null);
        result.setPath(Arrays.asList(url.getPath().split("/")));
        result.setRaw(host + rawUrl);

        List<PostmanCollection.Query> queryList = urlParamsKeyValueList.stream()
                .filter(ParamKeyValue::getEnabled)
                .map(q -> {
                    PostmanCollection.Query query = new PostmanCollection.Query();
                    query.setKey(q.getKey());
                    query.setValue(q.getValue().toString());
                    return query;
                })
                .collect(Collectors.toList());

        result.setQuery(queryList);
        return result;
    }

    private List<PostmanCollection.Header> convertToHeader(
            List<DataMapping> headerListMapping) {

        if (headerListMapping.isEmpty()) {
            return new ArrayList<>();
        }

        return headerListMapping.stream().map(q -> {
            PostmanCollection.Header header = new PostmanCollection.Header();
            header.setKey(q.getType());
            header.setValue("{{" + q.getType() + "}}");
            header.setDisabled(!q.getEnabled());
            headerMap.put(q.getType(), q.getValue());
            return header;
        }).collect(Collectors.toList());
    }
}
