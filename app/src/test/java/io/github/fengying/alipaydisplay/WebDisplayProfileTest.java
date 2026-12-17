package io.github.fengying.alipaydisplay;

import static org.junit.Assert.*;

import org.junit.Test;

public class WebDisplayProfileTest {
    private static final String TOTAL_ROUTE =
            "f102ae1536ea79d13fb2929e0ea6bfe897378bafe5c98d0f8648bfb8adeb384a";
    private static final String YUEBAO_ROUTE =
            "6a9168651f10d7a0250fdc28518a864e998285da3c21a510debe940027a1e87c";
    private static final String FUND_ROUTE =
            "28e71ca38fd84df8cbdd9a3f433e31850047146dca102228eac2708202e14239";

    @Test
    public void optionalValuesOnlyReachTheirOwnDocument() {
        for (DisplayConfig.Kind kind : DisplayConfig.Kind.values()) {
            int count = 0;
            for (WebDisplayProfile profile : WebDisplayProfile.values()) {
                if (profile.acceptsField(kind)) count++;
            }
            assertEquals(
                    kind.key(),
                    !kind.isIncome() ? 3 : kind == DisplayConfig.Kind.WEALTH_INCOME ? 0 : 1,
                    count);
        }
        assertTrue(WebDisplayProfile.TOTAL_ASSETS.acceptsField(DisplayConfig.Kind.TOTAL_YEAR_RATE));
        assertTrue(
                WebDisplayProfile.YUEBAO.acceptsField(DisplayConfig.Kind.YUEBAO_CUMULATIVE_INCOME));
        assertTrue(WebDisplayProfile.FUND.acceptsField(DisplayConfig.Kind.FUND_HOLDING_INCOME));
    }

    @Test
    public void matchingAppAndRoutesSelectAProfileWithoutResourceMetadata() {
        assertSame(
                WebDisplayProfile.TOTAL_ASSETS,
                WebDisplayProfile.matchRouteFingerprints("68688004", TOTAL_ROUTE, TOTAL_ROUTE));
        assertSame(
                WebDisplayProfile.YUEBAO,
                WebDisplayProfile.matchRouteFingerprints(
                        "2060090000375934", YUEBAO_ROUTE, YUEBAO_ROUTE));
        assertSame(
                WebDisplayProfile.FUND,
                WebDisplayProfile.matchRouteFingerprints("20000793", FUND_ROUTE, FUND_ROUTE));
    }

    @Test
    public void validRoutesCannotAuthorizeAnotherApp() {
        assertNull(WebDisplayProfile.matchRouteFingerprints(null, FUND_ROUTE, FUND_ROUTE));
        assertNull(WebDisplayProfile.matchRouteFingerprints("68688004", FUND_ROUTE, FUND_ROUTE));
        assertNull(WebDisplayProfile.matchRouteFingerprints("20000243", TOTAL_ROUTE, TOTAL_ROUTE));
    }

    @Test
    public void bothRoutesMustBelongToTheSelectedProfile() {
        for (String other : new String[] {null, "unknown", TOTAL_ROUTE, YUEBAO_ROUTE}) {
            assertNull(WebDisplayProfile.matchRouteFingerprints("20000793", other, FUND_ROUTE));
            assertNull(WebDisplayProfile.matchRouteFingerprints("20000793", FUND_ROUTE, other));
            assertNull(WebDisplayProfile.matchRouteFingerprints("20000793", other, other));
        }
    }

    @Test
    public void unknownOrIncompleteIdentitiesNeverChooseAProfile() {
        String unknownRoute = "https://example.invalid/";
        assertNull(WebDisplayProfile.match(null, null, null));
        assertNull(WebDisplayProfile.match("20000243", unknownRoute, unknownRoute));
        assertNull(WebDisplayProfile.match("68688004", unknownRoute, unknownRoute));
        assertNull(WebDisplayProfile.match("2060090000375934", unknownRoute, unknownRoute));
        assertNull(WebDisplayProfile.match("68688004", null, null));
        assertFalse(WebDisplayProfile.acceptsDocument(null));
        assertFalse(WebDisplayProfile.acceptsDocument(unknownRoute));
    }
}
