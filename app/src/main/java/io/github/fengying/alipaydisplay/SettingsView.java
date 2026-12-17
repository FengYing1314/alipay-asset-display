package io.github.fengying.alipaydisplay;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import io.github.fengying.alipaydisplay.DisplayConfig.Kind;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Objects;

/** 设置页的布局与交互呈现，不持有框架服务或配置存储。 */
final class SettingsView extends FrameLayout {
    private final EnumMap<Kind, EditText> amounts = new EnumMap<>(Kind.class);
    private final EnumMap<Kind, IncomeGroup> incomeGroups = new EnumMap<>(Kind.class);
    private final LinearLayout content;
    private final Switch enabled;
    private final Switch diagnostics;
    private final TextView frameworkStatus;
    private final TextView saveStatus;
    private final Button saveButton;
    private final Button advancedToggle;
    private final View advancedContent;
    private Runnable onEdited = () -> {};
    private Runnable onSave = () -> {};

    public SettingsView(Context context) {
        super(context);
        inflate(context, R.layout.view_settings, this);
        setBackgroundColor(getContext().getColor(R.color.settings_background));
        content = findViewById(R.id.settings_content);
        enabled = findViewById(R.id.settings_enabled);
        diagnostics = findViewById(R.id.settings_diagnostics);
        frameworkStatus = findViewById(R.id.settings_framework_status);
        saveStatus = findViewById(R.id.settings_save_status);
        saveButton = findViewById(R.id.settings_save);
        advancedToggle = findViewById(R.id.settings_advanced_toggle);
        advancedContent = findViewById(R.id.settings_advanced_content);

        bindAmountInputs();

        enabled.setOnCheckedChangeListener((button, checked) -> onEdited.run());
        diagnostics.setOnCheckedChangeListener(
                (button, checked) -> {
                    updateAdvancedToggle();
                    onEdited.run();
                });
        advancedToggle.setOnClickListener(
                view -> {
                    advancedContent.setVisibility(
                            advancedContent.getVisibility() == VISIBLE ? GONE : VISIBLE);
                    updateAdvancedToggle();
                });
        saveButton.setOnClickListener(view -> onSave.run());
        saveButton.setBackgroundTintList(null);
        saveButton.setTextColor(
                new ColorStateList(
                        new int[][] {new int[] {-android.R.attr.state_enabled}, new int[] {}},
                        new int[] {
                            getContext().getColor(R.color.settings_on_disabled),
                            getContext().getColor(R.color.settings_on_primary)
                        }));
        applyWindowInsets();
    }

    void bindActions(Runnable onEdited, Runnable onSave) {
        this.onEdited = Objects.requireNonNull(onEdited);
        this.onSave = Objects.requireNonNull(onSave);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int available =
                Math.max(
                        0,
                        MeasureSpec.getSize(widthMeasureSpec)
                                - getPaddingLeft()
                                - getPaddingRight());
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) content.getLayoutParams();
        params.width = Math.min(toPixels(632), available);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    // 呈现接口

    boolean isDisplayEnabled() {
        return enabled.isChecked();
    }

    void setDisplayEnabled(boolean value) {
        enabled.setChecked(value);
    }

    boolean isDiagnosticsEnabled() {
        return diagnostics.isChecked();
    }

    void setDiagnosticsEnabled(boolean value) {
        diagnostics.setChecked(value);
        updateAdvancedToggle();
    }

    String getAmountText(Kind kind) {
        return amounts.get(kind).getText().toString();
    }

    void setAmountText(Kind kind, String value) {
        amounts.get(kind).setText(value);
    }

    void setAmountError(Kind kind, String message) {
        EditText input = amounts.get(kind);
        input.setError(message);
        if (message == null) return;
        IncomeGroup group = incomeGroups.get(kind);
        if (group != null) group.setExpanded(true);
        input.requestFocus();
        input.post(
                () ->
                        input.requestRectangleOnScreen(
                                new Rect(0, 0, input.getWidth(), input.getHeight())));
    }

