package team.creative.creativecore.common.util.argument;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.arguments.SerializableArgument;

public class StringArrayArgumentType implements SerializableArgument.ContextFree<String[]> {
    
    public static final SerializableArgument.Type<StringArrayArgumentType> TYPE = SerializableArgument.singletonType(new StringArrayArgumentType());
    public static final List<String> EXAMPLES = Arrays.asList("name1", "name1,name2", "name1,name2,name3");
    
    public static String[] getStringArray(final CommandContext<?> context, final String name) {
        return context.getArgument(name, String[].class);
    }
    
    public static StringArrayArgumentType stringArray() {
        return new StringArrayArgumentType();
    }
    
    @Override
    public String[] parse(StringReader reader) throws CommandSyntaxException {
        return reader.readString().split(",");
    }
    
    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
    
    @Override
    public Type<? extends ContextFree<String[]>> type() {
        return TYPE;
    }
    
}
