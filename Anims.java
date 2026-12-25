package at.knifemod;

import java.util.*;

/** Reine Animationsdaten: 50 Kombinationen je Messertyp, weich interpoliert. */
public final class Anims {
    // Kanäle: Position, Drehung, Griff A, Griff B
    public static final int X = 0, Y = 1, Z = 2, RX = 3, RY = 4, RZ = 5, A = 6, B = 7, N = 8;
    private static final String[] NAMES = {"x", "y", "z", "rx", "ry", "rz", "a", "b"};

    public static final class Anim {
        private final float[] t;
        private final float[][] v, m;

        private Anim(List<float[]> keys, List<Float> times) {
            int n = keys.size();
            t = new float[n];
            v = keys.toArray(new float[0][]);
            m = new float[n][N];
            for (int i = 0; i < n; i++) t[i] = times.get(i);
            // Monotone kubische Interpolation: kein Ruckeln, kein Überschwingen
            for (int i = 1; i < n - 1; i++) {
                float h0 = t[i] - t[i - 1], h1 = t[i + 1] - t[i];
                for (int c = 0; c < N; c++) {
                    float d0 = (v[i][c] - v[i - 1][c]) / h0, d1 = (v[i + 1][c] - v[i][c]) / h1;
                    if (d0 * d1 > 0) {
                        float w0 = 2 * h1 + h0, w1 = h1 + 2 * h0;
                        m[i][c] = (w0 + w1) / (w0 / d0 + w1 / d1);
                    }
                }
            }
        }

        public float length() { return t[t.length - 1]; }

        public void sample(float time, float[] out) {
            int i = 0;
            while (i < t.length - 2 && time > t[i + 1]) i++;
            float h = t[i + 1] - t[i];
            float s = Math.max(0, Math.min(1, (time - t[i]) / h)), s2 = s * s, s3 = s2 * s;
            for (int c = 0; c < N; c++) {
                out[c] = (2 * s3 - 3 * s2 + 1) * v[i][c] + (s3 - 2 * s2 + s) * h * m[i][c]
                        + (-2 * s3 + 3 * s2) * v[i + 1][c] + (s3 - s2) * h * m[i + 1][c];
            }
        }
    }

    // Format: "Sekunden kanal=wert ..." ; Winkel sind relativ, x/y/z absolut; '/' trennt Keyframes
    private static final Map<String, String> MOVES = new HashMap<>();
    private static void def(String name, String keys) { MOVES.put(name, keys); }

    static {
        // Allgemein
        def("present", ".35 x=-.18 y=.08 ry=60 / .45 x=-.2 y=.09 ry=10 / .35 ry=-70");
        def("flip", ".4 x=-.14 y=.06 ry=180 / .35 x=-.14 y=.07 ry=8 / .4 ry=172");
        def("raise", ".3 y=.14 rx=-35 / .4 y=.15 rz=25 / .3 rx=35 rz=-25");
        def("near", ".35 x=-.25 z=.15 ry=35 rz=30 / .5 x=-.26 z=.16 ry=-70 / .35 ry=35 rz=-30");
        def("tilt", ".3 rz=55 x=-.08 / .4 rz=-110 x=.03 / .3 rz=55");
        def("dip", ".25 y=-.1 rz=-30 / .25 y=.08 rz=50 / .25 rz=-20");
        def("toss", ".2 y=-.08 / .25 y=.34 rz=-360 / .25 y=.36 rz=-360 / .25 y=-.06 / .15");
        def("aerial", ".18 y=-.06 / .3 y=.3 rx=360 / .3 y=.26 rx=360 / .2 y=-.04 / .15");
        def("roll", ".28 y=.07 ry=180 / .28 y=.02 ry=180");
        def("spin", ".22 y=.04 rz=-360 / .22 y=.04 rz=-360");
        def("catch", ".14 y=-.07 rz=12 / .18 y=.02 rz=-12");
        def("snap", ".12 rz=-35 x=.05 / .22 rz=35");
        def("twist", ".2 rx=40 ry=-50 / .3 rx=-80 ry=100 / .2 rx=40 ry=-50");
        def("rest", ".3");
        // Butterfly
        def("close", ".16 a=90 rz=15 / .16 a=90 b=-90 / .16 b=-90 rz=-15");
        def("open", ".16 b=-90 rz=-20 / .16 b=-90 a=90 / .16 a=90 rz=20");
        def("safe", ".18 a=180 rz=-20 / .18 a=180 rz=20");
        def("bite", ".18 b=-180 rz=20 / .18 b=-180 rz=-20");
        def("fan", ".14 a=180 rz=40 y=.03 / .14 b=-180 rz=-60 / .14 a=180 rz=60 / .14 b=-180 rz=-40");
        def("twin", ".22 a=180 b=-180 y=.08 / .22 a=180 b=-180");
        def("ladder", ".13 a=180 rz=-90 y=.02 / .13 b=-180 rz=-90 y=.05 / .13 a=180 rz=-90 y=.08 / .13 b=-180 rz=-90 y=.04");
        def("chaplin", ".2 a=180 rz=-180 x=-.06 / .2 a=180 b=-180 rz=-180 / .2 b=-180 rz=360");
        def("helix", ".18 a=180 ry=120 y=.05 / .18 b=-180 ry=120 y=.09 / .18 a=180 b=-180 ry=120 y=.04");
        def("air", ".18 a=180 y=-.05 / .25 y=.3 b=-180 rz=-360 / .25 y=.32 a=180 rz=-360 / .22 b=-180 y=-.05");
        def("wave", ".2 a=120 rz=30 / .2 a=-120 b=-120 rz=-60 / .2 b=120 rz=30");
        // Karambit: Drehungen um den Fingerring
        def("twirl", ".18 rz=-360 / .18 rz=-360 / .18 rz=-360");
        def("back", ".22 rz=360 y=.05 / .22 rz=360");
        def("orbit", ".25 x=-.15 ry=180 rz=-360 / .25 y=.08 ry=180 rz=-360");
        def("claw", ".2 rz=140 rx=-30 y=.08 / .3 rz=15 / .2 rz=-155 rx=30");
        def("figure8", ".2 x=-.12 y=.07 rz=-360 ry=40 / .2 x=0 rz=-180 / .2 x=.08 y=.05 rz=360 ry=-40 / .2 rz=180");
    }

