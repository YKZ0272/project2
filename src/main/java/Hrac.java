import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Hrac {

    private String aktualniLokalita;
    private final List<Predmet> inventar;
    private final Set<String> ziskanePredmety;

    private int den;
    private int aura;
    private boolean klicVracenDoStolu;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
        ziskanePredmety = new LinkedHashSet<>();
        den = 1;
        aura = 100;
        klicVracenDoStolu = false;
    }

    public String getAktualniLokalita() {
        return aktualniLokalita;
    }

    public List<Predmet> getInventar() {
        return Collections.unmodifiableList(inventar);
    }

    public Set<String> getZiskanePredmety() {
        return Collections.unmodifiableSet(ziskanePredmety);
    }

    public int getDen() {
        return den;
    }

    public int getAura() {
        return aura;
    }

    public boolean jeKlicVracenDoStolu() {
        return klicVracenDoStolu;
    }

    public boolean pridejPredmet(Predmet predmet) {
        if (predmet == null || maPredmet(predmet.getId())) {
            return false;
        }

        boolean jdeOVracenyKlic = predmet.getId().equalsIgnoreCase("klic_kabinet")
                && klicVracenDoStolu;

        // Ostatní předměty lze získat jen jednou. Klíč je výjimka:
        // po vrácení do zásuvky ho Denis musí mít možnost znovu sebrat.
        if (maZiskanyPredmet(predmet.getId()) && !jdeOVracenyKlic) {
            return false;
        }

        inventar.add(predmet);
        ziskanePredmety.add(predmet.getId());

        if (jdeOVracenyKlic) {
            klicVracenDoStolu = false;
        }

        System.out.println("Získal jsi: " + predmet.getNazev());
        return true;
    }

    public void odeberPredmet(Predmet predmet) {
        inventar.remove(predmet);
    }

    public boolean maPredmet(String identifikatorNeboNazev) {
        return inventar.stream()
                .anyMatch(predmet -> odpovidaPredmetu(predmet, identifikatorNeboNazev));
    }

    public boolean maZiskanyPredmet(String identifikator) {
        if (identifikator == null) {
            return false;
        }

        String hledany = TextUtils.normalizuj(identifikator);
        return ziskanePredmety.stream()
                .anyMatch(id -> TextUtils.normalizuj(id).equals(hledany));
    }

    public void vypisInventar() {
        System.out.println("Tvůj inventář:");
        if (inventar.isEmpty()) {
            System.out.println("Inventář je prázdný.");
            return;
        }

        inventar.forEach(predmet -> System.out.println("- " + predmet.getNazev()));
    }

    public void ztratAuru(int pocet) {
        aura -= pocet;
        if (aura < 0) {
            aura = 0;
        }

        System.out.println("Ztratil jsi " + pocet + " bodů aury.");
        System.out.println("Aktuální aura: " + aura + "/100");
    }

    public boolean maVyfocenyTest() {
        return maZiskanyPredmet("vyfoceny_test") || maZiskanyPredmet("test");
    }

    public boolean prejdiDomu() {
        if (den >= 2) {
            System.out.println("Druhý den už skončil.");
            return false;
        }

        den = 2;
        aktualniLokalita = "hala";
        return true;
    }

    public void prejdiDoLokace(
            String cilovaLokalita,
            List<Lokace> lokace,
            List<NPC> npc,
            List<Predmet> katalogPredmetu) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);
        Lokace cil = najdiLokaciPodleIdNeboNazvu(lokace, cilovaLokalita);

        if (aktualni == null || cil == null) {
            System.out.println("Tato lokace neexistuje.");
            return;
        }

        if (!aktualni.lzeOpustit(inventar, katalogPredmetu)) {
            return;
        }

        boolean jeSoused = false;
        for (String soused : aktualni.getSousedniLokality().split(";")) {
            if (TextUtils.normalizuj(soused).equals(TextUtils.normalizuj(cil.getLokalitaId()))) {
                jeSoused = true;
                break;
            }
        }

        if (!jeSoused) {
            System.out.println("Tudy se do této místnosti nedostaneš.");
            return;
        }

        if (cil.getLokalitaId().equalsIgnoreCase("kabinet")) {
            if (!maPredmet("klic_kabinet")) {
                System.out.println("Dveře kabinetu jsou zamčené.");
                return;
            }

            if (!cil.jeKabinetOtevren()) {
                System.out.println("Dveře kabinetu jsou zamčené.");
                return;
            }
        }

        if (cil.getLokalitaId().equalsIgnoreCase("zkousejici_trida")) {
            NPC dozorce = najdiNPC(npc, "npc_dozorce");
            if (!cil.lzeVstoupit(dozorce, den, aktualniLokalita)) {
                return;
            }
        }

        aktualniLokalita = cil.getLokalitaId();
        System.out.println("Přesunul ses do lokace: " + cil.getNazev());
    }

    public void vypisDostupneLokace(List<Lokace> lokace) {
        if (!maZiskanyPredmet("skolni_planek")) {
            return;
        }

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);
        if (aktualni == null) {
            return;
        }

        List<String> dostupneLokace = new ArrayList<>();
        for (String soused : aktualni.getSousedniLokality().split(";")) {
            Lokace cil = najdiLokaci(lokace, soused.trim());
            if (cil != null) {
                dostupneLokace.add(cil.getNazev());
            }
        }

        if (!dostupneLokace.isEmpty()) {
            System.out.println("Můžeš jít do: " + String.join(", ", dostupneLokace));
        }
    }

    public void prozkoumej(List<Lokace> lokace, List<Predmet> katalogPredmetu) {
        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);
        if (aktualni == null) {
            System.out.println("Tuto lokaci se nepodařilo najít.");
            return;
        }

        System.out.println();
        System.out.println(aktualni.getNazev());
        System.out.println(aktualni.getPopis());

        if (!maZiskanyPredmet("skolni_planek")) {
            return;
        }

        System.out.println();
        switch (aktualni.getLokalitaId().toLowerCase()) {
            case "hala":
                System.out.println("Objekty v okolí: Odpadkový koš, Recepce, Lavičky");
                break;
            case "toaleta":
                System.out.println("Objekty v okolí: Umyvadla, Toaletní kabinky");
                break;
            case "trida":
                System.out.println("Objekty v okolí: Učitelský stůl, Školní lavice");
                break;
            case "knihovna":
                System.out.println("Objekty v okolí: Knihovní regály, Počítač");
                break;
            case "dvur":
                System.out.println("Objekty v okolí: Lavičky");
                break;
            case "kabinet":
                System.out.println("Objekty v okolí: Stůl");
                break;
            case "zkousejici_trida":
                System.out.println("Objekty v okolí: Učitelský stůl, Zasedací pořádek");
                break;
            default:
                System.out.println("Objekty v okolí: Nic zajímavého tu není.");
        }
    }

    public void seberPredmet(String nazev, List<Predmet> katalogPredmetu) {
        Predmet nalezeny = katalogPredmetu.stream()
                .filter(predmet -> odpovidaPredmetu(predmet, nazev))
                .filter(predmet -> predmet.getVychoziLokalita().equalsIgnoreCase(aktualniLokalita))
                .findFirst()
                .orElse(null);

        if (nalezeny == null || !nalezeny.lzeSebrat()) {
            System.out.println("Tento předmět zde nemůžeš sebrat.");
            return;
        }

        if (!pridejPredmet(nalezeny)) {
            System.out.println("Tento předmět už jsi získal.");
        }
    }

    public void pouzijPredmet(String nazev, List<Lokace> lokace) {
        Predmet predmet = najdiPredmetVInventari(nazev);
        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzij(this, lokace);
    }

    public void pouzijAkciPredmetu(String nazevPredmetu, String akce, List<Predmet> katalogPredmetu) {
        Predmet predmet = najdiPredmetVInventari(nazevPredmetu);
        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzijAkciTelefonu(akce, this, katalogPredmetu);
    }

    public void pouzijPocitac(String akce, List<Predmet> katalogPredmetu) {
        Predmet pocitac = najdiPredmet(katalogPredmetu, "tahak_databaze");
        if (pocitac == null) {
            System.out.println("Počítač nebo databázový tahák nebyl nalezen.");
            return;
        }

        pocitac.pouzijPocitac(akce, this);
    }

    public void pouzijPredmetNaCil(
            String nazevPredmetu,
            String nazevCile,
            List<NPC> npc,
            List<Predmet> katalogPredmetu) {

        Predmet pouzivanyPredmet = najdiPredmetVInventari(nazevPredmetu);
        if (pouzivanyPredmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        NPC postava = npc.stream()
                .filter(osoba -> TextUtils.normalizuj(osoba.getNazev()).equals(TextUtils.normalizuj(nazevCile))
                        || TextUtils.normalizuj(osoba.getNpcId()).equals(TextUtils.normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (postava != null) {
            if (!TextUtils.normalizuj(postava.getLokalita())
                    .equals(TextUtils.normalizuj(nazevAktualniLokace()))) {
                System.out.println("Tato postava tady není.");
                return;
            }

            pouzivanyPredmet.pouzijNaNPC(this, postava);
            return;
        }

        Predmet cilovyPredmet = katalogPredmetu.stream()
                .filter(predmet -> TextUtils.normalizuj(predmet.getNazev()).equals(TextUtils.normalizuj(nazevCile))
                        || TextUtils.normalizuj(predmet.getId()).equals(TextUtils.normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (cilovyPredmet == null || !maPredmet(cilovyPredmet.getId())) {
            System.out.println("Tento cíl nemůžeš použít s daným předmětem.");
            return;
        }

        pouzivanyPredmet.pouzijNaPredmet(this, cilovyPredmet);
    }

    public void vyberMistoZasedacihoPoradku(String pozice, List<Predmet> katalogPredmetu) {
        Predmet poradek = najdiPredmet(katalogPredmetu, "zasedaci_poradek");
        if (poradek == null || !maPredmet("zasedaci_poradek")) {
            System.out.println("Zasedací pořádek nemáš u sebe.");
            return;
        }

        poradek.vyberPoziciZasedacihoPoradku(pozice);
    }

    public void polozPredmet(String nazev, List<Lokace> lokace, List<Predmet> katalogPredmetu) {
        Predmet predmet = najdiPredmetVInventari(nazev);
        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        if (predmet.getId().equalsIgnoreCase("klic_kabinet")) {
            if (!aktualniLokalita.equalsIgnoreCase("trida")) {
                System.out.println("Klíč sem nepatří.");
                return;
            }

            Lokace kabinet = najdiLokaci(lokace, "kabinet");
            if (kabinet != null && kabinet.jeKabinetOtevren()) {
                System.out.println("Kabinet je stále odemčený.");
                return;
            }

            odeberPredmet(predmet);
            klicVracenDoStolu = true;
            System.out.println("Vrátil jsi klíč do zásuvky učitelského stolu.");
            return;
        }

        if (predmet.getId().equalsIgnoreCase("zasedaci_poradek")) {
            if (!aktualniLokalita.equalsIgnoreCase("zkousejici_trida")) {
                System.out.println("Zasedací pořádek sem nepatří.");
                return;
            }

            if (!predmet.maVybranouPozici()) {
                System.out.println("Zasedací pořádek zatím není upravený.");
                return;
            }

            predmet.oznacJakoVraceny();
            odeberPredmet(predmet);
            System.out.println("Vrátil jsi zasedací pořádek do původní zásuvky.");
            return;
        }

        if (predmet.getId().equalsIgnoreCase("telefon")) {
            System.out.println("Telefon nemůžeš odložit.");
            return;
        }

        odeberPredmet(predmet);
        ziskanePredmety.removeIf(id -> id.equalsIgnoreCase(predmet.getId()));
        predmet.polozDoLokace(aktualniLokalita);
        System.out.println("Položil jsi: " + predmet.getNazev());
    }

    public void mluvSNPC(String prikaz, List<NPC> npc, List<Predmet> katalogPredmetu, List<Lokace> lokace) {
        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);
        if (aktualni == null) {
            return;
        }

        String normalizovanyPrikaz = TextUtils.normalizuj(prikaz);
        String hledanaPostava = normalizovanyPrikaz.replaceFirst("^mluv\\s+", "").trim();

        NPC nalezeneNPC = npc.stream()
                .filter(osoba -> TextUtils.normalizuj(osoba.getLokalita())
                        .equals(TextUtils.normalizuj(aktualni.getNazev())))
                .filter(osoba -> {
                    String jmeno = TextUtils.normalizuj(osoba.getNazev());
                    String id = TextUtils.normalizuj(osoba.getNpcId());
                    String prikazNPC = TextUtils.normalizuj(osoba.getPrikaz());
                    String alias = prikazNPC.replaceFirst("^mluv\\s+", "").trim();

                    return jmeno.equals(hledanaPostava)
                            || id.equals(hledanaPostava)
                            || alias.equals(hledanaPostava)
                            || alias.startsWith(hledanaPostava + " ");
                })
                .findFirst()
                .orElse(null);

        if (nalezeneNPC == null) {
            System.out.println("Tady s nikým takovým mluvit nemůžeš.");
            return;
        }

        nalezeneNPC.mluv(this, katalogPredmetu);
    }

    void obnovStav(
            String aktualniLokalita,
            List<Predmet> ulozenyInventar,
            Set<String> ulozenePredmety,
            int den,
            int aura,
            boolean klicVracenDoStolu) {

        this.aktualniLokalita = aktualniLokalita;
        this.inventar.clear();
        this.inventar.addAll(ulozenyInventar);
        this.ziskanePredmety.clear();
        this.ziskanePredmety.addAll(ulozenePredmety);
        this.den = den;
        this.aura = Math.max(0, Math.min(100, aura));
        this.klicVracenDoStolu = klicVracenDoStolu;
    }

    private Predmet najdiPredmetVInventari(String nazev) {
        return inventar.stream()
                .filter(predmet -> odpovidaPredmetu(predmet, nazev))
                .findFirst()
                .orElse(null);
    }

    private Predmet najdiPredmet(List<Predmet> predmety, String id) {
        return predmety.stream()
                .filter(predmet -> predmet.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private NPC najdiNPC(List<NPC> npc, String id) {
        return npc.stream()
                .filter(osoba -> osoba.getNpcId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaci(List<Lokace> lokace, String id) {
        return lokace.stream()
                .filter(mistnost -> mistnost.getLokalitaId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaciPodleIdNeboNazvu(List<Lokace> lokace, String hodnota) {
        return lokace.stream()
                .filter(mistnost -> TextUtils.normalizuj(mistnost.getLokalitaId()).equals(TextUtils.normalizuj(hodnota))
                        || TextUtils.normalizuj(mistnost.getNazev()).equals(TextUtils.normalizuj(hodnota)))
                .findFirst()
                .orElse(null);
    }

    private String nazevAktualniLokace() {
        switch (aktualniLokalita) {
            case "hala": return "Vstupní hala";
            case "toaleta": return "Toaleta";
            case "trida": return "Třída";
            case "knihovna": return "Knihovna";
            case "dvur": return "Dvůr";
            case "kabinet": return "Kabinet";
            case "zkousejici_trida": return "Zkoušející třída";
            default: return "";
        }
    }

    private boolean odpovidaPredmetu(Predmet predmet, String hledanyText) {
        String hledany = TextUtils.normalizuj(hledanyText);
        if (TextUtils.normalizuj(predmet.getId()).equals(hledany)
                || TextUtils.normalizuj(predmet.getNazev()).equals(hledany)) {
            return true;
        }

        return predmet.getId().equalsIgnoreCase("klic_kabinet") && hledany.equals("klic");
    }
}