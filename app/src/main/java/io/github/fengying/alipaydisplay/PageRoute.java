package io.github.fengying.alipaydisplay;

/** Web 与 Cube 共用的业务页面标识。版本变化不改变容器和路由的含义。 */
enum PageRoute {
    TOTAL_ASSETS(
            "total-assets",
            "68688004",
            "f102ae1536ea79d13fb2929e0ea6bfe897378bafe5c98d0f8648bfb8adeb384a"),
    YUEBAO(
            "yuebao",
            "2060090000375934",
            "6a9168651f10d7a0250fdc28518a864e998285da3c21a510debe940027a1e87c"),
    FUND("fund", "20000793", "28e71ca38fd84df8cbdd9a3f433e31850047146dca102228eac2708202e14239"),
    BALANCE(
            "balance",
            "77700300",
            "bf0155f27c322f06e77362dbb3c41988efdae4e371fd0cda6f04d89a729a9eef");

    final String key;
    final String appId;
    final String fingerprint;

    PageRoute(String key, String appId, String fingerprint) {
        this.key = key;
        this.appId = appId;
        this.fingerprint = fingerprint;
    }

    boolean matches(String appId, String fingerprint) {
        return this.appId.equals(appId) && this.fingerprint.equals(fingerprint);
    }
}
