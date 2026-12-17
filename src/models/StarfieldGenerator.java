package models;

import java.util.Random;

import renderEngine.Loader;

// Proyecto final: miles de estrellas en UNA sola malla (una sola llamada de dibujo).
// Cada estrella es un cuadrito sobre una esfera gigante, orientado hacia el centro.
// Parte de las estrellas se concentran en una franja (la Vía Láctea).
public class StarfieldGenerator {

    public static RawModel generate(Loader loader, int count, float radius, long seed) {
        Random random = new Random(seed);
        float[] vertices = new float[count * 4 * 3];
        float[] normals = new float[count * 4 * 3];
        float[] textureCoords = new float[count * 4 * 2];
        int[] indices = new int[count * 6];

        for (int s = 0; s < count; s++) {
            // 1) dirección de la estrella
            float dx, dy, dz;
            if (random.nextFloat() < 0.45f) {
                // dentro de la franja de la galaxia (cerca del ecuador local)
                double lon = random.nextDouble() * 2 * Math.PI;
                double lat = random.nextGaussian() * 0.12;
                dx = (float) (Math.cos(lat) * Math.cos(lon));
                dy = (float) Math.sin(lat);
                dz = (float) (Math.cos(lat) * Math.sin(lon));
            } else {
                // repartida uniformemente en todo el cielo
                double z = random.nextDouble() * 2 - 1;
                double lon = random.nextDouble() * 2 * Math.PI;
                double r = Math.sqrt(1 - z * z);
                dx = (float) (r * Math.cos(lon));
                dy = (float) z;
                dz = (float) (r * Math.sin(lon));
            }

            // 2) dos vectores perpendiculares (derecha y arriba) para armar el cuadrito
            float rx = -dz, ry = 0, rz = dx;                    // derecha = d x (0,1,0)
            float rl = (float) Math.sqrt(rx * rx + rz * rz);
            if (rl < 1e-4f) { rx = 1; rz = 0; rl = 1; }
            rx /= rl; rz /= rl;
            float ux = ry * dz - rz * dy;                       // arriba = derecha x d
            float uy = rz * dx - rx * dz;
            float uz = rx * dy - ry * dx;

            // 3) tamaño: casi todas pequeñas, muy pocas grandes y brillantes
            float size = radius * (0.004f + 0.012f * (float) Math.pow(random.nextFloat(), 7));

            // 4) color: celda del atlas 2x2 (blanca, azul, amarilla, roja)
            float c = random.nextFloat();
            int cell = c < 0.5f ? 0 : c < 0.72f ? 1 : c < 0.92f ? 2 : 3;
            float u0 = (cell % 2) * 0.5f, v0 = (cell / 2) * 0.5f;

            float cx = dx * radius, cy = dy * radius, cz = dz * radius;
            float[][] corners = { { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, 1 } };
            for (int k = 0; k < 4; k++) {
                int vi = s * 4 + k;
                float a = corners[k][0] * size, b = corners[k][1] * size;
                vertices[vi * 3] = cx + rx * a + ux * b;
                vertices[vi * 3 + 1] = cy + ry * a + uy * b;
                vertices[vi * 3 + 2] = cz + rz * a + uz * b;
                normals[vi * 3] = -dx;
                normals[vi * 3 + 1] = -dy;
                normals[vi * 3 + 2] = -dz;
                textureCoords[vi * 2] = u0 + (corners[k][0] + 1) * 0.25f;
                textureCoords[vi * 2 + 1] = v0 + (1 - corners[k][1]) * 0.25f;
            }
            int base = s * 4;
            indices[s * 6] = base; indices[s * 6 + 1] = base + 1; indices[s * 6 + 2] = base + 2;
            indices[s * 6 + 3] = base; indices[s * 6 + 4] = base + 2; indices[s * 6 + 5] = base + 3;
        }
        return loader.loadToVAO(vertices, textureCoords, normals, indices);
    }
}
