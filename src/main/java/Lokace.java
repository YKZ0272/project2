
public class Lokace {

    String lokalitaId;
    String nazev;
    String popis;
    String sousedniLokality;
    String podminkaVstupu;

    public Lokace(String lokalitaId, String nazev, String popis,
                  String sousedniLokality, String podminkaVstupu) {

        this.lokalitaId = lokalitaId;
        this.nazev = nazev;
        this.popis = popis;
        this.sousedniLokality = sousedniLokality;
        this.podminkaVstupu = podminkaVstupu;
    }
}
