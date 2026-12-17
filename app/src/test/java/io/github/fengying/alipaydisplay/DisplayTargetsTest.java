package io.github.fengying.alipaydisplay;

import static org.junit.Assert.*;

import org.junit.Test;

public class DisplayTargetsTest {
    @Test
    public void selectsOnlyVerifiedAssetTitles() {
        String amount = DisplayTargets.WEALTH + "asset_horizon_content";
        assertEquals(DisplayConfig.Kind.YUEBAO, DisplayTargets.wealthKind(amount, "余额宝"));
        assertEquals(DisplayConfig.Kind.FUND, DisplayTargets.wealthKind(amount, "基金"));
        assertNull(DisplayTargets.wealthKind(amount, "花呗"));
        assertNull(DisplayTargets.wealthKind(amount, "保险"));
        assertNull(DisplayTargets.wealthKind(amount, "昨日收益"));
        assertNull(
                DisplayTargets.wealthKind(DisplayTargets.WEALTH + "asset_horizon_profile", "基金"));
        assertNull(
                DisplayTargets.wealthKind(
                        DisplayTargets.WEALTH + "fh_tv_assets_yesterday_num", "总资产(元)"));
    }

    @Test
    public void yesterdayIncomeRequiresItsOwnTitleAndAmountResources() {
        String income = DisplayTargets.WEALTH + "fh_tv_assets_yesterday_num";
        String title = DisplayTargets.WEALTH + "fh_tv_assets_yesterday_title";
        assertTrue(DisplayTargets.isAmountResource(income));
        assertTrue(DisplayTargets.isTitleResource(title));
        assertEquals(title, DisplayTargets.titleResource(income));
        assertEquals(
                DisplayTargets.TOTAL_TITLE,
                DisplayTargets.titleResource(DisplayTargets.TOTAL_AMOUNT));
        assertEquals(
                DisplayTargets.CARD_TITLE,
                DisplayTargets.titleResource(DisplayTargets.CARD_AMOUNT));
        assertEquals(DisplayConfig.Kind.WEALTH_INCOME, DisplayTargets.wealthKind(income, "昨日收益"));
        assertNull(DisplayTargets.wealthKind(income, "昨日体验收益"));
        assertNull(DisplayTargets.wealthKind(income, "今日更新"));
        assertNull(DisplayTargets.wealthKind(income, "昨日收益(元)"));
        assertNull(DisplayTargets.wealthKind(DisplayTargets.TOTAL_AMOUNT, "昨日收益"));
        assertNull(
                DisplayTargets.wealthKind(DisplayTargets.WEALTH + "asset_horizon_profile", "昨日收益"));
        assertFalse(
                DisplayTargets.isConfigured(
                        DisplayConfig.disabled(), DisplayConfig.Kind.WEALTH_INCOME));
    }

    @Test
    public void onlyYesterdayIncomeAcceptsSignedNativeAmounts() {
        DisplayConfig.Kind income = DisplayConfig.Kind.WEALTH_INCOME;
        for (String text : new String[] {"+1,234.56", "-42.10", "+0.01", "-0.01"}) {
            assertTrue(DisplayTargets.isHostAmount(income, text, false, false));
            assertFalse(DisplayTargets.isHostAmount(income, text, true, false));
            assertFalse(DisplayTargets.isHostAmount(income, text, false, true));
            assertFalse(DisplayTargets.isVisibleAmount(text));
            for (DisplayConfig.Kind kind : DisplayTargets.WEALTH_KINDS) {
                if (kind != income) assertFalse(DisplayTargets.isVisibleAmount(kind, text));
            }
        }
        assertTrue(DisplayTargets.isVisibleAmount(income, "0.00"));
        for (String text :
                new String[] {
                    null, "", "****", "--", "+", "-+", "--1.00", "+1,23.45", "-2.1%", "+ 3.00"
                }) {
            assertFalse(text, DisplayTargets.isVisibleAmount(income, text));
        }
    }

    @Test
    public void hiddenAndLoadingAmountsRemainUntouched() {
        assertTrue(DisplayTargets.isVisibleAmount("0.00"));
        assertTrue(DisplayTargets.isVisibleAmount("1,234.56"));
        assertFalse(DisplayTargets.isVisibleAmount("****"));
        assertFalse(DisplayTargets.isVisibleAmount("--"));
        assertFalse(DisplayTargets.isVisibleAmount("加载中"));
        assertFalse(DisplayTargets.isVisibleAmount("3.50%"));
        assertFalse(DisplayTargets.isVisibleAmount("1,23.00"));
        assertFalse(DisplayTargets.isVisibleAmount("演示 100.00"));
    }

    @Test
    public void onlyAmountNodeDescriptionSuppliesMaskSignal() {
        assertTrue(DisplayTargets.isHiddenDescription("总资产已隐藏"));
        assertTrue(DisplayTargets.isHiddenDescription("****"));
        assertTrue(DisplayTargets.isHiddenDescription("●●●●"));
        assertFalse(DisplayTargets.isHiddenDescription(null));
        assertFalse(DisplayTargets.isHiddenDescription("总资产100.00元"));
    }

    @Test
    public void moduleOwnedNumericOutputIsNeverAHostSource() {
        DisplayConfig.Kind kind = DisplayConfig.Kind.TOTAL;
        assertFalse(DisplayTargets.isHostAmount(kind, "9,999.99", true, false));
        assertFalse(DisplayTargets.isHostAmount(kind, "0.00", true, false));
        assertTrue(DisplayTargets.isHostAmount(kind, "9,999.99", false, false));
        assertFalse(DisplayTargets.isHostAmount(kind, "9,999.99", false, true));
        assertFalse(DisplayTargets.isHostAmount(kind, "****", false, false));
        assertFalse(DisplayTargets.isHostAmount(kind, "--", false, false));
    }
}
