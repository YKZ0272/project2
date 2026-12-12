
import java.util.ArrayList;
import java.text.Normalizer;
import java.util.Locale;

public class Predmet {

    String predmetId;
    String nazev;
    String popis;
    String vychoziLokalita;
    String ziskani;
    boolean lzeSebrat;
    boolean spotrebujeSePoPouziti;
    String pouziti;
    boolean nutnyProHru;

    private boolean prohlizecOtevren;
    private boolean cekaNaVyberMista;
    private String vybranaPozice;
    private boolean zasedaciPoradekVracen;

    public Predmet(
            String predmetId,
            String nazev,
            String popis,
            String vychoziLokalita,
            String ziskani,
            boolean lzeSebrat,
            boolean spotrebujeSePoPouziti,
            String pouziti,
            boolean nutnyProHru) {

        this.predmetId = predmetId;
        this.nazev = nazev;
        this.popis = popis;
        this.vychoziLokalita = vychoziLokalita;
        this.ziskani = ziskani;
        this.lzeSebrat = predmetId.equalsIgnoreCase("tahak_databaze")
                ? false : lzeSebrat;
        this.spotrebujeSePoPouziti = spotrebujeSePoPouziti;
        this.pouziti = pouziti;
        this.nutnyProHru = nutnyProHru;

        this.prohlizecOtevren = false;
        this.cekaNaVyberMista = false;
        this.vybranaPozice = "";
        this.zasedaciPoradekVracen = false;
    }

    public void pouzij(Hrac hrac, ArrayList<Lokace> lokace) {

        if (predmetId.equalsIgnoreCase("telefon")) {
            System.out.println("Otevřel jsi telefon. Co chceš udělat?");
            System.out.println("- pouzij telefon na volat");
            System.out.println("- pouzij telefon na fotit");
            return;
        }

        if (predmetId.equalsIgnoreCase("klic_kabinet")) {

            if (!hrac.aktualniLokalita.equalsIgnoreCase("knihovna")) {
                System.out.println("Klíč můžeš použít u dveří kabinetu v knihovně.");
                return;
            }

            Lokace kabinet = najdiLokaci(lokace, "kabinet");

            if (kabinet == null) {
                System.out.println("Kabinet nebyl nalezen.");
                return;
            }

            kabinet.prepniStavKabinetu();

            return;
        }

        if (predmetId.equalsIgnoreCase("zasedaci_poradek")) {
            System.out.println("Na změnu zasedacího pořádku potřebuješ pero.");
            return;
        }

        if (predmetId.equalsIgnoreCase("pero")) {
            System.out.println("Použij pero na zasedací pořádek.");
            return;
        }

        System.out.println(nazev + ": " + pouziti);
    }

    public void pouzijAkciTelefonu(
            String akce,
            Hrac hrac,
            ArrayList<Predmet> katalogPredmetu) {

        if (!predmetId.equalsIgnoreCase("telefon")) {
            System.out.println("Tuto akci lze provést pouze telefonem.");
            return;
        }

        if (akce.equalsIgnoreCase("volat")) {
            zavolejStudentum(hrac, katalogPredmetu);

        } else if (akce.equalsIgnoreCase("fotit")) {
            vyfotPredmet(hrac, katalogPredmetu);

        } else {
            System.out.println("Telefon tuto akci neumí.");
        }
    }

    public void pouzijPocitac(String akce, Hrac hrac) {

        if (!predmetId.equalsIgnoreCase("tahak_databaze")) {
            System.out.println("Tento předmět není počítač.");
            return;
        }

        if (!hrac.aktualniLokalita.equalsIgnoreCase("knihovna")) {
            System.out.println("Počítač se nachází v knihovně.");
            return;
        }

        if (akce == null || akce.isBlank()) {

            System.out.println("Počítač nabízí tyto možnosti:");
            System.out.println("- pouzij pocitac na prohlizec");
            System.out.println("- pouzij pocitac na soubory");

        } else if (akce.equalsIgnoreCase("prohlizec")) {

            prohlizecOtevren = true;

            System.out.println("Otevřel jsi prohlížeč.");
            System.out.println("Našel jsi databázový tahák.");
            System.out.println("Teď ho můžeš vyfotit příkazem 'pouzij telefon na fotit'.");

        } else if (akce.equalsIgnoreCase("soubory")) {

            System.out.println("V souborech se nenachází nic užitečného.");

        } else {

            System.out.println("Tuto možnost počítač nenabízí.");
        }
    }

    private void zavolejStudentum(
            Hrac hrac,
            ArrayList<Predmet> katalogPredmetu) {

        if (!hrac.maPredmet("kontakty_studenti")) {
            System.out.println("Nemáš kontakty na studenty z vyššího ročníku.");
            return;
        }

        if (hrac.maZiskanyPredmet("tahak_programovani")) {
            System.out.println("Tahák programování už jsi získal.");
            return;
        }

        Predmet tahak = najdiPredmet(
                katalogPredmetu,
                "tahak_programovani"
        );

        if (tahak == null) {
            System.out.println("Tahák programování nebyl nalezen.");
            return;
        }

        System.out.println("Voláš studentům z vyššího ročníku...");

        if (hrac.pridejPredmet(tahak)) {
            System.out.println("Studenti ti poslali tahák programování!");
        }
    }

