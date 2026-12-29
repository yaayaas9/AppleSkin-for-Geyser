package yousef.appleskin.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.item.components.Rarity;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.FoodProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import yousef.appleskin.FoodIcons;

/**
 * Puts the icons on the lines after a food's name, the way Geyser adds effects to potion names. The player's game
 * then has them before the item is picked, in its slot and above the hotbar.
 */
@Mixin(value = ItemTranslator.class, remap = false)
public abstract class GeyserItemTranslatorMixin {
    @Shadow @Final private static Style BEDROCK_NAME_STYLE;

    @Shadow
    private static Rarity javaRarity(GeyserSession session, DataComponents components, Item javaItem) {
        throw new AssertionError();
    }

    @ModifyExpressionValue(
        method = "translateToBedrock(Lorg/geysermc/geyser/session/GeyserSession;Lorg/geysermc/geyser/item/type/Item;Lorg/geysermc/geyser/registry/type/ItemMapping;ILorg/geysermc/mcprotocollib/protocol/data/game/item/component/DataComponents;)Lorg/geysermc/geyser/shaded/org/cloudburstmc/protocol/bedrock/data/inventory/ItemData$Builder;",
        at = @At(value = "INVOKE", target = "Lorg/geysermc/geyser/translator/item/ItemTranslator;getCustomName(Lorg/geysermc/geyser/session/GeyserSession;Lorg/geysermc/mcprotocollib/protocol/data/game/item/component/DataComponents;Lorg/geysermc/geyser/registry/type/ItemMapping;)Ljava/lang/String;"),
        require = 0)
    private static String appleskin$addIcons(String name, GeyserSession session, Item item, ItemMapping mapping, int count, DataComponents patch) {
        if (!session.integratedPackActive()) {
            return name;
        }
        DataComponents components = item.gatherComponents(session.getComponentCache(), patch);
        FoodProperties food = components.get(DataComponentTypes.FOOD);
        if (food == null || components.get(DataComponentTypes.CONSUMABLE) == null || TooltipOptions.hideTooltip(components)) {
            return name;
        }
        // Once Geyser has named the item it no longer matches a freshly crafted one anyway, so icons cost nothing.
        // (Geyser currently names every item for the newest Bedrock version.)
        if (name == null && FoodIcons.mustStayPlain(item.javaKey().value())) {
            return null;
        }
        List<String> lines = FoodIcons.lines(item.javaKey().value(), food.getNutrition(), food.getSaturationModifier());
        if (lines.isEmpty()) {
            return name;
        }
        if (name == null) {
            Component own = Component.translatable(item.translationKey(), javaRarity(session, patch, item).getColor());
            name = MessageTranslator.convertMessageAfterClientStyle(own, session.locale(), BEDROCK_NAME_STYLE);
        }
        return name + "\n" + String.join("\n", lines);
    }
}
