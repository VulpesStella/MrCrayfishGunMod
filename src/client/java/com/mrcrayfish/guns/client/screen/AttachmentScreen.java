package com.mrcrayfish.guns.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.guns.client.handler.GunRenderingHandler;
import com.mrcrayfish.guns.client.util.RenderUtil;
import com.mrcrayfish.guns.common.container.AttachmentContainer;
import com.mrcrayfish.guns.common.container.slot.AttachmentSlot;
import com.mrcrayfish.guns.item.GunItem;
import com.mrcrayfish.guns.item.attachment.IAttachment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Author: MrCrayfish
 */
public class AttachmentScreen extends AbstractContainerScreen<AttachmentContainer> {
    private static final ResourceLocation GUI_TEXTURES = ResourceLocation.parse("cgm:textures/gui/attachments.png");

    private final Inventory playerInventory;
    private final Container weaponInventory;

    private boolean showHelp = true;
    private int windowZoom = 10;
    private int windowX, windowY;
    private float windowRotationX, windowRotationY;
    private boolean mouseGrabbed;
    private int mouseGrabbedButton;
    private int mouseClickedX, mouseClickedY;

    public AttachmentScreen(AttachmentContainer screenContainer, Inventory playerInventory, Component titleIn) {
        super(screenContainer, playerInventory, titleIn);
        this.playerInventory = playerInventory;
        this.weaponInventory = screenContainer.getWeaponInventory();
        this.imageHeight = 184;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.minecraft != null && this.minecraft.player != null) {
            if (!(this.minecraft.player.getMainHandItem().getItem() instanceof GunItem)) {
                Minecraft.getInstance().setScreen(null);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics, mouseX, mouseY, partialTicks);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY); //Render tool tips
        this.renderPieces(graphics, mouseX, mouseY);
        this.renderSwatches(graphics, mouseX, mouseY);

        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;

