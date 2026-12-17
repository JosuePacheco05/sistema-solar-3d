package models;

import renderEngine.Loader;

// Proyecto final: genera una malla "de torno" (gira un perfil 2D alrededor del eje Y).
// Con el mismo código salen el platillo del OVNI, la cúpula, las colas de cometa,
// el haz de luz y los discos de resplandor.
public class LatheGenerator {

    /**
     * @param radii    radio de cada punto del perfil (de abajo hacia arriba)
     * @param heights  altura (Y) de cada punto del perfil
     * @param segments cuántas "rebanadas" alrededor del eje
     * Texturas: u = vuelta alrededor del eje (0..1), v = recorrido del perfil (0..1)
     */
    public static RawModel generate(Loader loader, float[] radii, float[] heights, int segments) {
        int n = radii.length;
        float[] vertices = new float[(segments + 1) * n * 3];
        float[] normals = new float[(segments + 1) * n * 3];
        float[] textureCoords = new float[(segments + 1) * n * 2];
        int[] indices = new int[segments * (n - 1) * 6];

        // v proporcional a la longitud del perfil, para que la textura no se estire
        float[] arc = new float[n];
        for (int j = 1; j < n; j++) {
            float dr = radii[j] - radii[j - 1];
            float dy = heights[j] - heights[j - 1];
            arc[j] = arc[j - 1] + (float) Math.sqrt(dr * dr + dy * dy);
        }

        int v = 0;
        for (int i = 0; i <= segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            for (int j = 0; j < n; j++) {
                // tangente del perfil con los vecinos -> normal perpendicular hacia afuera
                int a = Math.max(j - 1, 0), b = Math.min(j + 1, n - 1);
                float tr = radii[b] - radii[a];
                float ty = heights[b] - heights[a];
                float nr = ty, ny = -tr;
                float len = (float) Math.sqrt(nr * nr + ny * ny);
                if (len > 0) { nr /= len; ny /= len; }

                vertices[v * 3] = radii[j] * cos;
                vertices[v * 3 + 1] = heights[j];
                vertices[v * 3 + 2] = -radii[j] * sin;
                normals[v * 3] = nr * cos;
                normals[v * 3 + 1] = ny;
                normals[v * 3 + 2] = -nr * sin;
                textureCoords[v * 2] = (float) i / segments;
                textureCoords[v * 2 + 1] = arc[n - 1] > 0 ? arc[j] / arc[n - 1] : 0;
                v++;
            }
        }

        int p = 0;
        for (int i = 0; i < segments; i++) {
            for (int j = 0; j < n - 1; j++) {
                int a = i * n + j, b = (i + 1) * n + j, c = (i + 1) * n + j + 1, d = i * n + j + 1;
                indices[p++] = a; indices[p++] = b; indices[p++] = c;   // antihorario visto desde afuera
                indices[p++] = a; indices[p++] = c; indices[p++] = d;
            }
        }
        return loader.loadToVAO(vertices, textureCoords, normals, indices);
    }

    // Disco plano de radio 1 (mira hacia +Y). v = distancia al centro -> ideal para resplandores
    public static RawModel generateDisk(Loader loader, int segments) {
        return generate(loader, new float[] { 0f, 0.25f, 0.5f, 0.75f, 1f },
                new float[] { 0f, 0f, 0f, 0f, 0f }, segments);
    }
}
