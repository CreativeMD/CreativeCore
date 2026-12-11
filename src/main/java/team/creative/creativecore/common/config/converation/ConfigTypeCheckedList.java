package team.creative.creativecore.common.config.converation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.HolderLookup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.gui.IGuiConfigParent;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.premade.CheckedList;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.control.collection.GuiListBoxBase;
import team.creative.creativecore.common.gui.control.simple.GuiCheckBox;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class ConfigTypeCheckedList extends ConfigTypeConveration<CheckedList> {
    
    @Override
    public CheckedList readElement(HolderLookup.Provider provider, CheckedList defaultValue, boolean loadDefault, boolean ignoreRestart, JsonElement element, Side side,
            ConfigKey key) {
        if (element.isJsonArray()) {
            JsonArray array = (JsonArray) element;
            List<String> checked = new ArrayList<>();
            for (int i = 0; i < array.size(); i++)
                checked.add(array.get(i).getAsString());
            return defaultValue.copyWith(checked);
        }
        return defaultValue.copy();
    }
    
    @Override
    public JsonElement writeElement(HolderLookup.Provider provider, CheckedList value, boolean saveDefault, boolean ignoreRestart, Side side, ConfigKey key) {
        JsonArray array = new JsonArray();
        for (String element : value)
            array.add(element);
        return array;
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void createControls(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
        parent.flow = GuiFlow.STACK_Y;
        GuiListBoxBase<GuiCheckBox> listBox = (GuiListBoxBase<GuiCheckBox>) new GuiListBoxBase<>("data", false, new ArrayList<>()).setDim(50, 130).setExpandable();
        parent.add(listBox);
        listBox.spacing = -1;
        
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void loadValue(CheckedList value, CheckedList defaultValue, GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
        GuiListBoxBase<GuiCheckBox> box = parent.get("data");
        if (!box.isEmpty())
            box.clearItems();
        
        List<GuiCheckBox> controls = new ArrayList<>();
        for (String id : value.all())
            controls.add(new GuiCheckBox(id, value.isChecked(id)).setTitle(value.translate(id)));
        box.addAllItems(controls);
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    protected CheckedList saveValue(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
        GuiListBoxBase<GuiCheckBox> box = parent.get("data");
        List<String> checked = new ArrayList<>();
        for (int i = 0; i < box.size(); i++) {
            var entry = box.get(i);
            if (entry.value)
                checked.add(entry.name);
        }
        return ((CheckedList) key.get()).copyWith(checked);
    }
    
    @Override
    public CheckedList set(ConfigKey key, CheckedList value) {
        return value;
    }
    
    public List createList(ConfigKey key, int expectedSize) {
        var result = ConfigTypeConveration.createCollection(key);
        if (result instanceof List l)
            return l;
        return new ArrayList<>(expectedSize);
    }
    
    @Override
    public boolean areEqual(CheckedList one, CheckedList two, ConfigKey key, Side side) {
        if (one.checkedCount() != two.checkedCount())
            return false;
        
        for (int i = 0; i < one.checkedCount(); i++)
            if (!Objects.equals(one.getChecked(i), two.getChecked(i)))
                return false;
            
        return true;
    }
    
}
