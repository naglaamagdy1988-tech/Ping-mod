package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
    private final Screen parent;
    private int selectedSetting;

    public CoveredBlocksScreen(Screen parent) {
        super(Component.translatable("options.pingmod.menuTitle"));
        this.parent = parent;
    }

    private int panelX, panelY, panelWidth, panelHeight;
    private int leftWidth, rightX, rightWidth, buttonX, buttonWidth;
    private int firstButtonY, secondButtonY, doneButtonY, buttonHeight, doneHeight;
    private boolean stacked;
    private Button blocksButton, particlesButton, doneButton;
    private int stackedTopHeight;

    private void calculateLayout() {
        // Screen width/height are already Minecraft's GUI-scaled dimensions.
        // Fit the complete menu into that usable area instead of assuming a
        // fixed 700x300 window exists at every GUI scale and resolution.
        int margin = Math.max(6, Math.min(24, this.width / 30));
        int availableWidth = Math.max(1, this.width - margin * 2);
        int availableHeight = Math.max(1, this.height - margin * 2);
        this.stacked = availableWidth < 620;
        int desiredWidth = Math.min(700, availableWidth);
        int desiredHeight = Math.min(this.stacked ? 430 : 300, availableHeight);
        this.panelWidth = desiredWidth;
        this.panelHeight = desiredHeight;
        this.panelX = (this.width - panelWidth) / 2;
        this.panelY = (this.height - panelHeight) / 2;

        if (this.stacked) {
            this.leftWidth = panelWidth;
            this.rightX = panelX;
            this.rightWidth = panelWidth;

            // Reserve a dedicated top area for all three controls. Calculate
            // each row from the available height so no minimum button size can
            // force the Done control to overlap the particle toggle.
            int panelGap = Math.max(6, Math.min(14, panelHeight / 35));
            int leftPanelHeight = Math.max(1, (panelHeight - panelGap) * 62 / 100);
            this.stackedTopHeight = leftPanelHeight;
            int innerPadding = Math.max(5, Math.min(14, leftPanelHeight / 12));
            int rowGap = Math.max(4, Math.min(12, leftPanelHeight / 24));
            int maxRowHeight = Math.max(1,
                (leftPanelHeight - innerPadding * 2 - rowGap * 2) / 3);
            this.buttonHeight = Math.min(34, maxRowHeight);
            this.doneHeight = this.buttonHeight;
            int rowsHeight = this.buttonHeight * 3 + rowGap * 2;
            int firstRowY = panelY + Math.max(innerPadding,
                (leftPanelHeight - rowsHeight) / 2);
            this.firstButtonY = firstRowY;
            this.secondButtonY = firstRowY + this.buttonHeight + rowGap;
            this.doneButtonY = firstRowY + (this.buttonHeight + rowGap) * 2;
            this.buttonX = panelX + Math.max(8, panelWidth / 20);
            this.buttonWidth = Math.max(1, panelWidth - (this.buttonX - panelX) * 2);
        } else {
            this.stackedTopHeight = panelHeight;
            this.leftWidth = (panelWidth - 18) / 2;
            this.rightX = panelX + leftWidth + 18;
            this.rightWidth = panelWidth - leftWidth - 18;
            this.buttonX = panelX + 17;
            this.buttonWidth = Math.max(1, leftWidth - 34);
            this.buttonHeight = Math.max(24, Math.min(34, panelHeight / 9));
            this.firstButtonY = panelY + panelHeight * 14 / 100;
            this.secondButtonY = panelY + panelHeight * 32 / 100;
            this.doneHeight = Math.max(22, Math.min(28, panelHeight / 10));
            this.doneButtonY = panelY + panelHeight - this.doneHeight - 12;
        }
    }

    @Override
    protected void init() {
        this.calculateLayout();
        Button blocks = Button.builder(this.toggleLabel(), button -> {
            this.selectedSetting = 0;
            VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
            button.setMessage(this.toggleLabel());
        }).bounds(buttonX, firstButtonY, buttonWidth, buttonHeight).build();
        blocks.setAlpha(0.0F);
        this.blocksButton = blocks;
        this.addRenderableWidget(blocks);

        Button particles = Button.builder(this.particleToggleLabel(), button -> {
            this.selectedSetting = 1;
            ParticleCullingConfig.setEnabled(!ParticleCullingConfig.isEnabled());
            button.setMessage(this.particleToggleLabel());
        }).bounds(buttonX, secondButtonY, buttonWidth, buttonHeight).build();
        particles.setAlpha(0.0F);
        this.particlesButton = particles;
        this.addRenderableWidget(particles);

        Button done = Button.builder(Component.translatable("gui.done"),
            button -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(buttonX, doneButtonY, buttonWidth, doneHeight).build();
        done.setAlpha(0.0F);
        this.doneButton = done;
        this.addRenderableWidget(done);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.calculateLayout();
        // Keep native hitboxes synchronized with the custom-drawn controls, even after a GUI-scale or window resize.
        if (this.blocksButton != null) this.blocksButton.setX(buttonX);
        if (this.blocksButton != null) this.blocksButton.setY(firstButtonY);
        if (this.blocksButton != null) this.blocksButton.setWidth(buttonWidth);
        if (this.blocksButton != null) this.blocksButton.setHeight(buttonHeight);
        if (this.particlesButton != null) this.particlesButton.setX(buttonX);
        if (this.particlesButton != null) this.particlesButton.setY(secondButtonY);
        if (this.particlesButton != null) this.particlesButton.setWidth(buttonWidth);
        if (this.particlesButton != null) this.particlesButton.setHeight(buttonHeight);
        if (this.doneButton != null) this.doneButton.setX(buttonX);
        if (this.doneButton != null) this.doneButton.setY(doneButtonY);
        if (this.doneButton != null) this.doneButton.setWidth(buttonWidth);
        if (this.doneButton != null) this.doneButton.setHeight(doneHeight);
        roundedPanel(graphics, panelX, panelY, leftWidth, panelHeight, 0xB8202020);
        if (!stacked) {
            roundedPanel(graphics, rightX, panelY, rightWidth, panelHeight, 0xD0181818);
        } else {
            int gap = Math.max(6, Math.min(14, panelHeight / 35));
            int leftPanelHeight = Math.max(1, (panelHeight - gap) * 56 / 100);
            roundedPanel(graphics, panelX, panelY + leftPanelHeight + gap,
                panelWidth, panelHeight - leftPanelHeight - gap, 0xD0181818);
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        drawControl(graphics, buttonX, firstButtonY, buttonWidth, buttonHeight,
            this.toggleLabel(), mouseX, mouseY, 0);
        drawControl(graphics, buttonX, secondButtonY, buttonWidth, buttonHeight,
            this.particleToggleLabel(), mouseX, mouseY, 1);
        drawControl(graphics, buttonX, doneButtonY, buttonWidth, doneHeight,
            Component.translatable("gui.done"), mouseX, mouseY, 2);

        int descriptionTop = stacked
            ? panelY + stackedTopHeight + Math.max(6, Math.min(14, panelHeight / 35))
            : panelY;
        int descriptionHeight = panelY + panelHeight - descriptionTop;
        int cx = rightX + rightWidth / 2;
        Component heading = Component.literal(this.selectedSetting == 0 ? "SIX-FACE BLOCK CULLING" : "DISTANT PARTICLE CULLING");
        Component body = Component.literal(this.selectedSetting == 0
            ? "Hides a block only when all six neighboring sides are covered by solid-rendering blocks. If any side is open, it stays visible."
            : "Skips rendering supported single-quad particles farther than 96 blocks. Particle simulation and ticking continue normally.");
        int textTop = descriptionTop + Math.max(12, descriptionHeight / 4);
        graphics.centeredText(this.font, heading, cx, textTop, 0xFFFFFFFF);
        int wrapWidth = Math.max(1, rightWidth - 24);
        int lineY = textTop + this.font.lineHeight + 12;
        for (net.minecraft.util.FormattedCharSequence line : this.font.split(body, wrapWidth)) {
            graphics.centeredText(this.font, line, cx, lineY, 0xFFE5E5E5);
            lineY += this.font.lineHeight + 4;
        }
    }

    private void drawControl(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                             Component label, int mouseX, int mouseY, int index) {
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        int color = index == 2 ? (hovered ? 0xFF383838 : 0xFF292929)
            : (hovered ? 0xFFFF5555 : 0xFFFF3535);
        roundedPanel(graphics, x, y, width, height, color);
        graphics.centeredText(this.font, label, x + width / 2, y + (height - 8) / 2, 0xFFFFFFFF);
    }

    private static void roundedPanel(GuiGraphicsExtractor graphics,
                                     int x, int y, int width, int height, int color) {
        int radius = Math.min(28, Math.min(width / 2, height / 2));
        for (int row = 0; row < radius; row++) {
            double dy = radius - row - 0.5D;
            int inset = (int) Math.ceil(radius - Math.sqrt(radius * radius - dy * dy));
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            graphics.fill(x + inset, y + height - row - 1, x + width - inset, y + height - row, color);
        }
        graphics.fill(x, y + radius, x + width, y + height - radius, color);
    }

    private Component particleToggleLabel() {
        return Component.translatable(ParticleCullingConfig.isEnabled()
            ? "options.pingmod.particleCulling.on" : "options.pingmod.particleCulling.off");
    }

    private Component toggleLabel() {
        return Component.translatable(VisibilityConfig.isEnabled()
            ? "options.pingmod.hideCoveredBlocks.on" : "options.pingmod.hideCoveredBlocks.off");
    }
}