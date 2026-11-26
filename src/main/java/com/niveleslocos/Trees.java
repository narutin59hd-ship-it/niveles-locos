package com.niveleslocos;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/** Configuracion de los 5 arboles de habilidades. */
public final class Trees {
    private Trees() {}

    public static final int N = 5;
    public static final int MAXL = 200;
    public static final int PER_LEVEL = 50;

    public static final String[] ID = {"pico", "hacha", "pala", "espada", "armadura"};
    public static final String[] NAME = {"Pico", "Hacha", "Pala", "Espada", "Armadura"};
    public static final int[] COLOR = {0xFFFFAA00, 0xFF55FF55, 0xFFFFFF55, 0xFFFF5555, 0xFF55FFFF};
    public static final String[] TASK = {
            "Pica bloques con un pico (los minerales raros dan mas XP)",
            "Tala troncos y madera con un hacha",
            "Cava tierra, arena, grava y arcilla con una pala",
            "Golpea y mata mobs con una espada (los peligrosos dan mas XP)",
            "Aguanta dano llevando armadura"
    };

    /** Nivel necesario para desbloquear cada habilidad (0-2 principales, 3-4 especiales). */
    public static final int[] UNLOCK = {1, 25, 75, 40, 100};

    /** Rango maximo de cada habilidad. */
    public static final int[][] MAX = {
            {50, 50, 50, 10, 1},
            {50, 50, 50, 6, 1},
            {50, 50, 50, 3, 3},
            {50, 50, 50, 5, 4},
            {50, 50, 50, 2, 1}
    };

    public static final String[][] PN = {
            {"Eficiencia minera", "Brazo largo", "Pies de escalador", "Prisa minera", "Ojos de minero"},
            {"Talador veloz", "Filo bruto", "Golpe pesado", "Furia del lenador", "Piel de corteza"},
            {"Piernas ligeras", "Aterrizaje suave", "Saltador", "Zancada", "Salto de excavador"},
            {"Dano letal", "Manos rapidas", "Alcance de combate", "Sed de sangre", "Instinto asesino"},
            {"Vitalidad", "Coraza", "Firmeza", "Piel de hierro", "Sangre de dragon"}
    };

    public static final String[][] PD = {
            {"+0.6 de eficiencia al picar por rango", "+0.12 bloques de alcance por rango", "+0.06 de altura de paso por rango",
                    "Prisa al llevar un pico (hasta Prisa V)", "Vision nocturna al llevar un pico"},
            {"+8% de velocidad de rotura por rango", "+0.5 de dano por rango", "+0.2 de empuje por rango",
                    "Fuerza al llevar un hacha (hasta Fuerza II)", "Resistencia al llevar un hacha"},
            {"+1.5% de velocidad por rango", "+1 bloque de caida segura por rango", "+0.02 de salto por rango",
                    "Velocidad al llevar una pala (hasta III)", "Salto mejorado al llevar una pala (hasta III)"},
            {"+0.8 de dano por rango", "+0.1 de velocidad de ataque por rango", "+0.1 de alcance de ataque por rango",
                    "Al golpear con espada te curas (Regeneracion)", "Al matar con espada ganas Absorcion (hasta IV)"},
            {"+1 de vida maxima (medio corazon) por rango", "+0.5 de armadura por rango", "+1% de resistencia al empuje por rango",
                    "Resistencia con armadura puesta (hasta II)", "Resistencia al fuego con armadura puesta"}
    };

    public static final Item[][] ICON = {
            {Items.IRON_PICKAXE, Items.SPYGLASS, Items.LEATHER_BOOTS, Items.GOLDEN_PICKAXE, Items.ENDER_EYE},
            {Items.IRON_AXE, Items.DIAMOND_AXE, Items.ANVIL, Items.BLAZE_POWDER, Items.OAK_LOG},
            {Items.SUGAR, Items.FEATHER, Items.RABBIT_FOOT, Items.GOLDEN_BOOTS, Items.SLIME_BALL},
            {Items.DIAMOND_SWORD, Items.IRON_SWORD, Items.TRIDENT, Items.REDSTONE, Items.GOLDEN_APPLE},
            {Items.HEART_OF_THE_SEA, Items.IRON_CHESTPLATE, Items.SHIELD, Items.NETHERITE_CHESTPLATE, Items.DRAGON_BREATH}
    };

    /** Atributo de las 3 habilidades principales de cada arbol. */
    public static final List<List<Holder<Attribute>>> ATTR = List.of(
            List.of(Attributes.MINING_EFFICIENCY, Attributes.BLOCK_INTERACTION_RANGE, Attributes.STEP_HEIGHT),
            List.of(Attributes.BLOCK_BREAK_SPEED, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_KNOCKBACK),
            List.of(Attributes.MOVEMENT_SPEED, Attributes.SAFE_FALL_DISTANCE, Attributes.JUMP_STRENGTH),
            List.of(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.ENTITY_INTERACTION_RANGE),
            List.of(Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.KNOCKBACK_RESISTANCE)
    );

    /** Cuanto da cada rango. */
    public static final double[][] UNIT = {
            {0.6, 0.12, 0.06},
            {0.08, 0.5, 0.2},
            {0.015, 1.0, 0.02},
            {0.8, 0.1, 0.1},
            {1.0, 0.5, 0.01}
    };

    public static final Operation[][] OP = {
            {Operation.ADD_VALUE, Operation.ADD_VALUE, Operation.ADD_VALUE},
            {Operation.ADD_MULTIPLIED_BASE, Operation.ADD_VALUE, Operation.ADD_VALUE},
            {Operation.ADD_MULTIPLIED_BASE, Operation.ADD_VALUE, Operation.ADD_VALUE},
            {Operation.ADD_VALUE, Operation.ADD_VALUE, Operation.ADD_VALUE},
            {Operation.ADD_VALUE, Operation.ADD_VALUE, Operation.ADD_VALUE}
    };

    /** Maestrias automaticas. */
    public static final int[] ML = {5, 10, 25, 50, 100, 200};
    public static final List<Holder<Attribute>> MATTR = List.of(
            Attributes.MINING_EFFICIENCY, Attributes.BLOCK_BREAK_SPEED, Attributes.MOVEMENT_SPEED,
            Attributes.ATTACK_DAMAGE, Attributes.MAX_HEALTH);
    public static final Operation[] MOP = {
            Operation.ADD_VALUE, Operation.ADD_MULTIPLIED_BASE, Operation.ADD_MULTIPLIED_BASE,
            Operation.ADD_VALUE, Operation.ADD_VALUE};
    public static final double[][] MVAL = {
            {3, 4, 6, 10, 15, 25},
            {0.4, 0.6, 0.8, 1.0, 1.5, 2.0},
            {0.1, 0.15, 0.2, 0.3, 0.4, 0.5},
            {3, 5, 8, 12, 20, 30},
            {6, 8, 10, 14, 20, 30}
    };
    public static final String[] MLABEL = {
            "de eficiencia al picar", "de velocidad de rotura", "de velocidad", "de dano", "de vida maxima"};

    /** Texto de una maestria, p. ej. "+25 de eficiencia al picar". */
    public static String masteryText(int tree, int index) {
        double v = MVAL[tree][index];
        if (MOP[tree] == Operation.ADD_MULTIPLIED_BASE) {
            return "+" + Math.round(v * 100) + "% " + MLABEL[tree];
        }
        return "+" + Math.round(v) + " " + MLABEL[tree];
    }
}
