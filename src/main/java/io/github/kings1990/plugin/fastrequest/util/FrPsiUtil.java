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

import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiMethod;
import io.github.kings1990.plugin.fastrequest.config.Constant;

public class FrPsiUtil {

    public static Constant.FrameworkType calcFrameworkType(PsiMethod psiMethod) {
        String pathAnnotation = Constant.JaxRsMappingConfig.PATH.getCode();
        if (psiMethod.getAnnotation(pathAnnotation) != null) {
            return Constant.FrameworkType.JAX_RS;
        }
        PsiClass containingClass = psiMethod.getContainingClass();
        if (containingClass != null && containingClass.getAnnotation(pathAnnotation) != null) {
            return Constant.FrameworkType.JAX_RS;
        }
        return Constant.FrameworkType.SPRING;
    }
}
