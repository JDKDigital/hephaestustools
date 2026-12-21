package com.titammods.hephaestus_tools.datagen;

import com.google.gson.JsonObject;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.client.renderer.ToolItemRenderer;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModItemModelProvider extends JsonProvider {

    private static final String NS = HephaestusTools.MOD_ID;
    private static final String PART_TINT = NS + ":part_material";
    private static final String MODIFIER_RENDERER = NS + ":tool_modifiers";
    private static final String HANDHELD = "minecraft:item/handheld";
    private static final String MODELS = "models/item";
    private static final String ITEMS = "items";

    public ModItemModelProvider(PackOutput output) {
        super(output, NS, "Hephaestus Tools - Item Models");
    }

    private static final Map<String, List<String>> TOOL_LAYERS = new LinkedHashMap<>();

    static {
        TOOL_LAYERS.put("pickaxe", List.of(
                "item/tool/pickaxe/handle",
                "item/tool/pickaxe/head",
                "item/tool/pickaxe/binding"));
        TOOL_LAYERS.put("sledge_hammer", List.of(
                "item/tool/sledge_hammer/handle",
                "item/tool/sledge_hammer/head",
                "item/tool/sledge_hammer/front",
                "item/tool/sledge_hammer/back"));
        TOOL_LAYERS.put("vein_hammer", List.of(
                "item/tool/vein_hammer/handle",
                "item/tool/vein_hammer/head",
                "item/tool/vein_hammer/front",
                "item/tool/vein_hammer/grip"));
        TOOL_LAYERS.put("mattock", List.of(
                "item/tool/mattock/handle",
                "item/tool/mattock/axe",
                "item/tool/mattock/pick"));
        TOOL_LAYERS.put("paxel", List.of(
                "item/tool/paxel/handle",
                "item/tool/paxel/head"));
        TOOL_LAYERS.put("excavator", List.of(
                "item/tool/excavator/handle",
                "item/tool/excavator/grip",
                "item/tool/excavator/binding",
                "item/tool/excavator/head"));
        TOOL_LAYERS.put("hand_axe", List.of(
                "item/tool/hand_axe/handle",
                "item/tool/hand_axe/head",
                "item/tool/hand_axe/binding"));
        TOOL_LAYERS.put("broad_axe", List.of(
                "item/tool/broad_axe/handle",
                "item/tool/broad_axe/blade",
                "item/tool/broad_axe/back",
                "item/tool/broad_axe/binding"));
        TOOL_LAYERS.put("kama", List.of(
                "item/tool/kama/handle",
                "item/tool/kama/head",
                "item/tool/kama/binding"));
        TOOL_LAYERS.put("scythe", List.of(
                "item/tool/scythe/handle",
                "item/tool/scythe/accessory",
                "item/tool/scythe/binding",
                "item/tool/scythe/head"));
        TOOL_LAYERS.put("dagger", List.of(
                "item/tool/dagger/handle",
                "item/tool/dagger/guard",
                "item/tool/dagger/crossguard",
                "item/tool/dagger/blade"));
        TOOL_LAYERS.put("sword", List.of(
                "item/tool/sword/handle",
                "item/tool/sword/blade",
                "item/tool/sword/guard"));
        TOOL_LAYERS.put("cleaver", List.of(
                "item/tool/cleaver/handle",
                "item/tool/cleaver/head",
                "item/tool/cleaver/shield",
                "item/tool/cleaver/guard"));
        TOOL_LAYERS.put("mace", List.of(
                "item/tool/mace/handle",
                "item/tool/mace/head"));
        TOOL_LAYERS.put("spear", List.of(
                "item/tool/spear/handle",
                "item/tool/spear/head",
                "item/tool/spear/binding"));
        TOOL_LAYERS.put("staff", List.of(
                "item/tool/staff/handle",
                "item/tool/staff/head",
                "item/tool/staff/binding",
                "item/tool/staff/orb"));
        TOOL_LAYERS.put("bow", List.of(
                "item/tool/bow/grip",
                "item/tool/bow/limb",
                "item/tool/bow/string"));
    }

    private static final Map<String, List<String>> WORKBENCH_LAYERS = new LinkedHashMap<>();

    static {
        WORKBENCH_LAYERS.put("hand_axe", List.of(
                "item/tool/hand_axe/handle",
                "item/tool/hand_axe/head",
                "item/tool/hand_axe/binding"));
    }

    private static final List<String> PARTS = List.of(
            "pick_head", "hammer_head", "small_axe_head", "broad_axe_head", "adze_head", "large_plate",
            "small_blade", "large_blade", "tool_handle", "tough_handle", "tool_binding", "tough_binding", "mace_head", "spear_head", "bow_limb", "bowstring", "staff_focus");

    private static final List<String> PLAIN_ITEMS = List.of(
            "pattern", "forge_key",
            "pick_head_cast", "hammer_head_cast", "small_axe_head_cast", "broad_axe_head_cast",
            "adze_head_cast", "large_plate_cast", "small_blade_cast", "large_blade_cast",
            "tool_handle_cast", "tough_handle_cast", "tool_binding_cast", "tough_binding_cast", "mace_head_cast", "spear_head_cast", "bow_limb_cast", "bowstring_cast", "staff_focus_cast");

    @Override
    protected void gather() {
        for (Map.Entry<String, List<String>> entry : TOOL_LAYERS.entrySet()) {
            String tool = entry.getKey();
            List<String> layers = entry.getValue();

            assets(MODELS, "tool/" + tool, layeredToolModel(layers));
            assets(MODELS, "tool/" + tool + "_overlay", particleModel(HANDHELD, particleLayer(layers)));

            List<String> workbench = WORKBENCH_LAYERS.get(tool);
            if (workbench != null) assets(MODELS, "tool/workbench/" + tool, layeredToolModel(workbench));
            assets(ITEMS, tool, toolClientItem(tool));
        }

        for (String part : PARTS) {
            assets(ITEMS, part, DataJson.clientModel(ref("item/" + part), List.of(DataJson.tint(PART_TINT, 0))));
        }

        for (String plain : PLAIN_ITEMS) {
            assets(ITEMS, plain, DataJson.clientModel(ref("item/" + plain)));
        }

        assets(ITEMS, "arsenal_table", DataJson.clientModel(ref("item/arsenal_table")));
    }

    private JsonObject layeredToolModel(List<String> layers) {
        return DataJson.layeredModel(HANDHELD, layers.stream().map(this::ref).toList());
    }

    private static String particleLayer(List<String> layers) {
        return layers.get(ToolItemRenderer.particleLayer(layers));
    }

    private JsonObject particleModel(String parent, String texture) {
        return DataJson.model(parent, Map.of("particle", ref(texture)));
    }

    private JsonObject toolClientItem(String tool) {
        return DataJson.clientSpecial(ref("item/tool/" + tool + "_overlay"), MODIFIER_RENDERER);
    }
}
