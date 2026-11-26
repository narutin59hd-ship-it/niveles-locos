package com.niveleslocos;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NivelesMod implements ModInitializer {
    public static final String MOD_ID = "nivelesmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Net.SyncPayload.TYPE, Net.SyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(Net.BuyPayload.TYPE, Net.BuyPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Net.BuyPayload.TYPE, (payload, context) ->
                context.server().execute(() ->
                        Logic.buy(context.player(), payload.tree(), payload.perk(), payload.count())));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.player;
            PlayerData d = DataStore.load(server, p.getUUID());
            Logic.applyAll(p, d);
            Logic.sync(p, d);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            DataStore.save(server, handler.player.getUUID());
            DataStore.remove(handler.player.getUUID());
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(DataStore::saveAll);

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerData d = DataStore.get(newPlayer);
            Logic.applyAll(newPlayer, d);
            Logic.sync(newPlayer, d);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int tick = server.getTickCount();
            if (tick % 10 == 0) {
                Logic.tickEffects(server);
            }
            if (tick % 6000 == 0) {
                DataStore.saveAll(server);
            }
        });

        // XP por bloques con pico, hacha y pala
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(player instanceof ServerPlayer sp) || sp.isCreative()) return;
            ItemStack held = sp.getMainHandItem();
            String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            Integer w = null;
            int tree = -1;
            if (held.is(ItemTags.PICKAXES)) {
                w = Weights.PICK.get(id);
                tree = 0;
            } else if (held.is(ItemTags.AXES)) {
                w = Weights.AXE.get(id);
                tree = 1;
            } else if (held.is(ItemTags.SHOVELS)) {
                w = Weights.SHOVEL.get(id);
                tree = 2;
            }
            if (w != null && tree >= 0) {
                Logic.addXp(sp, tree, w);
            }
        });

        // XP por golpes con espada
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide && player instanceof ServerPlayer sp && !sp.isCreative()
                    && entity instanceof LivingEntity && sp.getMainHandItem().is(ItemTags.SWORDS)) {
                Logic.onSwordHit(sp);
            }
            return InteractionResult.PASS;
        });

        // XP por matar mobs con espada
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getEntity() instanceof ServerPlayer sp && !sp.isCreative()
                    && sp.getMainHandItem().is(ItemTags.SWORDS)) {
                String mob = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
                Logic.onSwordKill(sp, mob);
            }
        });

        // XP de armadura por dano recibido
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer sp) {
                Logic.onArmorDamage(sp, amount);
            }
            return true;
        });

        // Comando de pruebas: /niveles xp <arbol> <cantidad>  (solo operadores)
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("niveles")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("xp")
                                .then(Commands.argument("arbol", StringArgumentType.word())
                                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 1000000))
                                                .executes(ctx -> {
                                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                                    String name = StringArgumentType.getString(ctx, "arbol");
                                                    int amount = IntegerArgumentType.getInteger(ctx, "cantidad");
                                                    int tree = -1;
                                                    for (int i = 0; i < Trees.N; i++) {
                                                        if (Trees.ID[i].equals(name)) tree = i;
                                                    }
                                                    if (tree < 0) {
                                                        ctx.getSource().sendFailure(Component.literal(
                                                                "Arbol desconocido. Usa: pico, hacha, pala, espada, armadura"));
                                                        return 0;
                                                    }
                                                    Logic.addXp(sp, tree, amount);
                                                    return 1;
                                                }))))));

        LOGGER.info("Niveles Locos cargado");
    }
}
