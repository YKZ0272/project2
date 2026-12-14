
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

public class Hrac {

    String aktualniLokalita;
    ArrayList<Predmet> inventar;

    private ArrayList<String> ziskanePredmety;
    private int den;
    private int aura;
    private boolean klicVracenDoStolu;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
        ziskanePredmety = new ArrayList<>();
        den = 1;
        aura = 100;
        klicVracenDoStolu = false;
    }

    public boolean pridejPredmet(Predmet predmet) {

        if (predmet == null || maZiskanyPredmet(predmet.predmetId)) {
            return false;
        }

        inventar.add(predmet);
        ziskanePredmety.add(predmet.predmetId);

        System.out.println("Získal jsi: " + predmet.nazev);
        return true;
    }

    public void odeberPredmet(Predmet predmet) {
        inventar.remove(predmet);
    }

    public boolean maPredmet(String identifikatorNeboNazev) {

        return inventar.stream()
                .anyMatch(p -> odpovidaPredmetu(p, identifikatorNeboNazev));
    }

    public boolean maZiskanyPredmet(String identifikator) {

        if (identifikator == null) {
            return false;
        }

        return ziskanePredmety.stream()
                .anyMatch(id -> normalizuj(id).equals(normalizuj(identifikator)));
    }

    public void vypisInventar() {

        System.out.println("Tvůj inventář:");

        if (inventar.isEmpty()) {
            System.out.println("Inventář je prázdný.");
            return;
        }

        for (Predmet predmet : inventar) {
            System.out.println("- " + predmet.nazev);
        }
    }

    public void ztratAuru(int pocet) {

        aura -= pocet;

        if (aura < 0) {
            aura = 0;
        }

        System.out.println("Ztratil jsi " + pocet + " bodů aury.");
        System.out.println("Aktuální aura: " + aura + "/100");
    }

    public int getAura() {
        return aura;
    }

    public int getDen() {
        return den;
    }

    public boolean jeKlicVracenDoStolu() {
        return klicVracenDoStolu;
    }

    public boolean maVyfocenyTest() {
        return maZiskanyPredmet("vyfoceny_test")
                || maZiskanyPredmet("test");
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
            ArrayList<Lokace> lokace,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu) {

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

        for (String soused : aktualni.sousedniLokality.split(";")) {

            if (normalizuj(soused).equals(normalizuj(cil.lokalitaId))) {
                jeSoused = true;
                break;
            }
        }

        if (!jeSoused) {
            System.out.println("Tudy se do této místnosti nedostaneš.");
            return;
        }

        if (cil.lokalitaId.equalsIgnoreCase("kabinet")) {

            if (!maPredmet("klic_kabinet")) {
                System.out.println("Dveře kabinetu jsou zamčené.");
                return;
            }

            if (!cil.jeKabinetOtevren()) {
                System.out.println("Dveře kabinetu jsou zamčené.");
                return;
            }
        }

        if (cil.lokalitaId.equalsIgnoreCase("zkousejici_trida")) {

            NPC dozorce = najdiNPC(npc, "npc_dozorce");

            if (!cil.lzeVstoupit(dozorce, den, aktualniLokalita)) {
                return;
            }
        }

        aktualniLokalita = cil.lokalitaId;

        System.out.println("Přesunul ses do lokace: " + cil.nazev);
    }

    public void vypisDostupneLokace(ArrayList<Lokace> lokace) {

        if (!maZiskanyPredmet("skolni_planek")) {
            return;
        }

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            return;
        }

        ArrayList<String> dostupneLokace = new ArrayList<>();

        for (String soused : aktualni.sousedniLokality.split(";")) {

            Lokace cil = najdiLokaci(lokace, soused.trim());

            if (cil != null) {
                dostupneLokace.add(cil.nazev);
            }
        }

        if (!dostupneLokace.isEmpty()) {
            System.out.println("Můžeš jít do: " + String.join(", ", dostupneLokace));
        }
    }

    public void prozkoumej(
            ArrayList<Lokace> lokace,
            ArrayList<Predmet> katalogPredmetu) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            System.out.println("Tuto lokaci se nepodařilo najít.");
            return;
        }

        System.out.println();
        System.out.println(aktualni.nazev);
        System.out.println(aktualni.popis);

        if (!maZiskanyPredmet("skolni_planek")) {
            return;
        }

        System.out.println();

        switch (aktualni.lokalitaId.toLowerCase(Locale.ROOT)) {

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

    public void seberPredmet(
            String nazev,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet nalezeny = katalogPredmetu.stream()
                .filter(p -> odpovidaPredmetu(p, nazev))
                .filter(p -> p.vychoziLokalita.equalsIgnoreCase(aktualniLokalita))
                .findFirst()
                .orElse(null);

        if (nalezeny == null || !nalezeny.lzeSebrat) {
            System.out.println("Tento předmět zde nemůžeš sebrat.");
            return;
        }

        if (maZiskanyPredmet(nalezeny.predmetId)) {
            System.out.println("Tento předmět už jsi získal.");
            return;
        }

        pridejPredmet(nalezeny);
    }

    public void pouzijPredmet(String nazev, ArrayList<Lokace> lokace) {

        Predmet predmet = najdiPredmetVInventari(nazev);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzij(this, lokace);
    }

    public void pouzijAkciPredmetu(
            String nazevPredmetu,
            String akce,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet predmet = najdiPredmetVInventari(nazevPredmetu);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzijAkciTelefonu(akce, this, katalogPredmetu);
    }

    public void pouzijPocitac(
            String akce,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet pocitac = najdiPredmet(
                katalogPredmetu,
                "tahak_databaze"
        );

        if (pocitac == null) {
            System.out.println("Počítač nebo databázový tahák nebyl nalezen.");
            return;
        }

        pocitac.pouzijPocitac(akce, this);
    }

    public void pouzijPredmetNaCil(
            String nazevPredmetu,
            String nazevCile,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet pouzivanyPredmet = najdiPredmetVInventari(nazevPredmetu);

        if (pouzivanyPredmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        NPC postava = npc.stream()
                .filter(n -> normalizuj(n.jmeno).equals(normalizuj(nazevCile))
                        || normalizuj(n.npcId).equals(normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (postava != null) {

            if (!normalizuj(postava.lokalita).equals(normalizuj(nazevAktualniLokace()))) {
                System.out.println("Tato postava tady není.");
                return;
            }

            pouzivanyPredmet.pouzijNaNPC(this, postava);
            return;
        }

        Predmet cilovyPredmet = katalogPredmetu.stream()
                .filter(p -> normalizuj(p.nazev).equals(normalizuj(nazevCile))
                        || normalizuj(p.predmetId).equals(normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (cilovyPredmet == null || !maPredmet(cilovyPredmet.predmetId)) {
            System.out.println("Tento cíl nemůžeš použít s daným předmětem.");
            return;
        }

        pouzivanyPredmet.pouzijNaPredmet(this, cilovyPredmet);
    }

    public void vyberMistoZasedacihoPoradku(
            String pozice,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet poradek = najdiPredmet(
                katalogPredmetu,
                "zasedaci_poradek"
        );

        if (poradek == null || !maPredmet("zasedaci_poradek")) {
            System.out.println("Zasedací pořádek nemáš u sebe.");
            return;
        }

        poradek.vyberPoziciZasedacihoPoradku(pozice);
    }

    public void polozPredmet(
            String nazev,
            ArrayList<Lokace> lokace,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet predmet = najdiPredmetVInventari(nazev);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        if (predmet.predmetId.equalsIgnoreCase("klic_kabinet")) {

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

        if (predmet.predmetId.equalsIgnoreCase("zasedaci_poradek")) {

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

        if (predmet.predmetId.equalsIgnoreCase("telefon")) {
            System.out.println("Telefon nemůžeš odložit.");
            return;
        }

        odeberPredmet(predmet);

        ziskanePredmety.removeIf(
                id -> id.equalsIgnoreCase(predmet.predmetId)
        );

        predmet.vychoziLokalita = aktualniLokalita;
        predmet.lzeSebrat = true;

        System.out.println("Položil jsi: " + predmet.nazev);
    }

    public void mluvSNPC(
            String prikaz,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu,
            ArrayList<Lokace> lokace) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            return;
        }

        String normalizovanyPrikaz = normalizuj(prikaz);

        String hledanaPostava = normalizovanyPrikaz
                .replaceFirst("^mluv\\s+", "")
                .trim();

        NPC nalezeneNPC = npc.stream()
                .filter(n -> normalizuj(n.lokalita).equals(normalizuj(aktualni.nazev)))
                .filter(n -> {

                    String jmeno = normalizuj(n.jmeno);
                    String id = normalizuj(n.npcId);
                    String prikazNPC = normalizuj(n.prikaz);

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

    private Predmet najdiPredmetVInventari(String nazev) {

        return inventar.stream()
                .filter(p -> odpovidaPredmetu(p, nazev))
                .findFirst()
                .orElse(null);
    }

    private Predmet najdiPredmet(
            ArrayList<Predmet> predmety,
            String id) {

        return predmety.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private NPC najdiNPC(ArrayList<NPC> npc, String id) {

        return npc.stream()
                .filter(n -> n.npcId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaci(ArrayList<Lokace> lokace, String id) {

        return lokace.stream()
                .filter(l -> l.lokalitaId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaciPodleIdNeboNazvu(
            ArrayList<Lokace> lokace,
            String hodnota) {

        return lokace.stream()
                .filter(l -> normalizuj(l.lokalitaId).equals(normalizuj(hodnota))
                        || normalizuj(l.nazev).equals(normalizuj(hodnota)))
                .findFirst()
                .orElse(null);
    }

    private String nazevAktualniLokace() {

        switch (aktualniLokalita) {
            case "hala":
                return "Vstupní hala";
            case "toaleta":
                return "Toaleta";
            case "trida":
                return "Třída";
            case "knihovna":
                return "Knihovna";
            case "dvur":
                return "Dvůr";
            case "kabinet":
                return "Kabinet";
            case "zkousejici_trida":
                return "Zkoušející třída";
            default:
                return "";
        }
    }

    private boolean odpovidaPredmetu(
            Predmet predmet,
            String hledanyText) {

        String hledany = normalizuj(hledanyText);

        if (normalizuj(predmet.predmetId).equals(hledany)
                || normalizuj(predmet.nazev).equals(hledany)) {
            return true;
        }

        return predmet.predmetId.equalsIgnoreCase("klic_kabinet")
                && hledany.equals("klic");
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
