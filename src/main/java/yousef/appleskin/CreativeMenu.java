package yousef.appleskin;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.shaded.org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.slf4j.Logger;

/** Geyser's creative menu is a fixed list, so give its foods the same icon lines that inventory items get. */
final class CreativeMenu {
    private CreativeMenu() {}

    static int addIcons(Logger log) {
        int changed = 0;
        try {
            for (ItemMappings mappings : Registries.ITEMS.get().values()) {
                List<CreativeItemData> items = mappings.getCreativeItems();
                for (int i = 0; i < items.size(); i++) {
                    CreativeItemData entry = items.get(i);
                    if (entry.getItem().getTag() != null && !entry.getItem().getTag().isEmpty()) {
                        continue;
                    }
                    List<String> lines = lines(mappings.getMapping(entry.getItem()).getJavaItem().javaKey().asString());
                    if (lines.isEmpty()) {
                        continue;
                    }
                    NbtMap tag = NbtMap.builder().putCompound("display",
                        NbtMap.builder().putList("Lore", NbtType.STRING, lines).build()).build();
                    items.set(i, new CreativeItemData(entry.getItem().toBuilder().tag(tag).build(), entry.getNetId(), entry.getGroupId()));
                    changed++;
                }
            }
        } catch (RuntimeException | LinkageError e) {
            log.warn("Could not add food icons to the Bedrock creative menu", e);
        }
        return changed;
    }

    private static List<String> lines(String id) {
        Identifier key = Identifier.tryParse(id);
        if (key == null) {
            return List.of();
        }
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(key));
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food == null || !stack.has(DataComponents.CONSUMABLE) || FoodIcons.mustStayPlain(key.getPath()) ? List.of()
            : FoodIcons.lines(key.getPath(), food.nutrition(), food.saturation());
    }
}
