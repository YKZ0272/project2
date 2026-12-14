import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

public class UlozeniHry {

    private static final int VERZE_ULOZENI = 1;
    private final Path cesta;

    public UlozeniHry() {
        this(Path.of("saves", "cheat-or-repeat.properties"));
    }

    public UlozeniHry(Path cesta) {
        this.cesta = cesta;
    }

    public Path getCesta() {
        return cesta;
    }

    public void uloz(
            Hrac hrac,
            List<Lokace> lokace,
            List<Predmet> predmety,
            List<NPC> npc,
            boolean tahakMatematikaOdhalen) throws IOException {

        Properties data = new Properties();
        data.setProperty("verze", String.valueOf(VERZE_ULOZENI));
        data.setProperty("hra.tahakMatematikaOdhalen", String.valueOf(tahakMatematikaOdhalen));

        data.setProperty("hrac.aktualniLokalita", hrac.getAktualniLokalita());
        data.setProperty("hrac.den", String.valueOf(hrac.getDen()));
        data.setProperty("hrac.aura", String.valueOf(hrac.getAura()));
        data.setProperty("hrac.klicVracenDoStolu", String.valueOf(hrac.jeKlicVracenDoStolu()));
        data.setProperty("hrac.inventar", spojId(hrac.getInventar()));
        data.setProperty("hrac.ziskanePredmety", hrac.getZiskanePredmety().stream()
                .collect(Collectors.joining(";")));

        for (Predmet predmet : predmety) {
            String klic = "predmet." + predmet.getId() + ".";
            data.setProperty(klic + "lokalita", predmet.getVychoziLokalita());
            data.setProperty(klic + "lzeSebrat", String.valueOf(predmet.lzeSebrat()));
            data.setProperty(klic + "prohlizecOtevren", String.valueOf(predmet.jeProhlizecOtevren()));
            data.setProperty(klic + "cekaNaVyberMista", String.valueOf(predmet.cekaNaVyberMista()));
            data.setProperty(klic + "vybranaPozice", predmet.getVybranaPozice() == null
                    ? "" : predmet.getVybranaPozice().getText());
            data.setProperty(klic + "zasedaciPoradekVracen", String.valueOf(predmet.jeZasedaciPoradekVracen()));
        }

        for (Lokace mistnost : lokace) {
            data.setProperty("lokace." + mistnost.getId() + ".kabinetOtevren",
                    String.valueOf(mistnost.jeKabinetOtevren()));
        }

        for (NPC postava : npc) {
            String klic = "npc." + postava.getId() + ".";
            data.setProperty(klic + "odlakan", String.valueOf(postava.jeOdlakan()));
            data.setProperty(klic + "uzMluvil", String.valueOf(postava.jeUzMluvil()));
        }

        Path adresar = cesta.getParent();
        if (adresar != null) {
            Files.createDirectories(adresar);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(cesta, StandardCharsets.UTF_8)) {
            data.store(writer, "Ulozena hra CHEAT or repeat!");
        }
    }

    public Optional<Boolean> nacti(
            Hrac hrac,
            List<Lokace> lokace,
            List<Predmet> predmety,
            List<NPC> npc) throws IOException {

        if (!Files.exists(cesta)) {
            return Optional.empty();
        }

        Properties data = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(cesta, StandardCharsets.UTF_8)) {
            data.load(reader);
        }

