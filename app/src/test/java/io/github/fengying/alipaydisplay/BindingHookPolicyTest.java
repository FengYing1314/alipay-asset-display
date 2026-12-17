package io.github.fengying.alipaydisplay;

import static org.junit.Assert.*;

import org.junit.Test;

import java.lang.reflect.Method;

public class BindingHookPolicyTest {
    private static final String V4 = "com.alipay.android.render.engine.asset.AssetsHeaderV4View";
    private static final String PAGER =
            "com.alipay.android.render.engine.asset.AssetsHeaderPagerView";
    private static final String MODEL = AssetsCardModel.class.getName();

    @Test
    public void findsUniqueDelegateAcrossBothHostVersions() throws Exception {
        Method m = delegate("M");
        Method o = delegate("O");
        Method q = delegate("Q");
        assertSame(m, BindingHookPolicy.findHeaderDelegate(V4, MODEL, new Method[] {m}));
        assertSame(o, BindingHookPolicy.findHeaderDelegate(PAGER, MODEL, new Method[] {o}));

        Method[] others = OtherMethods.class.getDeclaredMethods();
        Method[] methods = java.util.Arrays.copyOf(others, others.length + 1);
        methods[others.length] = o;
        assertSame(o, BindingHookPolicy.findHeaderDelegate(V4, MODEL, methods));
        methods[others.length] = q;
        assertSame(q, BindingHookPolicy.findHeaderDelegate(PAGER, MODEL, methods));
    }

    @Test
    public void rejectsOtherOwnersAndAmbiguousDelegates() throws Exception {
        Method m = delegate("M");
        Method o = delegate("O");
        Method[] methods = {m};
        assertNull(BindingHookPolicy.findHeaderDelegate(V4.replace("V4", "Old"), MODEL, methods));
        assertNull(BindingHookPolicy.findHeaderDelegate(V4.replace("V4", "Bank"), MODEL, methods));
        assertNull(BindingHookPolicy.findHeaderDelegate(V4 + "$Child", MODEL, methods));
        assertNull(BindingHookPolicy.findHeaderDelegate(V4, MODEL, new Method[] {m, o}));
        assertNull(BindingHookPolicy.findHeaderDelegate(V4, MODEL, new Method[] {o, m}));
    }

    @Test
    public void rejectsOtherContractsAndUnknownSetDataOverloads() throws Exception {
        assertNull(
                BindingHookPolicy.findHeaderDelegate(
                        V4, MODEL, OtherMethods.class.getDeclaredMethods()));
        assertNull(
                BindingHookPolicy.findHeaderDelegate(
                        PAGER, MODEL, new Method[] {delegate("setData")}));
    }

    private static Method delegate(String name) throws NoSuchMethodException {
        return Delegates.class.getDeclaredMethod(
                name, AssetsCardModel.class, boolean.class, boolean.class);
    }

    private static final class AssetsCardModel {}

    private static final class Delegates {
        public void M(AssetsCardModel model, boolean hidden, boolean refresh) {}

        public void O(AssetsCardModel model, boolean hidden, boolean refresh) {}

        public void Q(AssetsCardModel model, boolean hidden, boolean refresh) {}

        public void setData(AssetsCardModel model, boolean hidden, boolean refresh) {}
    }

    private static final class OtherMethods {
        public void setData(AssetsCardModel model, boolean hidden) {}

        public void M(Object model, boolean hidden, int index, int count) {}

        public void O(Object model, boolean hidden, boolean refresh) {}

        public void boxed(AssetsCardModel model, Boolean hidden, boolean refresh) {}

        public void wrongFlag(AssetsCardModel model, boolean hidden, int refresh) {}

        public void extra(AssetsCardModel model, boolean hidden, boolean refresh, boolean flag) {}

        public Void wrongReturn(AssetsCardModel model, boolean hidden, boolean refresh) {
            return null;
        }

        public static void shared(AssetsCardModel model, boolean hidden, boolean refresh) {}

        private void internal(AssetsCardModel model, boolean hidden, boolean refresh) {}
    }
}
