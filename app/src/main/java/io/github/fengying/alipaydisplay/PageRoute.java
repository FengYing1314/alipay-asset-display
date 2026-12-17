package io.github.fengying.alipaydisplay;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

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

    static boolean validAppId(String appId) {
        return appId != null && appId.matches("(?:[0-9]{8}|[0-9]{16})");
    }

    static String fingerprintOf(String uri) {
        return hexDigest(routeKey(uri));
    }

    /** 仅用摘要比较路由；查询参数、fragment及原始URL不保留也不输出。 */
    static byte[] routeKey(String value) {
        if (value == null || value.isEmpty() || value.length() > 8192) return null;
        try {
            URI uri = new URI(value).normalize();
            if (uri.isOpaque() || uri.getRawPath() == null || uri.getRawUserInfo() != null)
                return null;
            String route =
                    String.valueOf(uri.getScheme())
                            + ":"
                            + String.valueOf(uri.getRawAuthority())
                            + String.valueOf(uri.getRawPath());
            return MessageDigest.getInstance("SHA-256")
                    .digest(route.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
            return null;
        }
    }

    static String hexDigest(byte[] key) {
        if (key == null || key.length != 32) return "unknown";
        char[] hex = "0123456789abcdef".toCharArray();
        char[] output = new char[64];
        for (int i = 0; i < key.length; i++) {
            int value = key[i] & 0xff;
            output[i * 2] = hex[value >>> 4];
            output[i * 2 + 1] = hex[value & 0xf];
        }
        return new String(output);
    }
}
