package com.dseel.imageframe.screen;

import com.dseel.imageframe.client.ImageCache;
import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.network.RemoveImageFramePacket;
import com.dseel.imageframe.network.SetImagePacket;
import com.dseel.imageframe.network.SpawnImageFramePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.neoforged.neoforge.network.PacketDistributor;

public class ImageFrameScreen extends Screen {

    private final int entityId;
    private final boolean placing;
    private String url;
    private EditBox urlBox;
    private int selectedWidth;
    private int selectedHeight;
    private boolean isMirrored;

    private static final int[][] SIZES = {
            {1, 1}, {2, 1}, {2, 2},
            {3, 2}, {3, 3}, {4, 3},
            {4, 4}, {1, 2}, {1, 3}
    };

    private static final String[] SIZE_LABELS = {
            "1×1", "2×1", "2×2",
            "3×2", "3×3", "4×3",
            "4×4", "1×2", "1×3"
    };

    public ImageFrameScreen(ImageFrameEntity entity) {
        this(entity.getId(), false, entity.getImageUrl(), entity.getWidth(), entity.getHeight(), entity.isMirrored());
    }

    public ImageFrameScreen(ItemFrame frame) {
        this(frame.getId(), true, "", 1, 1, false);
    }

    private ImageFrameScreen(int entityId, boolean placing, String url, int width, int height, boolean mirrored) {
        super(Component.translatable(placing ? "gui.imageframe.new_title" : "gui.imageframe.title"));
        this.entityId = entityId;
        this.placing = placing;
        this.url = url;
        this.selectedWidth = width;
        this.selectedHeight = height;
        this.isMirrored = mirrored;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        urlBox = new EditBox(this.font, cx - 140, cy - 50, 280, 20,
                Component.translatable("gui.imageframe.url"));

        urlBox.setMaxLength(512);
        urlBox.setValue(url);
        urlBox.setResponder(value -> url = value);
        urlBox.setHint(Component.literal("https://example.com/image.png"));

        this.addRenderableWidget(urlBox);
        this.setInitialFocus(urlBox);

        int btnW = 46, btnH = 18, gap = 4;
        int startX = cx - 140; // Align with URL box
        int startY = cy - 10;

        for (int i = 0; i < SIZES.length; i++) {
            final int w = SIZES[i][0];
            final int h = SIZES[i][1];
            int col = i % 3, row = i / 3;
            int bx = startX + col * (btnW + gap);
            int by = startY + row * (btnH + gap);

            this.addRenderableWidget(Button.builder(
                    Component.literal(SIZE_LABELS[i]),
                    btn -> {
                        selectedWidth = w;
                        selectedHeight = h;
                    }
            ).bounds(bx, by, btnW, btnH).build());
        }

        // Mirror Toggle
        this.addRenderableWidget(Button.builder(
                Component.translatable(isMirrored ? "gui.imageframe.mirror_on" : "gui.imageframe.mirror_off"),
                btn -> {
                    isMirrored = !isMirrored;
                    btn.setMessage(Component.translatable(isMirrored ? "gui.imageframe.mirror_on" : "gui.imageframe.mirror_off"));
                }
        ).bounds(cx + 40, cy + 50, 100, 20).build());

        // Confirm
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.imageframe.confirm"),
                btn -> onConfirm()
        ).bounds(cx - 140, cy + 75, 135, 20).build());

        // Remove
        this.addRenderableWidget(Button.builder(
                Component.translatable(placing ? "gui.cancel" : "gui.imageframe.gallery.delete"),
                btn -> {
                    if (placing) {
                        onClose();
                    } else {
                        onRemove();
                    }
                }
        ).bounds(cx + 5, cy + 75, 135, 20).build());
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {}

    private void onConfirm() {
        String url = urlBox.getValue().trim();

        if (url.startsWith("https://") || url.startsWith("http://")) {
            if (placing) {
                PacketDistributor.sendToServer(new SpawnImageFramePacket(
                        entityId,
                        url,
                        selectedWidth,
                        selectedHeight,
                        isMirrored
                ));
            } else {
                PacketDistributor.sendToServer(new SetImagePacket(
                        entityId,
                        url,
                        selectedWidth,
                        selectedHeight,
                        isMirrored
                ));
            }
        }

        this.onClose();
    }

    private void onRemove() {
        PacketDistributor.sendToServer(new RemoveImageFramePacket(entityId));
        this.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mx, int my, float delta) {
        super.renderBackground(gfx, mx, my, delta);

        int cx = this.width / 2;
        int cy = this.height / 2;

        // Modern Panel
        gfx.fill(cx - 160, cy - 110, cx + 160, cy + 110, 0xAA000000); // Shadow/Blur border
        gfx.fill(cx - 158, cy - 108, cx + 158, cy + 108, 0xFF2D2D3A); // Main bg
        gfx.fill(cx - 158, cy - 108, cx + 158, cy - 90, 0xFF3D3D4D); // Title bar

        // Preview Area Background
        gfx.fill(cx + 40, cy - 8, cx + 140, cy + 46, 0xFF1A1A24);

        ImageCache.TextureData previewData = ImageCache.getTexture(url.trim(), 0);

        ResourceLocation tex = (previewData != null) ? previewData.location() : MissingTextureAtlasSprite.getLocation();
        int tw = (previewData != null) ? previewData.width() : 16;
        int th = (previewData != null) ? previewData.height() : 16;

        // Preview Scaling
        float scale = Math.min(96f / tw, 50f / th);
        int dw = Math.max(1, (int)(tw * scale));
        int dh = Math.max(1, (int)(th * scale));
        int dx = cx + 90 - dw / 2;
        int dy = (cy + 19) - dh / 2;

        if (isMirrored) {
            gfx.blit(tex, dx, dy, dw, dh, tw, 0, -tw, th, tw, th);
        } else {
            gfx.blit(tex, dx, dy, dw, dh, 0, 0, tw, th, tw, th);
        }

        // Labels
        gfx.drawCenteredString(this.font,
                title,
                cx, cy - 104, 0xFFE0C080);

        gfx.drawString(this.font,
                Component.translatable("gui.imageframe.url_label"),
                cx - 140, cy - 63, 0xFFAAAAAA);

        gfx.drawString(this.font,
                Component.translatable("gui.imageframe.size_label"),
                cx - 140, cy - 18, 0xFFAAAAAA);

        gfx.drawCenteredString(this.font,
                "▶ " + selectedWidth + "×" + selectedHeight,
                cx + 90, cy - 18, 0xFF80E0C0);

        int btnW = 46, btnH = 18, gap = 4;
        int startX = cx - 140; 
        int startY = cy - 10;

        for (int i = 0; i < SIZES.length; i++) {
            if (SIZES[i][0] == selectedWidth && SIZES[i][1] == selectedHeight) {
                int col = i % 3, row = i / 3;
                int bx = startX + col * (btnW + gap);
                int by = startY + row * (btnH + gap);
                gfx.fill(bx - 1, by - 1, bx + btnW + 1, by + btnH + 1, 0xFF80E0C0); // Brighter selection border
                gfx.fill(bx, by, bx + btnW, by + btnH, 0xFF1A1A2E); // Inner button fill for contrast
                break;
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) {
            this.onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}