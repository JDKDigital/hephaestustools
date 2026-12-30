package com.titammods.hephaestus_tools.datagen;

import com.titammods.hephaestus_tools.materials.tier.BuiltInTiers;
import com.titammods.hephaestus_tools.materials.tier.TierDefinition;
import com.titammods.hephaestus_tools.materials.trait.BuiltInTraits;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.compat.neovitae.NeoVitaeCompat;
import com.titammods.hephaestus_tools.compat.neovitae.StaffModifiers;
import com.titammods.hephaestus_tools.table.upgrade.BuiltInUpgrades;
import com.titammods.titamlib.datagen.CodecProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;

public class ModDataGenerators {

    private ModDataGenerators() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModDataGenerators::onClientData);
        modEventBus.addListener(ModDataGenerators::onServerData);
    }

    private static void onClientData(GatherDataEvent.Client event) {
        event.createProvider(ModItemModelProvider::new);
    }

    private static void onServerData(GatherDataEvent.Server event) {
        event.createProvider(ModBlockDataProvider::new);
        event.createProvider(ModRecipeProvider::new);
        event.createProvider(PartCastingMeltingProvider::new);
        event.createProvider(output -> new CodecProvider<>(output, "Hephaestus Tools - Traits",
                "hephaestus_tools/traits", TraitDefinition.CODEC, BuiltInTraits::definitions));
        event.createProvider(output -> new CodecProvider<>(output, "Hephaestus Tools - Tiers",
                "hephaestus_tools/tiers", TierDefinition.CODEC, BuiltInTiers::definitions));
        event.createProvider(output -> new UpgradeProvider(output, HephaestusTools.MOD_ID, "Hephaestus Tools - Upgrades",
                BuiltInUpgrades::definitions, List.of()));
        if (NeoVitaeCompat.LOADED) {
            event.createProvider(output -> new UpgradeProvider(output, HephaestusTools.MOD_ID, "Hephaestus Tools - Staff Upgrades",
                    StaffModifiers::definitions, List.of(NeoVitaeCompat.MOD_ID)));
        }
    }
}
