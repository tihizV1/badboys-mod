package fr.badboys.mod;

import java.util.ArrayList;
import java.util.List;

/** Chapeaux en boîtes colorées. Coordonnées en blocs, repère de la tête : y vers le haut, z positif = derrière. {x0,y0,z0,x1,y1,z1,couleur} */
public class Hats {
    // couleurs de la palette : 0 violet, 1 violet foncé, 2 lavande, 3 bleu, 4 bleu foncé, 5 noir, 6 blanc, 7 cyan
    private static float[] bx(double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        return new float[] { (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1, c };
    }

    private static float[][] crown(int ring, int spike, int tip, int gem) {
        List<float[]> l = new ArrayList<float[]>();
        l.add(bx(-.29, .38, -.29, .29, .52, -.25, ring)); l.add(bx(-.29, .38, .25, .29, .52, .29, ring));
        l.add(bx(-.29, .38, -.25, -.25, .52, .25, ring)); l.add(bx(.25, .38, -.25, .29, .52, .25, ring));
        double[][] pos = { { -.27, -.27, .20 }, { .27, -.27, .20 }, { -.27, .27, .20 }, { .27, .27, .20 },
            { 0, -.27, .13 }, { 0, .27, .13 }, { -.27, 0, .13 }, { .27, 0, .13 } };
        for (double[] p : pos) {
            l.add(bx(p[0] - .03, .52, p[1] - .03, p[0] + .03, .52 + p[2], p[1] + .03, spike));
            l.add(bx(p[0] - .03, .48 + p[2], p[1] - .03, p[0] + .03, .52 + p[2], p[1] + .03, tip));
        }
        l.add(bx(-.04, .42, -.30, .04, .50, -.29, gem));
        return l.toArray(new float[0][]);
    }

    private static float[][] band(int ring, int logo, int tail1, int tail2) {
        List<float[]> l = new ArrayList<float[]>();
        l.add(bx(-.27, .26, -.27, .27, .38, -.25, ring)); l.add(bx(-.27, .26, .25, .27, .38, .27, ring));
        l.add(bx(-.27, .26, -.25, -.25, .38, .25, ring)); l.add(bx(.25, .26, -.25, .27, .38, .25, ring));
        l.add(bx(-.09, .27, -.285, .09, .37, -.27, logo));
        l.add(bx(.05, -.20, .27, .11, .34, .31, tail1)); l.add(bx(-.11, -.20, .27, -.05, .34, .31, tail2));
        return l.toArray(new float[0][]);
    }

    public static float[][] get(String id) {
        if ("crown_purple".equals(id)) return crown(0, 0, 2, 5);
        if ("crown_blue".equals(id)) return crown(3, 3, 7, 4);
        if ("band_black".equals(id)) return band(5, 2, 5, 5);
        if ("band_purple".equals(id)) return band(0, 6, 0, 3);
        return null;
    }
}
