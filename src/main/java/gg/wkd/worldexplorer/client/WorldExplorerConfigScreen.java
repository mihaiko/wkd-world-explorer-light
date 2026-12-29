package gg.wkd.worldexplorer.client;

import gg.wkd.worldexplorer.core.ModConfig;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.OpenBehavior;
import gg.wkd.worldexplorer.core.ViewMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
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

/**
 * In-game configuration screen for Mod Menu, NeoForge/Forge config hooks, and /wkd config.
 */
public final class WorldExplorerConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int COLOR_PANEL_BG = 0xD8141820;
    private static final int COLOR_PANEL_BORDER = 0xFF3A4658;
    private static final int COLOR_TITLE = 0xFFFFFFFF;
    private static final int COLOR_LABEL = 0xFFC5D0DE;

    private final Screen parent;

    private OpenBehavior draftOpenBehavior;
    private ViewMode draftViewMode;
    private boolean draftAutoPause;
    private boolean draftAutoProbe;

    private EditBox zoomInput;
    private EditBox distanceInput;
    private EditBox baseUrlInput;

    private int panelLeft;
    private int panelTop;
    private int panelHeight;
    private int zoomLabelY;
    private int urlLabelY;

    public WorldExplorerConfigScreen(Screen parent) {
        super(McCompat.translatable("screen." + ModConstants.MOD_ID + ".config.title"));
        this.parent = parent;
        ModConfig cfg = WorldExplorerClient.getConfig();
        this.draftOpenBehavior = cfg.getOpenBehavior();
        this.draftViewMode = cfg.getViewMode();
        this.draftAutoPause = cfg.isAutoPauseSingleplayer();
        this.draftAutoProbe = cfg.isAutoProbeSeedCommand();
    }

    @Override
    protected void init() {
        super.init();
        ModConfig cfg = WorldExplorerClient.getConfig();
        String currentServerKey = WorldContextCollector.resolveServerKey(this.minecraft);
        boolean hasSavedServerSeed = currentServerKey != null && cfg.getServerSeed(currentServerKey) != null;

        panelHeight = hasSavedServerSeed ? 268 : 244;
        panelLeft = (this.width - PANEL_WIDTH) / 2;
        panelTop = Math.max(10, (this.height - panelHeight) / 2);

        int innerX = panelLeft + 16;
        int innerWidth = PANEL_WIDTH - 32;
        int halfW = (innerWidth - 8) / 2;
        int y = panelTop + 28;

        addWidgetCompat(McCompat.createButton(
                innerX, y, innerWidth, 20,
                McCompat.translatable("config." + ModConstants.MOD_ID + ".open_behavior", draftOpenBehavior.getDisplayName()),
                btn -> {
                    draftOpenBehavior = draftOpenBehavior.next();
                    btn.setMessage(McCompat.translatable(
                            "config." + ModConstants.MOD_ID + ".open_behavior",
                            draftOpenBehavior.getDisplayName()
                    ));
                }
        ));
        y += 24;

        addWidgetCompat(McCompat.createButton(
                innerX, y, innerWidth, 20,
                McCompat.translatable("config." + ModConstants.MOD_ID + ".view_mode", draftViewMode.getDisplayName()),
                btn -> {
                    draftViewMode = draftViewMode.next();
                    btn.setMessage(McCompat.translatable(
                            "config." + ModConstants.MOD_ID + ".view_mode",
                            draftViewMode.getDisplayName()
                    ));
                }
        ));
        y += 24;

        addWidgetCompat(McCompat.createButton(
                innerX, y, innerWidth, 20,
                McCompat.translatable("config." + ModConstants.MOD_ID + ".auto_pause", onOff(draftAutoPause)),
                btn -> {
                    draftAutoPause = !draftAutoPause;
                    btn.setMessage(McCompat.translatable("config." + ModConstants.MOD_ID + ".auto_pause", onOff(draftAutoPause)));
                }
        ));
        y += 24;

        addWidgetCompat(McCompat.createButton(
                innerX, y, innerWidth, 20,
                McCompat.translatable("config." + ModConstants.MOD_ID + ".auto_probe", onOff(draftAutoProbe)),
                btn -> {
                    draftAutoProbe = !draftAutoProbe;
                    btn.setMessage(McCompat.translatable("config." + ModConstants.MOD_ID + ".auto_probe", onOff(draftAutoProbe)));
                }
        ));
        y += 26;

        zoomLabelY = y;
        y += 12;

        zoomInput = new EditBox(this.font, innerX, y, halfW, 20, McCompat.translatable("config." + ModConstants.MOD_ID + ".zoom_2d"));
        zoomInput.setMaxLength(16);
        zoomInput.setValue(Double.toString(cfg.getDefaultZoom2d()));
        addWidgetCompat(zoomInput);

        distanceInput = new EditBox(this.font, innerX + halfW + 8, y, halfW, 20, McCompat.translatable("config." + ModConstants.MOD_ID + ".distance_3d"));
        distanceInput.setMaxLength(16);
        distanceInput.setValue(Double.toString(cfg.getDefaultDistance3d()));
        addWidgetCompat(distanceInput);
        y += 26;

        urlLabelY = y;
        y += 12;

        int resetW = 72;
        baseUrlInput = new EditBox(this.font, innerX, y, innerWidth - resetW - 6, 20, McCompat.translatable("config." + ModConstants.MOD_ID + ".base_url"));
        baseUrlInput.setMaxLength(256);
        baseUrlInput.setValue(cfg.getBaseUrl());
        addWidgetCompat(baseUrlInput);

        addWidgetCompat(McCompat.createButton(
                innerX + innerWidth - resetW, y, resetW, 20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".reset_url"),
                btn -> baseUrlInput.setValue(ModConstants.DEFAULT_BASE_URL)
        ));
        y += 26;

        if (hasSavedServerSeed) {
            addWidgetCompat(McCompat.createButton(
                    innerX, y, innerWidth, 20,
                    McCompat.translatable("screen." + ModConstants.MOD_ID + ".clear_server_seed"),
                    btn -> {
                        if (this.minecraft != null) {
                            Component result = WorldExplorerClient.clearManualServerSeed(this.minecraft);
                            McCompat.sendActionBar(this.minecraft, result);
                            btn.active = false;
                        }
                    }
            ));
        }

        int footerY = panelTop + panelHeight - 28;
        addWidgetCompat(McCompat.createButton(
                innerX, footerY, halfW, 20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".done"),
                btn -> saveAndClose()
        ));
        addWidgetCompat(McCompat.createButton(
                innerX + halfW + 8, footerY, halfW, 20,
                McCompat.translatable("screen." + ModConstants.MOD_ID + ".cancel"),
                btn -> closeToParent()
        ));
    }

    private void saveAndClose() {
        ModConfig cfg = WorldExplorerClient.getConfig();
        cfg.setOpenBehavior(draftOpenBehavior);
        cfg.setViewMode(draftViewMode);
        cfg.setAutoPauseSingleplayer(draftAutoPause);
        cfg.setAutoProbeSeedCommand(draftAutoProbe);

        if (zoomInput != null) {
            try {
                cfg.setDefaultZoom2d(Double.parseDouble(zoomInput.getValue().trim()));
            } catch (NumberFormatException ignored) {
                // Keep previous valid zoom.
            }
        }
        if (distanceInput != null) {
            try {
                cfg.setDefaultDistance3d(Double.parseDouble(distanceInput.getValue().trim()));
            } catch (NumberFormatException ignored) {
                // Keep previous valid distance.
            }
        }
        if (baseUrlInput != null) {
            cfg.setBaseUrl(baseUrlInput.getValue());
        }

        WorldExplorerClient.saveConfig();
        closeToParent();
    }

    private void closeToParent() {
        Minecraft mc = this.minecraft;
        if (mc != null) {
            McCompat.setScreen(mc, parent);
        }
    }

    @Override
    public void onClose() {
        closeToParent();
    }

    private <T extends AbstractWidget> void addWidgetCompat(T widget) {
        //? if >=1.17 {
        this.addRenderableWidget(widget);
        //?} else {
        /*this.addButton(widget);
        *///?}
    }

    private static Component onOff(boolean value) {
        return McCompat.translatable("screen." + ModConstants.MOD_ID + (value ? ".on" : ".off"));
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
        renderOverlayLabels(graphics);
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
        renderOverlayLabels(graphics);
    }
    *///?}

    //? if >=26.1 {
    private void renderOverlayLabels(GuiGraphicsExtractor graphics) {
        int centerX = panelLeft + PANEL_WIDTH / 2;
        int innerX = panelLeft + 16;
        int halfW = (PANEL_WIDTH - 32 - 8) / 2;
        graphics.centeredText(this.font, this.title, centerX, panelTop + 10, COLOR_TITLE);
        graphics.text(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".zoom_2d"), innerX, zoomLabelY, COLOR_LABEL);
        graphics.text(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".distance_3d"), innerX + halfW + 8, zoomLabelY, COLOR_LABEL);
        graphics.text(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".base_url"), innerX, urlLabelY, COLOR_LABEL);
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

        int centerX = panelLeft + PANEL_WIDTH / 2;
        int innerX = panelLeft + 16;
        int halfW = (PANEL_WIDTH - 32 - 8) / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, panelTop + 10, COLOR_TITLE);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".zoom_2d"), innerX, zoomLabelY, COLOR_LABEL);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".distance_3d"), innerX + halfW + 8, zoomLabelY, COLOR_LABEL);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".base_url"), innerX, urlLabelY, COLOR_LABEL);
    }
    *///?} else if >=1.20 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = panelLeft + PANEL_WIDTH / 2;
        int innerX = panelLeft + 16;
        int halfW = (PANEL_WIDTH - 32 - 8) / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, panelTop + 10, COLOR_TITLE);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".zoom_2d"), innerX, zoomLabelY, COLOR_LABEL);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".distance_3d"), innerX + halfW + 8, zoomLabelY, COLOR_LABEL);
        graphics.drawString(this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".base_url"), innerX, urlLabelY, COLOR_LABEL);
    }
    *///?} else {
    /*@Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        fill(poseStack, panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + panelHeight + 1, COLOR_PANEL_BORDER);
        fill(poseStack, panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + panelHeight, COLOR_PANEL_BG);
        super.render(poseStack, mouseX, mouseY, partialTick);

        int centerX = panelLeft + PANEL_WIDTH / 2;
        int innerX = panelLeft + 16;
        int halfW = (PANEL_WIDTH - 32 - 8) / 2;
        drawCenteredString(poseStack, this.font, this.title, centerX, panelTop + 10, COLOR_TITLE);
        drawString(poseStack, this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".zoom_2d"), innerX, zoomLabelY, COLOR_LABEL);
        drawString(poseStack, this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".distance_3d"), innerX + halfW + 8, zoomLabelY, COLOR_LABEL);
        drawString(poseStack, this.font, McCompat.translatable("config." + ModConstants.MOD_ID + ".base_url"), innerX, urlLabelY, COLOR_LABEL);
    }
    *///?}
}
