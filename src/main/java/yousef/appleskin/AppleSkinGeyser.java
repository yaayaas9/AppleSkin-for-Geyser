package yousef.appleskin;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.session.GeyserSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import yousef.appleskin.mixin.FoodDataAccessor;

/** Sends Bedrock players the food numbers their game never receives, for the AppleSkin resource pack to draw. */
public final class AppleSkinGeyser implements ModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("AppleSkin for Geyser");
    private final Map<UUID, Display> displays = new HashMap<>();
    /** Players who turned it off. */
    private final Set<UUID> off = new HashSet<>();
    private Path file;
    private boolean broken;
    private boolean creativeDone;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> dispatcher.register(
            Commands.literal("appleskin")
                .executes(context -> set(context, off.contains(context.getSource().getPlayerOrException().getUUID())))
                .then(Commands.literal("on").executes(context -> set(context, true)))
                .then(Commands.literal("off").executes(context -> set(context, false)))));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> load(server.getWorldPath(LevelResource.ROOT).resolve("bedrock-appleskin-off.txt")));
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            server.execute(() -> displays.remove(handler.player.getUUID())));
        LOG.info("Ready");
    }

    private void tick(MinecraftServer server) {
        if (broken) {
            return;
        }
        try {
            GeyserImpl geyser = GeyserImpl.getInstance();
            if (geyser == null) {
                return;
            }
            if (!creativeDone) {
                creativeDone = true;
                CreativeMenu.addIcons(LOG);
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                GeyserSession session = geyser.connectionByUuid(player.getUUID());
                if (session == null) {
                    continue; // Java player
                }
                Display display = displays.get(player.getUUID());
                if (display == null || display.session != session) {
                    display = new Display(session);
                    displays.put(player.getUUID(), display);
                }
                Display target = display;
                String text = off.contains(player.getUUID()) ? HudText.EMPTY : describe(player);
                session.ensureInEventLoop(() -> target.update(text));
            }
        } catch (LinkageError e) {
            broken = true;
            LOG.error("This Geyser version changed something this mod needs, so the saturation bar is off", e);
        }
    }

    private int set(CommandContext<CommandSourceStack> context, boolean on) throws CommandSyntaxException {
        UUID id = context.getSource().getPlayerOrException().getUUID();
        if (!displays.containsKey(id)) {
            context.getSource().sendFailure(Component.literal("This is for Bedrock players. On Java, use the AppleSkin mod."));
            return 0;
        }
        if (on ? off.remove(id) : off.add(id)) {
            save();
        }
        context.getSource().sendSuccess(() -> Component.literal(on ? "AppleSkin on." : "AppleSkin off. /appleskin on brings it back."), false);
        return 1;
    }

    private void load(Path from) {
        file = from;
        off.clear();
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                try {
                    if (!line.isBlank()) {
                        off.add(UUID.fromString(line.trim()));
                    }
                } catch (IllegalArgumentException e) {
                    LOG.warn("Skipping a line that is not a player id: {}", line);
                }
            }
        } catch (IOException e) {
            LOG.error("Could not read {}", file, e);
        }
    }

    private void save() {
        try {
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, off.stream().map(UUID::toString).sorted().toList());
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Could not save {}", file, e);
        }
    }

    static String describe(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return HudText.EMPTY;
        }
        FoodData data = player.getFoodData();
        ItemStack held = player.getMainHandItem();
        if (!edible(held, player)) {
            held = player.getOffhandItem();
        }
        FoodProperties food = edible(held, player) ? held.get(DataComponents.FOOD) : null;
        return HudText.build(data.getFoodLevel(), data.getSaturationLevel(), ((FoodDataAccessor) data).appleskin$exhaustion(),
            food == null ? 0 : food.nutrition(), food == null ? 0f : food.saturation(), food != null && harmful(held));
    }

    private static boolean edible(ItemStack stack, ServerPlayer player) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food != null && stack.has(DataComponents.CONSUMABLE) && player.canEat(food.canAlwaysEat());
    }

    private static boolean harmful(ItemStack stack) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        return consumable != null && consumable.onConsumeEffects().stream().anyMatch(effect ->
            effect instanceof ApplyStatusEffectsConsumeEffect status && status.effects().stream().anyMatch(e ->
                e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL));
    }
}
