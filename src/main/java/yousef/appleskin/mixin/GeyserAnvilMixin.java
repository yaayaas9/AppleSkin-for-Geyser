package yousef.appleskin.mixin;

import net.kyori.adventure.text.Component;
import org.geysermc.geyser.inventory.AnvilContainer;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yousef.appleskin.FoodIcons;

/** The anvil's text field starts with the name we sent, icons included. Keep those out of the item's real name. */
@Mixin(value = AnvilContainer.class, remap = false)
public abstract class GeyserAnvilMixin {
    @Shadow
    public abstract GeyserItemStack getInput();

    @ModifyVariable(method = "checkForRename", at = @At("HEAD"), argsOnly = true, require = 0)
    private String appleskin$cleanRename(String rename) {
        return FoodIcons.strip(rename);
    }

    @Inject(method = "isNameUnchanged", at = @At("HEAD"), cancellable = true, require = 0)
    private void appleskin$ownName(GeyserSession session, String rename, CallbackInfoReturnable<Boolean> cir) {
        GeyserItemStack input = getInput();
        if (input.isEmpty() || input.asItem().getComponent(session.getComponentCache(), DataComponentTypes.FOOD) == null
            || ItemTranslator.getJavaCustomName(input.getComponents()) != null) {
            return;
        }
        String own = MessageTranslator.convertToPlainText(Component.translatable(input.asItem().translationKey()), session.locale());
        if (own.equals(MessageTranslator.convertIncomingToPlainText(FoodIcons.strip(rename)))) {
            cir.setReturnValue(true);
        }
    }
}
