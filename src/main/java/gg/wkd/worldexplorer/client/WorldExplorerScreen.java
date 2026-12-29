package gg.wkd.worldexplorer.client;

import gg.wkd.worldexplorer.core.ModConfig;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.OpenBehavior;
import gg.wkd.worldexplorer.core.SeedParser;
import gg.wkd.worldexplorer.core.SeedResolutionState;
import gg.wkd.worldexplorer.core.ViewMode;
import gg.wkd.worldexplorer.core.WorldContext;
import gg.wkd.worldexplorer.core.WorldExplorerUrlBuilder;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

import java.util.OptionalLong;

/**
 * Confirmation, manual seed entry, and unsupported-dimension dialog.
 */
public final class WorldExplorerScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int COLOR_PANEL_BG = 0xD8141820;
    private static final int COLOR_PANEL_BORDER = 0xFF3A4658;
    private static final int COLOR_TITLE = 0xFFFFFFFF;
    private static final int COLOR_TEXT = 0xFFDDE4EE;
    private static final int COLOR_MUTED = 0xFF9AA7B8;
    private static final int COLOR_WARN = 0xFFFFCC66;
    private static final int COLOR_ERROR = 0xFFFF6B6B;

    private final WorldContext context;
    private final SeedResolutionState.ResolvedSeed resolvedSeed;
    private final ViewMode viewModeOverride;
    private boolean editingSeed;
    private WorldType chosenWorldType;

    private EditBox seedInput;
    private Checkbox saveServerCheckbox;
    private Checkbox alwaysDirectCheckbox;
    private Button worldTypeButton;
    private Button openButton;
    private Button copyButton;
    private Component validationError;

    private int panelLeft;
    private int panelTop;
    private int panelHeight;

    public WorldExplorerScreen(
            WorldContext context,
            SeedResolutionState.ResolvedSeed resolvedSeed,
            ViewMode viewModeOverride,
            boolean forceEditSeed
    ) {
        super(McCompat.translatable("screen." + ModConstants.MOD_ID + ".title"));
        this.context = context;
        this.resolvedSeed = resolvedSeed;
        this.viewModeOverride = viewModeOverride;
        this.editingSeed = forceEditSeed || !resolvedSeed.isKnown();
        this.chosenWorldType = resolvedSeed.isKnown() ? resolvedSeed.getWorldType() : WorldType.DEFAULT;
    }

    @Override
    public boolean isPauseScreen() {
        return WorldExplorerClient.getConfig().isAutoPauseSingleplayer();
    }

    @Override
    protected void init() {
        super.init();
        validationError = null;
        seedInput = null;
        saveServerCheckbox = null;
        alwaysDirectCheckbox = null;
        worldTypeButton = null;
        openButton = null;
        copyButton = null;

        panelHeight = editingSeed ? 216 : (!context.isSupportedDimension() ? 176 : 196);
        panelLeft = (this.width - PANEL_WIDTH) / 2;
        panelTop = Math.max(16, (this.height - panelHeight) / 2);

        int innerX = panelLeft + 16;
        int innerWidth = PANEL_WIDTH - 32;
        int halfW = (innerWidth - 8) / 2;

        if (editingSeed) {
            initSeedEntryControls(innerX, innerWidth, halfW);
        } else {
            initConfirmControls(innerX, innerWidth, halfW);
        }
    }

    private void initConfirmControls(int innerX, int innerWidth, int halfW) {
        int y = panelTop + (context.isSupportedDimension() ? 106 : 96);

        if (context.isSupportedDimension()) {
            alwaysDirectCheckbox = McCompat.createCheckbox(
                    this.font,
                    innerX,
                    y,
                    innerWidth,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".always_direct"),
                    WorldExplorerClient.getConfig().getOpenBehavior() == OpenBehavior.DIRECT
            );
            addWidgetCompat(alwaysDirectCheckbox);
            y += 28;
        }

        Component openLabel = context.isSupportedDimension()
                ? McCompat.translatable("screen." + ModConstants.MOD_ID + ".open_browser")
                : McCompat.translatable("screen." + ModConstants.MOD_ID + ".open_overworld");

        openButton = McCompat.createButton(innerX, y, halfW, 20, openLabel, btn -> onConfirmOpen(false));
        copyButton = McCompat.createButton(
                innerX + halfW + 8, y, halfW, 20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".copy_link"),
                btn -> onConfirmOpen(true)
        );
        addWidgetCompat(openButton);
        addWidgetCompat(copyButton);
        y += 26;

        boolean canEditSeed = !context.isSingleplayer();
        if (canEditSeed) {
            int thirdW = (innerWidth - 12) / 3;
            addWidgetCompat(McCompat.createButton(
                    innerX, y, thirdW, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".edit_seed"),
                    btn -> {
                        this.editingSeed = true;
                        recreateScreen();
                    }
            ));
            addWidgetCompat(McCompat.createButton(
                    innerX + thirdW + 6, y, thirdW, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".settings"),
                    btn -> WorldExplorerClient.openConfigScreen(this.minecraft, this)
            ));
            addWidgetCompat(McCompat.createButton(
                    innerX + (thirdW + 6) * 2, y, innerWidth - (thirdW + 6) * 2, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".cancel"),
                    btn -> closeModal()
            ));
        } else {
            addWidgetCompat(McCompat.createButton(
                    innerX, y, halfW, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".settings"),
                    btn -> WorldExplorerClient.openConfigScreen(this.minecraft, this)
            ));
            addWidgetCompat(McCompat.createButton(
                    innerX + halfW + 8, y, halfW, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".cancel"),
                    btn -> closeModal()
            ));
        }
    }

    private void initSeedEntryControls(int innerX, int innerWidth, int halfW) {
        int y = panelTop + 56;
        seedInput = new EditBox(
                this.font,
                innerX,
                y,
                innerWidth,
                20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".seed_placeholder")
        );
        seedInput.setMaxLength(128);
        if (resolvedSeed.isKnown()) {
            seedInput.setValue(Long.toString(resolvedSeed.getSeed()));
        }
        seedInput.setResponder(text -> updateSeedInputValidation());
        addWidgetCompat(seedInput);
        setInitialFocus(seedInput);
        y += 28;

        saveServerCheckbox = McCompat.createCheckbox(
                this.font,
                innerX,
                y,
                halfW,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".save_for_server"),
                true
        );
        addWidgetCompat(saveServerCheckbox);

        worldTypeButton = McCompat.createButton(
                innerX + halfW + 8,
                y,
                halfW,
                20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".world_type", chosenWorldType.getDisplayName()),
                btn -> {
                    chosenWorldType = chosenWorldType.toggle();
                    btn.setMessage(McCompat.translatable(
                            "screen." + ModConstants.MOD_ID + ".world_type",
                            chosenWorldType.getDisplayName()
                    ));
                }
        );
        addWidgetCompat(worldTypeButton);
        y += 28;

        Component openLabel = context.isSupportedDimension()
                ? McCompat.translatable("screen." + ModConstants.MOD_ID + ".open_browser")
                : McCompat.translatable("screen." + ModConstants.MOD_ID + ".open_overworld");

        openButton = McCompat.createButton(innerX, y, halfW, 20, openLabel, btn -> onSubmitManualSeed(false));
        addWidgetCompat(openButton);

        boolean canTrySeedCmd = !context.isSingleplayer() && !WorldExplorerClient.getSeedState().isSeedCommandDenied();
        if (canTrySeedCmd && !resolvedSeed.isKnown()) {
            copyButton = McCompat.createButton(
                    innerX + halfW + 8,
                    y,
                    halfW,
                    20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".try_seed_cmd"),
                    btn -> {
                        Minecraft mc = this.minecraft;
                        closeModal();
                        if (mc != null) {
                            WorldExplorerClient.startSeedProbe(mc, WorldExplorerClient.TriggerMode.MODAL, viewModeOverride);
                        }
                    }
            );
        } else {
            copyButton = McCompat.createButton(
                    innerX + halfW + 8,
                    y,
                    halfW,
                    20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".copy_link"),
                    btn -> onSubmitManualSeed(true)
            );
        }
        addWidgetCompat(copyButton);
        y += 26;

        // Open the bare World Explorer URL without overwriting the browser's saved world.
        addWidgetCompat(McCompat.createButton(
                innerX,
                y,
                innerWidth,
                20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".open_without_seed"),
                btn -> {
                    Minecraft mc = this.minecraft;
                    closeModal();
                    if (mc != null) {
                        WorldExplorerClient.openBareUrlInBrowser(mc);
                    }
                }
        ));
        y += 26;

        addWidgetCompat(McCompat.createButton(
                innerX,
                y,
                halfW,
                20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".settings"),
                btn -> WorldExplorerClient.openConfigScreen(this.minecraft, this)
        ));
        addWidgetCompat(McCompat.createButton(
                innerX + halfW + 8,
                y,
                halfW,
                20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".cancel"),
                btn -> closeModal()
        ));

        updateSeedInputValidation();
    }

    private void updateSeedInputValidation() {
        if (seedInput == null || openButton == null) {
            return;
        }
        String raw = seedInput.getValue();
        if (raw == null || raw.trim().isEmpty()) {
            validationError = null;
            openButton.active = false;
            return;
        }
        try {
            OptionalLong parsed = SeedParser.parse(raw);
            validationError = null;
            openButton.active = parsed.isPresent();
        } catch (IllegalArgumentException e) {
            validationError = McCompat.translatable("screen." + ModConstants.MOD_ID + ".invalid_seed");
            openButton.active = false;
        }
    }

    private void onConfirmOpen(boolean copyOnly) {
        Minecraft mc = this.minecraft;
        if (mc == null || !resolvedSeed.isKnown()) {
            return;
        }
        if (alwaysDirectCheckbox != null) {
            ModConfig cfg = WorldExplorerClient.getConfig();
            OpenBehavior next = alwaysDirectCheckbox.selected() ? OpenBehavior.DIRECT : OpenBehavior.CONFIRM;
            if (cfg.getOpenBehavior() != next) {
                cfg.setOpenBehavior(next);
                WorldExplorerClient.saveConfig();
            }
        }
        boolean fallbackOverworld = !context.isSupportedDimension();
        ViewMode mode = viewModeOverride != null ? viewModeOverride : WorldExplorerClient.getConfig().getViewMode();
        String url = WorldExplorerClient.buildUrl(
                context,
                resolvedSeed.getSeed(),
                resolvedSeed.getWorldType(),
                mode,
                fallbackOverworld
        );
        closeModal();
        if (copyOnly) {
            WorldExplorerClient.copyUrlWithFeedback(mc, url);
        } else {
            WorldExplorerClient.openContextUrlInBrowser(mc, context, url, fallbackOverworld);
        }
    }

    private void onSubmitManualSeed(boolean copyOnly) {
        Minecraft mc = this.minecraft;
        if (mc == null || seedInput == null) {
            return;
        }
        OptionalLong parsed;
        try {
            parsed = SeedParser.parse(seedInput.getValue());
        } catch (IllegalArgumentException e) {
            validationError = McCompat.translatable("screen." + ModConstants.MOD_ID + ".invalid_seed");
            return;
        }
        if (!parsed.isPresent()) {
            validationError = McCompat.translatable("screen." + ModConstants.MOD_ID + ".invalid_seed");
            return;
        }
        long seed = parsed.getAsLong();
        if (saveServerCheckbox != null && saveServerCheckbox.selected() && context.getServerKey() != null) {
            WorldExplorerClient.getConfig().putServerSeed(context.getServerKey(), seed, chosenWorldType);
            WorldExplorerClient.saveConfig();
        }
        WorldExplorerClient.getSeedState().onSeedCommandSuccess(seed);

        boolean fallbackOverworld = !context.isSupportedDimension();
        ViewMode mode = viewModeOverride != null ? viewModeOverride : WorldExplorerClient.getConfig().getViewMode();
        String url = WorldExplorerClient.buildUrl(context, seed, chosenWorldType, mode, fallbackOverworld);
        closeModal();
        if (copyOnly) {
            WorldExplorerClient.copyUrlWithFeedback(mc, url);
        } else {
            WorldExplorerClient.openContextUrlInBrowser(mc, context, url, fallbackOverworld);
        }
    }

    private void recreateScreen() {
        if (this.minecraft != null) {
            McCompat.setScreen(this.minecraft, new WorldExplorerScreen(context, resolvedSeed, viewModeOverride, editingSeed));
        }
    }

    private void closeModal() {
        if (this.minecraft != null) {
            McCompat.setScreen(this.minecraft, null);
        }
    }

    @Override
    public void onClose() {
        closeModal();
    }

    private <T extends AbstractWidget> void addWidgetCompat(T widget) {
        //? if >=1.17 {
        this.addRenderableWidget(widget);
        //?} else {
        /*this.addButton(widget);
        *///?}
    }

    private String viewModeSummary() {
        ViewMode mode = viewModeOverride != null ? viewModeOverride : WorldExplorerClient.getConfig().getViewMode();
        return WorldExplorerUrlBuilder.resolveUse3D(mode) ? "3D" : "2D";
    }

    private Component seedLineComponent() {
        return McCompat.translatable(
                "screen." + ModConstants.MOD_ID + ".seed_line",
                Long.toString(resolvedSeed.getSeed()),
                resolvedSeed.getSource().getLabel()
        );
    }

    private Component positionLineComponent() {
        return McCompat.translatable(
                "screen." + ModConstants.MOD_ID + ".position_line",
                context.getDimension().getDisplayName(),
                Integer.toString(context.getBlockX()),
                Integer.toString(context.getBlockZ())
        );
    }

    private Component versionLineComponent(boolean includeWorldType) {
        if (includeWorldType && resolvedSeed.getWorldType() == WorldType.LARGE_BIOMES) {
            return McCompat.translatable(
                    "screen." + ModConstants.MOD_ID + ".version_line_large_biomes",
                    context.getMcVersion(),
                    viewModeSummary()
            );
        }
        return McCompat.translatable(
                "screen." + ModConstants.MOD_ID + ".version_line",
                context.getMcVersion(),
                viewModeSummary()
        );
    }

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderOverlayText(graphics);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderOverlayText(graphics);
    }
    *///?}

    //? if >=26.1 {
    private void renderOverlayText(GuiGraphicsExtractor graphics) {
        int centerX = panelLeft + PANEL_WIDTH / 2;
        int leftX = panelLeft + 16;
        graphics.centeredText(this.font, this.title, centerX, panelTop + 12, COLOR_TITLE);

        if (editingSeed) {
            graphics.text(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_notice"), leftX, panelTop + 30, COLOR_WARN);
            graphics.text(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_hint"), leftX, panelTop + 42, COLOR_MUTED);
            if (validationError != null) {
                graphics.text(this.font, validationError, leftX, panelTop + 78, COLOR_ERROR);
            }
        } else if (!context.isSupportedDimension()) {
            graphics.text(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_notice"), leftX, panelTop + 34, COLOR_WARN);
            graphics.text(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_current", context.getRawDimensionId()), leftX, panelTop + 48, COLOR_MUTED);
            graphics.text(this.font, seedLineComponent(), leftX, panelTop + 66, COLOR_TEXT);
            graphics.text(this.font, versionLineComponent(false), leftX, panelTop + 80, COLOR_MUTED);
        } else {
            graphics.text(this.font, seedLineComponent(), leftX, panelTop + 34, COLOR_TEXT);
            graphics.text(this.font, positionLineComponent(), leftX, panelTop + 50, COLOR_TEXT);
            graphics.text(this.font, versionLineComponent(true), leftX, panelTop + 66, COLOR_MUTED);
            graphics.text(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".shift_tip"), leftX, panelTop + 84, COLOR_MUTED);
        }
    }
    //?} else if >=1.20.2 {
    /*@Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderOverlayText(graphics);
    }

    private void renderOverlayText(GuiGraphics graphics) {
        int centerX = panelLeft + PANEL_WIDTH / 2;
        int leftX = panelLeft + 16;
        graphics.drawCenteredString(this.font, this.title, centerX, panelTop + 12, COLOR_TITLE);

        if (editingSeed) {
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_notice"), leftX, panelTop + 30, COLOR_WARN);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_hint"), leftX, panelTop + 42, COLOR_MUTED);
            if (validationError != null) {
                graphics.drawString(this.font, validationError, leftX, panelTop + 78, COLOR_ERROR);
            }
        } else if (!context.isSupportedDimension()) {
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_notice"), leftX, panelTop + 34, COLOR_WARN);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_current", context.getRawDimensionId()), leftX, panelTop + 48, COLOR_MUTED);
            graphics.drawString(this.font, seedLineComponent(), leftX, panelTop + 66, COLOR_TEXT);
            graphics.drawString(this.font, versionLineComponent(false), leftX, panelTop + 80, COLOR_MUTED);
        } else {
            graphics.drawString(this.font, seedLineComponent(), leftX, panelTop + 34, COLOR_TEXT);
            graphics.drawString(this.font, positionLineComponent(), leftX, panelTop + 50, COLOR_TEXT);
            graphics.drawString(this.font, versionLineComponent(true), leftX, panelTop + 66, COLOR_MUTED);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".shift_tip"), leftX, panelTop + 84, COLOR_MUTED);
        }
    }
    *///?} else if >=1.20 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = panelLeft + PANEL_WIDTH / 2;
        int leftX = panelLeft + 16;
        graphics.drawCenteredString(this.font, this.title, centerX, panelTop + 12, COLOR_TITLE);

        if (editingSeed) {
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_notice"), leftX, panelTop + 30, COLOR_WARN);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_hint"), leftX, panelTop + 42, COLOR_MUTED);
            if (validationError != null) {
                graphics.drawString(this.font, validationError, leftX, panelTop + 78, COLOR_ERROR);
            }
        } else if (!context.isSupportedDimension()) {
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_notice"), leftX, panelTop + 34, COLOR_WARN);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_current", context.getRawDimensionId()), leftX, panelTop + 48, COLOR_MUTED);
            graphics.drawString(this.font, seedLineComponent(), leftX, panelTop + 66, COLOR_TEXT);
            graphics.drawString(this.font, versionLineComponent(false), leftX, panelTop + 80, COLOR_MUTED);
        } else {
            graphics.drawString(this.font, seedLineComponent(), leftX, panelTop + 34, COLOR_TEXT);
            graphics.drawString(this.font, positionLineComponent(), leftX, panelTop + 50, COLOR_TEXT);
            graphics.drawString(this.font, versionLineComponent(true), leftX, panelTop + 66, COLOR_MUTED);
            graphics.drawString(this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".shift_tip"), leftX, panelTop + 84, COLOR_MUTED);
        }
    }
    *///?} else {
    /*@Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        fill(poseStack, panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        fill(poseStack, panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
        super.render(poseStack, mouseX, mouseY, partialTick);

        int centerX = panelLeft + PANEL_WIDTH / 2;
        int leftX = panelLeft + 16;
        drawCenteredString(poseStack, this.font, this.title, centerX, panelTop + 12, COLOR_TITLE);

        if (editingSeed) {
            drawString(poseStack, this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_notice"), leftX, panelTop + 30, COLOR_WARN);
            drawString(poseStack, this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".no_seed_hint"), leftX, panelTop + 42, COLOR_MUTED);
            if (validationError != null) {
                drawString(poseStack, this.font, validationError, leftX, panelTop + 78, COLOR_ERROR);
            }
        } else if (!context.isSupportedDimension()) {
            drawString(poseStack, this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_notice"), leftX, panelTop + 34, COLOR_WARN);
            drawString(poseStack, this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".unsupported_dim_current", context.getRawDimensionId()), leftX, panelTop + 48, COLOR_MUTED);
            drawString(poseStack, this.font, seedLineComponent(), leftX, panelTop + 66, COLOR_TEXT);
            drawString(poseStack, this.font, versionLineComponent(false), leftX, panelTop + 80, COLOR_MUTED);
        } else {
            drawString(poseStack, this.font, seedLineComponent(), leftX, panelTop + 34, COLOR_TEXT);
            drawString(poseStack, this.font, positionLineComponent(), leftX, panelTop + 50, COLOR_TEXT);
            drawString(poseStack, this.font, versionLineComponent(true), leftX, panelTop + 66, COLOR_MUTED);
            drawString(poseStack, this.font, McCompat.translatable("screen." + ModConstants.MOD_ID + ".shift_tip"), leftX, panelTop + 84, COLOR_MUTED);
        }
    }
    *///?}
}
