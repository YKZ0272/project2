
import java.util.ArrayList;
import java.text.Normalizer;
import java.util.Locale;

public class NPC {

    String npcId;
    String jmeno;
    String lokalita;
    String prikaz;
    String role;
    String ziskanaPolozka;
    String podminka;

    private boolean odlakan;
    private boolean uzMluvil;

    public NPC(
            String npcId,
            String jmeno,
            String lokalita,
            String prikaz,
            String role,
            String ziskanaPolozka,
            String podminka) {

        this.npcId = npcId;
        this.jmeno = jmeno;
        this.lokalita = lokalita;
        this.prikaz = prikaz;
        this.role = role;
        this.ziskanaPolozka = ziskanaPolozka;
        this.podminka = podminka;

        this.odlakan = false;
        this.uzMluvil = false;
    }

    public void mluv(Hrac hrac, ArrayList<Predmet> predmety) {

        if (npcId.equalsIgnoreCase("npc_vratna")) {

            Predmet planek = najdiPredmet(predmety, ziskanaPolozka);

            if (planek == null) {
                System.out.println("Školní plánek nebyl nalezen.");
                return;
            }

            if (hrac.maZiskanyPredmet(planek.predmetId)) {
                System.out.println("Vrátná: Jedna mapa ti stačí! Šetříme papírem.");
                return;
            }

            System.out.println(role);
            hrac.pridejPredmet(planek);
            uzMluvil = true;
            return;
        }

        if (npcId.equalsIgnoreCase("npc_dozorce")) {

            if (odlakan) {
                System.out.println("Dozorce: Jenom ještě jednu kapitolu...");
            } else {
                System.out.println(role);
            }

            return;
        }

        if (npcId.equalsIgnoreCase("npc_studenti_knihovna")) {

            if (uzMluvil) {
                System.out.println("Studenti se dál věnují svému učení a nereagují.");
                return;
            }

            System.out.println(role);
            hrac.ztratAuru(10);
            uzMluvil = true;
            return;
        }

        if (npcId.equalsIgnoreCase("npc_studenti_hala")) {

            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (npcId.equalsIgnoreCase("npc_knihovnik")) {

            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (npcId.equalsIgnoreCase("npc_studenti_dvur")) {

            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (npcId.equalsIgnoreCase("npc_studenti_toaleta")
                && uzMluvil) {

            System.out.println("Studenti: Kontakty už máš. Hodně štěstí!");
            return;
        }

        System.out.println(role);

        if (ziskanaPolozka == null || ziskanaPolozka.isBlank()) {
            uzMluvil = true;
            return;
        }

        Predmet novyPredmet = najdiPredmet(predmety, ziskanaPolozka);

        if (novyPredmet == null) {
            System.out.println("Předmět se nepodařilo najít.");
            return;
        }

        if (hrac.maZiskanyPredmet(novyPredmet.predmetId)) {
            System.out.println("Tento předmět už jsi získal.");
            uzMluvil = true;
            return;
        }

        if (hrac.pridejPredmet(novyPredmet)) {
            uzMluvil = true;
        }
    }

    public boolean jeOdlakan() {
        return odlakan;
    }

    public void odlakej() {
        odlakan = true;
    }

    public boolean jeUzMluvil() {
        return uzMluvil;
    }

    private Predmet najdiPredmet(
            ArrayList<Predmet> predmety,
            String hledany) {

        if (hledany == null || hledany.isBlank()) {
            return null;
        }

        String hledanyText = normalizuj(hledany);

        return predmety.stream()
                .filter(p -> normalizuj(p.nazev).equals(hledanyText)
                        || normalizuj(p.predmetId).equals(hledanyText))
                .findFirst()
                .orElse(null);
    }

    private String normalizuj(String text) {

        if (text == null) {
            return "";
        }

        return Normalizer.normalize(
                        text,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .replace('_', ' ')
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
