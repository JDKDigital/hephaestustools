package com.titammods.hephaestus_tools.table.upgrade;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.table.ToolUpgrades;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

public class UpgradeManager {

    public static final String FOLDER = "hephaestus_tools/upgrades";

    private static final Logger LOGGER = LoggerFactory.getLogger(UpgradeManager.class);
    private static final UpgradeManager INSTANCE = new UpgradeManager();

    private final SyncedJsonManager<Identifier, UpgradeDefinition> data = SyncedJsonManager
            .byFileId(Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "upgrades"), FOLDER,
                    UpgradeDefinition.CODEC, ByteBufCodecs.fromCodecWithRegistries(UpgradeDefinition.CODEC))
            .build();

    private UpgradeManager() {}

    public static UpgradeManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> INSTANCE.report());
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) INSTANCE.report();
        });
    }

    public Optional<UpgradeDefinition> get(Identifier id) {
        return data.find(id);
    }

    public Map<Identifier, UpgradeDefinition> all() {
        return data.all();
    }

    private void report() {
        data.all().forEach((id, definition) -> {
            if (ToolUpgrades.find(id).isEmpty()) LOGGER.warn("Upgrade {} does not exist, its file is ignored", id);
            for (int level = 1; definition.enabled() && level <= definition.maxLevel(); level++)
                for (UpgradeCost cost : definition.costs(level))
                    if (cost.options().isEmpty())
                        LOGGER.warn("Upgrade {} level {} cannot be paid: tag #{} is empty", id, level, cost.tag().orElseThrow().location());
        });
    }
}
