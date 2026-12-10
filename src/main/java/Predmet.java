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

        public Predmet(String predmetId, String nazev, String popis,
                       String vychoziLokalita, String ziskani,
                       boolean lzeSebrat, boolean spotrebujeSePoPouziti,
                       String pouziti, boolean nutnyProHru) {

            this.predmetId = predmetId;
            this.nazev = nazev;
            this.popis = popis;
            this.vychoziLokalita = vychoziLokalita;
            this.ziskani = ziskani;
            this.lzeSebrat = lzeSebrat;
            this.spotrebujeSePoPouziti = spotrebujeSePoPouziti;
            this.pouziti = pouziti;
            this.nutnyProHru = nutnyProHru;
        }
    }


