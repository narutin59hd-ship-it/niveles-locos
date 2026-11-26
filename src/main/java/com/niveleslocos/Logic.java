package com.niveleslocos;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/** Toda la logica: XP, niveles, habilidades y efectos. */
public final class Logic {
    private Logic() {}

    private static final int F = PlayerData.FIELDS;
    private static final ChatFormatting[] CF = {
            ChatFormatting.GOLD, ChatFormatting.GREEN, ChatFormatting.YELLOW, ChatFormatting.RED, ChatFormatting.AQUA};

    // ---------------------------------------------------------------- XP y niveles

    public static void addXp(ServerPlayer p, int t, int amount) {
        if (amount <= 0 || t < 0 || t >= Trees.N) return;
        PlayerData d = DataStore.get(p);
        d.v[t * F] += amount;
        boolean leveled = false;
        while (d.lvl(t) < Trees.MAXL && d.xp(t) >= Trees.PER_LEVEL * (d.lvl(t) + 1)) {
            d.v[t * F + 1]++;
            d.v[t * F + 2]++;
            leveled = true;
            levelUp(p, t, d.lvl(t));
        }
        if (leveled) {
            applyAll(p, d);
        }
        sync(p, d);
        showGain(p, t, amount, d);
    }

    private static void showGain(ServerPlayer p, int t, int amount, PlayerData d) {
        int lvl = d.lvl(t);
        StringBuilder sb = new StringBuilder();
        sb.append(Trees.NAME[t]).append(" +").append(amount).append(" XP  ");
        if (lvl >= Trees.MAXL) {
            sb.append("NIVEL MAXIMO");
        } else {
            int cur = Trees.PER_LEVEL * lvl;
            int filled = Math.max(0, Math.min(10, (d.xp(t) - cur) * 10 / Trees.PER_LEVEL));
            for (int i = 0; i < 10; i++) {
                sb.append(i < filled ? '|' : '.');
            }
            sb.append("  ").append(d.xp(t)).append(" / ").append(Trees.PER_LEVEL * (lvl + 1));
        }
        p.displayClientMessage(Component.literal(sb.toString()).withStyle(CF[t]), true);
    }

