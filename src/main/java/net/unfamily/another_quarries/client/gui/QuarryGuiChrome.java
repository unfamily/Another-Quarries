package net.unfamily.another_quarries.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;

/** iska_lib machine chrome helpers for the quarry screen (1.21.1 has PNG assets, not wrapper classes). */
public final class QuarryGuiChrome {
    public static final ResourceLocation MAIN_BACK =
            ResourceLocation.fromNamespaceAndPath("iska_lib", "textures/gui/main_back.png");
    public static final ResourceLocation SINGLE_SLOT =
            ResourceLocation.fromNamespaceAndPath("iska_lib", "textures/gui/components/single_slot.png");
    public static final ResourceLocation FLUID_TANK =
            ResourceLocation.fromNamespaceAndPath("iska_lib", "textures/gui/components/fluid_tank.png");
    public static final ResourceLocation RED_FLUX_BAR =
            ResourceLocation.fromNamespaceAndPath("iska_lib", "textures/gui/components/red_flux_bar.png");

    public static final int SLOT_FRAME = 18;
    public static final int TANK_W = 20;
    public static final int TANK_H = 40;
    public static final int ENERGY_W = 20;
    public static final int ENERGY_H = 40;

    private QuarryGuiChrome() {}

    public static void blitMainBack(GuiGraphics graphics, int x, int y) {
        graphics.blit(MAIN_BACK, x, y, 0, 0, QuarryMenu.GUI_WIDTH, QuarryMenu.GUI_HEIGHT,
                QuarryMenu.GUI_WIDTH, QuarryMenu.GUI_HEIGHT);
    }

    public static void blitSlotFrame(GuiGraphics graphics, int slotX, int slotY) {
        graphics.blit(SINGLE_SLOT, slotX - 1, slotY - 1, 0, 0, SLOT_FRAME, SLOT_FRAME, SLOT_FRAME, SLOT_FRAME);
    }

    public static void blitMachineSlots(GuiGraphics graphics, QuarryMenu menu, int leftPos, int topPos) {
        int machineSlots = QuarryMenu.PLAYER_SLOT_START;
        for (int i = 0; i < machineSlots; i++) {
            Slot slot = menu.getSlot(i);
            blitSlotFrame(graphics, leftPos + slot.x, topPos + slot.y);
        }
        for (int col = QuarryMenu.equipmentSlotCount(); col < net.unfamily.another_quarries.item.QuarryEquipmentSlots.guiColumnCount(); col++) {
            blitSlotFrame(graphics, leftPos + QuarryMenu.EQUIPMENT_SLOTS_X + col * 18, topPos + QuarryMenu.EQUIPMENT_SLOTS_Y);
        }
    }

    public static void blitTank(GuiGraphics graphics, int x, int y) {
        graphics.blit(FLUID_TANK, x, y, 0, 0, TANK_W, TANK_H, TANK_W, TANK_H);
    }

    public static void blitEnergy(GuiGraphics graphics, int x, int y, int energy, int capacity) {
        int texW = ENERGY_W * 2;
        graphics.blit(RED_FLUX_BAR, x, y, 0, 0, ENERGY_W, ENERGY_H, texW, ENERGY_H);
        if (energy <= 0 || capacity <= 0) {
            return;
        }
        int fillH = Math.min(ENERGY_H, Math.max(1, ENERGY_H * energy / capacity));
        int emptyH = ENERGY_H - fillH;
        graphics.blit(RED_FLUX_BAR, x, y + emptyH, ENERGY_W, emptyH, ENERGY_W, fillH, texW, ENERGY_H);
    }
}
