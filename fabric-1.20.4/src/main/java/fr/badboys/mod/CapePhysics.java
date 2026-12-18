package fr.badboys.mod;

/**
 * Cape en N segments reliés par des ressorts amortis : elle se soulève quand tu avances ou tombes,
 * est plaquée quand tu sautes, balance quand tu tournes ou te déplaces sur le côté, et ne traverse pas le dos.
 * Calcule aussi le battement des ailes.
 */
public class CapePhysics {
    public static final int N = 8;
    public final float[] a = new float[N], wa = new float[N], b = new float[N], wb = new float[N];
    private float wingAmp = 5f, wingFreq = 0.9f, wingPhase;
    private double lx, ly, lz;
    private float lyaw;
    private long lt;
    private boolean init;

    private static float wrap(float d) { d %= 360f; if (d > 180f) d -= 360f; if (d < -180f) d += 360f; return d; }
    private static float clamp(float v, float lo, float hi) { return v < lo ? lo : (v > hi ? hi : v); }

    private void reset(double x, double y, double z, float yaw, long now) {
        init = true; lx = x; ly = y; lz = z; lyaw = yaw; lt = now;
        for (int i = 0; i < N; i++) { a[i] = i == 0 ? 3f : 0f; wa[i] = 0f; b[i] = 0f; wb[i] = 0f; }
    }

    public float wingAngle() { return 24f + wingAmp * (float) Math.sin(wingPhase * 2.0 * Math.PI); }

    public void update(double x, double y, double z, float yaw, long nowNs) {
        if (!init || nowNs - lt > 500000000L) { reset(x, y, z, yaw, nowNs); return; }
        float dt = (nowNs - lt) / 1e9f;
        if (dt < 0.002f) return;                       // plusieurs rendus dans la même image
        lt = nowNs;
        dt = Math.min(dt, 0.05f);
        double vx = (x - lx) / dt, vz = (z - lz) / dt;
        float vy = (float) ((y - ly) / dt), dyaw = wrap(yaw - lyaw) / dt;
        double speed = Math.hypot(vx, vz);
        if (speed > 60 || Math.abs(vy) > 80) { reset(x, y, z, yaw, nowNs); return; }   // téléportation
        lx = x; ly = y; lz = z; lyaw = yaw;
        double r = Math.toRadians(yaw);
        float vf = (float) (-vx * Math.sin(r) + vz * Math.cos(r));     // vitesse vers l'avant
        float vs = (float) (-vx * Math.cos(r) - vz * Math.sin(r));     // vitesse vers la droite
        float wind = clamp(vf, -8f, 16f), lift = clamp(-vy, 0f, 40f), push = clamp(vy, 0f, 12f);
        float sway = clamp(vs * 60f + dyaw * 0.6f, -400f, 400f);

        int steps = Math.max(1, (int) Math.ceil(dt / 0.008f));
        float h = dt / steps;
        for (int s = 0; s < steps; s++) {
            float cum = 0f;
            for (int i = 0; i < N; i++) {
                float k = 0.35f + 0.65f * i / (N - 1);
                float rest = i == 0 ? 3f : 0f;
                float drive = (wind * 160f + lift * 60f - push * 40f) * k;
                float acc = -60f * (a[i] - rest) - 6f * wa[i] - 10f * (cum + a[i]) + drive;
                wa[i] += acc * h; a[i] += wa[i] * h;
                a[i] = clamp(a[i], -35f, 40f);
                if (cum + a[i] < 1f) { a[i] = 1f - cum; if (wa[i] < 0f) wa[i] = 0f; }   // le dos bloque la cape
                cum += a[i];
                float bacc = -60f * b[i] - 5f * wb[i] + sway * k;
                wb[i] += bacc * h; b[i] += wb[i] * h; b[i] = clamp(b[i], -25f, 25f);
            }
        }
        float tAmp, tFreq;
        if (vy < -4f) { tAmp = 26f; tFreq = 2.6f; } else if (speed > 4.5) { tAmp = 12f; tFreq = 1.6f; } else { tAmp = 5f; tFreq = 0.9f; }
        float kk = Math.min(1f, dt * 4f);
        wingAmp += (tAmp - wingAmp) * kk; wingFreq += (tFreq - wingFreq) * kk;
        wingPhase += wingFreq * dt;
        if (wingPhase > 1000f) wingPhase -= 1000f;
    }
}