    private static void levelUp(ServerPlayer p, int t, int newLevel) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal(Trees.NAME[t]).withStyle(CF[t], ChatFormatting.BOLD)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("Subes al nivel " + newLevel + "!").withStyle(ChatFormatting.WHITE)));
        p.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        p.sendSystemMessage(Component.literal("[Niveles Locos] +1 punto de habilidad de " + Trees.NAME[t]
                + ". Pulsa B para abrir el arbol.").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    // ---------------------------------------------------------------- Comprar habilidades

    public static void buy(ServerPlayer p, int t, int perk, int count) {
        if (t < 0 || t >= Trees.N || perk < 0 || perk > 4) return;
        count = Math.max(1, Math.min(10, count));
        PlayerData d = DataStore.get(p);
        int idx = t * F;
        if (d.lvl(t) < Trees.UNLOCK[perk]) {
            p.sendSystemMessage(Component.literal("Habilidad bloqueada: necesitas nivel " + Trees.UNLOCK[perk]
                    + " de " + Trees.NAME[t] + ".").withStyle(ChatFormatting.RED));
            return;
        }
        int bought = 0;
        for (int i = 0; i < count; i++) {
            if (d.v[idx + 3 + perk] >= Trees.MAX[t][perk]) break;
            if (d.v[idx + 2] <= 0) break;
            d.v[idx + 2]--;
            d.v[idx + 3 + perk]++;
            bought++;
        }
        if (bought == 0) {
            p.sendSystemMessage(Component.literal("No puedes mejorar esa habilidad (sin puntos o ya al maximo).")
                    .withStyle(ChatFormatting.RED));
        } else {
            p.playNotifySound(SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.5F);
        }
        applyAll(p, d);
        sync(p, d);
    }

    // ---------------------------------------------------------------- Atributos

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NivelesMod.MOD_ID, path);
    }

    private static void setMod(ServerPlayer p, Holder<Attribute> attr, ResourceLocation id, double amount,
                               AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (amount > 0) {
            inst.addPermanentModifier(new AttributeModifier(id, amount, op));
        }
    }

    /** Recalcula todos los bonus del jugador a partir de sus niveles y rangos. */
    public static void applyAll(ServerPlayer p, PlayerData d) {
        for (int t = 0; t < Trees.N; t++) {
            for (int i = 0; i < 3; i++) {
                setMod(p, Trees.ATTR.get(t).get(i), id(Trees.ID[t] + "_p" + i),
                        d.rk(t, i) * Trees.UNIT[t][i], Trees.OP[t][i]);
            }
            for (int j = 0; j < Trees.ML.length; j++) {
                double amount = d.lvl(t) >= Trees.ML[j] ? Trees.MVAL[t][j] : 0.0;
                setMod(p, Trees.MATTR.get(t), id(Trees.ID[t] + "_m" + j), amount, Trees.MOP[t]);
            }
            if (t < 3) {
                setMod(p, Attributes.MINING_EFFICIENCY, id(Trees.ID[t] + "_lvl"), d.lvl(t) * 0.1,
                        AttributeModifier.Operation.ADD_VALUE);
            }
        }
        if (p.getHealth() > p.getMaxHealth()) {
            p.setHealth(p.getMaxHealth());
        }
    }

    public static void sync(ServerPlayer p, PlayerData d) {
        ServerPlayNetworking.send(p, new Net.SyncPayload(d.v.clone()));
    }

    // ---------------------------------------------------------------- Efectos

    private static void eff(ServerPlayer p, Holder<MobEffect> effect, int ticks, int amp) {
        p.addEffect(new MobEffectInstance(effect, ticks, amp, false, false, false));
    }

    /** Se llama cada 10 ticks: efectos de las habilidades especiales. */
    public static void tickEffects(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            PlayerData d = DataStore.get(p);
            ItemStack main = p.getMainHandItem();
            boolean pick = main.is(ItemTags.PICKAXES);
            boolean axe = main.is(ItemTags.AXES);
            boolean shovel = main.is(ItemTags.SHOVELS);
            boolean chest = !p.getItemBySlot(EquipmentSlot.CHEST).isEmpty();

            int r;
            if (pick && (r = d.rk(0, 3)) > 0) eff(p, MobEffects.DIG_SPEED, 40, (r - 1) / 2);
            if (pick && d.rk(0, 4) > 0) eff(p, MobEffects.NIGHT_VISION, 320, 0);
            if (axe && (r = d.rk(1, 3)) > 0) eff(p, MobEffects.DAMAGE_BOOST, 40, (r - 1) / 3);
            if (axe && d.rk(1, 4) > 0) eff(p, MobEffects.DAMAGE_RESISTANCE, 40, 0);
            if (shovel && (r = d.rk(2, 3)) > 0) eff(p, MobEffects.MOVEMENT_SPEED, 40, r - 1);
            if (shovel && (r = d.rk(2, 4)) > 0) eff(p, MobEffects.JUMP, 40, r - 1);
            if (chest && (r = d.rk(4, 3)) > 0) eff(p, MobEffects.DAMAGE_RESISTANCE, 40, r - 1);
            if (chest && d.rk(4, 4) > 0) eff(p, MobEffects.FIRE_RESISTANCE, 40, 0);
        }
    }

    /** Golpe con espada: XP y Sed de sangre. */
    public static void onSwordHit(ServerPlayer p) {
        addXp(p, 3, 1);
        int r = DataStore.get(p).rk(3, 3);
        if (r > 0) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (r + 1) * 20, 1, false, false, false));
        }
    }

    /** Muerte de un mob con espada: XP segun el mob e Instinto asesino. */
    public static void onSwordKill(ServerPlayer p, String mobId) {
        Integer w = Weights.KILLS.get(mobId);
        if (w != null) {
            addXp(p, 3, w);
        }
        int r = DataStore.get(p).rk(3, 4);
        if (r > 0) {
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, r - 1, false, false, false));
        }
    }

    /** Dano recibido llevando armadura: XP de armadura. */
    public static void onArmorDamage(ServerPlayer p, float amount) {
        boolean armored = false;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!p.getItemBySlot(s).isEmpty()) {
                armored = true;
            }
        }
        if (armored && amount > 0) {
            addXp(p, 4, Math.max(1, Math.round(amount)));
        }
    }
}
