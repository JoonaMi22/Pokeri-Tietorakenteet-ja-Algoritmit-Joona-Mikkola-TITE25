import java.util.Scanner;


public class Pokeri {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int panos = 10;

        //Luodaan pelaaja sekä botti
        Player player = new Player("Pelaaja");
        Botti botti = new Botti();

        while (player.onkoRahaa() && botti.onkoRahaa()) {
            System.out.println("\n=== UUSI KIERROS ===");
            System.out.println("Pelaajan rahat: " + player.getRahat() + " € | Botin rahat: " + botti.getRahat() + " €");

            // uusi pakka joka kierroksella
            Deck deck = new Deck();
            player.tyhjennäKäsi();
            botti.tyhjennäKäsi();

            // alkunosto
            player.nostaKortit(deck, 5);
            botti.nostaKortit(deck, 5);

            // pelaaja näkee ensimmäisen kerran kätensä ja sillä on mahdollisuus nostaa
            player.näytäKäsi();
            player.vaihdaKortitValitsemalla(deck);
            player.näytäKäsi();
            // botin käsi paljastetaan
            botti.näytäKäsi();

            //tuloksen tarkistus
            Pelilogiikka.pelaaKierros(player, botti, panos);
            if (player.onkoRahaa() && botti.onkoRahaa()) {
                System.out.print("\nPaina Enter aloittaaksesi seuraavan kierroksen...");
                scanner.nextLine();
            }
        
        }

        // pelin lopetus kun rahat loppuvat
        if (!player.onkoRahaa()) {
            System.out.println("\nPeli päättyi! Hävisit kaikki rahasi.");
        } else {
            System.out.println("\nPeli päättyi! Botti hävisi kaikki rahansa. Voitit pelin!");
        }
    }
}