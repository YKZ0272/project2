import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UlozeniHryTest {

    @TempDir
    Path docasnaSlozka;

    @Test
    void uloziANacteDynamickyStavHry() throws Exception {
        HerniDataLoader loader = new HerniDataLoader();
        List<Lokace> lokace = loader.nactiLokace();
        List<Predmet> predmety = loader.nactiPredmety();
        List<NPC> npc = loader.nactiNPC();
        Hrac hrac = new Hrac();

        Predmet telefon = najdiPredmet(predmety, "telefon");
        Predmet matematika = najdiPredmet(predmety, "tahak_matematika");
        hrac.obnovStav("knihovna", Arrays.asList(telefon, matematika),
                new HashSet<>(Arrays.asList("telefon", "tahak_matematika", "kniha_fantasy")),
                2, 65, true);

        najdiLokaci(lokace, "kabinet").prepniStavKabinetu();
        najdiNPC(npc, "npc_dozorce").odlakej();
        najdiPredmet(predmety, "tahak_databaze")
                .obnovStav("knihovna", false, true, false, "", false);
        najdiPredmet(predmety, "zasedaci_poradek")
                .obnovStav("zkousejici_trida", true, false, false, "predni", true);

        UlozeniHry ulozeni = new UlozeniHry(docasnaSlozka.resolve("hra.properties"));
        ulozeni.uloz(hrac, lokace, predmety, npc, true);

        Hrac nactenyHrac = new Hrac();
        List<Lokace> nacteneLokace = loader.nactiLokace();
        List<Predmet> nactenePredmety = loader.nactiPredmety();
        List<NPC> nacteneNpc = loader.nactiNPC();

        Optional<Boolean> vysledek = ulozeni.nacti(
                nactenyHrac, nacteneLokace, nactenePredmety, nacteneNpc);

        assertTrue(vysledek.isPresent());
        assertTrue(vysledek.get());
        assertEquals("knihovna", nactenyHrac.getAktualniLokalita());
        assertEquals(2, nactenyHrac.getDen());
        assertEquals(65, nactenyHrac.getAura());
        assertTrue(nactenyHrac.jeKlicVracenDoStolu());
        assertTrue(nactenyHrac.maPredmet("tahak_matematika"));
        assertFalse(nactenyHrac.maPredmet("kniha_fantasy"));
        assertTrue(nactenyHrac.maZiskanyPredmet("kniha_fantasy"));
        assertTrue(najdiLokaci(nacteneLokace, "kabinet").jeKabinetOtevren());
        assertTrue(najdiNPC(nacteneNpc, "npc_dozorce").jeOdlakan());
        assertTrue(najdiPredmet(nactenePredmety, "tahak_databaze").jeProhlizecOtevren());
        assertTrue(najdiPredmet(nactenePredmety, "zasedaci_poradek").jeSpravneZmenenAVracen());
    }

    @Test
    void priNeexistujicimSouboruVratiPrazdnyVysledek() throws Exception {
        UlozeniHry ulozeni = new UlozeniHry(docasnaSlozka.resolve("neni.properties"));
        HerniDataLoader loader = new HerniDataLoader();

        Optional<Boolean> vysledek = ulozeni.nacti(
                new Hrac(), loader.nactiLokace(), loader.nactiPredmety(), loader.nactiNPC());

        assertFalse(vysledek.isPresent());
    }

    private Predmet najdiPredmet(List<Predmet> predmety, String id) {
        return predmety.stream().filter(p -> p.getId().equals(id)).findFirst().orElseThrow();
    }

    private Lokace najdiLokaci(List<Lokace> lokace, String id) {
        return lokace.stream().filter(l -> l.getId().equals(id)).findFirst().orElseThrow();
    }

    private NPC najdiNPC(List<NPC> npc, String id) {
        return npc.stream().filter(n -> n.getId().equals(id)).findFirst().orElseThrow();
    }
}
