import java.util.List;

public class NPC extends HerniObjekt {

    private final String lokalita;
    private final String prikaz;
    private final String role;
    private final String ziskanaPolozka;
    private final String podminka;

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

        super(npcId, jmeno);
        this.lokalita = lokalita;
        this.prikaz = prikaz;
        this.role = role;
        this.ziskanaPolozka = ziskanaPolozka;
        this.podminka = podminka;
        this.odlakan = false;
        this.uzMluvil = false;
    }

    public String getNpcId() {
        return getId();
    }

    public String getLokalita() {
        return lokalita;
    }

    public String getPrikaz() {
        return prikaz;
    }

    public String getRole() {
        return role;
    }

    public String getZiskanaPolozka() {
        return ziskanaPolozka;
    }

    public String getPodminka() {
        return podminka;
    }

    public void mluv(Hrac hrac, List<Predmet> predmety) {
        if (getNpcId().equalsIgnoreCase("npc_vratna")) {
            Predmet planek = najdiPredmet(predmety, ziskanaPolozka);

            if (planek == null) {
                System.out.println("Školní plánek nebyl nalezen.");
                return;
            }

            if (hrac.maZiskanyPredmet(planek.getId())) {
                System.out.println("Vrátná: Jedna mapa ti stačí! Šetříme papírem.");
                return;
            }

            System.out.println(role);
            hrac.pridejPredmet(planek);
            uzMluvil = true;
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_dozorce")) {
            if (odlakan) {
                System.out.println("Dozorce: Jenom ještě jednu kapitolu...");
            } else {
                System.out.println(role);
            }
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_studenti_knihovna")) {
            if (uzMluvil) {
                System.out.println("Studenti se dál věnují svému učení a nereagují.");
                return;
            }

            System.out.println(role);
            hrac.ztratAuru(10);
            uzMluvil = true;
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_studenti_hala")) {
            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_knihovnik")) {
            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_studenti_dvur")) {
            System.out.println(role);
            uzMluvil = true;
            return;
        }

        if (getNpcId().equalsIgnoreCase("npc_studenti_toaleta") && uzMluvil) {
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

        if (hrac.maZiskanyPredmet(novyPredmet.getId())) {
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

    void obnovStav(boolean odlakan, boolean uzMluvil) {
        this.odlakan = odlakan;
        this.uzMluvil = uzMluvil;
    }

    private Predmet najdiPredmet(List<Predmet> predmety, String hledany) {
        if (hledany == null || hledany.isBlank()) {
            return null;
        }

        String hledanyText = TextUtils.normalizuj(hledany);

        return predmety.stream()
                .filter(predmet -> TextUtils.normalizuj(predmet.getNazev()).equals(hledanyText)
                        || TextUtils.normalizuj(predmet.getId()).equals(hledanyText))
                .findFirst()
                .orElse(null);
    }
}
