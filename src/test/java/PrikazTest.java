import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PrikazTest {

    @Test
    void rozpoznaZakladniPrikazyAJejichAliasy() {
        assertEquals(Prikaz.NAPOVEDA, Prikaz.najdi("pomoc"));
        assertEquals(Prikaz.SEBER, Prikaz.najdi("vezmi"));
        assertEquals(Prikaz.NACTI, Prikaz.najdi("nacti"));
        assertEquals(Prikaz.NEZNAMY, Prikaz.najdi("neexistuje"));
    }
}