    public static final String[] TYPES = {"Butterfly", "Karambit", "Messer"};

    private static final String[][] OPENERS = {
            {"close open", "safe", "bite", "twin", "snap safe"},
            {"spin", "back", "snap", "dip", "claw"},
            {"dip", "tilt", "snap", "raise", "twist"}};
    private static final String[][] MAINS = {
            {"fan", "ladder", "chaplin", "helix", "air", "close roll open", "wave fan", "twin spin twin", "bite aerial safe", "ladder air"},
            {"twirl", "orbit", "figure8", "toss", "claw twirl", "back twirl", "aerial", "roll spin", "figure8 orbit", "twirl toss back"},
            {"toss", "aerial", "roll", "spin", "flip", "toss spin", "twist roll", "aerial catch spin", "roll toss", "spin flip"}};
    private static final String[][] FINISHERS = {
            {"present", "catch", "close present open", "flip", "near"},
            {"present", "catch", "flip", "near", "raise"},
            {"present", "catch", "near", "tilt present", "raise flip"}};

    public static final Anim[][] ALL = new Anim[3][50];

    static {
        for (int type = 0; type < 3; type++) {
            for (int i = 0; i < 50; i++) {
                int main = i % 10, open = i / 10;
                String seq = OPENERS[type][open] + " " + MAINS[type][main] + " "
                        + FINISHERS[type][(main + open * 2) % 5] + " rest";
                ALL[type][i] = build(seq, 0.92f + (i % 4) * 0.06f);
            }
        }
    }

    private static Anim build(String seq, float speed) {
        List<float[]> keys = new ArrayList<>();
        List<Float> times = new ArrayList<>();
        float[] cur = new float[N];
        float time = 0;
        keys.add(cur.clone());
        times.add(0f);
        for (String move : seq.split(" ")) {
            for (String key : MOVES.get(move).split("/")) {
                String[] p = key.trim().split(" ");
                time += Float.parseFloat(p[0]) / speed;
                cur[X] = cur[Y] = cur[Z] = 0;
                for (int i = 1; i < p.length; i++) {
                    String[] kv = p[i].split("=");
                    int c = Arrays.asList(NAMES).indexOf(kv[0]);
                    float val = Float.parseFloat(kv[1]);
                    cur[c] = c < RX ? val : cur[c] + val;
                }
                keys.add(cur.clone());
                times.add(time);
            }
        }
        // Am Ende immer sauber zurück in die Ruheposition (Vielfaches von 360°)
        boolean off = false;
        for (int c = RX; c < N; c++) {
            float home = Math.round(cur[c] / 360f) * 360f;
            off |= home != cur[c];
            cur[c] = home;
        }
        if (off) {
            keys.add(cur.clone());
            times.add(time + 0.3f);
        }
        return new Anim(keys, times);
    }
}
