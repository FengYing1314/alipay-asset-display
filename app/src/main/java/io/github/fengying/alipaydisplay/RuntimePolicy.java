package io.github.fengying.alipaydisplay;

/** 只检查宿主包、主进程和框架能力。各页自行验证当前结构。 */
final class RuntimePolicy {
    static final String PACKAGE = "com.eg.android.AlipayGphone";
    static final String WEALTH_ACTIVITY = PACKAGE + ".AlipayLogin";

    private RuntimePolicy() {}

    static boolean acceptsProcess(
            String process,
            String packageName,
            boolean firstPackage,
            int api,
            boolean remotePreferences) {
        return PACKAGE.equals(process)
                && PACKAGE.equals(packageName)
                && firstPackage
                && api == 102
                && remotePreferences;
    }

    static boolean isWealthActivity(String activityClass) {
        return WEALTH_ACTIVITY.equals(activityClass);
    }

    static boolean isBindingClass(String className) {
        return switch (className) {
            case "com.alipay.android.render.engine.asset.AssetHorizonItemV4View",
                    "com.alipay.android.render.engine.asset.AssetsHeaderV4View",
                    "com.alipay.android.render.engine.asset.AssetsHeaderPagerView",
                    "com.alipay.android.render.engine.asset.AssetsHeaderOldView",
                    "com.alipay.android.render.engine.asset.AssetsHeaderBankView" ->
                    true;
            default -> false;
        };
    }
}
