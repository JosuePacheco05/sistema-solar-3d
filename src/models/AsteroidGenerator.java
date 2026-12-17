package models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import renderEngine.Loader;

// Proyecto final: genera rocas irregulares (asteroides) a partir de una esfera geodésica deformada.
// Cada cara lleva su propia normal (sombreado facetado) para que se vean como roca.
public class AsteroidGenerator {

    public static RawModel generate(Loader loader, long seed) {
        Random random = new Random(seed);

        // 1) Icosaedro
        float t = (float) ((1 + Math.sqrt(5)) / 2);
        List<float[]> verts = new ArrayList<float[]>();
        float[][] base = { { -1, t, 0 }, { 1, t, 0 }, { -1, -t, 0 }, { 1, -t, 0 }, { 0, -1, t }, { 0, 1, t },
                { 0, -1, -t }, { 0, 1, -t }, { t, 0, -1 }, { t, 0, 1 }, { -t, 0, -1 }, { -t, 0, 1 } };
        for (float[] b : base) verts.add(normalize(b));
        List<int[]> faces = new ArrayList<int[]>();
        int[][] f = { { 0, 11, 5 }, { 0, 5, 1 }, { 0, 1, 7 }, { 0, 7, 10 }, { 0, 10, 11 }, { 1, 5, 9 }, { 5, 11, 4 },
                { 11, 10, 2 }, { 10, 7, 6 }, { 7, 1, 8 }, { 3, 9, 4 }, { 3, 4, 2 }, { 3, 2, 6 }, { 3, 6, 8 },
                { 3, 8, 9 }, { 4, 9, 5 }, { 2, 4, 11 }, { 6, 2, 10 }, { 8, 6, 7 }, { 9, 8, 1 } };
        for (int[] face : f) faces.add(face);

        // 2) Subdividir 2 veces (320 caras)
        for (int s = 0; s < 2; s++) {
            Map<Long, Integer> cache = new HashMap<Long, Integer>();
            List<int[]> next = new ArrayList<int[]>();
            for (int[] tri : faces) {
                int a = midpoint(tri[0], tri[1], verts, cache);
                int b = midpoint(tri[1], tri[2], verts, cache);
                int c = midpoint(tri[2], tri[0], verts, cache);
                next.add(new int[] { tri[0], a, c });
                next.add(new int[] { tri[1], b, a });
                next.add(new int[] { tri[2], c, b });
                next.add(new int[] { a, b, c });
            }
            faces = next;
        }

        // 3) Deformar: protuberancias suaves al azar + forma alargada (elipsoide)
        float[][] bumps = new float[7][4];
        for (float[] bump : bumps) {
            float[] dir = normalize(new float[] { (float) random.nextGaussian(), (float) random.nextGaussian(),
                    (float) random.nextGaussian() });
            bump[0] = dir[0]; bump[1] = dir[1]; bump[2] = dir[2];
            bump[3] = (random.nextFloat() - 0.45f) * 0.6f;
        }
        float sx = 0.8f + random.nextFloat() * 0.6f, sy = 0.6f + random.nextFloat() * 0.4f, sz = 0.8f + random.nextFloat() * 0.4f;
        List<float[]> deformed = new ArrayList<float[]>();
        for (float[] v : verts) {
            float r = 1;
            for (float[] bump : bumps) {
                float d = v[0] * bump[0] + v[1] * bump[1] + v[2] * bump[2];
                r += bump[3] * Math.max(0, d) * Math.max(0, d) * Math.max(0, d);
            }
            r += (random.nextFloat() - 0.5f) * 0.12f;    // rugosidad
            deformed.add(new float[] { v[0] * r * sx, v[1] * r * sy, v[2] * r * sz });
        }

        // 4) Armar la malla facetada (3 vértices propios por cara)
        int n = faces.size();
        float[] vertices = new float[n * 9];
        float[] normals = new float[n * 9];
        float[] textureCoords = new float[n * 6];
        int[] indices = new int[n * 3];
        for (int i = 0; i < n; i++) {
            int[] tri = faces.get(i);
            float[] p0 = deformed.get(tri[0]), p1 = deformed.get(tri[1]), p2 = deformed.get(tri[2]);
            float[] e1 = { p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2] };
            float[] e2 = { p2[0] - p0[0], p2[1] - p0[1], p2[2] - p0[2] };
            float[] nrm = normalize(new float[] { e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2],
                    e1[0] * e2[1] - e1[1] * e2[0] });
            float[] us = new float[3];
            for (int k = 0; k < 3; k++) {
                float[] o = verts.get(tri[k]);
                us[k] = (float) (Math.atan2(o[2], o[0]) / (2 * Math.PI) + 0.5);
            }
            // evitar que un triángulo "cruce" la costura de la textura
            float max = Math.max(us[0], Math.max(us[1], us[2]));
            for (int k = 0; k < 3; k++) if (max - us[k] > 0.5f) us[k] += 1;
            for (int k = 0; k < 3; k++) {
                float[] p = deformed.get(tri[k]);
                float[] o = verts.get(tri[k]);
                int vi = i * 3 + k;
                vertices[vi * 3] = p[0]; vertices[vi * 3 + 1] = p[1]; vertices[vi * 3 + 2] = p[2];
                normals[vi * 3] = nrm[0]; normals[vi * 3 + 1] = nrm[1]; normals[vi * 3 + 2] = nrm[2];
                textureCoords[vi * 2] = us[k];
                textureCoords[vi * 2 + 1] = (float) (Math.acos(Math.max(-1, Math.min(1, o[1]))) / Math.PI);
                indices[vi] = vi;
            }
        }
        return loader.loadToVAO(vertices, textureCoords, normals, indices);
    }

    private static int midpoint(int a, int b, List<float[]> verts, Map<Long, Integer> cache) {
        long key = a < b ? ((long) a << 32) | b : ((long) b << 32) | a;
        Integer idx = cache.get(key);
        if (idx != null) return idx;
        float[] p = verts.get(a), q = verts.get(b);
        verts.add(normalize(new float[] { (p[0] + q[0]) / 2, (p[1] + q[1]) / 2, (p[2] + q[2]) / 2 }));
        cache.put(key, verts.size() - 1);
        return verts.size() - 1;
    }

    private static float[] normalize(float[] v) {
        float l = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new float[] { v[0] / l, v[1] / l, v[2] / l };
    }
}
