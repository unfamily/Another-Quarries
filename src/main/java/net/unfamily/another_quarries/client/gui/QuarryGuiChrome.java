package net.unfamily.another_quarries.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.unfamily.iskalib.client.gui.MachineGuiTextures;

/** iska_lib machine chrome helpers for the quarry screen. */
public final class QuarryGuiChrome {
    public static final Identifier MAIN_BACK = MachineGuiTextures.MAIN_BACK;
    public static final Identifier SINGLE_SLOT = MachineGuiTextures.SINGLE_SLOT;
    public static final Identifier FLUID_TANK = MachineGuiTextures.FLUID_TANK;
    public static final Identifier RED_FLUX_BAR = MachineGuiTextures.RED_FLUX_BAR;

    public static final int SLOT_FRAME = 18;
    public static final int TANK_W = 20;
    public static final int TANK_H = 40;
    public static final int ENERGY_W = 20;
    public static final int ENERGY_H = 40;

    private QuarryGuiChrome() {}

    public static void blitMainBack(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, MAIN_BACK, x, y, 0.0F, 0.0F,
                QuarryMenu.GUI_WIDTH, QuarryMenu.GUI_HEIGHT, QuarryMenu.GUI_WIDTH, QuarryMenu.GUI_HEIGHT);
    }

    public static void blitSlotFrame(GuiGraphicsExtractor graphics, int slotX, int slotY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, SINGLE_SLOT, slotX - 1, slotY - 1, 0.0F, 0.0F,
                SLOT_FRAME, SLOT_FRAME, SLOT_FRAME, SLOT_FRAME);
    }

    public static void blitMachineSlots(GuiGraphicsExtractor graphics, QuarryMenu menu, int leftPos, int topPos) {
        int machineSlots = QuarryMenu.PLAYER_SLOT_START;
        for (int i = 0; i < machineSlots; i++) {
            Slot slot = menu.getSlot(i);
            blitSlotFrame(graphics, leftPos + slot.x, topPos + slot.y);
        }
        for (int col = QuarryMenu.equipmentSlotCount(); col < net.unfamily.another_quarries.item.QuarryEquipmentSlots.guiColumnCount(); col++) {
            blitSlotFrame(graphics, leftPos + QuarryMenu.EQUIPMENT_SLOTS_X + col * 18, topPos + QuarryMenu.EQUIPMENT_SLOTS_Y);
        }
    }

    public static void blitTank(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, FLUID_TANK, x, y, 0.0F, 0.0F, TANK_W, TANK_H, TANK_W, TANK_H);
    }

    public static void blitEnergy(GuiGraphicsExtractor graphics, int x, int y, int energy, int capacity) {
        int texW = ENERGY_W * 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, RED_FLUX_BAR, x, y, 0.0F, 0.0F, ENERGY_W, ENERGY_H, texW, ENERGY_H);
        if (energy <= 0 || capacity <= 0) {
            return;
        }
        int fillH = Math.min(ENERGY_H, Math.max(1, ENERGY_H * energy / capacity));
        int emptyH = ENERGY_H - fillH;
        graphics.blit(RenderPipelines.GUI_TEXTURED, RED_FLUX_BAR, x, y + emptyH, (float) ENERGY_W, (float) emptyH,
                ENERGY_W, fillH, texW, ENERGY_H);
    }
}
