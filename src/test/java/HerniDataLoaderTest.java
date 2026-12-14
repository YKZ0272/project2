import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class HerniDataLoaderTest {

    @Test
    void nacteVsechnyTriCsvSouboryAPlatiHlavicku() throws Exception {
        HerniDataLoader loader = new HerniDataLoader();

        assertTrue(loader.nactiLokace().size() >= 7);
        assertTrue(loader.nactiPredmety().size() >= 10);
        assertTrue(loader.nactiNPC().size() >= 5);
        assertFalse(loader.nactiPredmety().stream()
                .anyMatch(predmet -> predmet.getId().equals("predmet_id")));
    }
}