        try {
            int verze = Integer.parseInt(data.getProperty("verze", "-1"));
            if (verze != VERZE_ULOZENI) {
                throw new IOException("Toto ulozeni ma nepodporovanou verzi.");
            }

            String aktualniLokalita = povinnaHodnota(data, "hrac.aktualniLokalita");
            if (najdiLokaci(lokace, aktualniLokalita) == null) {
                throw new IOException("Ulozena hra odkazuje na neznamou lokaci: " + aktualniLokalita);
            }

            int den = Integer.parseInt(data.getProperty("hrac.den", "1"));
            int aura = Integer.parseInt(data.getProperty("hrac.aura", "100"));
            boolean klicVracen = booleanHodnota(data, "hrac.klicVracenDoStolu", false);
            boolean odhalenTahak = booleanHodnota(data, "hra.tahakMatematikaOdhalen", false);

            Map<String, Predmet> predmetyPodleId = predmety.stream()
                    .collect(Collectors.toMap(Predmet::getId, predmet -> predmet));
            List<Predmet> inventar = prevedNaPredmety(
                    data.getProperty("hrac.inventar", ""), predmetyPodleId);
            Set<String> ziskanePredmety = prevedNaIdSet(
                    data.getProperty("hrac.ziskanePredmety", ""), predmetyPodleId);

            Map<Predmet, StavPredmetu> stavyPredmetu = new HashMap<>();
            for (Predmet predmet : predmety) {
                String klic = "predmet." + predmet.getId() + ".";
                StavPredmetu stav = new StavPredmetu(
                        data.getProperty(klic + "lokalita", predmet.getVychoziLokalita()),
                        booleanHodnota(data, klic + "lzeSebrat", predmet.lzeSebrat()),
                        booleanHodnota(data, klic + "prohlizecOtevren", predmet.jeProhlizecOtevren()),
                        booleanHodnota(data, klic + "cekaNaVyberMista", predmet.cekaNaVyberMista()),
                        data.getProperty(klic + "vybranaPozice", ""),
                        booleanHodnota(data, klic + "zasedaciPoradekVracen", predmet.jeZasedaciPoradekVracen())
                );
                stavyPredmetu.put(predmet, stav);
            }

            Map<Lokace, Boolean> stavyLokaci = new HashMap<>();
            for (Lokace mistnost : lokace) {
                String klic = "lokace." + mistnost.getId() + ".kabinetOtevren";
                stavyLokaci.put(mistnost, booleanHodnota(data, klic, mistnost.jeKabinetOtevren()));
            }

            Map<NPC, StavNPC> stavyNPC = new HashMap<>();
            for (NPC postava : npc) {
                String klic = "npc." + postava.getId() + ".";
                stavyNPC.put(postava, new StavNPC(
                        booleanHodnota(data, klic + "odlakan", postava.jeOdlakan()),
                        booleanHodnota(data, klic + "uzMluvil", postava.jeUzMluvil())
                ));
            }

            // Vlastni obnoveni zacne az po nacteni a kontrole vsech ulozenych hodnot.
            hrac.obnovStav(aktualniLokalita, inventar, ziskanePredmety, den, aura, klicVracen);
            stavyPredmetu.forEach((predmet, stav) -> predmet.obnovStav(
                    stav.lokalita, stav.lzeSebrat, stav.prohlizecOtevren,
                    stav.cekaNaVyberMista, stav.vybranaPozice, stav.zasedaciPoradekVracen));
            stavyLokaci.forEach(Lokace::obnovStavKabinetu);
            stavyNPC.forEach((postava, stav) -> postava.obnovStav(stav.odlakan, stav.uzMluvil));

            return Optional.of(odhalenTahak);
        } catch (IllegalArgumentException e) {
            throw new IOException("Ulozeny soubor obsahuje neplatna data.", e);
        }
    }

    private String spojId(List<Predmet> predmety) {
        return predmety.stream()
                .map(Predmet::getId)
                .collect(Collectors.joining(";"));
    }

    private List<Predmet> prevedNaPredmety(String text, Map<String, Predmet> predmetyPodleId)
            throws IOException {
        List<Predmet> vysledek = new ArrayList<>();
        if (text.isBlank()) {
            return vysledek;
        }

        for (String id : text.split(";")) {
            Predmet predmet = predmetyPodleId.get(id);
            if (predmet == null) {
                throw new IOException("V ulozeni se nachazi neznamy predmet: " + id);
            }
            vysledek.add(predmet);
        }
        return vysledek;
    }

    private Set<String> prevedNaIdSet(String text, Map<String, Predmet> predmetyPodleId)
            throws IOException {
        Set<String> vysledek = new HashSet<>();
        if (text.isBlank()) {
            return vysledek;
        }

        for (String id : text.split(";")) {
            if (!predmetyPodleId.containsKey(id)) {
                throw new IOException("V ulozeni se nachazi neznamy predmet: " + id);
            }
            vysledek.add(id);
        }
        return vysledek;
    }

    private Lokace najdiLokaci(List<Lokace> lokace, String id) {
        return lokace.stream()
                .filter(mistnost -> mistnost.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private String povinnaHodnota(Properties data, String klic) throws IOException {
        String hodnota = data.getProperty(klic);
        if (hodnota == null || hodnota.isBlank()) {
            throw new IOException("V ulozeni chybi udaj: " + klic);
        }
        return hodnota;
    }

    private boolean booleanHodnota(Properties data, String klic, boolean vychoziHodnota) {
        String hodnota = data.getProperty(klic);
        return hodnota == null ? vychoziHodnota : Boolean.parseBoolean(hodnota);
    }

    private static class StavPredmetu {
        private final String lokalita;
        private final boolean lzeSebrat;
        private final boolean prohlizecOtevren;
        private final boolean cekaNaVyberMista;
        private final String vybranaPozice;
        private final boolean zasedaciPoradekVracen;

        private StavPredmetu(String lokalita, boolean lzeSebrat, boolean prohlizecOtevren,
                             boolean cekaNaVyberMista, String vybranaPozice,
                             boolean zasedaciPoradekVracen) {
            this.lokalita = lokalita;
            this.lzeSebrat = lzeSebrat;
            this.prohlizecOtevren = prohlizecOtevren;
            this.cekaNaVyberMista = cekaNaVyberMista;
            this.vybranaPozice = vybranaPozice;
            this.zasedaciPoradekVracen = zasedaciPoradekVracen;
        }
    }

    private static class StavNPC {
        private final boolean odlakan;
        private final boolean uzMluvil;

        private StavNPC(boolean odlakan, boolean uzMluvil) {
            this.odlakan = odlakan;
            this.uzMluvil = uzMluvil;
        }
    }
}
