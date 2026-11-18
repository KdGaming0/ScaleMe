package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * One tab of the menu: its rows and how its preview shows them. A lineup page lists its groups and the one it opens on.
 */
public record Page(Component title, PreviewMode mode, @Nullable LineupGroup lineupGroup, List<LineupGroup> lineupGroups,
                   List<SettingRow> rows) {

    public enum PreviewMode {
        /**
         * Players, a mob, a label and an item drawn in the menu.
         */
        LINEUP,
        /**
         * The real first-person view, with the hands swinging on a loop.
         */
        FIRST_PERSON,
        /**
         * The real camera, switchable between first and third person.
         */
        CAMERA,
        /**
         * Players and a mob holding the preview items in third person. A page never declares it: the menu shows it in
         * place of FIRST_PERSON while the third-person view is chosen.
         */
        HELD_ITEMS
    }

    /**
     * Every setting on this page, hidden ones included.
     */
    public Stream<Setting> settings() {
        return rows.stream().flatMap(row -> row.settings().stream());
    }

    /**
     * Whether this page has a link to that kind's list, so the list opens on this page.
     */
    public boolean links(OverrideKind<?, ?> kind) {
        return rows.stream().anyMatch(row -> row instanceof SettingRow.OverrideLink link && link.kind() == kind);
    }

    /**
     * Puts every setting on this page back to its default, hidden ones included.
     */
    public void reset() {
        settings().forEach(Setting::reset);
    }

    static Builder builder(String titleKey, PreviewMode mode) {
        return new Builder(Component.translatable(titleKey), mode);
    }

    static final class Builder {
        private static final BooleanSupplier ALWAYS = () -> true;

        private final Component title;
        private final PreviewMode mode;
        private final List<SettingRow> rows = new ArrayList<>();
        private BooleanSupplier visible = ALWAYS;
        private BooleanSupplier enabled = ALWAYS;
        private @Nullable String hook;
        private @Nullable LineupGroup lineupGroup;
        private List<LineupGroup> lineupGroups = List.of();

        private Builder(Component title, PreviewMode mode) {
            this.title = title;
            this.mode = mode;
        }

        Builder header(String key) {
            rows.add(new SettingRow.Header(Component.translatable("scaleme.screen.section." + key), visible, enabled));
            return this;
        }

        Builder preset() {
            rows.add(new SettingRow.Preset(visible, enabled));
            return this;
        }

        Builder overrideLink(OverrideKind<?, ?> kind) {
            rows.add(new SettingRow.OverrideLink(kind, visible, enabled));
            return this;
        }

        Builder lineup(LineupGroup opensOn, LineupGroup... groups) {
            lineupGroup = opensOn;
            lineupGroups = List.of(groups);
            return this;
        }

        Builder setting(String field, PreviewTarget target) {
            Setting setting = Setting.of(field, target, hook);
            if (setting != null) rows.add(new SettingRow.Single(setting, visible, enabled));
            return this;
        }

        /**
         * Sliders named {@code prefix + suffix}, such as mainItemX, mainItemY and mainItemZ, in one row.
         */
        Builder group(String titleKey, PreviewTarget target, String prefix, String... suffixes) {
            List<Setting> settings = new ArrayList<>();
            List<Component> labels = new ArrayList<>();
            for (String suffix : suffixes) {
                Setting setting = Setting.of(prefix + suffix, target, hook);
                if (setting == null) continue;
                settings.add(setting);
                labels.add(Component.translatable("scaleme.screen.axis." + suffix.toLowerCase(Locale.ROOT)));
            }
            if (!settings.isEmpty()) {
                rows.add(new SettingRow.Group(Component.translatable("scaleme.screen.group." + titleKey),
                        List.copyOf(settings), List.copyOf(labels), visible, enabled));
            }
            return this;
        }

        /**
         * Rows added inside are only shown while the condition holds.
         */
        Builder visibleWhen(BooleanSupplier condition, Consumer<Builder> rows) {
            BooleanSupplier outer = visible;
            visible = () -> outer.getAsBoolean() && condition.getAsBoolean();
            rows.accept(this);
            visible = outer;
            return this;
        }

        /**
         * Rows added inside are greyed out while the condition doesn't hold.
         */
        Builder enabledWhen(BooleanSupplier condition, Consumer<Builder> rows) {
            BooleanSupplier outer = enabled;
            enabled = () -> outer.getAsBoolean() && condition.getAsBoolean();
            rows.accept(this);
            enabled = outer;
            return this;
        }

        /**
         * Settings added inside work through an optional hook of this feature (see HookFeatures), so their tooltip says
         * when it is turned off.
         */
        Builder needsHook(String feature, Consumer<Builder> rows) {
            String outer = hook;
            hook = feature;
            rows.accept(this);
            hook = outer;
            return this;
        }

        Page build() {
            return new Page(title, mode, lineupGroup, lineupGroups, List.copyOf(rows));
        }
    }
}
//?}
