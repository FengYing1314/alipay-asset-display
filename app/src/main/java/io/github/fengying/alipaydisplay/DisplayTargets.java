package io.github.fengying.alipaydisplay;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 已在目标版本核实的展示节点；资源和标题必须同时匹配。 */
public final class DisplayTargets {
    public static final String WEALTH = "com.alipay.android.widget.fortunehome:id/";
    public static final String WEALTH_ROOT = WEALTH + "activity_fh_root";
    static final String TOTAL_AMOUNT = WEALTH + "fh_tv_assets_amount_num";
    static final String INCOME_AMOUNT = WEALTH + "fh_tv_assets_yesterday_num";
    static final String CARD_AMOUNT = WEALTH + "asset_horizon_content";
    static final String TOTAL_TITLE = WEALTH + "fh_tv_assets_amount_title";
    static final String INCOME_TITLE = WEALTH + "fh_tv_assets_yesterday_title";
    static final String CARD_TITLE = WEALTH + "asset_horizon_title";
    static final List<DisplayConfig.Kind> WEALTH_KINDS =
            Collections.unmodifiableList(
                    Arrays.asList(
                            DisplayConfig.Kind.TOTAL,
                            DisplayConfig.Kind.YUEBAO,
                            DisplayConfig.Kind.FUND,
                            DisplayConfig.Kind.WEALTH_INCOME));

    private DisplayTargets() {}

    public static DisplayConfig.Kind wealthKind(String resource, String title) {
        if (TOTAL_AMOUNT.equals(resource) && "总资产(元)".equals(title)) {
            return DisplayConfig.Kind.TOTAL;
        }
        // “昨日体验收益”布局也复用这个金额资源。
        if (INCOME_AMOUNT.equals(resource) && "昨日收益".equals(title)) {
            return DisplayConfig.Kind.WEALTH_INCOME;
        }
        if (CARD_AMOUNT.equals(resource)) {
            if ("余额宝".equals(title)) return DisplayConfig.Kind.YUEBAO;
            if ("基金".equals(title)) return DisplayConfig.Kind.FUND;
        }
        return null;
    }

    public static boolean isVisibleAmount(String text) {
        return text != null
                && text.matches("(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?");
    }

    static boolean isVisibleAmount(DisplayConfig.Kind kind, String text) {
        if (kind == DisplayConfig.Kind.WEALTH_INCOME
                && text != null
                && (text.startsWith("+") || text.startsWith("-"))) {
            return isVisibleAmount(text.substring(1));
        }
        return isVisibleAmount(text);
    }

    /** 纯数字模块产物也不能成为宿主原文，归属标记优先于字符串格式。 */
    static boolean isHostAmount(
            DisplayConfig.Kind kind, String text, boolean moduleOwned, boolean pendingModuleEcho) {
        return !moduleOwned && !pendingModuleEcho && isVisibleAmount(kind, text);
    }

    static boolean isConfigured(DisplayConfig config, DisplayConfig.Kind kind) {
        return !config.amount(kind).isEmpty();
    }

    static String titleResource(String amount) {
        if (TOTAL_AMOUNT.equals(amount)) return TOTAL_TITLE;
        if (INCOME_AMOUNT.equals(amount)) return INCOME_TITLE;
        if (CARD_AMOUNT.equals(amount)) return CARD_TITLE;
        return null;
    }

    static boolean isAmountResource(String name) {
        return titleResource(name) != null;
    }

    static boolean isTitleResource(String name) {
        return TOTAL_TITLE.equals(name) || INCOME_TITLE.equals(name) || CARD_TITLE.equals(name);
    }

    /** 只用于金额节点自身的描述，不能用于推断眼睛按钮的动作方向。 */
    static boolean isHiddenDescription(CharSequence value) {
        if (value == null) return false;
        String text = value.toString();
        return text.contains("隐藏")
                || text.contains("掩码")
                || text.contains("*")
                || text.contains("＊")
                || text.contains("•")
                || text.contains("●");
    }
}
