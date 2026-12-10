
public class NPC {

    String npcId;
    String jmeno;
    String lokalita;
    String prikaz;
    String role;
    String ziskanaPolozka;
    String podminka;

    public NPC(String npcId, String jmeno, String lokalita,
               String prikaz, String role, String ziskanaPolozka,
               String podminka) {

        this.npcId = npcId;
        this.jmeno = jmeno;
        this.lokalita = lokalita;
        this.prikaz = prikaz;
        this.role = role;
        this.ziskanaPolozka = ziskanaPolozka;
        this.podminka = podminka;
    }
}
