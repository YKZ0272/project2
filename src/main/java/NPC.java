import java.util.ArrayList;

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

    public void mluv(Hrac hrac, ArrayList<Predmet> predmety) {

        if (npcId.equals("npc_dozorce")) {
            System.out.println("Hlídám, aby se na dvoře nic nestalo. Nemám čas si povídat.");
            return;
        }

        System.out.println(role);

        if (ziskanaPolozka == null || ziskanaPolozka.isBlank()) {
            return;
        }

        Predmet novyPredmet = predmety.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(ziskanaPolozka))
                .findFirst()
                .orElse(null);

        if (novyPredmet == null) {
            System.out.println("Předmět se nepodařilo najít.");
            return;
        }

        if (hrac.maPredmet(novyPredmet.nazev)) {
            System.out.println("Tento předmět už máš.");
            return;
        }

        hrac.inventar.add(novyPredmet);
        System.out.println("Získal jsi: " + novyPredmet.nazev);
    }
}
