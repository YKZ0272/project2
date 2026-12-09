import java.io.FileReader;
import java.util.Properties;

public class Main {
    public static void main(String[] args) throws Exception {
        Properties obchod = new Properties();
        obchod.load(new FileReader("obchod.properties"));

        System.out.println(obchod.getProperty("nazev"));
        System.out.println(obchod.getProperty("adresa"));
    }
}