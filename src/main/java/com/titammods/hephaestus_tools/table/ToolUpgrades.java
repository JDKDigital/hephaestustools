package com.titammods.hephaestus_tools.table;

import com.titammods.hephaestus_tools.api.HephaestusToolsApi;
import com.titammods.hephaestus_tools.api.ToolsExtension;
import com.titammods.hephaestus_tools.api.item.IModifiable;
import com.titammods.hephaestus_tools.compat.neovitae.NeoVitaeCompat;
import com.titammods.hephaestus_tools.compat.neovitae.StaffModifiers;
import com.titammods.hephaestus_tools.registry.ModItems;
import com.titammods.hephaestus_tools.table.upgrade.BuiltInUpgrades;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeCost;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeDefinition;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeManager;
import com.titammods.hephaestus_tools.tables.menu.WorkbenchMenu;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffects;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ToolUpgrades {

    private ToolUpgrades() {}

    public static final List<ToolUpgrade> REGISTRY = new ArrayList<>();
    public static final int MAX_MODIFIER_SLOTS = 5;
    public static final int[] SLOT_UNLOCK_LEVEL = {0, 0, 10, 20, 30};

    public static int unlockedSlots(ItemStack tool) {
        int lvl = ToolXp.getLevel(tool), n = 0;
        for (int need : SLOT_UNLOCK_LEVEL) if (lvl >= need) n++;
        return Math.min(MAX_MODIFIER_SLOTS, Math.max(n, usedSlots(tool)));
    }

    public static int unlockLevel(int slotIndex) {
        return SLOT_UNLOCK_LEVEL[Math.max(0, Math.min(slotIndex, SLOT_UNLOCK_LEVEL.length - 1))];
    }

    public static boolean slotLocked(ItemStack tool, ToolUpgrade up) {
        return currentLevel(tool, up) == 0 && usedSlots(tool) >= unlockedSlots(tool);
    }

    private static final Map<String, Set<String>> INCOMPATIBLE = new HashMap<>();

    private static final Map<Item, Set<ToolRole>> TOOL_ROLES = new HashMap<>();
    private static boolean built = false;

    public static boolean hasIncompatible(ItemStack tool, ToolUpgrade up) {
        ensure();
        for (ToolConstructionData.ModifierEntry e : ToolStack.getModifiers(tool))
            if (e.level() > 0 && !e.id().equals(up.id()) && conflicts(up, e.id())) return true;
        return false;
    }

    private static boolean conflicts(ToolUpgrade up, Identifier other) {
        if (up.definition().incompatible().contains(other)) return true;
        if (find(other).filter(o -> o.definition().incompatible().contains(up.id())).isPresent()) return true;
        if (UpgradeManager.getInstance().get(up.id()).isPresent()) return false;
        Set<String> banned = INCOMPATIBLE.get(up.id().getPath());
        return banned != null && banned.contains(other.getPath());
    }

    public static int usedSlots(ItemStack tool) {
        return (int) ToolStack.getModifiers(tool).stream().filter(e -> e.level() > 0)
                .map(ToolConstructionData.ModifierEntry::id).distinct().count();
    }

    private static Identifier icon(String p) {
        return Identifier.fromNamespaceAndPath("hephaestus_tools",
                "textures/gui/arsenal_table/recipe_icons/" + p);
    }

    private static void ensure() {
        if (built) return;
        built = true;

        Map<Identifier, UpgradeDefinition> defaults = BuiltInUpgrades.definitions();
        REGISTRY.add(new ToolUpgrade(ModifierEffects.REINFORCED, "upgrade.hephaestus_tools.reinforced", defaults.get(ModifierEffects.REINFORCED), icon("upgrades/reach.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.HASTE, "upgrade.hephaestus_tools.haste", defaults.get(ModifierEffects.HASTE), icon("upgrades/attack_speed.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.FORTUNE, "upgrade.hephaestus_tools.fortune", defaults.get(ModifierEffects.FORTUNE), icon("upgrades/critical.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.SHARPNESS, "upgrade.hephaestus_tools.sharpness", defaults.get(ModifierEffects.SHARPNESS), icon("upgrades/damage.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.LOOTING, "upgrade.hephaestus_tools.looting", defaults.get(ModifierEffects.LOOTING), icon("upgrades/critical.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.SILK_TOUCH, "modifier.hephaestus_tools.silk_touch", defaults.get(ModifierEffects.SILK_TOUCH), icon("upgrades/reach.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.FLAME, "modifier.hephaestus_tools.flame", defaults.get(ModifierEffects.FLAME), icon("upgrades/damage.png")));
        REGISTRY.add(new ToolUpgrade(ModifierEffects.SWEEPING, "modifier.hephaestus_tools.sweeping", defaults.get(ModifierEffects.SWEEPING), icon("upgrades/attack_speed.png")));

        role(ModItems.PICKAXE.get(), ToolRole.MINING);
        role(ModItems.EXCAVATOR.get(), ToolRole.MINING);
        role(ModItems.PAXEL.get(), ToolRole.MINING);
        role(ModItems.SLEDGE_HAMMER.get(), ToolRole.MINING);
        role(ModItems.VEIN_HAMMER.get(), ToolRole.MINING);
        role(ModItems.MATTOCK.get(), ToolRole.MINING, ToolRole.HARVEST);
        role(ModItems.HAND_AXE.get(), ToolRole.MINING, ToolRole.COMBAT);
        role(ModItems.BROAD_AXE.get(), ToolRole.MINING, ToolRole.COMBAT);
        role(ModItems.KAMA.get(), ToolRole.HARVEST, ToolRole.COMBAT);
        role(ModItems.SCYTHE.get(), ToolRole.HARVEST, ToolRole.COMBAT);
        role(ModItems.DAGGER.get(), ToolRole.COMBAT);
        role(ModItems.SWORD.get(), ToolRole.COMBAT);
        role(ModItems.CLEAVER.get(), ToolRole.COMBAT);
        role(ModItems.MACE.get(), ToolRole.COMBAT);
        role(ModItems.SPEAR.get(), ToolRole.COMBAT);
        role(ModItems.BOW.get(), ToolRole.COMBAT);
        if (NeoVitaeCompat.LOADED) {
            StaffModifiers.addUpgrades(REGISTRY);
            role(NeoVitaeCompat.STAFF.get(), ToolRole.MAGIC);
        }
        for (ToolsExtension extension : HephaestusToolsApi.extensions()) {
            extension.upgrades(REGISTRY);
            extension.roles((tool, roles) -> TOOL_ROLES.put(tool, EnumSet.copyOf(roles)));
            extension.incompatibleUpgrades(INCOMPATIBLE::put);
        }
    }

    private static void role(Item tool, ToolRole... roles) {
        TOOL_ROLES.put(tool, EnumSet.copyOf(List.of(roles)));
    }

    public static Set<ToolRole> rolesOf(Item tool) {
        ensure();
        return TOOL_ROLES.getOrDefault(tool, Set.of());
    }

    public static List<ToolUpgrade> availableFor(Item tool) {
        ensure();
        Set<ToolRole> roles = rolesOf(tool);
        List<ToolUpgrade> out = new ArrayList<>();
        if (roles.isEmpty()) return out;
        for (ToolUpgrade u : REGISTRY) {
            if (!u.enabled()) continue;
            for (ToolRole r : u.roles()) {
                if (roles.contains(r)) { out.add(u); break; }
            }
        }
        return out;
    }

    public static Optional<ToolUpgrade> find(Identifier id) {
        ensure();
        return REGISTRY.stream().filter(up -> up.id().equals(id)).findFirst();
    }

    public static int indexOf(ToolUpgrade up) {
        ensure();
        return REGISTRY.indexOf(up);
    }

    public static Optional<ToolUpgrade> byIndex(int index) {
        ensure();
        return index >= 0 && index < REGISTRY.size() ? Optional.of(REGISTRY.get(index)) : Optional.empty();
    }

    public static int currentLevel(ItemStack tool, ToolUpgrade up) {
        for (ToolConstructionData.ModifierEntry e : ToolStack.getModifiers(tool)) {
            if (e.id().equals(up.id())) return e.level();
        }
        return 0;
    }

    public record CostStatus(UpgradeCost cost, int owned, boolean met) {

        public int missing() {
            return met ? 0 : Math.max(1, cost.count() - owned);
        }
    }

    public static boolean usesBench(Player p) {
        return p != null && p.containerMenu instanceof WorkbenchMenu m && m.getActiveTab() == 1;
    }

    private static List<ItemStack> benchStacks(Player p) {
        List<ItemStack> out = new ArrayList<>();
        if (usesBench(p) && p.containerMenu instanceof WorkbenchMenu m)
            for (int i = 0; i < WorkbenchMenu.UPGRADE_SLOTS; i++) out.add(m.input(i));
        return out;
    }

    private static List<ItemStack> sources(Player p, boolean loose) {
        List<ItemStack> out = benchStacks(p);
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) out.add(inv.getItem(i));
        if (loose && p.containerMenu instanceof WorkbenchMenu m) out.add(m.getCarried());
        return out;
    }

    public static List<Integer> payOrder(List<UpgradeCost> costs) {
        List<Integer> order = new ArrayList<>(costs.size());
        for (int i = 0; i < costs.size(); i++) order.add(i);
        if (costs.size() > 1 && costs.stream().anyMatch(cost -> cost.tag().isPresent()))
            order.sort(Comparator.comparingInt(i -> costs.get(i).item().isPresent() ? 0 : costs.get(i).options().size()));
        return order;
    }

    public static int[] allocate(List<ItemStack> sources, List<UpgradeCost> costs, int[] taken) {
        int[] paid = new int[costs.size()];
        for (int c : payOrder(costs)) {
            UpgradeCost cost = costs.get(c);
            for (int s = 0; s < sources.size() && paid[c] < cost.count(); s++) {
                int free = sources.get(s).getCount() - taken[s];
                if (free <= 0 || !cost.matches(sources.get(s))) continue;
                int used = Math.min(cost.count() - paid[c], free);
                taken[s] += used;
                paid[c] += used;
            }
        }
        return paid;
    }

    private static boolean covers(int[] paid, List<UpgradeCost> costs) {
        for (int i = 0; i < paid.length; i++) if (paid[i] < costs.get(i).count()) return false;
        return true;
    }

    public static List<CostStatus> costStatus(Player p, ToolUpgrade up, int targetLevel, boolean loose) {
        List<UpgradeCost> costs = up.costs(targetLevel);
        List<ItemStack> sources = p == null ? List.of() : sources(p, loose);
        int[] paid = allocate(sources, costs, new int[sources.size()]);
        List<CostStatus> out = new ArrayList<>(costs.size());
        for (int i = 0; i < costs.size(); i++) {
            int owned = 0;
            for (ItemStack stack : sources) if (costs.get(i).matches(stack)) owned += stack.getCount();
            out.add(new CostStatus(costs.get(i), owned, paid[i] >= costs.get(i).count()));
        }
        return out;
    }

    public static boolean canFill(Player p, ItemStack tool, ToolUpgrade up) {
        if (!usesBench(p)) return false;
        List<UpgradeCost> costs = up.costs(currentLevel(tool, up) + 1);
        List<ItemStack> bench = benchStacks(p);
        int[] paid = allocate(bench, costs, new int[bench.size()]);
        var inv = p.getInventory();
        for (int c = 0; c < costs.size(); c++) {
            if (paid[c] >= costs.get(c).count()) continue;
            for (int i = 0; i < inv.getContainerSize(); i++) if (costs.get(c).matches(inv.getItem(i))) return true;
        }
        return false;
    }

    public static boolean canApply(Player p, ItemStack tool, ToolUpgrade up) {
        return check(p, tool, up, false);
    }

    public static boolean canAfford(Player p, ItemStack tool, ToolUpgrade up) {
        return check(p, tool, up, true);
    }

    private static boolean check(Player p, ItemStack tool, ToolUpgrade up, boolean loose) {
        if (p == null || !(tool.getItem() instanceof IModifiable)
                || !ToolStack.isInitialized(tool)
                || tool.getCount() != 1 || !availableFor(tool.getItem()).contains(up)) return false;
        if (hasIncompatible(tool, up)) return false;
        int lvl = currentLevel(tool, up);
        if (lvl >= up.maxLevel()) return false;
        if (lvl == 0 && usedSlots(tool) >= unlockedSlots(tool)) return false;
        List<UpgradeCost> costs = up.costs(lvl + 1);
        if (costs.isEmpty()) return false;
        if (!(p.containerMenu instanceof WorkbenchMenu) && p.getAbilities().instabuild) return true;
        List<ItemStack> sources = sources(p, loose);
        return covers(allocate(sources, costs, new int[sources.size()]), costs);
    }

    public static boolean apply(Player p, ItemStack tool, ToolUpgrade up) {
        if (!canApply(p, tool, up)) return false;
        int next = currentLevel(tool, up) + 1;
        if (p.containerMenu instanceof WorkbenchMenu || !p.getAbilities().instabuild) pay(p, up.costs(next));
        ToolStack.addModifier(tool, new ToolConstructionData.ModifierEntry(up.id(), next));
        ToolStack.recalculate(tool);
        return true;
    }

    private static void pay(Player p, List<UpgradeCost> costs) {
        List<ItemStack> sources = sources(p, false);
        int[] taken = new int[sources.size()];
        allocate(sources, costs, taken);
        int benchSize = benchStacks(p).size();
        for (int s = 0; s < taken.length; s++) {
            if (taken[s] == 0) continue;
            if (s >= benchSize) {
                sources.get(s).shrink(taken[s]);
            } else if (p.containerMenu instanceof WorkbenchMenu m) {
                ItemStack rest = sources.get(s).copy();
                rest.shrink(taken[s]);
                m.getBlockEntity().getInputSlots().setStackInSlot(s, rest);
            }
        }
        p.getInventory().setChanged();
    }
}
