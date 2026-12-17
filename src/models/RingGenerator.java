package models;

import renderEngine.Loader;

//  genere la malla del anillo de Saturno 
public class RingGenerator {

    public static RawModel generateRing(Loader loader, float innerRadius, float outerRadius, int segments) {
        int vertsPerSide = (segments + 1) * 2;
        float[] vertices = new float[vertsPerSide * 2 * 3];
        float[] normals = new float[vertsPerSide * 2 * 3];
        float[] textureCoords = new float[vertsPerSide * 2 * 2];
        int[] indices = new int[segments * 6 * 2];

        int v = 0;
        for (int side = 0; side < 2; side++) {          // cara de arriba y cara de abajo
            for (int i = 0; i <= segments; i++) {
                double angle = 2 * Math.PI * i / segments;
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                for (int k = 0; k < 2; k++) {           // k = 0 borde interior, k = 1 borde exterior
                    float r = (k == 0) ? innerRadius : outerRadius;
                    vertices[v * 3] = r * cos;
                    vertices[v * 3 + 1] = 0;
                    vertices[v * 3 + 2] = -r * sin;
                    // normal radial (hacia afuera de Saturno): el lado que mira al Sol se ilumina
                    // y el lado opuesto queda oscuro, como si Saturno le hiciera sombra
                    normals[v * 3] = cos;
                    normals[v * 3 + 1] = 0;
                    normals[v * 3 + 2] = -sin;
                    textureCoords[v * 2] = k;            // u: del borde interior (0) al exterior (1)
                    textureCoords[v * 2 + 1] = (float) i / segments;
                    v++;
                }
            }
        }

        int p = 0;
        for (int side = 0; side < 2; side++) {
            int base = side * vertsPerSide;
            for (int i = 0; i < segments; i++) {
                int in0 = base + i * 2, out0 = in0 + 1, in1 = in0 + 2, out1 = in0 + 3;
                if (side == 0) {   // visto desde arriba: orden antihorario
                    indices[p++] = in0; indices[p++] = out0; indices[p++] = out1;
                    indices[p++] = in0; indices[p++] = out1; indices[p++] = in1;
                } else {           // visto desde abajo: orden invertido
                    indices[p++] = in0; indices[p++] = out1; indices[p++] = out0;
                    indices[p++] = in0; indices[p++] = in1; indices[p++] = out1;
                }
            }
        }
        return loader.loadToVAO(vertices, textureCoords, normals, indices);
    }
}
