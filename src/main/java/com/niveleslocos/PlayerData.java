package com.niveleslocos;

/** Datos de un jugador: por cada arbol 8 numeros: xp, nivel, puntos, rango de las 5 habilidades. */
public class PlayerData {
    public static final int FIELDS = 8;

    public int[] v = new int[Trees.N * FIELDS];

    public int xp(int t) { return v[t * FIELDS]; }
    public int lvl(int t) { return v[t * FIELDS + 1]; }
    public int pts(int t) { return v[t * FIELDS + 2]; }
    public int rk(int t, int p) { return v[t * FIELDS + 3 + p]; }
}
