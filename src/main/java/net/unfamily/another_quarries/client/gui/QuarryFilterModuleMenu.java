package net.unfamily.another_quarries.client.gui;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.unfamily.another_quarries.integration.anotherdynamics.AnotherDynamicsIntegration;
import net.unfamily.another_quarries.integration.anotherdynamics.QuarryFilterCopierCompat;
import net.unfamily.another_quarries.item.QuarryFilterModuleData;
import net.unfamily.another_quarries.registry.ModMenuTypes;

import java.util.ArrayList;
import java.util.List;

public class QuarryFilterModuleMenu extends AbstractContainerMenu {
    public static final int PLAYER_SLOT_COUNT = 36;

    private final InteractionHand editHand;
    /** True when editing the pump module drain list instead of the filter module destroy list. */
    private final boolean pumpVariant;
    private final List<String> clientDestroyFilters = new ArrayList<>();
    private final ItemStackHandler copierHandler = new ItemStackHandler(1);
    private List<String> serverDraftLines;
    private boolean blockInventorySlots;
    private int copySettingsSlotIndex = -1;
    private int playerSlotStart = -1;
    private boolean clientDestroyFiltersDirty;

    public static QuarryFilterModuleMenu create(int containerId, Inventory playerInventory, @Nullable FriendlyByteBuf extra) {
        InteractionHand hand = extra != null ? InteractionHand.STREAM_CODEC.decode(extra) : lookedAtHand(playerInventory.player);
        return new QuarryFilterModuleMenu(containerId, playerInventory, hand);
    }

    private static InteractionHand lookedAtHand(Player player) {
        if (isValidHandStack(player, InteractionHand.MAIN_HAND)) {
            return InteractionHand.MAIN_HAND;
        }
        if (isValidHandStack(player, InteractionHand.OFF_HAND)) {
            return InteractionHand.OFF_HAND;
        }
        throw new IllegalStateException("Missing filter module hand for menu");
    }

    public QuarryFilterModuleMenu(int containerId, Inventory playerInventory, InteractionHand editHand) {
        super(ModMenuTypes.QUARRY_FILTER_MODULE_MENU.get(), containerId);
        this.editHand = editHand;
        this.pumpVariant = QuarryFilterModuleData.isPumpModule(playerInventory.player.getItemInHand(editHand));
        addCopierSlotIfNeeded();
        playerSlotStart = slots.size();
        addPlayerInventory(playerInventory);
        if (!playerInventory.player.level().isClientSide()) {
            serverDraftLines = new ArrayList<>(
                    QuarryFilterModuleData.getEditableDestroyList(playerInventory.player.getItemInHand(editHand)));
        }
    }

    public InteractionHand getEditHand() {
        return editHand;
    }

    public boolean isPumpVariant() {
        return pumpVariant;
    }

    public static boolean isValidHandStack(Player player, InteractionHand hand) {
        return QuarryFilterModuleData.isListModule(player.getItemInHand(hand));
    }

    public int copySettingsSlotIndex() {
        return copySettingsSlotIndex;
    }

    /** Settings Copier currently in the GUI copy slot (empty if none placed). */
    public ItemStack copierSlotStack() {
        if (copySettingsSlotIndex < 0 || copySettingsSlotIndex >= slots.size()) {
            return ItemStack.EMPTY;
        }
        return getSlot(copySettingsSlotIndex).getItem();
    }

    public void markCopierSlotChanged() {
        if (copySettingsSlotIndex >= 0 && copySettingsSlotIndex < slots.size()) {
            getSlot(copySettingsSlotIndex).setChanged();
        }
    }

    public int playerSlotStart() {
        return playerSlotStart;
    }

    public boolean isInventoryInteractionBlocked() {
        return blockInventorySlots;
    }

    public void setInventoryInteractionBlocked(boolean blocked) {
        blockInventorySlots = blocked;
    }

    private boolean isSlotInteractive() {
        return !blockInventorySlots;
    }

    public void setServerDraftLine(int index, String text) {
        ensureServerDraft();
        while (serverDraftLines.size() <= index) {
            serverDraftLines.add("");
        }
        serverDraftLines.set(index, QuarryFilterModuleData.draftLine(pumpVariant, text));
    }

