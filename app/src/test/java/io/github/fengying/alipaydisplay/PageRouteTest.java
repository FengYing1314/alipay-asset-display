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
}
