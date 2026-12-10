package team.creative.creativecore.client.gui;

import java.util.List;

import javax.annotation.Nullable;

import org.joml.Matrix3x2fStack;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.event.GuiEvent;
import team.creative.creativecore.common.gui.event.GuiTooltipEvent;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.flow.GuiSizeRule.GuiFixedDimension;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.ControlFormattingFlexible;
import team.creative.creativecore.common.gui.style.ControlFormattingFlexible.ControlFormattingFlexibleImpl;
import team.creative.creativecore.common.gui.style.GuiStyle;
import team.creative.creativecore.common.gui.style.display.StyleDisplay;
import team.creative.creativecore.common.util.math.geo.Rect;
import team.creative.creativecore.common.util.text.TextBuilder;

public abstract class GuiClientControl<T extends GuiControl> implements GuiControlDistHandler {
    
    public static Rect getScreenRect() {
        Minecraft mc = Minecraft.getInstance();
        return new Rect(0, 0, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }
    
    public static void scissor(GuiGraphicsExtractor graphics, @Nullable Rect rect) {
        if (rect == null) {
            ((CreativeGuiGraphics) graphics).setOverrideScissor(null);
            return;
        }
        
        ((CreativeGuiGraphics) graphics).setOverrideScissor(new ScreenRectangle((int) Math.floor(rect.minX), (int) Math.floor(rect.minY), (int) Math.ceil(rect
                .getWidth()), (int) Math.ceil(rect.getHeight()) + 1));
    }
    
    public final GuiControlRect rect = new GuiControlRect(this);
    public final T control;
    public boolean enabled = true;
    
    public boolean visible = true;
    
    public GuiSizeRule preferred;
    public boolean expandableX = false;
    public boolean expandableY = false;
    
    private List<Component> customTooltip;
    private ControlFormatting customFormatting;
    
    public GuiClientControl(T control) {
        this.control = control;
    }
    
    // BASICS
    
    @Nullable
    public GuiClientControl getParent() {
        if (control.getParent() instanceof GuiControl c)
            return (GuiClientControl) c.dist();
        return null;
    }
    
    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
    }
    
    @Override
    public void setFixed() {
        this.expandableX = false;
        this.expandableY = false;
    }
    
    @Override
    public void setFixedX() {
        this.expandableX = false;
    }
    
    @Override
    public void setFixedY() {
        this.expandableY = false;
    }
    
    @Override
    public void setExpandable() {
        this.expandableX = true;
        this.expandableY = true;
    }
    
    @Override
    public void setExpandableX() {
        this.expandableX = true;
    }
    
    @Override
    public void setExpandableY() {
        this.expandableY = true;
    }
    
    @Override
    public void setDim(int width, int height) {
        this.preferred = new GuiFixedDimension(width, height);
    }
    
    @Override
    public void setDim(GuiSizeRule dim) {
        this.preferred = dim;
    }
    
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public void removeFormatting() {
        customFormatting = null;
    }
    
    @Override
    public void setFormatting(ControlFormatting formatting) {
        customFormatting = formatting;
    }
    
    @Override
    public ControlFormattingFlexible setCustomFormatting() {
        return (ControlFormattingFlexible) (customFormatting = new ControlFormattingFlexibleImpl(getControlFormatting()));
    }
    
    @Override
    public boolean isExpandableX() {
        return expandableX;
    }
    
    @Override
    public boolean isExpandableY() {
        return expandableY;
    }
    
    public GuiStyle getStyle() {
        if (control.getParent() instanceof GuiControl control)
            return ((GuiClientControl) control.dist()).getStyle();
        throw new RuntimeException("Invalid layer control");
    }
    
    public void raiseEvent(GuiEvent event) {
        control.raiseEvent(event);
    }
    
    // SIZE
    
    public Rect createChildRect(Rect contentRect, double scale, double xOffset, double yOffset) {
        return contentRect.child(rect, scale, xOffset, yOffset);
    }
    
    protected abstract void flowX(int width, int preferred);
    
    protected abstract void flowY(int width, int height, int preferred);
    
    protected int minWidth(int availableWidth) {
        return -1;
    }
    
    protected abstract int preferredWidth(int availableWidth);
    
    protected int maxWidth(int availableWidth) {
        return -1;
    }
    
    protected int minHeight(int width, int availableHeight) {
        return -1;
    }
    
    protected abstract int preferredHeight(int width, int availableHeight);
    
    protected int maxHeight(int width, int availableHeight) {
        return -1;
    }
    
    // INTERACTION
    
    public boolean testForDoubleClick(double x, double y, MouseButtonInfo info) {
        return false;
    }
    
    public boolean isInteractable() {
        return enabled && visible;
    }
    
    public void mouseMoved(double x, double y) {}
    
