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

import cn.hutool.core.lang.tree.Tree;
import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.intellij.psi.*;
import com.intellij.psi.javadoc.PsiDocComment;
import com.intellij.psi.javadoc.PsiDocToken;
import com.intellij.psi.util.PsiUtil;
import com.siyeh.ig.psiutils.CollectionUtils;
import io.github.kings1990.plugin.fastrequest.config.FastRequestComponent;
import io.github.kings1990.plugin.fastrequest.model.DataMapping;
import io.github.kings1990.plugin.fastrequest.model.FastRequestConfiguration;
import io.github.kings1990.plugin.fastrequest.model.ParamKeyValue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

public class KV<K, V> extends LinkedHashMap<K, V> {
    private static final String STRING = "java.lang.String";
    private static final String MULTIPART_FILE = "org.springframework.web.multipart.MultipartFile";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
    private static final Gson GSON = new Gson();
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    public static volatile Map<String, Object> normalTypes;
    private static Function<String, String> stringGenerator;

    // 兼容旧版调用方，字段解析已不再读写这些全局状态。
    @Deprecated
    public static Tree<String> root = new Tree<>();
    @Deprecated
    public static Map<String, Integer> parseCount = new HashMap<>();
    @Deprecated
    public static Map<String, Integer> parseListEntityCount = new HashMap<>();
    @Deprecated
    public static Map<String, Integer> parseArrayEntityCount = new HashMap<>();

    static {
        changeConfig();
    }

    /**
     * 重置旧版解析缓存，每次调用 {@link #getFields} 已独立处理循环引用。
     */
    public static void reset() {
        root = new Tree<>();
        parseCount = new HashMap<>();
        parseListEntityCount = new HashMap<>();
        parseArrayEntityCount = new HashMap<>();
    }

    /**
     * 按配置中的类型名更新默认值和字符串生成规则。
     */
    public static synchronized void changeConfig() {
        FastRequestConfiguration config = Objects.requireNonNull(FastRequestComponent.getInstance().getState());
        Map<String, Object> defaults = new HashMap<>();
        for (DataMapping mapping : config.getDefaultDataMappingList()) {
            defaults.put(mapping.getType(), convertDefaultValue(mapping.getType(), mapping.getValue()));
        }
        defaults.put(STRING, "");

        int length = config.getRandomStringLength();
        String strategy = config.getRandomStringStrategy();
        String delimiter = config.getRandomStringDelimiter();
        stringGenerator = name -> StringUtils.randomString(name, delimiter, length, strategy);
        normalTypes = defaults;
    }

    /**
     * 将配置文本转换为参数值，保留设置界面允许留空的包装类型。
     *
     * @param type {@link String} 基本类型名或引用类型全限定名
     * @param value {@link String} 配置中的默认值
     * @return {@link Object} 可直接用于生成请求的值
     */
    private static Object convertDefaultValue(String type, String value) {
        if (value == null || (value.isBlank() && !"java.lang.Character".equals(type) && !"char".equals(type))) {
            return "";
        }
        switch (type) {
            case "byte":
            case "java.lang.Byte":
                return Byte.valueOf(value);
            case "short":
            case "java.lang.Short":
                return Short.valueOf(value);
            case "int":
            case "java.lang.Integer":
                return Integer.valueOf(value);
            case "long":
            case "java.lang.Long":
                return Long.valueOf(value);
            case "float":
            case "java.lang.Float":
                return Float.valueOf(value);
            case "double":
            case "java.lang.Double":
                return Double.valueOf(value);
            case "boolean":
            case "java.lang.Boolean":
                return Boolean.valueOf(value);
            case "java.math.BigDecimal":
                return new BigDecimal(value);
            default:
                return value;
        }
    }

    /**
     * 创建包含一个键值对的有序映射。
     *
     * @param key 初始键
     * @param value 初始值
     * @return {@link KV} 可继续追加参数的映射
     */
    public static <K, V> KV<K, V> by(K key, V value) {
        return new KV<K, V>().set(key, value);
    }

    /**
     * 创建空的有序映射。
     *
     * @return {@link KV} 可按插入顺序遍历的映射
     */
    public static <K, V> KV<K, V> create() {
        return new KV<>();
    }

    /**
     * 按字段顺序生成请求参数，同一次解析共用配置和时间。
     *
     * @param psiClass {@link PsiClass} 请求参数对应的类
     * @return {@link KV} 字段名与参数的映射，未解析到类时返回空映射
     */
    public static KV<String, ParamKeyValue> getFields(PsiClass psiClass) {
        return psiClass == null ? create() : new FieldParser().parse(psiClass);
    }

