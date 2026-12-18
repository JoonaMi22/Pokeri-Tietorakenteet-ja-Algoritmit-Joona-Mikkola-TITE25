import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Luokka edustaa pelaajaa ja sen toimintoja

public class Player {

// Pelaajalla on nimi, rahasaldo ja käsi (lista kortteja)

    private String nimi;
    private List<Card> käsi = new ArrayList<>();
    private int rahat = 100;

    
// Oletuskonstruktori: luo pelaajan oletusnimellä "Pelaaja"

    public Player() {
        this.nimi = "Pelaaja";
    }

// Konstruktori pelaajan nimeämistä varten (tarvitsen tätä bottia varten)

    public Player(String nimi) {
        this.nimi = nimi;
    }

// Tyhjentää pelaajan käden (tarvitsen tätä aina kierroksen alussa)
    public void tyhjennäKäsi() {
        käsi.clear();
    }

// Palauttaa pelaajan tämänhetkisen rahasaldon
    public int getRahat() {
        return rahat;
    }

// Lisää pelaajalle rahaa voiton jälkeen
    public void lisääRahaa(int summa) {
        this.rahat += summa;
    }

// Vähentää rahaa häviön jälkeen
    public boolean vähennäRahaa(int summa) {
        if (rahat < summa) return false;
        rahat -= summa;
        return true;
    }

// Tarkistaa onko pelaajalla rahaa jäljellä
    public boolean onkoRahaa() {
        return rahat > 0;
    }

// Mahdollistaa pelaajan kortin noston
    public void nostaKortit(Deck pakka, int montako) {
        for (int i = 0; i < montako; i++) {
            käsi.add(pakka.drawCard());
        }
    }

// Näyttää pelaajan nimen sekä kortit
    public void näytäKäsi() {
        System.out.println(nimi + " käsi:");
        for (int i = 0; i < käsi.size(); i++) {
// Näytetään 1-pohjainen numero pelaajalle (1-5), vaikka indeksi on 0-4
            System.out.println("  " + (i + 1) + ". " + käsi.get(i));
        }
    }

    // Pelaaja valitsee itse vaihdettavat kortit
    public void vaihdaKortitValitsemalla(Deck pakka) {
        Scanner scanner = new Scanner(System.in);

// Kysyy pelaajalta mitkä kortit hän haluaa vaihtaa (1-4 kpl)
// Poistaa valitut kortit ja nostaa tilalle uudet pakasta
// Pelaaja syöttää korttien numerot pilkulla erotettuna (esim. "1,3,5")
// Tyhjä syöte peruu vaihdon

        näytäKäsi();
        System.out.println("Syötä vaihdettavien korttien numerot pilkulla erotettuna (esim. 1,3,5).");
        System.out.println("Voit vaihtaa 1-4 korttia. Tyhjä syöte peruu vaihdon.");
        System.out.print("Valintasi: ");

        String syote = scanner.nextLine().trim();

        if (syote.isEmpty()) {
            System.out.println("Vaihto peruttu.");
            return;
        }

// Pilkotaan syöte osiin pilkun kohdalta

        String[] osat = syote.split(",");
        List<Integer> indeksit = new ArrayList<>();

        for (String osa : osat) {
            try {
// Pelaaja syöttää 1-5, mutta listan indeksi on 0-4
                int numero = Integer.parseInt(osa.trim());
                int indeksi = numero - 1; // 1-5 -> 0-4

// Tarkistukset: kelvollinen indeksi ja ei duplikaatteja
                if (indeksi < 0 || indeksi >= käsi.size()) {
                    System.out.println("Virhe: korttia " + numero + " ei ole.");
                    return;
                }
                if (indeksit.contains(indeksi)) {
                    System.out.println("Virhe: kortti " + numero + " valittu kahdesti.");
                    return;
                }
                indeksit.add(indeksi);
            } catch (NumberFormatException e) {
                System.out.println("Virhe: syöte ei ole numero (" + osa + ").");
                return;
            }
        }

// Tarkistetaan määrä (1-4)
        if (indeksit.isEmpty() || indeksit.size() > 4) {
            System.out.println("Virhe: valitse 1-4 korttia.");
            return;
        }

// Lajitellaan indeksit suuruusjärjestykseen (suurin ensin), jotta poistaminen ei sotke pienempien indeksien paikkoja!
        indeksit.sort((a, b) -> b - a);

        for (int indeksi : indeksit) {
            käsi.remove(indeksi);
        }
// Nostetaan tilalle yhtä monta uutta korttia
        nostaKortit(pakka, indeksit.size());
        System.out.println("Vaihdettiin " + indeksit.size() + " korttia.");
    }
// Palauttaa pelaajan käden korttilistana.
// Käytetään Pelilogiikka-luokassa käsien arviointiin.
    public List<Card> getKäsi() {
    return käsi;
    }
}