    public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
        return false;
    }
    
    public boolean mouseDoubleClicked(double x, double y, MouseButtonInfo info) {
        return mouseClicked(x, y, info);
    }
    
    public void mouseReleased(double x, double y, MouseButtonInfo info) {}
    
    public void mouseDragged(double x, double y, MouseButtonInfo info, double dragX, double dragY, double time) {}
    
    public boolean mouseScrolled(double x, double y, double delta) {
        return false;
    }
    
    public boolean keyPressed(KeyEvent key) {
        return false;
    }
    
    public boolean keyReleased(KeyEvent key) {
        return false;
    }
    
    public boolean charTyped(CharacterEvent event) {
        return false;
    }
    
    public void looseFocus() {}
    
    // APPERANCE
    
    protected abstract ControlFormatting defaultFormatting();
    
    public ControlFormatting getControlFormatting() {
        if (customFormatting != null)
            return customFormatting;
        return defaultFormatting();
    }
    
    public int getContentOffset() {
        return getStyle().getContentOffset(getControlFormatting());
    }
    
    // RENDERING
    
    public StyleDisplay getBorder(GuiStyle style, StyleDisplay display) {
        return display;
    }
    
    public StyleDisplay getBackground(GuiStyle style, StyleDisplay display) {
        return display;
    }
    
    public void render(GuiGraphicsExtractor graphics, Rect controlRect, Rect realRect, double scale, int mouseX, int mouseY) {
        RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTexture(), 1.0);
        
        Rect rectCopy = null;
        if (!enabled)
            rectCopy = controlRect.copy();
        
        int width = rect.getWidth();
        int height = rect.getHeight();
        
        GuiStyle style = getStyle();
        ControlFormatting formatting = getControlFormatting();
        
        getBorder(style, style.get(formatting.border())).render(graphics, 0, 0, width, height);
        
        int borderSize = style.getBorder(formatting.border());
        
        width -= borderSize * 2;
        height -= borderSize * 2;
        
        getBackground(style, style.get(formatting.face(), enabled && realRect.inside(mouseX, mouseY))).render(graphics, borderSize, borderSize, width, height);
        
        controlRect.shrink(borderSize * scale);
        
        //graphics.flush();
        
        renderContent(graphics, formatting, borderSize, controlRect, realRect, scale, mouseX, mouseY);
        
        if (!enabled && formatting.hasDisabledEffect()) {
            scissor(graphics, realRect);
            //RenderSystem.disableDepthTest();
            // TODO 1.21.5 YET TO BE TESTED
            //RenderSystem.enableBlend();
            style.disabled.render(graphics, null, rectCopy);
            //RenderSystem.enableDepthTest();
        }
        
        //graphics.flush();
    }
    
    protected void renderContent(GuiGraphicsExtractor graphics, ControlFormatting formatting, int borderWidth, Rect controlRect, Rect realRect, double scale, int mouseX,
            int mouseY) {
        Matrix3x2fStack pose = graphics.pose();
        controlRect.shrink(formatting.padding() * scale);
        if (!enabled)
            pose.pushMatrix();
        pose.translate(borderWidth + formatting.padding(), borderWidth + formatting.padding());
        var r = controlRect.intersection(realRect);
        if (r != null)
            renderContent(graphics, controlRect, r, scale, mouseX, mouseY);
        if (!enabled)
            pose.popMatrix();
    }
    
    protected void renderContent(GuiGraphicsExtractor graphics, Rect controlRect, Rect realRect, double scale, int mouseX, int mouseY) {
        renderContent(graphics, mouseX, mouseY);
    }
    
    protected abstract void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
    
    // TOOLTIP
    
    public List<Component> getTooltip() {
        return customTooltip;
    }
    
    public int linesBeforeSpacing() {
        return 0;
    }
    
    public GuiTooltipEvent getTooltipEvent(double x, double y) {
        List<Component> toolTip = getTooltip();
        
        if (customTooltip != null) {
            if (toolTip == null)
                toolTip = customTooltip;
            else if (toolTip != customTooltip)
                toolTip.addAll(customTooltip);
        }
        
        if (toolTip == null) {
            String langTooltip = GuiControl.translateOrDefault(control.getNestedName() + ".tooltip", null);
            if (langTooltip != null)
                toolTip = new TextBuilder(langTooltip).build();
        }
        
        if (toolTip != null)
            return new GuiTooltipEvent(control, toolTip, linesBeforeSpacing());
        return null;
    }
    
    @Override
    public void setTooltip(List<Component> tooltip) {
        if (tooltip != null && tooltip.isEmpty())
            this.customTooltip = null;
        else
            this.customTooltip = tooltip;
    }
    
    @Override
    public void setTooltip(String translate) {
        setTooltip(new TextBuilder().translate(translate).build());
    }
    
    // SOUND
    
    public void playSound(SoundInstance sound) {
        Minecraft.getInstance().getSoundManager().play(sound);
    }
    
    @Override
    public void playSound(Holder<SoundEvent> sound) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound));
    }
    
    @Override
    public void playSound(SoundEvent sound) {
        playSound(sound, 1, 1);
    }
    
    @Override
    public void playSound(Holder<SoundEvent> event, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, volume));
    }
    
    @Override
    public void playSound(SoundEvent event, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(event.location(), SoundSource.UI, volume, pitch, SoundInstance
                .createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true));
    }
}
