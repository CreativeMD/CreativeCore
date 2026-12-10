package team.creative.creativecore.common.gui.control.inventory;

import org.apache.commons.lang3.function.TriFunction;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiPlayerInventoryGrid extends GuiInventoryGrid {
    
    public GuiPlayerInventoryGrid(IGuiParent parent) {
        super(parent, "player", parent.getPlayer().getInventory(), 9, 4, Slot.Section.INVENTORY);
        setExpandableX();
    }
    
    @Override
    protected void createInventoryGrid(TriFunction<Container, Integer, Slot.Section, Slot> slotFactory) {
        for (int i = 9; i < fixedSize; i++)
            addSlot(new GuiSlot(this, slotFactory.apply(container, i, section)));
        for (int i = 0; i < 9; i++)
            addSlot(new GuiSlot(this, slotFactory.apply(container, i, section)));
    }
    
    @Override
    public ItemStack moveInside(ItemStack toAdd, int slot) {
        if (slot < 10)
            insertClever(toAdd, 10, 36);
        else
            insertClever(toAdd, 0, 10);
        return toAdd;
    }
}
