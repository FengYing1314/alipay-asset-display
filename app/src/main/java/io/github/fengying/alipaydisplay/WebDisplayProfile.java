package io.github.fengying.alipaydisplay;

import java.util.Arrays;
import java.util.List;

/** 仅允许实机已确认的业务页面、资源版本和文档路由组合。 */
enum WebDisplayProfile {
    TOTAL_ASSETS(
            "total-assets",
            4,
            "68688004",
            "f102ae1536ea79d13fb2929e0ea6bfe897378bafe5c98d0f8648bfb8adeb384a",
            "0.1.2610262057.8",
            "0.1.2612171616.48"),
    YUEBAO(
            "yuebao",
            1,
            "2060090000375934",
            "6a9168651f10d7a0250fdc28518a864e998285da3c21a510debe940027a1e87c",
            "0.2.2610131729.24",
            "0.2.2611231940.30"),
    FUND(
            "fund",
            1,
            "20000793",
            "28e71ca38fd84df8cbdd9a3f433e31850047146dca102228eac2708202e14239",
            "3.36.2610281608.47",
            "3.36.2612151547.46");

    final String key;
    final int targetCount;
    final String scriptPath;
    private final String appId;
    private final String routeFingerprint;
    private final List<String> resourceVersions;

    WebDisplayProfile(
            String key,
            int targetCount,
            String appId,
            String routeFingerprint,
            String... resourceVersions) {
        this.key = key;
        this.targetCount = targetCount;
        this.scriptPath =
                "io/github/fengying/alipaydisplay/"
                        + ("fund".equals(key) ? "fund-summary.js" : "total-assets.js");
        this.appId = appId;
        this.routeFingerprint = routeFingerprint;
        this.resourceVersions = Arrays.asList(resourceVersions);
    }

    static WebDisplayProfile match(
            String appId, String version, String activityRoute, String documentRoute) {
        return matchRouteFingerprints(
                appId,
                version,
                DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(activityRoute)),
                DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(documentRoute)));
    }

    static WebDisplayProfile matchRouteFingerprints(
            String appId, String version, String activityProof, String documentProof) {
        for (WebDisplayProfile profile : values()) {
            if (profile.appId.equals(appId)
                    && profile.resourceVersions.contains(version)
                    && profile.routeFingerprint.equals(activityProof)
                    && profile.routeFingerprint.equals(documentProof)) return profile;
        }
        return null;
    }

    static boolean acceptsDocument(String route) {
        String proof = DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(route));
        for (WebDisplayProfile profile : values())
            if (profile.routeFingerprint.equals(proof)) return true;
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
