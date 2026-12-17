package io.github.fengying.alipaydisplay;

import android.app.Activity;
import android.view.View;

import java.net.URI;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;

/** 只保留页面对象、元数据和短期路由；不输出原URL或页面业务值。 */
final class WebPageIdentity {
    final String documentRoute;
    final String documentFingerprint;
    final WebDisplayProfile profile;
    private final ActiveRenderIdentity owner;
    private final byte[] documentNavigation;

    private WebPageIdentity(
            ActiveRenderIdentity owner, String documentRoute, byte[] documentNavigation) {
        this.owner = owner;
        this.documentRoute = documentRoute;
        this.documentFingerprint =
                DiagnosticPolicy.routeFingerprint(DiagnosticPolicy.routeKey(documentRoute));
        this.profile =
                WebDisplayProfile.matchRouteFingerprints(
                        owner.appId, owner.routeFingerprint, documentFingerprint);
        this.documentNavigation = documentNavigation;
    }

    static WebPageIdentity capture(Activity activity, View webView) {
        return capture(activity, webView, ignored -> {});
    }

    static WebPageIdentity capture(Activity activity, View webView, Consumer<String> diagnostic) {
        try {
            ActiveRenderIdentity owner = ActiveRenderIdentity.capture(activity, diagnostic);
            if (owner == null || canonicalizeDocumentRoute(owner.activityUri) == null) return null;
            if (!owner.owns(webView)) {
                diagnostic.accept("render-owner-unproved");
                return null;
            }
            Object committed = webView.getClass().getMethod("getLastCommittedUrl").invoke(webView);
            if (!(committed instanceof String uri) || uri.isEmpty()) {
                committed = webView.getClass().getMethod("getUrl").invoke(webView);
            }
            if (!(committed instanceof String document)) return null;
            String canonicalDocument = canonicalizeDocumentRoute(document);
            if (canonicalDocument == null) return null;
            return new WebPageIdentity(
                    owner, canonicalDocument, ActiveRenderIdentity.hashFullNavigation(document));
        } catch (ReflectiveOperationException
                | RuntimeException
                | LinkageError
                | NoSuchAlgorithmException ignored) {
            try {
                diagnostic.accept("identity-api-unavailable");
            } catch (RuntimeException | LinkageError ignoredDiagnostic) {
            }
            return null;
        }
    }

    boolean supported() {
        return profile != null;
    }

    boolean same(WebPageIdentity other) {
        return other != null
                && owner.same(other.owner)
                && Arrays.equals(documentNavigation, other.documentNavigation)
                && documentRoute.equals(other.documentRoute);
    }

    private static String canonicalizeDocumentRoute(String value) {
        if (value == null || value.length() > 16384) return null;
        try {
            URI uri = new URI(value).normalize();
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getRawUserInfo() != null) return null;
            String path = uri.getRawPath();
            return "https://"
                    + uri.getHost().toLowerCase(Locale.ROOT)
                    + (uri.getPort() < 0 ? "" : ":" + uri.getPort())
                    + (path == null || path.isEmpty() ? "/" : path);
        } catch (Exception ignored) {
            return null;
        }
    }
}
