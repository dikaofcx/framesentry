package com.dika.framesentry;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Native Minecraft settings screen exposed through the optional Mod Menu API. */
public final class FrameSentryConfigScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger("framesentry");
    private static final FrameSentryConfig DEFAULT_CONFIG = FrameSentryConfig.defaults();
    private static final List<Page> PAGES = List.of(
            page("framesentry.section.controller",
                    toggle("enabled", "framesentry.setting.enabled"),
                    number("target_fps", "framesentry.setting.target_fps", 0, 1000, 25, false, "framesentry.unit.fps"),
                    number("auto_headroom_percent", "framesentry.setting.auto_headroom_percent", 0, 50, 1, false, "framesentry.unit.percent"),
                    number("sample_ticks", "framesentry.setting.sample_ticks", 1, 200, 1, false, "framesentry.unit.ticks"),
                    number("low_fps_samples", "framesentry.setting.low_fps_samples", 1, 20, 1, false, "framesentry.unit.samples"),
                    number("recovery_samples", "framesentry.setting.recovery_samples", 1, 20, 1, false, "framesentry.unit.samples")),
            page("framesentry.section.quality_ranges",
                    toggle("optimize_render_distance", "framesentry.setting.optimize_render_distance"),
                    toggle("optimize_simulation_distance", "framesentry.setting.optimize_simulation_distance"),
                    toggle("optimize_entity_distance", "framesentry.setting.optimize_entity_distance"),
                    toggle("optimize_particles", "framesentry.setting.optimize_particles")),
            page("framesentry.section.quality_visuals",
                    toggle("optimize_clouds", "framesentry.setting.optimize_clouds"),
                    toggle("optimize_graphics", "framesentry.setting.optimize_graphics"),
                    toggle("optimize_ambient_occlusion", "framesentry.setting.optimize_ambient_occlusion"),
                    toggle("optimize_entity_shadows", "framesentry.setting.optimize_entity_shadows"),
                    toggle("optimize_biome_blend", "framesentry.setting.optimize_biome_blend")),
            page("framesentry.section.render_gates",
                    toggle("optimize_entity_render_distance", "framesentry.setting.optimize_entity_render_distance"),
                    toggle("optimize_block_entity_render_distance", "framesentry.setting.optimize_block_entity_render_distance"),
                    toggle("optimize_particle_render_distance", "framesentry.setting.optimize_particle_render_distance"),
                    toggle("optimize_entity_shadow_distance", "framesentry.setting.optimize_entity_shadow_distance")),
            page("framesentry.section.quality_limits",
                    number("min_render_distance", "framesentry.setting.min_render_distance", 8, 32, 1, false, "framesentry.unit.chunks"),
                    number("min_simulation_distance", "framesentry.setting.min_simulation_distance", 6, 32, 1, false, "framesentry.unit.chunks"),
                    number("min_entity_distance", "framesentry.setting.min_entity_distance", 0.5, 5.0, 0.1, true, "framesentry.unit.multiplier"),
                    number("entity_distance_step", "framesentry.setting.entity_distance_step", 0.05, 1.0, 0.05, true, "framesentry.unit.multiplier"),
                    number("min_biome_blend", "framesentry.setting.min_biome_blend", 0, 7, 1, false, "framesentry.unit.blocks")),
            page("framesentry.section.gate_limits_entities_particles",
                    number("min_entity_render_distance", "framesentry.setting.min_entity_render_distance", 8, 63, 1, false, "framesentry.unit.blocks"),
                    number("entity_render_distance_step", "framesentry.setting.entity_render_distance_step", 1, 32, 1, false, "framesentry.unit.blocks"),
                    number("min_particle_render_distance", "framesentry.setting.min_particle_render_distance", 8, 63, 1, false, "framesentry.unit.blocks"),
                    number("particle_render_distance_step", "framesentry.setting.particle_render_distance_step", 1, 32, 1, false, "framesentry.unit.blocks")),
            page("framesentry.section.gate_limits_shadows_block_entities",
                    number("min_entity_shadow_distance", "framesentry.setting.min_entity_shadow_distance", 8, 63, 1, false, "framesentry.unit.blocks"),
                    number("entity_shadow_distance_step", "framesentry.setting.entity_shadow_distance_step", 1, 32, 1, false, "framesentry.unit.blocks"),
                    number("min_block_entity_render_distance", "framesentry.setting.min_block_entity_render_distance", 8, 63, 1, false, "framesentry.unit.blocks"),
                    number("block_entity_render_distance_step", "framesentry.setting.block_entity_render_distance_step", 1, 32, 1, false, "framesentry.unit.blocks")),
            compatibilityPage("framesentry.section.compatibility_distances",
                    ownership("framesentry.compat.render_distance", ModCompatibility.Domain.RENDER_DISTANCE),
                    ownership("framesentry.compat.simulation_distance", ModCompatibility.Domain.SIMULATION_DISTANCE),
                    ownership("framesentry.compat.entity_distance", ModCompatibility.Domain.ENTITY_DISTANCE),
                    ownership("framesentry.compat.biome_blend", ModCompatibility.Domain.BIOME_BLEND)),
            compatibilityPage("framesentry.section.compatibility_visuals",
                    ownership("framesentry.compat.particles", ModCompatibility.Domain.PARTICLE_QUALITY),
                    ownership("framesentry.compat.clouds", ModCompatibility.Domain.CLOUDS),
                    ownership("framesentry.compat.graphics", ModCompatibility.Domain.GRAPHICS),
                    ownership("framesentry.compat.ambient_occlusion", ModCompatibility.Domain.AMBIENT_OCCLUSION),
                    ownership("framesentry.compat.entity_shadows", ModCompatibility.Domain.ENTITY_SHADOWS)),
            compatibilityPage("framesentry.section.compatibility_render_hooks",
                    ownership("framesentry.compat.mob_render_gate", ModCompatibility.Domain.MOB_RENDER_GATE),
                    ownership("framesentry.compat.block_entity_render_gate", ModCompatibility.Domain.BLOCK_ENTITY_RENDER_GATE),
                    ownership("framesentry.compat.particle_geometry_gate", ModCompatibility.Domain.PARTICLE_GEOMETRY_GATE),
                    ownership("framesentry.compat.shadow_distance_gate", ModCompatibility.Domain.SHADOW_DISTANCE_GATE),
                    ownership("framesentry.compat.chunk_builder", ModCompatibility.Domain.CHUNK_BUILDER),
                    ownership("framesentry.compat.mipmap", ModCompatibility.Domain.MIPMAP),
                    ownership("framesentry.compat.fps_cap", ModCompatibility.Domain.FPS_CAP),
                    ownership("framesentry.compat.chunk_meshing", ModCompatibility.Domain.CHUNK_MESHING),
                    ownership("framesentry.compat.entity_frustum_cull", ModCompatibility.Domain.ENTITY_FRUSTUM_CULL))
    );

    private final Screen parent;
    private final FrameSentryConfig draft;
    private final ModCompatibility.Runtime compatibilityRuntime;
    private final List<NumberLabel> numberLabels = new java.util.ArrayList<>();
    private int pageIndex;
    private String statusKey;

    public FrameSentryConfigScreen(Screen parent) {
        super(Text.translatable("framesentry.screen.title"));
        this.parent = parent;
        this.draft = FrameSentryClient.configurationCopy();
        this.compatibilityRuntime = FrameSentryClient.compatibilityRuntime();
    }

    @Override
    protected void init() {
        numberLabels.clear();
        int center = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("‹"), button -> changePage(-1))
                .dimensions(center - 105, 31, 28, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("›"), button -> changePage(1))
                .dimensions(center + 77, 31, 28, 20).build());

        Page page = PAGES.get(pageIndex);
        int rowWidth = Math.min(440, width - 24);
        int rowX = (width - rowWidth) / 2;
        int rowStartY = 69;
        int rowHeight = page.compatibility() ? 15 : 24;
        for (int i = 0; i < page.settings().size(); i++) {
            Setting setting = page.settings().get(i);
            int rowY = rowStartY + i * rowHeight;
            if (setting instanceof ToggleSetting toggle) {
                addDrawableChild(ButtonWidget.builder(toggleMessage(toggle), button -> {
                    draft.setBoolean(toggle.key(), !toggleValue(toggle.key()));
                    button.setMessage(toggleMessage(toggle));
                    statusKey = "framesentry.status.unsaved";
                }).dimensions(rowX, rowY, rowWidth, 20).build());
            } else if (setting instanceof NumberSetting number) {
                int labelWidth = rowWidth - 102;
                int minusX = rowX + labelWidth;
                int valueCenterX = minusX + 25 + 25;
                int plusX = minusX + 25 + 50;
                addDrawableChild(ButtonWidget.builder(Text.literal("-"), button -> adjust(number, -1))
                        .dimensions(minusX, rowY, 25, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> adjust(number, 1))
                        .dimensions(plusX, rowY, 25, 20).build());
                numberLabels.add(new NumberLabel(number, rowX, rowY + 6, labelWidth - 4, valueCenterX));
            }
        }

        int footerY = height - 27;
        addDrawableChild(ButtonWidget.builder(Text.translatable("framesentry.button.close"), button -> close())
                .dimensions(center - 101, footerY, 94, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("framesentry.button.apply"), button -> apply())
                .dimensions(center + 7, footerY, 94, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 11, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable(PAGES.get(pageIndex).titleKey(), pageIndex + 1, PAGES.size()),
                width / 2, 37, 0xFFFFFF);
        Page page = PAGES.get(pageIndex);
        ModCompatibility.Snapshot compatibility = ModCompatibility.evaluate(draft, compatibilityRuntime);
        if (page.compatibility()) {
            String summary = Text.translatable(compatibility.summaryKey(), compatibility.summaryVersion()).getString();
            summary = textRenderer.trimToWidth(summary, width - 24);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(summary), width / 2, 56, 0xA0A0A0);
            int rowWidth = Math.min(440, width - 24);
            int rowX = (width - rowWidth) / 2;
            for (int i = 0; i < page.settings().size(); i++) {
                if (!(page.settings().get(i) instanceof OwnershipSetting setting)) continue;
                int rowY = 77 + i * 15;
                String label = Text.translatable(setting.labelKey()).getString();
                int ownerWidth = 118;
                String visibleLabel = textRenderer.trimToWidth(label, Math.max(1, rowWidth - ownerWidth - 8));
                if (!visibleLabel.equals(label)) visibleLabel += "…";
                context.drawText(textRenderer, visibleLabel, rowX, rowY, 0xFFFFFF, false);
                Text ownerText = Text.translatable(compatibility.owner(setting.domain()).translationKey());
                int color = ownerColor(compatibility.owner(setting.domain()));
                context.drawText(textRenderer, ownerText, rowX + rowWidth - textRenderer.getWidth(ownerText), rowY, color, false);
            }
        } else {
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("framesentry.screen.hint"),
                    width / 2, 56, 0xA0A0A0);
        }
        for (NumberLabel label : numberLabels) {
            String fullLabel = Text.translatable(label.setting().labelKey()).getString();
            String visibleLabel = textRenderer.trimToWidth(fullLabel, Math.max(1, label.labelWidth() - 8));
            if (!visibleLabel.equals(fullLabel)) visibleLabel += "…";
            context.drawText(textRenderer, visibleLabel, label.x(), label.y(), 0xFFFFFF, false);
            context.drawCenteredTextWithShadow(textRenderer, valueText(label.setting()),
                    label.valueCenterX(), label.y(), 0xFFFFFF);
        }
        if (statusKey != null) {
            int statusY = 69 + PAGES.get(pageIndex).settings().size()
                    * (PAGES.get(pageIndex).compatibility() ? 15 : 24) - 1;
            if (statusY >= height - 43) return;
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable(statusKey),
                    width / 2, statusY, statusKey.equals("framesentry.status.error") ? 0xFF7777 : 0xA0A0A0);
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    private void changePage(int direction) {
        pageIndex = Math.floorMod(pageIndex + direction, PAGES.size());
        clearAndInit();
    }

    private void adjust(NumberSetting setting, int direction) {
        if (setting.decimal()) {
            double current = draft.decimal(setting.key(), setting.defaultValue(), setting.minimum(), setting.maximum());
            double next = Math.max(setting.minimum(), Math.min(setting.maximum(), current + setting.step() * direction));
            next = Math.round(next * 100.0) / 100.0;
            draft.setDecimal(setting.key(), next);
        } else {
            int current = draft.integer(setting.key(), (int) setting.defaultValue(),
                    (int) setting.minimum(), (int) setting.maximum());
            int next = (int) Math.max(setting.minimum(), Math.min(setting.maximum(), current + setting.step() * direction));
            draft.setInteger(setting.key(), next);
        }
        statusKey = "framesentry.status.unsaved";
    }

    private void apply() {
        try {
            FrameSentryClient.applyConfiguration(draft.copy());
            statusKey = "framesentry.status.saved";
        } catch (IOException exception) {
            LOGGER.error("Could not save FrameSentry settings.", exception);
            statusKey = "framesentry.status.error";
        }
    }

    private boolean toggleValue(String key) {
        return draft.bool(key, DEFAULT_CONFIG.bool(key, false));
    }

    private Text toggleMessage(ToggleSetting setting) {
        String stateKey = toggleValue(setting.key())
                ? "framesentry.toggle.on"
                : "framesentry.toggle.off";
        return Text.translatable(stateKey, Text.translatable(setting.labelKey()));
    }

    private Text valueText(NumberSetting setting) {
        String value = setting.decimal()
                ? String.format(Locale.ROOT, "%.2f", draft.decimal(setting.key(), setting.defaultValue(),
                        setting.minimum(), setting.maximum()))
                : Integer.toString(draft.integer(setting.key(), (int) setting.defaultValue(),
                        (int) setting.minimum(), (int) setting.maximum()));
        return Text.translatable("framesentry.value.unit", value, Text.translatable(setting.unitKey()));
    }

    private static Page page(String titleKey, Setting... settings) {
        return new Page(titleKey, List.of(settings), false);
    }

    private static Page compatibilityPage(String titleKey, Setting... settings) {
        return new Page(titleKey, List.of(settings), true);
    }

    private static ToggleSetting toggle(String key, String labelKey) {
        return new ToggleSetting(key, labelKey);
    }

    private static NumberSetting number(String key, String labelKey, double minimum, double maximum,
                                        double step, boolean decimal, String unitKey) {
        double defaultValue = decimal
                ? DEFAULT_CONFIG.decimal(key, minimum, minimum, maximum)
                : DEFAULT_CONFIG.integer(key, (int) minimum, (int) minimum, (int) maximum);
        return new NumberSetting(key, labelKey, minimum, maximum, step, defaultValue, decimal, unitKey);
    }

    private static OwnershipSetting ownership(String labelKey, ModCompatibility.Domain domain) {
        return new OwnershipSetting(labelKey, domain);
    }

    private static int ownerColor(ModCompatibility.Owner owner) {
        return switch (owner) {
            case FRAME_SENTRY -> 0x55C7FF;
            case RUST_PERF -> 0xFFC266;
            case VANILLA -> 0xB0B0B0;
            case UNKNOWN -> 0xFF7777;
        };
    }

    private interface Setting {
    }

    private record ToggleSetting(String key, String labelKey) implements Setting {
    }

    private record NumberSetting(String key, String labelKey, double minimum, double maximum,
                                 double step, double defaultValue, boolean decimal,
                                 String unitKey) implements Setting {
    }

    private record OwnershipSetting(String labelKey, ModCompatibility.Domain domain) implements Setting {
    }

    private record Page(String titleKey, List<Setting> settings, boolean compatibility) {
    }

    private record NumberLabel(NumberSetting setting, int x, int y, int labelWidth, int valueCenterX) {
    }
}
