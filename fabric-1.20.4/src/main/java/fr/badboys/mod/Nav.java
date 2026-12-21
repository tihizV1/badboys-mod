package fr.badboys.mod;

/** Actions de navigation, implémentées pour chaque version de Minecraft. */
public interface Nav {
    void singleplayer();
    void multiplayer();
    void options();
    void quit();
    void mods(int tab);      // 0 mods, 1 réglages, 2 waypoints, 3 cosmétiques, 10 = édition du HUD
    void resume();
    void disconnect();
    void back();
    String username();
    String version();
    boolean inWorld();
}
