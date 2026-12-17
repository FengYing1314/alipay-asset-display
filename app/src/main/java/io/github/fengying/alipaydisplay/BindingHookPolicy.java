package io.github.fengying.alipaydisplay;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** 仅允许已核实会绕过 setData 的两个原生金额隐藏委托。 */
final class BindingHookPolicy {
    private BindingHookPolicy() {}

    static Method findHeaderDelegate(String owner, String headerModel, Method[] declaredMethods) {
        if (!"com.alipay.android.render.engine.asset.AssetsHeaderV4View".equals(owner)
                && !"com.alipay.android.render.engine.asset.AssetsHeaderPagerView".equals(owner))
            return null;

        // 宿主更新可能改变混淆名，只有唯一匹配的实例方法才能证明隐藏参数的归属。
        Method delegate = null;
        for (Method method : declaredMethods) {
            int modifiers = method.getModifiers();
            if (!Modifier.isPublic(modifiers)
                    || Modifier.isStatic(modifiers)
                    || method.getReturnType() != void.class
                    || method.getParameterCount() != 3) continue;
            Class<?>[] parameters = method.getParameterTypes();
            if (!headerModel.equals(parameters[0].getName())
                    || parameters[1] != boolean.class
                    || parameters[2] != boolean.class) continue;
            if (delegate != null || "setData".equals(method.getName())) return null;
            delegate = method;
        }
        return delegate;
    }
}
