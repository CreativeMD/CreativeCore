package team.creative.creativecore.common.config.premade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;

public class CheckedList implements Iterable<String> {
    
    private final List<String> checked;
    private final Supplier<Iterable<String>> all;
    private final Function<String, Component> translate;
    
    public CheckedList(Supplier<Iterable<String>> all, Function<String, Component> translate, String... checked) {
        this(all, translate, Arrays.asList(checked));
    }
    
    public CheckedList(Supplier<Iterable<String>> all, Function<String, Component> translate, List<String> checked) {
        this.checked = checked;
        this.all = all;
        this.translate = translate;
    }
    
    public CheckedList copy() {
        return new CheckedList(all, translate, new ArrayList<>(checked));
    }
    
    public CheckedList copyWith(List<String> checked) {
        return new CheckedList(all, translate, checked);
    }
    
    public String previous(String current) {
        int index = checked.indexOf(current);
        if (index < 0)
            return checked.isEmpty() ? null : checked.getLast();
        if (index == 0)
            index = checked.size();
        index--;
        return checked.get(index);
    }
    
    public String next(String current) {
        int index = checked.indexOf(current);
        if (index < 0)
            return checked.isEmpty() ? null : checked.getFirst();
        index++;
        if (index == checked.size())
            index = 0;
        return checked.get(index);
    }
    
    public boolean isEmpty() {
        return checked.isEmpty();
    }
    
    public String getChecked(int index) {
        return checked.get(index);
    }
    
    public int checkedCount() {
        return checked.size();
    }
    
    @Override
    public Iterator<String> iterator() {
        return checked.iterator();
    }
    
    public Iterable<String> all() {
        return all.get();
    }
    
    public boolean isChecked(String id) {
        return checked.contains(id);
    }
    
    public Component translate(String id) {
        return translate.apply(id);
    }
}