    private static final class FieldParser {
        private final Map<String, Object> defaults;
        private final Function<String, String> generateString;
        private final Deque<PsiClass> ancestors = new ArrayDeque<>();

        private FieldParser() {
            synchronized (KV.class) {
                defaults = new HashMap<>(normalTypes);
                generateString = stringGenerator;
            }
            Instant now = Instant.now();
            String date = DATE_FORMAT.format(now);
            LocalDateTime local = LocalDateTime.ofInstant(now, JSON.defaultTimeZone.toZoneId());
            defaults.put("java.util.Date", date);
            defaults.put("java.sql.Date", date);
            defaults.put("java.sql.Timestamp", now.toEpochMilli());
            defaults.put("java.time.LocalDate", local.toLocalDate().toString());
            defaults.put("java.time.LocalTime", local.toLocalTime().toString());
            defaults.put("java.time.LocalDateTime", local.toString());
            defaults.put("java.time.YearMonth", YearMonth.from(local).toString());
        }

        /**
         * 展开实例字段，顶层枚举只返回首个枚举常量。
         *
         * @param owner {@link PsiClass} 当前展开的类
         * @return {@link KV} 当前层的参数
         */
        private KV<String, ParamKeyValue> parse(PsiClass owner) {
            KV<String, ParamKeyValue> fields = create();
            if (owner.isEnum()) {
                PsiField constant = firstEnumConstant(owner);
                if (constant != null) {
                    String name = constant.getName();
                    fields.put(name, new ParamKeyValue(name, name, 2, TypeUtil.Type.String.name(), commentOf(constant)));
                }
                return fields;
            }

            for (PsiField field : owner.getAllFields()) {
                if (field.hasModifierProperty(PsiModifier.STATIC)) {
                    continue;
                }
                ParamKeyValue parameter = parseField(owner, field);
                if (parameter != null) {
                    fields.put(field.getName(), parameter);
                }
            }
            return fields;
        }

        /**
         * 解析普通字段或容器中的一个示例元素，跳过无泛型的集合和无法解析的类型。
         *
         * @param owner {@link PsiClass} 当前展开的类
         * @param field {@link PsiField} 待解析的实例字段
         * @return {@link ParamKeyValue} 字段参数，无法展开时返回 null
         */
        private ParamKeyValue parseField(PsiClass owner, PsiField field) {
            PsiType type = field.getType();
            String typeName = type.getCanonicalText();
            boolean array = type instanceof PsiArrayType;
            boolean collection = !array && !defaults.containsKey(typeName)
                    && CollectionUtils.isCollectionClassOrInterface(type);
            if (array || collection) {
                type = array ? type.getDeepComponentType() : PsiUtil.extractIterableTypeParameter(type, false);
                if (type == null) {
                    return null;
                }
                typeName = type.getCanonicalText();
            }

            String name = field.getName();
            String comment = commentOf(field);
            ParamKeyValue parameter;
            if (defaults.containsKey(typeName)) {
                Object value = STRING.equals(typeName) ? generateString.apply(name) : defaults.get(typeName);
                String valueType = "".equals(value) ? TypeUtil.calcType(typeName) : TypeUtil.calcTypeByValue(value);
                String key = collection || (array && type instanceof PsiPrimitiveType) ? "" : name;
                parameter = new ParamKeyValue(key, value, 2, valueType, comment);
            } else if (MULTIPART_FILE.equals(typeName)) {
                parameter = new ParamKeyValue(name, "", 2, TypeUtil.Type.File.name(), comment);
            } else {
                parameter = parseReference(owner, type, name, comment);
            }

            if (parameter == null || (!array && !collection)) {
                return parameter;
            }
            // 参数树要求实体元素直接存放 KV，标量元素保留类型和注释。
            ArrayList<Object> values = new ArrayList<>(1);
            values.add(parameter.getValue() instanceof KV<?, ?> ? parameter.getValue() : parameter);
            return new ParamKeyValue(name, values, 2, TypeUtil.Type.Array.name(), comment);
        }

        /**
         * 取枚举首值或展开子对象，仅沿当前路径检查循环引用。
         *
         * @param owner {@link PsiClass} 当前展开的类
         * @param type {@link PsiType} 字段或容器元素的类型
         * @param name {@link String} 字段名
         * @param comment {@link String} 字段说明
         * @return {@link ParamKeyValue} 引用参数，类型无法解析或指向上级类时返回 null
         */
        private ParamKeyValue parseReference(PsiClass owner, PsiType type, String name, String comment) {
            PsiClass nested = PsiUtil.resolveClassInType(type);
            if (nested == null || ancestors.contains(nested)) {
                return null;
            }
            if (nested.isEnum()) {
                PsiField constant = firstEnumConstant(nested);
                String value = constant == null ? null : constant.getName();
                return new ParamKeyValue(name, value, 2, TypeUtil.Type.String.name(), comment);
            }

            // 检查后再入栈，让直接自引用保留一层示例。
            ancestors.push(owner);
            try {
                return new ParamKeyValue(name, parse(nested), 2, TypeUtil.Type.Object.name(), comment);
            } finally {
                ancestors.pop();
            }
        }

