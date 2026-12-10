package team.creative.creativecore;

import java.util.function.Supplier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import team.creative.creativecore.CommonRegistry.BoundRegistry;
import team.creative.creativecore.CommonRegistry.DeferredHolder;
import team.creative.creativecore.common.config.event.ConfigEventHandler;
import team.creative.creativecore.common.config.gui.ClientSyncGuiLayer;
import team.creative.creativecore.common.config.gui.ConfigGuiLayer;
import team.creative.creativecore.common.config.holder.CreativeConfigRegistry;
import team.creative.creativecore.common.config.sync.ConfigurationChangePacket;
import team.creative.creativecore.common.config.sync.ConfigurationClientPacket;
import team.creative.creativecore.common.config.sync.ConfigurationPacket;
import team.creative.creativecore.common.gui.creator.GuiCreator;
import team.creative.creativecore.common.gui.creator.GuiCreator.GuiCreatorBasic;
import team.creative.creativecore.common.gui.integration.ContainerIntegration;
import team.creative.creativecore.common.gui.packet.ControlSyncPacket;
import team.creative.creativecore.common.gui.packet.ImmediateItemStackPacket;
import team.creative.creativecore.common.gui.packet.LayerClosePacket;
import team.creative.creativecore.common.gui.packet.OpenGuiPacket;
import team.creative.creativecore.common.gui.packet.SyncPacket;
import team.creative.creativecore.common.loader.FabricLoaderUtils;
import team.creative.creativecore.common.loader.ILoaderUtils;
import team.creative.creativecore.common.network.CreativeNetwork;
import team.creative.creativecore.common.test.CreativeTestArgument;
import team.creative.creativecore.common.util.argument.StringArrayArgumentType;

public class CreativeCore implements ModInitializer {
    
    private static final ICreativeLoader LOADER = new CreativeFabricLoader();
    private static final ILoaderUtils UTILS = new FabricLoaderUtils();
    public static final String MODID = "creativecore";
    public static final Logger LOGGER = LogManager.getLogger(CreativeCore.MODID);
    public static final CreativeNetwork NETWORK = new CreativeNetwork(1, LOGGER, Identifier.tryBuild(CreativeCore.MODID, "main"));
    public static final CreativeCoreConfig CONFIG = new CreativeCoreConfig();
    
    public static final GuiCreatorBasic CONFIG_OPEN = GuiCreator.register("config", new GuiCreatorBasic((nbt, player) -> new ConfigGuiLayer(player.level()
            .isClientSide(), CreativeConfigRegistry.ROOT, Side.SERVER)));
    public static final GuiCreatorBasic CONFIG_CLIENT_OPEN = GuiCreator.register("clientconfig", new GuiCreatorBasic((nbt, player) -> new ConfigGuiLayer(player.level()
            .isClientSide(), CreativeConfigRegistry.ROOT, Side.CLIENT)));
    public static final GuiCreatorBasic CONFIG_CLIENT_SYNC_OPEN = GuiCreator.register("clientsyncconfig", new GuiCreatorBasic((nbt, player) -> new ClientSyncGuiLayer(player.level()
            .isClientSide(), CreativeConfigRegistry.ROOT)));
    public static ConfigEventHandler CONFIG_HANDLER;
    
    public static final CommonRegistry COMMON_REGISTRY = new CommonRegistry();
    public static final CommonRegistry.NamespacedRegistry REGISTRY = COMMON_REGISTRY.bindToNamespace(MODID);
    
    public static final BoundRegistry<SerializableArgument.Type<?>> COMMAND_ARGUMENT_TYPES = REGISTRY.bindToRegistry(BuiltInRegistries.COMMAND_ARGUMENT_TYPE);
    public static final Supplier<SerializableArgument.Type<StringArrayArgumentType>> STRING_ARRAY_ARGUMENT_TYPE = COMMAND_ARGUMENT_TYPES.register("string_array",
        () -> StringArrayArgumentType.TYPE);
    public static final Supplier<SerializableArgument.Type<CreativeTestArgument>> TEST_ARGUMENT_TYPE = COMMAND_ARGUMENT_TYPES.register("test", () -> CreativeTestArgument.TYPE);
    
    public static final BoundRegistry<MenuType<?>> MENU_TYPES = REGISTRY.bindToRegistry(BuiltInRegistries.MENU);
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerIntegration>> GUI_CONTAINER = MENU_TYPES.register("container",
        () -> new MenuType<ContainerIntegration>((windowId, playerInv) -> new ContainerIntegration(CreativeCore.GUI_CONTAINER
                .value(), windowId, playerInv.player), FeatureFlags.VANILLA_SET));
    
    public CreativeCore() {
        CommandRegistrationCallback.EVENT.register(this::register);
        
        CONFIG_HANDLER = new ConfigEventHandler(FabricLoader.getInstance().getConfigDir().toFile(), LOGGER);
        LOADER.register(COMMON_REGISTRY);
    }
    
    private void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal("cmdconfig").executes((CommandContext<CommandSourceStack> x) -> {
            CONFIG_OPEN.open(new CompoundTag(), x.getSource().getPlayerOrException());
            return 0;
        }));
    }
    
    @Override
    public void onInitialize() {
        NETWORK.registerType(ConfigurationChangePacket.class, ConfigurationChangePacket::new);
        NETWORK.registerType(ConfigurationClientPacket.class, ConfigurationClientPacket::new);
        NETWORK.registerType(ConfigurationPacket.class, ConfigurationPacket::new);
        NETWORK.registerType(LayerClosePacket.class, LayerClosePacket::new);
        NETWORK.registerType(OpenGuiPacket.class, OpenGuiPacket::new);
        NETWORK.registerType(ControlSyncPacket.class, ControlSyncPacket::new);
        NETWORK.registerType(SyncPacket.class, SyncPacket::new);
        NETWORK.registerType(ImmediateItemStackPacket.class, ImmediateItemStackPacket::new);
        
        CreativeConfigRegistry.ROOT.registerValue(MODID, CONFIG);
        
        LOADER.loadCommon();
    }
    
    public static ICreativeLoader loader() {
        return LOADER;
    }
    
    public static ILoaderUtils utils() {
        return UTILS;
    }
}
