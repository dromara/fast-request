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

package io.github.kings1990.plugin.fastrequest.generator;

import com.google.common.base.Splitter;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiMethod;
import io.github.kings1990.plugin.fastrequest.model.ParamNameType;

import java.util.List;
import java.util.regex.Pattern;

public abstract class FastUrlGenerator {
    private static final Pattern TYPE_SEPARATOR_PATTERN = Pattern.compile("<|>|[|]");
    public abstract String generate(PsiElement psiElement);

    /**
     * 获取方法级映射路径，例如 {@code @GetMapping("/{id}")} 或 {@code @Path("/{id}")}。
     *
     * @param psiMethod 待解析的接口方法
     * @return 方法级路径，不含类级路径前缀
     * @author Kings
     * @date 2021/05/23
     */
    public abstract String getMethodRequestMappingUrl(PsiMethod psiMethod);

    /**
     * 获取方法所在类的路径前缀，例如 {@code @RequestMapping("/users")} 或 {@code @Path("/users")}。
     *
     * @param psiMethod 待解析的接口方法
     * @return 类级路径，不含方法级路径
     * @author Kings
     * @date 2021/05/23
     */
    public abstract String getClassRequestMappingUrl(PsiMethod psiMethod);


    /**
     * 收集供路径参数和请求参数解析器使用的方法参数。
     *
     * @param psiMethod 待解析的接口方法
     * @return 包含参数名、类型和解析方式的 {@link ParamNameType} 列表
     * @author Kings
     * @date 2021/05/24
     */
    public abstract List<ParamNameType> getMethodUrlParamList(PsiMethod psiMethod);

    /** 收集供请求体解析器使用的方法参数。 */
    public abstract List<ParamNameType> getMethodBodyParamList(PsiMethod psiMethod);


    /**
     * 获取接口方法的描述。
     *
     * @param psiMethod 待解析的接口方法
     * @return 接口描述文本
     * @author Kings
     * @date 2021/07/27
     */
    public abstract String getMethodDescription(PsiMethod psiMethod);

    public abstract String getMethodType(PsiMethod psiMethod);

    public boolean judgeIgnore(List<String> ignoreList, String canonicalText) {
        List<String> allTypeList = Splitter.on(TYPE_SEPARATOR_PATTERN).trimResults().omitEmptyStrings().splitToList(canonicalText);
        return allTypeList.stream().anyMatch(ignoreList::contains);
    }
}