        /**
         * 按声明顺序查找枚举的示例值。
         *
         * @param enumClass {@link PsiClass} 枚举类
         * @return {@link PsiField} 第一个枚举常量，空枚举返回 null
         */
        private static PsiField firstEnumConstant(PsiClass enumClass) {
            for (PsiField field : enumClass.getFields()) {
                if (field instanceof PsiEnumConstant) {
                    return field;
                }
            }
            return null;
        }

        /**
         * 提取字段文档中的描述文本。
         *
         * @param field {@link PsiField} 参数字段
         * @return {@link String} 去除首尾空白的描述，无注释时为空字符串
         */
        private static String commentOf(PsiField field) {
            PsiDocComment doc = field.getDocComment();
            if (doc == null) {
                return "";
            }
            StringBuilder comment = new StringBuilder();
            for (PsiElement element : doc.getDescriptionElements()) {
                if (element instanceof PsiDocToken) {
                    comment.append(element.getText());
                }
            }
            return comment.toString().trim();
        }
    }

    /**
     * 写入或覆盖单个键的值。
     *
     * @param key 目标键
     * @param value 写入的值
     * @return {@link KV} 当前映射
     */
    public KV<K, V> set(K key, V value) {
        put(key, value);
        return this;
    }

    /**
     * 合并其他映射中的键值对，同名键使用传入的值。
     *
     * @param map {@link Map} 待合并的键值对
     * @return {@link KV} 当前映射
     */
    public KV<K, V> set(Map<? extends K, ? extends V> map) {
        putAll(map);
        return this;
    }

    /**
     * 合并另一组有序参数。
     *
     * @param values {@link KV} 待合并的参数
     * @return {@link KV} 当前映射
     */
    public KV<K, V> set(KV<? extends K, ? extends V> values) {
        putAll(values);
        return this;
    }

    /**
     * 删除指定键及其对应的值。
     *
     * @param key {@link Object} 待删除的键
     * @return {@link KV} 当前映射
     */
    public KV<K, V> delete(Object key) {
        remove(key);
        return this;
    }

    /**
     * 按调用方指定的类型读取值。
     *
     * @param key {@link Object} 查询的键
     * @return 对应的值，键不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    public <T> T getAs(Object key) {
        return (T) get(key);
    }

    public String getStr(Object key) {
        return (String) get(key);
    }

    public Integer getInt(Object key) {
        return (Integer) get(key);
    }

    public Long getLong(Object key) {
        return (Long) get(key);
    }

    public Boolean getBoolean(Object key) {
        return (Boolean) get(key);
    }

    public Float getFloat(Object key) {
        return (Float) get(key);
    }

    /**
     * key 存在，并且 value 不为 null
     */
    public boolean notNull(Object key) {
        return get(key) != null;
    }

    /**
     * key 不存在，或者 key 存在但 value 为null
     */
    public boolean isNull(Object key) {
        return get(key) == null;
    }

    /**
     * 判断指定键的值是否为布尔真。
     *
     * @param key {@link Object} 查询的键
     * @return {@link Boolean} 仅当值为布尔真时返回 true
     */
    public boolean isTrue(Object key) {
        return Boolean.TRUE.equals(get(key));
    }

    /**
     * 判断指定键的值是否为布尔假。
     *
     * @param key {@link Object} 查询的键
     * @return {@link Boolean} 仅当值为布尔假时返回 true
     */
    public boolean isFalse(Object key) {
        return Boolean.FALSE.equals(get(key));
    }

    /**
     * 按键的插入顺序序列化为 JSON。
     *
     * @return {@link String} 紧凑的 JSON 文本
     */
    public String toJson() {
        return GSON.toJson(this);
    }

    /**
     * 将有序参数格式化为多行 JSON。
     *
     * @return {@link String} 带缩进的 JSON 文本
     */
    public String toPrettyJson() {
        return PRETTY_GSON.toJson(this);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof KV<?, ?> && super.equals(other);
    }

    /**
     * 读取基本类型在当前配置中的默认值。
     *
     * @param type {@link PsiType} 待查询的字段类型
     * @return {@link Object} 对应的默认值，非基本类型返回 null
     */
    public static Object getPrimitiveDefaultValue(PsiType type) {
        return type instanceof PsiPrimitiveType ? normalTypes.get(type.getCanonicalText()) : null;
    }
}
