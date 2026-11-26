package com.niveleslocos.client;

import com.niveleslocos.PlayerData;
import com.niveleslocos.Trees;

/** Copia de los datos del jugador en el cliente (la envia el servidor). */
public final class ClientData {
    private ClientData() {}

    private static int[] data = new int[Trees.N * PlayerData.FIELDS];

    public static void set(int[] d) {
        if (d != null && d.length == data.length) {
            data = d;
        }
    }

    public static int xp(int t) { return data[t * PlayerData.FIELDS]; }
    public static int lvl(int t) { return data[t * PlayerData.FIELDS + 1]; }
    public static int pts(int t) { return data[t * PlayerData.FIELDS + 2]; }
    public static int rk(int t, int p) { return data[t * PlayerData.FIELDS + 3 + p]; }
}
