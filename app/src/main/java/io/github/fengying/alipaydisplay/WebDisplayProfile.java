package io.github.fengying.alipaydisplay;

/** 业务容器、活动页和实际文档路由必须同时匹配，金额结构由对应脚本复核。 */
enum WebDisplayProfile {
    TOTAL_ASSETS(PageRoute.TOTAL_ASSETS, 4, "total-assets.js"),
    YUEBAO(PageRoute.YUEBAO, 1, "total-assets.js"),
    FUND(PageRoute.FUND, 1, "fund-summary.js");

    final PageRoute route;
    final int targetCount;
    final String scriptPath;

    WebDisplayProfile(PageRoute route, int targetCount, String script) {
        this.route = route;
        this.targetCount = targetCount;
        this.scriptPath = "io/github/fengying/alipaydisplay/" + script;
    }

    static WebDisplayProfile match(String appId, String activityRoute, String documentRoute) {
        return matchRouteFingerprints(
                appId,
                DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(activityRoute)),
                DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(documentRoute)));
    }

    static WebDisplayProfile matchRouteFingerprints(
            String appId, String activityProof, String documentProof) {
        for (WebDisplayProfile profile : values()) {
            if (profile.route.matches(appId, activityProof)
                    && profile.route.fingerprint.equals(documentProof)) return profile;
        }
        return null;
    }

    static boolean acceptsDocument(String route) {
        String proof = DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(route));
        for (WebDisplayProfile profile : values())
            if (profile.route.fingerprint.equals(proof)) return true;
        return false;
    }

    boolean acceptsField(DisplayConfig.Kind kind) {
        return switch (kind) {
            case BALANCE, YUEBAO, FUND, TOTAL -> true;
            case WEALTH_INCOME -> false;
            case TOTAL_INCOME, TOTAL_MONTH_INCOME, TOTAL_YEAR_RATE -> this == TOTAL_ASSETS;
            case FUND_INCOME, FUND_HOLDING_INCOME, FUND_CUMULATIVE_INCOME -> this == FUND;
            case YUEBAO_CUMULATIVE_INCOME -> this == YUEBAO;
        };
    }
}
