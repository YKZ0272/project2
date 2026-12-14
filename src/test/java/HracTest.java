import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class HracTest {

    @Test
    void hracSiPredmetPridaPouzeJednou() {
        Hrac hrac = new Hrac();
        Predmet telefon = vytvorTelefon();

        assertTrue(hrac.pridejPredmet(telefon));
        assertFalse(hrac.pridejPredmet(telefon));
        assertTrue(hrac.maPredmet("telefon"));
        assertEquals(1, hrac.getInventar().size());
    }

    @Test
    void auraNeklesnePodNulu() {
        Hrac hrac = new Hrac();

        hrac.ztratAuru(150);

        assertEquals(0, hrac.getAura());
    }

    @Test
    void odchodDomuPrepneHraceNaDruhyDen() {
        Hrac hrac = new Hrac();

        assertTrue(hrac.prejdiDomu());
        assertEquals(2, hrac.getDen());
        assertEquals("hala", hrac.getAktualniLokalita());
        assertFalse(hrac.prejdiDomu());
    }

    private Predmet vytvorTelefon() {
        return new Predmet("telefon", "Telefon", "Telefon hráče", "hrac",
                "Automaticky", false, false, "Volat a fotit", true);
    }
}
