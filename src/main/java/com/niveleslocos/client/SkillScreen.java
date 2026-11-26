package com.niveleslocos.client;

import com.niveleslocos.Net;
import com.niveleslocos.Trees;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Pantalla del arbol de habilidades (se abre con B). */
public class SkillScreen extends Screen {
    private int tab = 0;

    /** kind 0 = habilidad (idx 0-4), kind 1 = maestria (idx 0-5). x,y = esquina superior izquierda. */
    private record Node(int kind, int idx, int x, int y) {}

    public SkillScreen() {
        super(Component.literal("Arbol de habilidades"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int centerX() {
        return this.width / 2 + 40;
    }

    private List<Node> nodes() {
        int cx = centerX();
        int h = this.height;
        List<Node> l = new ArrayList<>();
        l.add(new Node(0, 0, cx - 90, h - 100));
        l.add(new Node(0, 1, cx - 10, h - 114));
        l.add(new Node(0, 2, cx + 70, h - 100));
        l.add(new Node(0, 3, cx - 58, h - 152));
        l.add(new Node(0, 4, cx + 38, h - 152));
        int[] mx = {-110, -70, -30, 10, 50, 90};
        int[] my = {22, 8, 0, 0, 8, 22};
        for (int i = 0; i < 6; i++) {
            l.add(new Node(1, i, cx + mx[i], h - 206 + my[i]));
        }
        return l;
    }

    private static boolean inside(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2;
    }

    private boolean unlocked(Node n) {
        int lvl = ClientData.lvl(tab);
        return n.kind() == 0 ? lvl >= Trees.UNLOCK[n.idx()] : lvl >= Trees.ML[n.idx()];
    }

    private static void line(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + dx * i / steps;
            int y = y1 + dy * i / steps;
            g.fill(x, y, x + 2, y + 2, color);
        }
    }

    private Node find(List<Node> nodes, int kind, int idx) {
        for (Node n : nodes) {
            if (n.kind() == kind && n.idx() == idx) return n;
        }
        return nodes.get(0);
    }

    private void connect(GuiGraphics g, int ax, int ay, Node b) {
        int color = unlocked(b) ? 0xFFCC3322 : 0xFF3A2A2A;
        line(g, ax, ay, b.x() + 10, b.y() + 10, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xFF0B0707);
        int cx = centerX();
        int h = this.height;
        List<Node> nodes = nodes();
        int lvl = ClientData.lvl(tab);

        // titulo
        g.drawCenteredString(this.font, Component.literal("ARBOL DE " + Trees.NAME[tab].toUpperCase())
                .withStyle(ChatFormatting.BOLD), cx, 8, Trees.COLOR[tab]);
        g.drawCenteredString(this.font, Trees.TASK[tab], cx, 20, 0xFF999999);

        // pestanas
        for (int i = 0; i < Trees.N; i++) {
            int y = 30 + i * 24;
            boolean sel = i == tab;
            g.fill(8, y, 92, y + 20, sel ? Trees.COLOR[i] : 0xFF3A2A2A);
            g.fill(9, y + 1, 91, y + 19, sel ? 0xFF2A1A12 : 0xFF150F0F);
            g.drawString(this.font, Trees.NAME[i] + " " + ClientData.lvl(i), 14, y + 6, sel ? Trees.COLOR[i] : 0xFFAAAAAA, false);
        }

        // ramas (lineas)
        Node p0 = find(nodes, 0, 0), p1 = find(nodes, 0, 1), p2 = find(nodes, 0, 2);
        Node s0 = find(nodes, 0, 3), s1 = find(nodes, 0, 4);
        int trunkTopY = h - 70;
        connect(g, cx, trunkTopY, p0);
        connect(g, cx, trunkTopY, p1);
        connect(g, cx, trunkTopY, p2);
        connect(g, p0.x() + 10, p0.y() + 10, s0);
        connect(g, p1.x() + 10, p1.y() + 10, s0);
        connect(g, p1.x() + 10, p1.y() + 10, s1);
        connect(g, p2.x() + 10, p2.y() + 10, s1);
        for (int i = 0; i < 6; i++) {
            Node m = find(nodes, 1, i);
            Node from = i < 3 ? s0 : s1;
            connect(g, from.x() + 10, from.y() + 10, m);
        }

        // tronco y raices
        g.fill(cx - 5, trunkTopY, cx + 5, h - 34, 0xFF2A1A12);
        line(g, cx, h - 34, cx - 70, h - 26, 0xFF5A1A1A);
        line(g, cx, h - 34, cx + 70, h - 26, 0xFF5A1A1A);
        int barX1 = cx - 110;
        int barX2 = cx + 110;
        g.fill(barX1, h - 30, barX2, h - 24, 0xFF2A0A0A);
        int xp = ClientData.xp(tab);
        int cur = Trees.PER_LEVEL * lvl;
        double frac = lvl >= Trees.MAXL ? 1.0 : Math.max(0.0, Math.min(1.0, (xp - cur) / (double) Trees.PER_LEVEL));
        g.fill(barX1, h - 30, barX1 + (int) ((barX2 - barX1) * frac), h - 24, 0xFFCC2222);
        String info = "Nivel " + lvl + "/" + Trees.MAXL + "   XP " + xp
                + (lvl >= Trees.MAXL ? "" : " / " + Trees.PER_LEVEL * (lvl + 1))
                + "   Puntos: " + ClientData.pts(tab);
        g.drawCenteredString(this.font, info, cx, h - 18, 0xFFFFFFFF);
        g.drawCenteredString(this.font, "Click = +1 rango   Shift+click = +10   B / Esc = cerrar", cx, h - 8, 0xFF777777);

        // nodos
        Node hovered = null;
        for (Node n : nodes) {
            boolean hover = inside(mouseX, mouseY, n.x(), n.y(), n.x() + 20, n.y() + 20);
            if (hover) hovered = n;
            drawNode(g, n, hover);
        }

        if (hovered != null) {
            g.renderComponentTooltip(this.font, tooltip(hovered), mouseX, mouseY);
        }
    }

    private void drawNode(GuiGraphics g, Node n, boolean hover) {
        int lvl = ClientData.lvl(tab);
        int x = n.x();
        int y = n.y();
        boolean locked = !unlocked(n);
        int border;
        ItemStack icon;
        int rank = 0;
        if (n.kind() == 0) {
            rank = ClientData.rk(tab, n.idx());
            boolean maxed = rank >= Trees.MAX[tab][n.idx()];
            border = locked ? 0xFF555555 : maxed ? 0xFFFFAA00 : (n.idx() >= 3 ? 0xFFAA55FF : 0xFF55CC55);
            icon = new ItemStack(Trees.ICON[tab][n.idx()]);
        } else {
            border = locked ? 0xFF555555 : 0xFFFFAA00;
            icon = new ItemStack(Items.NETHER_STAR);
        }
        g.fill(x - 1, y - 1, x + 21, y + 21, border);
        g.fill(x, y, x + 20, y + 20, 0xFF141010);
        g.renderItem(icon, x + 2, y + 2);
        if (locked) {
            g.fill(x, y, x + 20, y + 20, 0xAA000000);
        }
        if (n.kind() == 0 && !locked && rank > 0) {
            String s = String.valueOf(rank);
            g.drawString(this.font, s, x + 21 - this.font.width(s), y + 12, 0xFFFFFFFF, true);
        }
        if (hover) {
            g.fill(x, y, x + 20, y + 20, 0x33FFFFFF);
        }
    }

    private List<Component> tooltip(Node n) {
        List<Component> t = new ArrayList<>();
        int lvl = ClientData.lvl(tab);
        if (n.kind() == 0) {
            int p = n.idx();
            int rank = ClientData.rk(tab, p);
            int max = Trees.MAX[tab][p];
            t.add(Component.literal(Trees.PN[tab][p]).withStyle(p >= 3 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN, ChatFormatting.BOLD));
            t.add(Component.literal(Trees.PD[tab][p]).withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("Rango " + rank + "/" + max).withStyle(ChatFormatting.WHITE));
            if (lvl < Trees.UNLOCK[p]) {
                t.add(Component.literal("Bloqueada: necesitas nivel " + Trees.UNLOCK[p]).withStyle(ChatFormatting.RED));
            } else if (rank >= max) {
                t.add(Component.literal("MAXIMO").withStyle(ChatFormatting.GOLD));
            } else {
                t.add(Component.literal("Cuesta 1 punto por rango (tienes " + ClientData.pts(tab) + ")").withStyle(ChatFormatting.YELLOW));
            }
        } else {
            int i = n.idx();
            t.add(Component.literal("Maestria nivel " + Trees.ML[i]).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            t.add(Component.literal(Trees.masteryText(tab, i)).withStyle(ChatFormatting.GRAY));
            t.add(Component.literal(lvl >= Trees.ML[i] ? "Desbloqueada (automatica)" : "Bloqueada: llega al nivel " + Trees.ML[i])
                    .withStyle(lvl >= Trees.ML[i] ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        return t;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < Trees.N; i++) {
                int y = 30 + i * 24;
                if (inside(mouseX, mouseY, 8, y, 92, y + 20)) {
                    tab = i;
                    return true;
                }
            }
            for (Node n : nodes()) {
                if (n.kind() == 0 && inside(mouseX, mouseY, n.x(), n.y(), n.x() + 20, n.y() + 20)) {
                    ClientPlayNetworking.send(new Net.BuyPayload(tab, n.idx(), hasShiftDown() ? 10 : 1));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_B) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