        for (int i = 0; i < IAttachment.Type.values().length; i++) {
            if (RenderUtil.isMouseWithin(mouseX, mouseY, startX + 7, startY + 16 + i * 18, 18, 18)) {
                IAttachment.Type type = IAttachment.Type.values()[i];
                if (!this.menu.getSlot(i).isActive()) {
                    graphics.renderComponentTooltip(this.font, Arrays.asList(Component.translatable("slot.cgm.attachment." + type.getTranslationKey()), Component.translatable("slot.cgm.attachment.not_applicable")), mouseX, mouseY);
                } else if (this.menu.getSlot(i) instanceof AttachmentSlot slot && slot.getItem().isEmpty() && !this.isCompatible(this.menu.getCarried(), slot)) {
                    graphics.renderComponentTooltip(this.font, Arrays.asList(Component.translatable("slot.cgm.attachment.incompatible").withStyle(ChatFormatting.YELLOW)), mouseX, mouseY);
                } else if (this.weaponInventory.getItem(i).isEmpty()) {
                    graphics.renderComponentTooltip(this.font, Collections.singletonList(Component.translatable("slot.cgm.attachment." + type.getTranslationKey())), mouseX, mouseY);
                }
            }
        }
    }

    /* Colour swatches to the right of the window: 16 dyes in two columns and a reset below them. */
    private static final int SWATCH = 10;

    /* Attachment slot being painted, or -1 for the weapon. */
    private int piece = -1;

    private ItemStack paintTarget() {
        if (this.piece != -1 && this.menu.getSlot(this.piece).getItem().isEmpty()) this.piece = -1;
        return this.piece == -1 ? this.minecraft.player.getMainHandItem() : this.menu.getSlot(this.piece).getItem();
    }

    private boolean canPaint() {
        ItemStack stack = this.paintTarget();
        return stack.getItem() instanceof com.mrcrayfish.guns.item.IColored colored && colored.canColor(stack);
    }

    private int swatchAt(double mouseX, double mouseY) {
        int x = (int) Math.floor((mouseX - this.leftPos - this.imageWidth - 3) / (SWATCH + 1));
        int y = (int) Math.floor((mouseY - this.topPos - 4) / (SWATCH + 1));
        if (x < 0 || x > 1 || y < 0 || y > 8) return -1;
        int index = y * 2 + x;
        return index <= 16 ? index : -1;
    }

    private boolean hasDye(int id) {
        net.minecraft.world.item.Item item = net.minecraft.world.item.DyeItem.byColor(net.minecraft.world.item.DyeColor.byId(id));
        return this.minecraft.player.isCreative() || this.minecraft.player.getInventory().contains(new ItemStack(item));
    }

    /* Piece buttons under the colours: the weapon and each equipped attachment. */
    private List<Integer> pieces() {
        List<Integer> pieces = new ArrayList<>();
        pieces.add(-1);
        for (int i = 0; i < IAttachment.Type.values().length; i++) {
            if (!this.menu.getSlot(i).getItem().isEmpty()) pieces.add(i);
        }
        return pieces;
    }

    private int pieceX(int n) {
        return this.leftPos + this.imageWidth + 3 + (n % 2) * 19;
    }

    private int pieceY(int n) {
        return this.topPos + 107 + (n / 2) * 19;
    }

    private int pieceAt(double mouseX, double mouseY) {
        for (int n = 0; n < this.pieces().size(); n++) {
            if (mouseX >= this.pieceX(n) && mouseX < this.pieceX(n) + 18 && mouseY >= this.pieceY(n) && mouseY < this.pieceY(n) + 18) return n;
        }
        return -1;
    }

    private void renderPieces(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Integer> pieces = this.pieces();
        for (int n = 0; n < pieces.size(); n++) {
            int x = this.pieceX(n), y = this.pieceY(n), slot = pieces.get(n);
            ItemStack stack = slot == -1 ? this.minecraft.player.getMainHandItem() : this.menu.getSlot(slot).getItem();
            graphics.fill(x, y, x + 18, y + 18, slot == this.piece ? 0xFFFFFF00 : 0xFF000000);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            graphics.renderItem(stack, x + 1, y + 1);
        }

        int hovered = this.pieceAt(mouseX, mouseY);
        if (hovered != -1) {
            int slot = pieces.get(hovered);
            ItemStack stack = slot == -1 ? this.minecraft.player.getMainHandItem() : this.menu.getSlot(slot).getItem();
            graphics.renderTooltip(this.font, Component.translatable("container.cgm.attachments.paint", stack.getHoverName()), mouseX, mouseY);
        }
    }

    private void renderSwatches(GuiGraphics graphics, int mouseX, int mouseY) {
        ItemStack target = this.paintTarget();
        boolean paintable = this.canPaint();
        for (int i = 0; i <= 16; i++) {
            int x = this.leftPos + this.imageWidth + 3 + (i % 2) * (SWATCH + 1);
            int y = this.topPos + 4 + (i / 2) * (SWATCH + 1);
            graphics.fill(x, y, x + SWATCH, y + SWATCH, this.swatchAt(mouseX, mouseY) == i ? 0xFFFFFFFF : 0xFF000000);
            if (i < 16) {
                int color = net.minecraft.world.item.DyeColor.byId(i).getTextureDiffuseColor() & 0xFFFFFF;
                graphics.fill(x + 1, y + 1, x + SWATCH - 1, y + SWATCH - 1, (paintable && this.hasDye(i) ? 0xFF000000 : 0x40000000) | color);
            } else {
                graphics.fill(x + 1, y + 1, x + SWATCH - 1, y + SWATCH - 1, 0xFF8B8B8B);
                graphics.drawString(this.font, "x", x + 2, y, 0xFFFFFF, false);
            }
        }

        int index = this.swatchAt(mouseX, mouseY);
        if (index == -1) return;
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("container.cgm.attachments.painting", target.getHoverName()));
        if (!paintable) {
            lines.add(Component.translatable("container.cgm.attachments.no_color").withStyle(ChatFormatting.RED));
        }
        if (index == 16) {
            lines.add(Component.translatable("container.cgm.attachments.remove_color"));
        } else {
            lines.add(Component.translatable("color.minecraft." + net.minecraft.world.item.DyeColor.byId(index).getName()));
            if (paintable && !this.hasDye(index)) {
                lines.add(Component.translatable("container.cgm.attachments.needs_dye").withStyle(ChatFormatting.RED));
            }
        }
        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
        graphics.drawString(this.font, this.playerInventory.getDisplayName(), this.inventoryLabelX, this.inventoryLabelY + 19, 4210752, false);

        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        graphics.enableScissor(left + 26, top + 17, left + 26 + 142, top + 17 + 70);
        graphics.pose().pushPose();
        graphics.pose().translate(96, 50, 150);
        graphics.pose().translate(this.windowX + (this.mouseGrabbed && this.mouseGrabbedButton == 0 ? mouseX - this.mouseClickedX : 0), 0, 0);
        graphics.pose().translate(0, this.windowY + (this.mouseGrabbed && this.mouseGrabbedButton == 0 ? mouseY - this.mouseClickedY : 0), 0);
        graphics.pose().mulPose(Axis.XP.rotationDegrees(-30F));
        graphics.pose().mulPose(Axis.XP.rotationDegrees(this.windowRotationY - (this.mouseGrabbed && this.mouseGrabbedButton == 1 ? mouseY - this.mouseClickedY : 0)));
        graphics.pose().mulPose(Axis.YP.rotationDegrees(this.windowRotationX + (this.mouseGrabbed && this.mouseGrabbedButton == 1 ? mouseX - this.mouseClickedX : 0)));
        graphics.pose().mulPose(Axis.YP.rotationDegrees(150F));
        graphics.pose().scale(this.windowZoom / 10F, this.windowZoom / 10F, this.windowZoom / 10F);
        graphics.pose().mulPose(Axis.YP.rotationDegrees(90F));
        graphics.pose().mulPose((new Matrix4f()).scaling(1.0F, -1.0F, 1.0F));
        graphics.pose().scale(90.0F, 90.0F, 90.0F);
        Matrix4fStack modelStack = RenderSystem.getModelViewStack();
        modelStack.pushMatrix();
        modelStack.mul(graphics.pose().last().pose());
        RenderSystem.applyModelViewMatrix();
        MultiBufferSource.BufferSource buffer = this.minecraft.renderBuffers().bufferSource();
        GunRenderingHandler.get().renderWeapon(this.minecraft.player, this.minecraft.player.getMainHandItem(), ItemDisplayContext.GROUND, new PoseStack(), buffer, 15728880, 0F);
        buffer.endBatch();
        graphics.pose().popPose();
        modelStack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        graphics.disableScissor();

        if (this.showHelp) {
            graphics.pose().pushPose();
            graphics.pose().scale(0.5F, 0.5F, 0.5F);
            graphics.drawString(minecraft.font, I18n.get("container.cgm.attachments.window_help"), 56, 38, 0xFFFFFF, false);
            graphics.pose().popPose();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        graphics.blit(GUI_TEXTURES, left, top, 0, 0, this.imageWidth, this.imageHeight);

        /* Draws the icons for each attachment slot. If not applicable
         * for the weapon, it will draw a cross instead. */
        for (int i = 0; i < IAttachment.Type.values().length; i++) {
            if (!this.canPlaceAttachmentInSlot(this.menu.getCarried(), this.menu.getSlot(i))) {
                graphics.blit(GUI_TEXTURES, left + 8, top + 17 + i * 18, 176, 0, 16, 16);
            } else if (this.weaponInventory.getItem(i).isEmpty()) {
                graphics.blit(GUI_TEXTURES, left + 8, top + 17 + i * 18, 176, 16 + i * 16, 16, 16);
            }
        }
    }

    private boolean canPlaceAttachmentInSlot(ItemStack stack, Slot slot) {
        if (!slot.isActive()) return false;

        if (!slot.equals(this.hoveredSlot)) return true;

        if (!slot.getItem().isEmpty()) return true;

        if (!(slot instanceof AttachmentSlot s)) return true;

        if (!(stack.getItem() instanceof IAttachment<?> a)) return true;

        if (!s.getType().equals(a.getType())) return true;

        return s.mayPlace(stack);
    }

    private boolean isCompatible(ItemStack stack, AttachmentSlot slot) {
        if (stack.isEmpty()) return true;

        if (!(stack.getItem() instanceof IAttachment<?> attachment)) return false;

        if (!attachment.getType().equals(slot.getType())) return true;

        if (!attachment.canAttachTo(stack)) return false;

        return slot.mayPlace(stack);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scroll) {
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (RenderUtil.isMouseWithin((int) mouseX, (int) mouseY, startX + 26, startY + 17, 142, 70)) {
            if (scroll < 0 && this.windowZoom > 0) {
                this.showHelp = false;
                this.windowZoom--;
            } else if (scroll > 0) {
                this.showHelp = false;
                this.windowZoom++;
            }
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int clicked = this.pieceAt(mouseX, mouseY);
        if (clicked != -1) {
            this.piece = this.pieces().get(clicked);
            return true;
        }

        int swatch = this.swatchAt(mouseX, mouseY);
        if (swatch != -1 && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            com.mrcrayfish.guns.network.PacketHandler.getPlayChannel().sendToServer(new com.mrcrayfish.guns.network.message.C2SMessageDye(this.piece, swatch == 16 ? -1 : swatch));
            return true;
        }
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;

        if (RenderUtil.isMouseWithin((int) mouseX, (int) mouseY, startX + 26, startY + 17, 142, 70)) {
            if (!this.mouseGrabbed && (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
                this.mouseGrabbed = true;
                this.mouseGrabbedButton = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? 1 : 0;
                this.mouseClickedX = (int) mouseX;
                this.mouseClickedY = (int) mouseY;
                this.showHelp = false;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.mouseGrabbed) {
            if (this.mouseGrabbedButton == 0 && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.mouseGrabbed = false;
                this.windowX += (mouseX - this.mouseClickedX - 1);
                this.windowY += (mouseY - this.mouseClickedY);
            } else if (mouseGrabbedButton == 1 && button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                this.mouseGrabbed = false;
                this.windowRotationX += (mouseX - this.mouseClickedX);
                this.windowRotationY -= (mouseY - this.mouseClickedY);
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
