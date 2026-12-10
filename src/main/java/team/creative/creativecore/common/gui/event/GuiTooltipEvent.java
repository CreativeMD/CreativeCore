package team.creative.creativecore.common.gui.event;

import java.util.List;

import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.GuiControl;

public class GuiTooltipEvent extends GuiControlEvent {
    
    public final List<Component> tooltip;
    public final int linesBeforeSpacing;
    
    public GuiTooltipEvent(GuiControl control, List<Component> tooltip, int linesBeforeSpacing) {
        super(control);
        this.tooltip = tooltip;
        this.linesBeforeSpacing = linesBeforeSpacing;
    }
    
    @Override
    public boolean cancelable() {
        return true;
    }
    
}