    void setFrameworkStatus(CharSequence message, boolean connected) {
        frameworkStatus.setText(message);
        frameworkStatus.setTextColor(
                getContext()
                        .getColor(
                                connected
                                        ? R.color.settings_primary
                                        : R.color.settings_text_secondary));
    }

    void setSaveStatus(int messageId) {
        saveStatus.setText(messageId);
    }

    void setInputsEnabled(boolean value) {
        enabled.setEnabled(value);
        diagnostics.setEnabled(value);
        for (EditText input : amounts.values()) input.setEnabled(value);
    }

    void renderSaveAction(boolean available, boolean saving) {
        saveButton.setEnabled(available);
        saveButton.setText(saving ? R.string.settings_saving : R.string.settings_save);
    }

    // 控件绑定与布局辅助

    private void bindAmountInputs() {
        bindAmountInput(
                Kind.BALANCE, R.id.settings_amount_balance, R.string.settings_balance, null);
        bindAmountInput(Kind.YUEBAO, R.id.settings_amount_yuebao, R.string.settings_yuebao, null);
        bindAmountInput(Kind.FUND, R.id.settings_amount_fund, R.string.settings_fund, null);
        bindAmountInput(Kind.TOTAL, R.id.settings_amount_total, R.string.settings_total, null);

        IncomeGroup wealth = new IncomeGroup(R.string.settings_wealth_group);
        bindAmountInput(
                Kind.WEALTH_INCOME,
                R.id.settings_amount_wealth_income,
                R.string.settings_yesterday_income,
                wealth);

        IncomeGroup total = new IncomeGroup(R.string.settings_total_group);
        bindAmountInput(
                Kind.TOTAL_INCOME,
                R.id.settings_amount_total_income,
                R.string.settings_yesterday_income,
                total);
        bindAmountInput(
                Kind.TOTAL_MONTH_INCOME,
                R.id.settings_amount_total_month_income,
                R.string.settings_month_income,
                total);
        bindAmountInput(
                Kind.TOTAL_YEAR_RATE,
                R.id.settings_amount_total_year_rate,
                R.string.settings_year_rate,
                total);

        IncomeGroup fund = new IncomeGroup(R.string.settings_fund_group);
        bindAmountInput(
                Kind.FUND_INCOME,
                R.id.settings_amount_fund_income,
                R.string.settings_yesterday_income,
                fund);
        bindAmountInput(
                Kind.FUND_HOLDING_INCOME,
                R.id.settings_amount_fund_holding_income,
                R.string.settings_holding_income,
                fund);
        bindAmountInput(
                Kind.FUND_CUMULATIVE_INCOME,
                R.id.settings_amount_fund_cumulative_income,
                R.string.settings_cumulative_income,
                fund);

        IncomeGroup yuebao = new IncomeGroup(R.string.settings_yuebao_group);
        bindAmountInput(
                Kind.YUEBAO_CUMULATIVE_INCOME,
                R.id.settings_amount_yuebao_cumulative_income,
                R.string.settings_cumulative_income,
                yuebao);
        amounts.get(Kind.YUEBAO_CUMULATIVE_INCOME).setImeOptions(EditorInfo.IME_ACTION_DONE);
    }