    private void vyfotPredmet(
            Hrac hrac,
            ArrayList<Predmet> katalogPredmetu) {

        if (hrac.aktualniLokalita.equalsIgnoreCase("knihovna")) {

            Predmet tahakDatabaze = najdiPredmet(
                    katalogPredmetu,
                    "tahak_databaze"
            );

            if (tahakDatabaze == null) {
                System.out.println("Databázový tahák nebyl nalezen.");
                return;
            }

            if (!tahakDatabaze.prohlizecOtevren) {
                System.out.println("Nejdřív otevři prohlížeč na počítači a zobraz databázový tahák.");
                return;
            }

            if (hrac.maZiskanyPredmet("tahak_databaze")) {
                System.out.println("Databázový tahák už máš vyfocený.");
                return;
            }

            System.out.println("Vyfotil jsi databázový tahák na obrazovce počítače.");
            hrac.pridejPredmet(tahakDatabaze);
            return;
        }

        if (hrac.aktualniLokalita.equalsIgnoreCase("kabinet")) {

            if (hrac.maZiskanyPredmet("vyfoceny_test")) {
                System.out.println("Test už máš vyfocený.");
                return;
            }

            Predmet test = najdiPredmet(katalogPredmetu, "test");
            Predmet vyfocenyTest = najdiPredmet(
                    katalogPredmetu,
                    "vyfoceny_test"
            );

            if (test == null || vyfocenyTest == null) {
                System.out.println("Test nebo fotografie testu nebyly nalezeny v katalogu předmětů.");
                return;
            }

            if (!hrac.pridejPredmet(test)) {
                System.out.println("Zadání testu už máš zaznamenané.");
                return;
            }

            hrac.odeberPredmet(test);

            if (!hrac.pridejPredmet(vyfocenyTest)) {
                System.out.println("Fotografii testu se nepodařilo uložit.");
                return;
            }

            System.out.println("Vytáhl jsi telefon a vyfotil zadání testu.");
            System.out.println("Fotografie testu je uložená v inventáři.");
            return;
        }

        System.out.println("Tady není nic, co bys mohl telefonem vyfotit.");
    }

    public void pouzijNaNPC(Hrac hrac, NPC npc) {

        if (!predmetId.equalsIgnoreCase("kniha_fantasy")
                || !npc.npcId.equalsIgnoreCase("npc_dozorce")) {

            System.out.println("Tento předmět na tuto postavu použít nemůžeš.");
            return;
        }

        if (!hrac.aktualniLokalita.equalsIgnoreCase("dvur")) {
            System.out.println("Dozorce je na dvoře.");
            return;
        }

        if (npc.jeOdlakan()) {
            System.out.println("Dozorce už je zabraný do čtení.");
            return;
        }

        npc.odlakej();
        hrac.odeberPredmet(this);

        System.out.println("Předal jsi dozorci fantasy knihu.");
        System.out.println("Dozorce se okamžitě začetl a zapomněl na své povinnosti.");
        System.out.println("Cesta do zkoušející třídy je volná!");
    }

    public void pouzijNaPredmet(Hrac hrac, Predmet cil) {

        if (!predmetId.equalsIgnoreCase("pero")
                || !cil.predmetId.equalsIgnoreCase("zasedaci_poradek")) {

            System.out.println("Tyto předměty spolu nemůžeš použít.");
            return;
        }

        if (!hrac.aktualniLokalita.equalsIgnoreCase("zkousejici_trida")) {
            System.out.println("Zasedací pořádek můžeš upravit pouze ve zkoušející třídě.");
            return;
        }

        if (cil.cekaNaVyberMista || !cil.vybranaPozice.isBlank()) {
            System.out.println("Místo už jsi vybral. Vrať zasedací pořádek příkazem 'poloz zasedaci poradek'.");
            return;
        }

        cil.cekaNaVyberMista = true;

        System.out.println("Kam chceš přesunout své místo?");
        System.out.println("Napiš: zvol misto predni, zvol misto prostredni nebo zvol misto zadni.");
    }

    public boolean vyberPoziciZasedacihoPoradku(String pozice) {

        if (!cekaNaVyberMista) {
            System.out.println("Nejdřív použij pero na zasedací pořádek.");
            return false;
        }

        String vyber = normalizuj(pozice);

        if (vyber.equals("predni")) {
            vybranaPozice = "predni";

        } else if (vyber.equals("prostredni")) {
            vybranaPozice = "prostredni";

        } else if (vyber.equals("zadni")) {
            vybranaPozice = "zadni";

        } else {
            System.out.println("Vyber přední, prostřední nebo zadní místo.");
            return false;
        }

        cekaNaVyberMista = false;

        System.out.println("Zvolil jsi místo: " + vybranaPozice + ".");

        if (vybranaPozice.equals("predni")) {
            System.out.println("Dobrá volba. Učitelé stojí vzadu.");
        } else {
            System.out.println("To není nejvýhodnější místo. Učitelé tě mohou snadno vidět.");
        }

        return true;
    }

    public boolean jeSpravneZmenenAVracen() {
        return vybranaPozice.equals("predni") && zasedaciPoradekVracen;
    }

    public boolean maVybranouPozici() {
        return !vybranaPozice.isBlank();
    }

    public void oznacJakoVraceny() {
        zasedaciPoradekVracen = true;
    }

    public boolean jeZasedaciPoradekVracen() {
        return zasedaciPoradekVracen;
    }

    private static Predmet najdiPredmet(
            ArrayList<Predmet> predmety,
            String id) {

        return predmety.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private static Lokace najdiLokaci(
            ArrayList<Lokace> lokace,
            String id) {

        return lokace.stream()
                .filter(l -> l.lokalitaId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private String normalizuj(String text) {

        return Normalizer.normalize(
                        text.toLowerCase(Locale.ROOT),
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .trim();
    }
}