    public void replaceServerDraft(List<String> lines) {
        serverDraftLines = new ArrayList<>(QuarryFilterModuleData.padForEditing(lines));
    }

    public List<String> getServerDraftForSync() {
        ensureServerDraft();
        return QuarryFilterModuleData.padForEditing(serverDraftLines);
    }

    public List<String> getCompactServerDraft() {
        ensureServerDraft();
        return QuarryFilterModuleData.compactList(pumpVariant, serverDraftLines);
    }

    private void ensureServerDraft() {
        if (serverDraftLines == null) {
            serverDraftLines = new ArrayList<>();
        }
    }

    private void addCopierSlotIfNeeded() {
        if (!AnotherDynamicsIntegration.isLoaded() || copySettingsSlotIndex >= 0) {
            return;
        }
        copySettingsSlotIndex = slots.size();
        addSlot(new SlotItemHandler(copierHandler, 0,
                QuarryFilterGuiLayout.SLOT_COPY_X, QuarryFilterGuiLayout.SLOT_COPY_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isSlotInteractive() && QuarryFilterCopierCompat.isSettingsCopierItem(stack);
            }

            @Override
            public boolean isActive() {
                return isSlotInteractive();
            }

            @Override
            public boolean mayPickup(Player player) {
                return isSlotInteractive() && super.mayPickup(player);
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        int startX = QuarryFilterGuiLayout.PLAYER_SLOTS_X;
        int startY = QuarryFilterGuiLayout.PLAYER_SLOTS_Y;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = col + row * 9 + 9;
                addSlot(new Slot(playerInventory, index, startX + col * 18, startY + row * 18) {
                    @Override
                    public boolean isActive() {
                        return isSlotInteractive();
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return isSlotInteractive() && super.mayPickup(player);
                    }
                });
            }
        }
        int hotbarY = startY + 3 * 18 + QuarryFilterGuiLayout.HOTBAR_GAP;
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, startX + col * 18, hotbarY) {
                @Override
                public boolean isActive() {
                    return isSlotInteractive();
                }

                @Override
                public boolean mayPickup(Player player) {
                    return isSlotInteractive() && super.mayPickup(player);
                }
            });
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return isValidHandStack(player, editHand)
                && QuarryFilterModuleData.isPumpModule(player.getItemInHand(editHand)) == pumpVariant;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide()) {
            return;
        }
        ItemStack leftover = copierHandler.getStackInSlot(0);
        if (!leftover.isEmpty()) {
            player.getInventory().placeItemBackInInventory(leftover);
            copierHandler.setStackInSlot(0, ItemStack.EMPTY);
        }
        if (serverDraftLines != null && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            QuarryFilterModuleData.replaceAllInHand(serverPlayer, editHand, serverDraftLines);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (blockInventorySlots) {
            return ItemStack.EMPTY;
        }
        if (playerSlotStart < 0) {
            return ItemStack.EMPTY;
        }
        int playerEnd = playerSlotStart + PLAYER_SLOT_COUNT;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (copySettingsSlotIndex >= 0 && index == copySettingsSlotIndex) {
            if (moveItemStackTo(stack, playerSlotStart, playerEnd, false)) {
                return original;
            }
            return ItemStack.EMPTY;
        }

        if (index >= playerSlotStart && index < playerEnd) {
            if (copySettingsSlotIndex >= 0
                    && QuarryFilterCopierCompat.isSettingsCopierItem(stack)
                    && moveItemStackTo(stack, copySettingsSlotIndex, copySettingsSlotIndex + 1, false)) {
                return original;
            }
        }

        return ItemStack.EMPTY;
    }

    public void applyClientDestroyFilters(List<String> lines) {
        clientDestroyFilters.clear();
        if (lines != null) {
            clientDestroyFilters.addAll(lines);
        }
        clientDestroyFiltersDirty = true;
    }

    public boolean consumeClientDestroyFiltersDirty() {
        if (clientDestroyFiltersDirty) {
            clientDestroyFiltersDirty = false;
            return true;
        }
        return false;
    }

    public List<String> getClientDestroyFilters() {
        return clientDestroyFilters;
    }

    public void setClientDestroyFilterLine(int index, String text) {
        while (clientDestroyFilters.size() <= index) {
            clientDestroyFilters.add("");
        }
        clientDestroyFilters.set(index, text != null ? text : "");
    }
}
