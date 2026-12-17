package io.github.fengying.alipaydisplay;

import android.content.SharedPreferences;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** 只保存用户输入的显示金额，不读取账户资产。 */
public final class DisplayConfig {
    public static final String GROUP = "display";
    public static final int SCHEMA = 1;
    private static final Pattern AMOUNT = Pattern.compile("[0-9]{1,9}(?:\\.[0-9]{1,2})?");
    private static final Pattern INCOME = Pattern.compile("[+-]?" + AMOUNT.pattern());

    public final boolean enabled;
    public final boolean diagnostics;
    public final long revision;
    private final String[] amounts;

    private DisplayConfig(boolean enabled, boolean diagnostics, long revision, String[] amounts) {
        this.enabled = enabled;
        this.diagnostics = diagnostics;
        this.revision = revision;
        this.amounts = amounts.clone();
    }

    public static DisplayConfig disabled() {
        String[] amounts = new String[Kind.values().length];
        for (Kind kind : Kind.values()) amounts[kind.ordinal()] = kind.defaultAmount();
        return new DisplayConfig(false, false, 0L, amounts);
    }

    public String amount(Kind kind) {
        return amounts[kind.ordinal()];
    }

    public String formatted(Kind kind) {
        String value = amount(kind);
        if (value.isEmpty()) return "";
        BigDecimal number = new BigDecimal(value);
        DecimalFormat formatter =
                new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        formatter.setRoundingMode(RoundingMode.UNNECESSARY);
        if (kind.isIncome() && number.signum() > 0) formatter.setPositivePrefix("+");
        return formatter.format(number) + (kind.isRate() ? "%" : "");
    }

    /** 接受普通十进制输入，禁止隐式舍入、正负号、逗号和科学计数法。 */
    public static String normalize(String input) {
        return normalize(input, false);
    }

    private static String normalize(String input, boolean income) {
        if (input == null) {
            throw new IllegalArgumentException("请输入金额");
        }
        String text = input.trim();
        if (income && text.isEmpty()) return "";
        if (!(income ? INCOME : AMOUNT).matcher(text).matches()) {
            if (income) throw new IllegalArgumentException("收益最多九位整数、两位小数，不含逗号");
            throw new IllegalArgumentException("金额须为 0～999999999.99，最多两位小数，不含逗号");
        }
        return new BigDecimal(text).setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }

    /** 旧配置缺少的收益项按留空处理。必填项缺失、类型不符或金额非法时禁用显示。 */
    public static DisplayConfig read(SharedPreferences preferences) {
        if (preferences == null) {
            return disabled();
        }
        try {
            Map<String, ?> values = preferences.getAll();
            if (values == null
                    || !(values.get("schema") instanceof Integer)
                    || ((Integer) values.get("schema")) != SCHEMA
                    || !(values.get("enabled") instanceof Boolean)
                    || !(values.get("revision") instanceof Long)
                    || ((Long) values.get("revision")) < 0L) {
                return disabled();
            }
            String[] amounts = new String[Kind.values().length];
            for (Kind kind : Kind.values()) {
                if (kind.isIncome() && !values.containsKey(kind.key())) {
                    amounts[kind.ordinal()] = kind.defaultAmount();
                    continue;
                }
                Object value = values.get(kind.key());
                if (!(value instanceof String)) {
                    return disabled();
                }
                amounts[kind.ordinal()] = kind.normalize((String) value);
            }
            // schema 1 的旧配置没有此项；未知类型不允许开启诊断。
            boolean diagnostics = Boolean.TRUE.equals(values.get("diagnostics"));
            return new DisplayConfig(
                    (Boolean) values.get("enabled"),
                    diagnostics,
                    (Long) values.get("revision"),
                    amounts);
        } catch (RuntimeException ignored) {
            return disabled();
        }
    }

    public enum Kind {
        BALANCE("balance", false),
        YUEBAO("yuebao", false),
        FUND("fund", false),
        TOTAL("total", false),
        WEALTH_INCOME("wealthIncome", true),
        TOTAL_INCOME("totalIncome", true),
        TOTAL_MONTH_INCOME("totalMonthIncome", true),
        TOTAL_YEAR_RATE("totalYearRate", true),
        FUND_INCOME("fundIncome", true),
        FUND_HOLDING_INCOME("fundHoldingIncome", true),
        FUND_CUMULATIVE_INCOME("fundCumulativeIncome", true),
        YUEBAO_CUMULATIVE_INCOME("yuebaoCumulativeIncome", true);

        private final String key;
        private final boolean income;

        Kind(String key, boolean income) {
            this.key = key;
            this.income = income;
        }

        public String key() {
            return key;
        }

        public boolean isIncome() {
            return income;
        }

        public boolean isRate() {
            return this == TOTAL_YEAR_RATE;
        }

        String defaultAmount() {
            return income ? "" : "0.00";
        }

        String normalize(String input) {
            return DisplayConfig.normalize(input, income);
        }
    }
}
