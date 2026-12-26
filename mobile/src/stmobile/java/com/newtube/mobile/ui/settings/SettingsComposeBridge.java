package com.newtube.mobile.ui.settings;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Public bridge exposing MeeTube's declarative SettingsPages / SettingsRow model
 * to the Material 3 Expressive Jetpack Compose Settings screen without modifying
 * any existing preference storage or SettingsPages logic.
 */
public final class SettingsComposeBridge {
    private SettingsComposeBridge() {
    }

    public static final class PageData {
        @NonNull public final String id;
        @NonNull public final String title;
        @NonNull public final List<RowData> rows;

        public PageData(@NonNull String id, @NonNull String title, @NonNull List<RowData> rows) {
            this.id = id;
            this.title = title;
            this.rows = rows;
        }
    }

    public static final class OptionData {
        @NonNull public final String id;
        @NonNull public final String label;
        @Nullable public final String description;
        public final boolean selected;
        @Nullable final Object rawValue;

        OptionData(@NonNull String id, @NonNull String label, @Nullable String description, boolean selected, @Nullable Object rawValue) {
            this.id = id;
            this.label = label;
            this.description = description;
            this.selected = selected;
            this.rawValue = rawValue;
        }
    }

    public static final class RowData {
        public final int kind;
        @NonNull public final String id;
        @NonNull public final String title;
        @Nullable public final String summary;
        @Nullable public final String targetPage;
        public final boolean checked;
        public final boolean enabled;
        public final boolean destructive;
        @NonNull public final List<OptionData> options;
        @NonNull public final String currentLabel;
        @Nullable final SettingsRow raw;

        RowData(int kind, @NonNull String id, @NonNull String title, @Nullable String summary,
                @Nullable String targetPage, boolean checked, boolean enabled, boolean destructive,
                @NonNull List<OptionData> options, @NonNull String currentLabel, @Nullable SettingsRow raw) {
            this.kind = kind;
            this.id = id;
            this.title = title;
            this.summary = summary;
            this.targetPage = targetPage;
            this.checked = checked;
            this.enabled = enabled;
            this.destructive = destructive;
            this.options = options;
            this.currentLabel = currentLabel;
            this.raw = raw;
        }
    }

    @NonNull
    public static PageData buildPage(@NonNull Context context, @NonNull String pageId) {
        SettingsPages.Page page = SettingsPages.build(context, pageId);
        List<RowData> out = new ArrayList<>(page.rows.size());
        for (int i = 0; i < page.rows.size(); i++) {
            SettingsRow row = page.rows.get(i);
            if (row.kind == SettingsRow.KIND_DIVIDER || row.kind == SettingsRow.KIND_CUSTOM || row.kind == SettingsRow.KIND_CUSTOM_CARDED) {
                continue;
            }
            String title = row.title != null ? row.title.toString() : "";
            String summary = null;
            if (row.summary != null) {
                CharSequence s = row.summary.get();
                summary = s != null ? s.toString() : null;
            }
            boolean enabled = row.enabled == null || row.enabled.getAsBoolean();
            boolean checked = row.checked != null && row.checked.getAsBoolean();
            List<OptionData> options = new ArrayList<>();
            String currentLabel = summary != null ? summary : "";
            if (row.kind == SettingsRow.KIND_CHOICE && row.options != null) {
                Object current = row.current != null ? row.current.get() : null;
                for (int j = 0; j < row.options.size(); j++) {
                    SettingsRow.Option opt = row.options.get(j);
                    String label = opt.label != null ? opt.label.toString() : "";
                    String desc = opt.description != null ? opt.description.toString() : null;
                    boolean selected = Objects.equals(current, opt.value);
                    if (selected) {
                        currentLabel = label;
                    }
                    options.add(new OptionData(i + "_" + j, label, desc, selected, opt.value));
                }
            }
            out.add(new RowData(
                    row.kind,
                    pageId + "_" + i + "_" + title,
                    title,
                    summary,
                    row.page,
                    checked,
                    enabled,
                    row.destructive,
                    options,
                    currentLabel,
                    row
            ));
        }
        return new PageData(pageId, page.title != null ? page.title.toString() : "Settings", out);
    }

    public static void applyToggle(@NonNull RowData row, boolean checked) {
        if (row.raw != null && row.raw.toggle != null) {
            row.raw.toggle.set(checked);
        }
    }

    public static void applyChoice(@NonNull RowData row, @NonNull OptionData option) {
        if (row.raw != null && row.raw.pick != null) {
            row.raw.pick.pick(option.rawValue);
        }
    }
}
