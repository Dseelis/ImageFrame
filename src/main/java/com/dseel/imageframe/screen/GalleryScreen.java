package com.dseel.imageframe.screen;

import com.dseel.imageframe.client.ImageCache;
import com.dseel.imageframe.network.GalleryPagePacket;
import com.dseel.imageframe.network.GalleryPagePacket.Row;
import com.dseel.imageframe.network.GalleryRequestPacket;
import com.dseel.imageframe.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GalleryScreen extends Screen {
    private static final int PANEL_HEIGHT = 188;

    private GalleryPagePacket page;
    private Row selected;
    private Button removeButton;
    private final List<Button> rowButtons = new ArrayList<>();
    private boolean waiting;
    private int left;
    private int top;
    private int listWidth;
    private int panelWidth;

    public GalleryScreen(GalleryPagePacket page) {
        super(Component.translatable("gui.imageframe.gallery.title"));
        this.page = page;
    }

    public static void showPage(GalleryPagePacket page) {
        Minecraft minecraft = Minecraft.getInstance();
        if (page.open()) {
            minecraft.setScreen(new GalleryScreen(page));
        } else if (minecraft.screen instanceof GalleryScreen gallery) {
            gallery.updatePage(page);
        }
    }

    public void updatePage(GalleryPagePacket page) {
        this.page = page;
        selected = null;
        waiting = false;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(420, width - 12);
        left = (width - panelWidth) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        listWidth = panelWidth * 51 / 100;
        rowButtons.clear();
        for (int i = 0; i < page.rows().size(); i++) {
            Row row = page.rows().get(i);
            Button button = addRenderableWidget(Button.builder(label(row), clicked -> {
                selected = row;
                removeButton.active = row.canRemove();
                refreshLabels();
            }).bounds(left + 8, top + 26 + i * 22, listWidth - 12, 20).build());
            button.active = !waiting;
            rowButtons.add(button);
        }

        int controlsY = top + PANEL_HEIGHT - 26;
        addRenderableWidget(Button.builder(Component.literal("<"),
                button -> request(page.page() - 1, null))
                .bounds(left + 8, controlsY, 24, 20).build()).active = !waiting && page.page() > 0;
        addRenderableWidget(Button.builder(Component.literal(">"),
                button -> request(page.page() + 1, null))
                .bounds(left + listWidth - 28, controlsY, 24, 20).build()).active =
                !waiting && page.page() + 1 < page.pageCount();

        removeButton = addRenderableWidget(Button.builder(Component.translatable("gui.imageframe.gallery.delete"),
                button -> confirmRemoval()).bounds(left + listWidth + 4, controlsY, panelWidth - listWidth - 12, 20).build());
        removeButton.active = !waiting && selected != null && selected.canRemove();
        refreshLabels();
    }

    private void refreshLabels() {
        for (int i = 0; i < rowButtons.size(); i++) {
            Row row = page.rows().get(i);
            String text = (row.equals(selected) ? "▶ " : "") + label(row).getString();
            rowButtons.get(i).setMessage(Component.literal(font.plainSubstrByWidth(text, listWidth - 20)));
        }
    }

    private Component label(Row row) {
        BlockPos pos = row.position();
        return Component.translatable("gui.imageframe.gallery.row",
                row.dimension().getPath(), pos.getX(), pos.getY(), pos.getZ());
    }

    private void confirmRemoval() {
        Row row = selected;
        if (row == null || !row.canRemove() || minecraft == null) return;

        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) {
                request(page.page(), row.id());
            }
            minecraft.setScreen(this);
        }, Component.translatable("gui.imageframe.gallery.confirm"), label(row),
                Component.translatable("gui.imageframe.gallery.delete"), Component.translatable("gui.cancel")) {
            @Override
            protected void renderBlurredBackground(float partialTick) {}
        });
    }

    private void request(int page, UUID removeId) {
        waiting = true;
        if (minecraft != null && minecraft.screen == this) {
            rebuildWidgets();
        }
        ModNetwork.sendToServer(new GalleryRequestPacket(page, removeId));
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {}

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.fill(left, top, left + panelWidth, top + PANEL_HEIGHT, 0xFF272631);
        graphics.fill(left, top, left + panelWidth, top + 20, 0xFF3D3B48);
        graphics.drawCenteredString(font, title, width / 2, top + 6, 0xFFF2E3C2);
        graphics.drawCenteredString(font,
                Component.translatable("gui.imageframe.gallery.pages", page.page() + 1, page.pageCount()),
                left + listWidth / 2, top + PANEL_HEIGHT - 20, 0xFFFFFFFF);

        Row preview = selected;
        for (int i = 0; i < rowButtons.size(); i++) {
            if (rowButtons.get(i).isMouseOver(mouseX, mouseY)) {
                preview = page.rows().get(i);
                break;
            }
        }

        if (page.rows().isEmpty()) {
            graphics.drawCenteredString(font, Component.translatable("gui.imageframe.gallery.empty"),
                    left + listWidth / 2, top + 87, 0xFFD6D3E1);
        }

        int previewLeft = left + listWidth + 4;
        int previewRight = left + panelWidth - 8;
        int previewTop = top + 26;
        int previewBottom = top + 142;
        graphics.fill(previewLeft, previewTop, previewRight, previewBottom, 0xFF15141C);

        int cx = (previewLeft + previewRight) / 2;
        int cy = (previewTop + previewBottom) / 2;
        if (preview == null) {
            drawPreviewStatus(graphics, "gui.imageframe.gallery.hover", cx, cy, previewRight - previewLeft);
        } else {
            ImageCache.TextureData texture = ImageCache.getTexture(preview.url(), 0);
            if (texture == null) {
                String status = ImageCache.hasFailed(preview.url()) ? "preview_failed" : "preview_loading";
                drawPreviewStatus(graphics, "gui.imageframe.gallery." + status, cx, cy, previewRight - previewLeft);
            } else {
                float scale = Math.min((previewRight - previewLeft - 8f) / texture.width(),
                        (previewBottom - previewTop - 8f) / texture.height());
                int drawnWidth = Math.max(1, (int) (texture.width() * scale));
                int drawnHeight = Math.max(1, (int) (texture.height() * scale));
                int textureWidth = texture.width();
                int textureHeight = texture.height();
                graphics.blit(texture.location(), cx - drawnWidth / 2, cy - drawnHeight / 2, drawnWidth, drawnHeight,
                        preview.mirrored() ? textureWidth : 0, 0, preview.mirrored() ? -textureWidth : textureWidth,
                        textureHeight, textureWidth, textureHeight);
            }
            graphics.drawCenteredString(font, preview.width() + " × " + preview.height(), cx, previewBottom + 6, 0xFFD6D3E1);
        }
    }

    private void drawPreviewStatus(GuiGraphics graphics, String key, int cx, int cy, int availableWidth) {
        var lines = font.split(Component.translatable(key), availableWidth - 8);
        int y = cy - lines.size() * font.lineHeight / 2;
        for (var line : lines) {
            graphics.drawCenteredString(font, line, cx, y, 0xFFD6D3E1);
            y += font.lineHeight;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
