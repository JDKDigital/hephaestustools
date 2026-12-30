package com.titammods.hephaestus_tools;

import com.titammods.hephaestus_tools.compat.neovitae.NeoVitaeCompat;
import com.titammods.hephaestus_tools.config.HephaestusConfig;
import com.titammods.hephaestus_tools.datagen.ModDataGenerators;
import com.titammods.hephaestus_tools.effect.EffectRegistries;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.tier.TierManager;
import com.titammods.hephaestus_tools.materials.trait.ToolTraitManager;
import com.titammods.hephaestus_tools.materials.trait.TraitManager;
import com.titammods.hephaestus_tools.registry.ModBlocks;
import com.titammods.hephaestus_tools.registry.ModComponents;
import com.titammods.hephaestus_tools.registry.ModCreativeTabs;
import com.titammods.hephaestus_tools.registry.ModDataMaps;
import com.titammods.hephaestus_tools.registry.ModItems;
import com.titammods.hephaestus_tools.registry.ModMenus;
import com.titammods.hephaestus_tools.registry.ModSounds;
import com.titammods.setup.ModRecipes;
import com.titammods.titamlib.recipe.RecipeSync;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;

@Mod(HephaestusTools.MOD_ID)
public class HephaestusTools {

    public static final String MOD_ID = "hephaestus_tools";
    public static final String FORGE_MOD_ID = "hephaestus";

    public HephaestusTools(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, HephaestusConfig.SPEC, HephaestusConfig.FILE_NAME);
        ModComponents.REGISTRAR.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlocks.BLOCK_ENTITIES.register(modBus);
        NeoVitaeCompat.init();
        ModItems.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        EffectRegistries.register(modBus);
        modBus.addListener(ModDataMaps::register);

        MaterialManager.register(modBus);
        TierManager.register(modBus);
        TraitManager.register(modBus);
        ToolTraitManager.register(modBus);
        UpgradeManager.register(modBus);

        ModDataGenerators.register(modBus);

        if (ModList.get().isLoaded(FORGE_MOD_ID)) {
            RecipeSync.register(() -> ModRecipes.CASTING_TABLE_TYPE.get());
        }
    }
}