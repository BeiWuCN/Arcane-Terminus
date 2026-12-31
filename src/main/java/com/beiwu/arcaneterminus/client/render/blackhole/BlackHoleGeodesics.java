package com.beiwu.arcaneterminus.client.render.blackhole;

/** Null geodesics in Schwarzschild coordinates, in units where Rs = 1. */
public final class BlackHoleGeodesics {
    public static final double CRITICAL_IMPACT = 1.5 * Math.sqrt(3.0);
    public static final double PHI_MAX = Math.PI * 4.0;
    public static final int WIDTH = 1024;
    public static final int HEIGHT = 512;
    public static final double LOG_MIN = Math.log(0.025);
    public static final double LOG_SPAN = Math.log(64.0) - LOG_MIN;

    private final float[] data = new float[WIDTH * HEIGHT * 4];
    private final int[] incomingEnd = new int[WIDTH];

    public BlackHoleGeodesics() {
        double h = PHI_MAX / (HEIGHT - 1);
        for (int i = 0; i < WIDTH; i++) {
            double impact = Math.exp(LOG_MIN + LOG_SPAN * i / (WIDTH - 1));
            double u = 0, v = 1 / impact, end = PHI_MAX;
            boolean stopped = false, captured = false;
            incomingEnd[i] = HEIGHT - 1;
            for (int j = 0; j < HEIGHT; j++) {
                int k = (j * WIDTH + i) * 4;
                data[k] = (float) u;
                data[k + 1] = (float) v;
                if (v <= 0 && incomingEnd[i] == HEIGHT - 1) incomingEnd[i] = Math.max(1, j);
                if (stopped) continue;
                double[] next = step(u, v, h);
                if (next[0] <= 0 || next[0] >= 1) {
                    captured = next[0] >= 1;
                    double terminal = captured ? 1 : 0;
                    end = j * h + h * Math.clamp((terminal - u) / (next[0] - u), 0, 1);
                    u = terminal;
                    v = 0;
                    stopped = true;
                } else {
                    u = next[0];
                    v = next[1];
                }
            }
            for (int j = 0; j < HEIGHT; j++) {
                int k = (j * WIDTH + i) * 4;
                data[k + 2] = (float) end;
                data[k + 3] = captured ? 1 : 0;
            }
        }
    }

    public float[] data() { return data; }

    /** Only a small camera row changes when moving; the 8MB orbit atlas is immutable. */
    public void cameraRow(double observerRadius, float[] row) {
        double target = 1 / observerRadius;
        for (int i = 0; i < WIDTH; i++) {
            int lo = 0, hi = incomingEnd[i];
            while (hi - lo > 1) {
                int mid = (lo + hi) >>> 1;
                if (data[(mid * WIDTH + i) * 4] < target) lo = mid;
                else hi = mid;
            }
            float lower = data[(lo * WIDTH + i) * 4];
            float upper = data[(hi * WIDTH + i) * 4];
            double fraction = Math.clamp((target - lower) / Math.max(1e-20, upper - lower), 0, 1);
            row[i * 4] = (float) ((lo + fraction) * PHI_MAX / (HEIGHT - 1));
            row[i * 4 + 1] = row[i * 4 + 2] = row[i * 4 + 3] = 0;
        }
    }

    public static double[] step(double u, double v, double h) {
        double a = v, b = acceleration(u);
        double c = v + h * b / 2, d = acceleration(u + h * a / 2);
        double e = v + h * d / 2, f = acceleration(u + h * c / 2);
        double g = v + h * f, k = acceleration(u + h * e);
        return new double[]{u + h * (a + 2 * c + 2 * e + g) / 6,
                v + h * (b + 2 * d + 2 * f + k) / 6};
    }

    private static double acceleration(double u) { return -u + 1.5 * u * u; }
}
