public abstract class HerniObjekt {

    private final String id;
    private final String nazev;

    protected HerniObjekt(String id, String nazev) {
        this.id = id;
        this.nazev = nazev;
    }

    public String getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }
}