    private void bindAmountInput(Kind kind, int inputId, int labelId, IncomeGroup group) {
        LinearLayout parent =
                group == null ? findViewById(R.id.settings_amount_rows) : group.fields;
        LinearLayout row =
                (LinearLayout)
                        LayoutInflater.from(getContext())
                                .inflate(R.layout.item_settings_amount, parent, false);
        parent.addView(row);
        TextView label = row.findViewById(R.id.settings_amount_label);
        EditText input = row.findViewById(R.id.settings_amount_input);
        input.setId(inputId);
        input.setBackgroundTintList(null);
        label.setText(labelId);
        label.setLabelFor(inputId);
        if (group != null) {
            incomeGroups.put(kind, group);
            group.inputs.add(input);
            input.setInputType(input.getInputType() | InputType.TYPE_NUMBER_FLAG_SIGNED);
            input.setHint(
                    kind.isRate()
                            ? R.string.settings_rate_placeholder
                            : R.string.settings_income_placeholder);
            group.updateSummary();
        }
        // 窄屏或大字体改为上下排列，输入框独占整行。
        if (getResources().getConfiguration().screenWidthDp < 340
                || getResources().getConfiguration().fontScale > 1.15f) {
            row.setOrientation(LinearLayout.VERTICAL);
            label.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.topMargin = toPixels(4);
            input.setLayoutParams(params);
        }
        input.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence value, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(
                            CharSequence value, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable value) {
                        if (group != null) group.updateSummary();
                        onEdited.run();
                    }
                });
        amounts.put(kind, input);
    }

    private void updateAdvancedToggle() {
        advancedToggle.setText(
                diagnostics.isChecked()
                        ? R.string.settings_advanced_active
                        : R.string.settings_advanced);
        updateDisclosure(advancedToggle, advancedContent);
    }

    private void updateDisclosure(Button toggle, View fields) {
        boolean expanded = fields.getVisibility() == VISIBLE;
        toggle.setActivated(expanded);
        toggle.setContentDescription(
                getContext()
                        .getString(
                                expanded
                                        ? R.string.settings_group_collapse
                                        : R.string.settings_group_expand,
                                toggle.getText()));
    }

    private void applyWindowInsets() {
        if (Build.VERSION.SDK_INT < 30) return;
        // edge-to-edge 下统一处理系统栏和键盘，避免底部保存区被遮住或重复留白。
        setOnApplyWindowInsetsListener(
                (view, insets) -> {
                    Insets safe =
                            insets.getInsets(
                                    WindowInsets.Type.systemBars()
                                            | WindowInsets.Type.displayCutout()
                                            | WindowInsets.Type.ime());
                    setPadding(safe.left, safe.top, safe.right, safe.bottom);
                    return WindowInsets.CONSUMED;
                });
        requestApplyInsets();
    }

    private int toPixels(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** 折叠只改变可见性，未保存的输入仍参与摘要与校验。 */
    private final class IncomeGroup {
        final String title;
        final Button toggle;
        final LinearLayout fields;
        final ArrayList<EditText> inputs = new ArrayList<>();

        IncomeGroup(int titleId) {
            title = getContext().getString(titleId);
            LinearLayout parent = findViewById(R.id.settings_income_rows);
            View section =
                    LayoutInflater.from(getContext())
                            .inflate(R.layout.item_settings_group, parent, false);
            parent.addView(section);
            toggle = section.findViewById(R.id.settings_group_toggle);
            fields = section.findViewById(R.id.settings_group_fields);
            toggle.setOnClickListener(view -> setExpanded(fields.getVisibility() != VISIBLE));
        }

        void setExpanded(boolean expanded) {
            fields.setVisibility(expanded ? VISIBLE : GONE);
            updateDisclosure(toggle, fields);
        }

        void updateSummary() {
            int filled = 0;
            for (EditText input : inputs)
                if (!input.getText().toString().trim().isEmpty()) filled++;
            SpannableString summary =
                    new SpannableString(
                            getContext()
                                    .getString(
                                            R.string.settings_group_summary,
                                            title,
                                            filled,
                                            inputs.size()));
            int color = filled > 0 ? R.color.settings_primary : R.color.settings_text_secondary;
            summary.setSpan(
                    new ForegroundColorSpan(getContext().getColor(color)),
                    title.length(),
                    summary.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            summary.setSpan(
                    new RelativeSizeSpan(0.87f),
                    title.length(),
                    summary.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            toggle.setText(summary);
            updateDisclosure(toggle, fields);
        }
    }
}
