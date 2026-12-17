package textures;

public class ModelTexture {

    private int textureID;

    // Clase 11: propiedades del brillo especular
    private float shineDamper = 1;   // qué tan concentrado es el brillo (más alto = punto más pequeño)
    private float reflectivity = 0;  // qué tanto refleja (0 = mate)

    // Proyecto final: un objeto emisivo (el Sol) brilla con su propia luz y no se sombrea
    private boolean emissive = false;

    // Proyecto final: un objeto "glow" se dibuja con mezcla aditiva (resplandores, colas de cometa,
    // estrellas, cúpula de cristal...). Suma luz a lo que está detrás y no tapa nada.
    private boolean glow = false;

    public ModelTexture(int textureID) {
        this.textureID = textureID;
    }

    public int getTextureID() {
        return textureID;
    }

    public float getShineDamper() { return shineDamper; }
    public void setShineDamper(float shineDamper) { this.shineDamper = shineDamper; }

    public float getReflectivity() { return reflectivity; }
    public void setReflectivity(float reflectivity) { this.reflectivity = reflectivity; }

    public boolean isEmissive() { return emissive; }
    public void setEmissive(boolean emissive) { this.emissive = emissive; }

    public boolean isGlow() { return glow; }
    public void setGlow(boolean glow) { this.glow = glow; }
}
