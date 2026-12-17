package io.github.fengying.alipaydisplay;

import static org.junit.Assert.*;

import org.junit.Test;

public class PageRouteTest {
    @Test
    public void balanceRequiresItsOwnContainerAndRoute() {
        String route = "bf0155f27c322f06e77362dbb3c41988efdae4e371fd0cda6f04d89a729a9eef";
        assertTrue(PageRoute.BALANCE.matches("77700300", route));
        assertFalse(PageRoute.BALANCE.matches("77700300", null));
        assertFalse(PageRoute.BALANCE.matches(null, route));
        assertFalse(PageRoute.BALANCE.matches("77700301", route));
        assertFalse(PageRoute.BALANCE.matches("77700300", PageRoute.FUND.fingerprint));
        assertNull(WebDisplayProfile.matchRouteFingerprints("77700300", route, route));
        assertFalse(PageRoute.BALANCE.matches("77700300", route + "0"));
        assertFalse(PageRoute.BALANCE.matches("20000793", route));
    }

    @Test
    public void fingerprintsKeepTheExistingSchemeAuthorityAndPathEncoding() {
        String expected = "1c9bb01ce1ac60a6d4274b95bb1d89b3d242438b5de8be0dcf08bd18a0607c57";
        assertEquals(
                expected,
                PageRoute.fingerprintOf("https://example.invalid/pages/assets?x=one#section"));
        assertEquals(
                expected,
                PageRoute.fingerprintOf("https://example.invalid/pages/../pages/assets?x=two"));
        assertNotEquals(expected, PageRoute.fingerprintOf("https://example.invalid/pages/other"));
        assertNotEquals(expected, PageRoute.fingerprintOf("https://other.invalid/pages/assets"));
        assertNotEquals(expected, PageRoute.fingerprintOf("http://example.invalid/pages/assets"));
        assertEquals("unknown", PageRoute.fingerprintOf(null));
    }
}
