import java.util.List;
import java.util.Optional;

public class Predmet extends HerniObjekt {

    private final String popis;
    private String vychoziLokalita;
    private final String ziskani;
    private boolean lzeSebrat;
    private final boolean spotrebujeSePoPouziti;
    private final String pouziti;
    private final boolean nutnyProHru;

    private boolean prohlizecOtevren;
    private boolean cekaNaVyberMista;
    private PoziceZasedacihoPoradku vybranaPozice;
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

        super(predmetId, nazev);
        this.popis = popis;
        this.vychoziLokalita = vychoziLokalita;
        this.ziskani = ziskani;
        this.lzeSebrat = "tahak_databaze".equalsIgnoreCase(predmetId) ? false : lzeSebrat;
        this.spotrebujeSePoPouziti = spotrebujeSePoPouziti;
        this.pouziti = pouziti;
        this.nutnyProHru = nutnyProHru;
        this.prohlizecOtevren = false;
        this.cekaNaVyberMista = false;
        this.vybranaPozice = null;
        this.zasedaciPoradekVracen = false;
    }

    public String getPopis() {
        return popis;
    }

    public String getVychoziLokalita() {
        return vychoziLokalita;
    }

    public String getZiskani() {
        return ziskani;
    }

    public boolean lzeSebrat() {
        return lzeSebrat;
    }

    void polozDoLokace(String lokalita) {
        this.vychoziLokalita = lokalita;
        this.lzeSebrat = true;
    }

    public boolean isSpotrebujeSePoPouziti() {
        return spotrebujeSePoPouziti;
    }

    public String getPouziti() {
        return pouziti;
    }

    public boolean jeNutnyProHru() {
        return nutnyProHru;
    }

    public boolean jeProhlizecOtevren() {
        return prohlizecOtevren;
    }

    public boolean cekaNaVyberMista() {
        return cekaNaVyberMista;
    }

    public PoziceZasedacihoPoradku getVybranaPozice() {
        return vybranaPozice;
    }

    public void pouzij(Hrac hrac, List<Lokace> lokace) {
        if (getId().equalsIgnoreCase("telefon")) {
            System.out.println("Otevřel jsi telefon. Co chceš udělat?");
            System.out.println("- pouzij telefon na volat");
            System.out.println("- pouzij telefon na fotit");
            return;
        }

        if (getId().equalsIgnoreCase("klic_kabinet")) {
            if (!hrac.getAktualniLokalita().equalsIgnoreCase("knihovna")) {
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

        if (getId().equalsIgnoreCase("zasedaci_poradek")) {
            System.out.println("Na změnu zasedacího pořádku potřebuješ pero.");
            return;
        }

        if (getId().equalsIgnoreCase("pero")) {
            System.out.println("Použij pero na zasedací pořádek.");
            return;
        }

        System.out.println(getNazev() + ": " + pouziti);
    }

    public void pouzijAkciTelefonu(String akce, Hrac hrac, List<Predmet> katalogPredmetu) {
        if (!getId().equalsIgnoreCase("telefon")) {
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
        if (!getId().equalsIgnoreCase("tahak_databaze")) {
            System.out.println("Tento předmět není počítač.");
            return;
        }

        if (!hrac.getAktualniLokalita().equalsIgnoreCase("knihovna")) {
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

    private void zavolejStudentum(Hrac hrac, List<Predmet> katalogPredmetu) {
        if (!hrac.maPredmet("kontakty_studenti")) {
            System.out.println("Nemáš kontakty na studenty z vyššího ročníku.");
            return;
        }

        if (hrac.maZiskanyPredmet("tahak_programovani")) {
            System.out.println("Tahák programování už jsi získal.");
            return;
        }

        Predmet tahak = najdiPredmet(katalogPredmetu, "tahak_programovani");
        if (tahak == null) {
            System.out.println("Tahák programování nebyl nalezen.");
            return;
        }

        System.out.println("Voláš studentům z vyššího ročníku...");
        if (hrac.pridejPredmet(tahak)) {
            System.out.println("Studenti ti poslali tahák programování!");
        }
    }

    private void vyfotPredmet(Hrac hrac, List<Predmet> katalogPredmetu) {
        if (hrac.getAktualniLokalita().equalsIgnoreCase("knihovna")) {
            Predmet tahakDatabaze = najdiPredmet(katalogPredmetu, "tahak_databaze");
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

        if (hrac.getAktualniLokalita().equalsIgnoreCase("kabinet")) {
            if (hrac.maZiskanyPredmet("vyfoceny_test")) {
                System.out.println("Test už máš vyfocený.");
                return;
            }

            Predmet test = najdiPredmet(katalogPredmetu, "test");
            Predmet vyfocenyTest = najdiPredmet(katalogPredmetu, "vyfoceny_test");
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
        if (!getId().equalsIgnoreCase("kniha_fantasy")
                || !npc.getNpcId().equalsIgnoreCase("npc_dozorce")) {
            System.out.println("Tento předmět na tuto postavu použít nemůžeš.");
            return;
        }

        if (!hrac.getAktualniLokalita().equalsIgnoreCase("dvur")) {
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
        if (!getId().equalsIgnoreCase("pero")
                || !cil.getId().equalsIgnoreCase("zasedaci_poradek")) {
            System.out.println("Tyto předměty spolu nemůžeš použít.");
            return;
        }

        if (!hrac.getAktualniLokalita().equalsIgnoreCase("zkousejici_trida")) {
            System.out.println("Zasedací pořádek můžeš upravit pouze ve zkoušející třídě.");
            return;
        }

        if (cil.cekaNaVyberMista || cil.vybranaPozice != null) {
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

        Optional<PoziceZasedacihoPoradku> vyber = PoziceZasedacihoPoradku.zTextu(pozice);
        if (!vyber.isPresent()) {
            System.out.println("Vyber přední, prostřední nebo zadní místo.");
            return false;
        }

        vybranaPozice = vyber.get();
        cekaNaVyberMista = false;
        System.out.println("Zvolil jsi místo: " + vybranaPozice.getText() + ".");

        if (vybranaPozice == PoziceZasedacihoPoradku.PREDNI) {
            System.out.println("Dobrá volba. Učitelé stojí vzadu.");
        } else {
            System.out.println("To není nejvýhodnější místo. Učitelé tě mohou snadno vidět.");
        }

        return true;
    }

    public boolean jeSpravneZmenenAVracen() {
        return vybranaPozice == PoziceZasedacihoPoradku.PREDNI && zasedaciPoradekVracen;
    }

    public boolean maVybranouPozici() {
        return vybranaPozice != null;
    }

    public void oznacJakoVraceny() {
        zasedaciPoradekVracen = true;
    }

    public boolean jeZasedaciPoradekVracen() {
        return zasedaciPoradekVracen;
    }

    void obnovStav(
            String vychoziLokalita,
            boolean lzeSebrat,
            boolean prohlizecOtevren,
            boolean cekaNaVyberMista,
            String vybranaPozice,
            boolean zasedaciPoradekVracen) {

        this.vychoziLokalita = vychoziLokalita;
        this.lzeSebrat = lzeSebrat;
        this.prohlizecOtevren = prohlizecOtevren;
        this.cekaNaVyberMista = cekaNaVyberMista;
        this.vybranaPozice = PoziceZasedacihoPoradku.zTextu(vybranaPozice).orElse(null);
        this.zasedaciPoradekVracen = zasedaciPoradekVracen;
    }

    private Predmet najdiPredmet(List<Predmet> predmety, String id) {
        return predmety.stream()
                .filter(predmet -> predmet.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaci(List<Lokace> lokace, String id) {
        return lokace.stream()
                .filter(lokaceItem -> lokaceItem.getLokalitaId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
}
