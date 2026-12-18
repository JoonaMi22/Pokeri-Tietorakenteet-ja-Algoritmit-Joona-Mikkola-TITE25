import java.util.*;

/*
 * Luokka sisältää pokeripelin sääntölogiikan:
 * - tunnistaa 5 kortin käsien tyypit (värisuora, neloset, jne.)
 * - laskee kertoimet ja voittosummat
 * - vertailee pelaajan ja botin käsiä sekä ratkaisee tasapelit
 */

public class Pelilogiikka {

    // Apuluokka: käden tulos (kerroin, kuvaus ja tasapelin ratkaisevat kortit)
    public static class KädenTulos {
        public int kerroin; // Käden voittokerroin 
        public String nimi; // Käden nimi tulostusta varten
        public List<Card> ratkaisevatKortit; // Suurimmasta pienimpään

        public KädenTulos(int kerroin, String nimi, List<Card> ratkaisevatKortit) {
            this.kerroin = kerroin;
            this.nimi = nimi;
            this.ratkaisevatKortit = ratkaisevatKortit;
        }
    }

    // Apumetodi: palauttaa käden kortit lajiteltuna suurimmasta pienimpään. Hyödyntää card luokan compareTo metodia
    private static List<Card> lajitteleKortit(List<Card> käsi) {
        List<Card> kopio = new ArrayList<>(käsi);
        Collections.sort(kopio, Collections.reverseOrder()); // Käyttää Card.compareTo()
        return kopio;
    }

    // Tunnistaa käden ja palauttaa kertoimen, nimen ja ratkaisevat kortit
    public static KädenTulos arvioiKäsi(Player pelaaja) {
        List<Card> käsi = pelaaja.getKäsi();
        if (käsi.size() != 5) {
            return new KädenTulos(0, "Virheellinen käsi", new ArrayList<>());
        }

        List<Card> lajiteltu = lajitteleKortit(käsi);
        List<Integer> arvot = new ArrayList<>();
        Map<String, Integer> maat = new HashMap<>();
        Map<Integer, List<Card>> arvoKortit = new HashMap<>();
// Kerätään korttien arvot, maiden lukumäärät ja ryhmitellään kortit arvon mukaan
        for (Card c : käsi) {
            int arvo = c.getRankNumber();
            arvot.add(arvo);
            maat.put(c.getSuit(), maat.getOrDefault(c.getSuit(), 0) + 1);
            arvoKortit.computeIfAbsent(arvo, k -> new ArrayList<>()).add(c);
        }

        Collections.sort(arvot);
// Väri: kaikki 5 korttia samaa maata
        boolean onVäri = maat.size() == 1;
// Suora: arvot ovat peräkkäisiä
        boolean onSuora = true;
        for (int i = 1; i < arvot.size(); i++) {
            if (arvot.get(i) != arvot.get(i - 1) + 1) {
                onSuora = false;
                break;
            }
        }
// Erityistapaus: A-2-3-4-5 (ässä toimii ykkösenä)
        if (!onSuora && arvot.equals(Arrays.asList(2, 3, 4, 5, 14))) {
            onSuora = true;
        }
// Lasketaan, kuinka monta samanarvoista korttia kädessä on (esim. [3, 2] = täyskäsi)
        List<Integer> maaraLista = new ArrayList<>();
        for (List<Card> lista : arvoKortit.values()) {
            maaraLista.add(lista.size());
        }
        Collections.sort(maaraLista, Collections.reverseOrder());

        // 1. Värisuora
        if (onVäri && onSuora) {
            return new KädenTulos(30, "Värisuora", lajiteltu);
        }

        // 2. Neloset
        if (maaraLista.get(0) == 4) {
            List<Card> ratkaisevat = new ArrayList<>();
            for (List<Card> lista : arvoKortit.values()) {
                if (lista.size() == 4) ratkaisevat.addAll(lista);
            }
            return new KädenTulos(15, "Neloset", ratkaisevat);
        }

        // 3. Täyskäsi (3 + 2)
        if (maaraLista.size() == 2 && maaraLista.get(0) == 3 && maaraLista.get(1) == 2) {
            List<Card> ratkaisevat = new ArrayList<>();
            for (List<Card> lista : arvoKortit.values()) {
                if (lista.size() == 3) ratkaisevat.addAll(lista);
            }
            return new KädenTulos(10, "Täyskäsi", ratkaisevat);
        }

        // 4. Väri
        if (onVäri) {
            return new KädenTulos(5, "Väri", lajiteltu);
        }

        // 5. Suora
        if (onSuora) {
            return new KädenTulos(4, "Suora", lajiteltu);
        }

        // 6. Kolmoset
        if (maaraLista.get(0) == 3) {
            List<Card> ratkaisevat = new ArrayList<>();
            for (List<Card> lista : arvoKortit.values()) {
                if (lista.size() == 3) ratkaisevat.addAll(lista);
            }
            return new KädenTulos(3, "Kolmoset", ratkaisevat);
        }

        // 7. 2 paria
        if (maaraLista.size() >= 2 && maaraLista.get(0) == 2 && maaraLista.get(1) == 2) {
            List<Card> ratkaisevat = new ArrayList<>();
            for (List<Card> lista : arvoKortit.values()) {
                if (lista.size() == 2) ratkaisevat.add(lista.get(0));
            }
            // Järjestetään parit suurimmasta pienimpään
            Collections.sort(ratkaisevat, Collections.reverseOrder());
            return new KädenTulos(3, "2 paria", ratkaisevat);
        }

        // 8. 1 pari
        if (maaraLista.get(0) == 2) {
            List<Card> ratkaisevat = new ArrayList<>();
            for (List<Card> lista : arvoKortit.values()) {
                if (lista.size() == 2) ratkaisevat.add(lista.get(0));
            }
            return new KädenTulos(1, "1 pari", ratkaisevat);
        }

        // 9. Hai (korkein kortti ratkaisee)
        return new KädenTulos(0, "Hai", lajiteltu);
    }

    // Vertailee kahta ratkaisevaa korttilistaa compareTo-metodilla
    private static int vertaaRatkaisevia(List<Card> lista1, List<Card> lista2) {
        int pituus = Math.min(lista1.size(), lista2.size());
        for (int i = 0; i < pituus; i++) {
            int tulos = lista1.get(i).compareTo(lista2.get(i));
            if (tulos != 0) return tulos;
        }
        return 0; // Täysin tasan
    }

    // Palauttaa voittosumman (panos * kerroin)
    public static int laskeVoitto(int panos, KädenTulos tulos) {
        return panos * tulos.kerroin;
    }

    // Vertailee pelaajan ja botin käsiä
    public static void pelaaKierros(Player pelaaja, Player botti, int panos) {
        // Tarkistetaan, onko pelaajalla varaa panostaa
        if (!pelaaja.vähennäRahaa(panos)) {
            System.out.println("Sinulla ei ole tarpeeksi rahaa!");
            return;
        }

        
        System.out.println("Panos asetettu: " + panos + " €");

        KädenTulos pTulos = arvioiKäsi(pelaaja);
        KädenTulos bTulos = arvioiKäsi(botti);

        System.out.println("\n--- KÄSIEN VERTAILU ---");
        System.out.println("Pelaajan käsi: " + pTulos.nimi + " (" + pTulos.kerroin + "p)");
        System.out.println("Botin käsi:    " + bTulos.nimi + " (" + bTulos.kerroin + "p)");

        // Ensisijainen vertailu kertoimien perusteella

        int vertaus = Integer.compare(pTulos.kerroin, bTulos.kerroin);

        // Jos kertoimet ovat samat, käytetään compareTo-metodia
        if (vertaus == 0) {
            vertaus = vertaaRatkaisevia(pTulos.ratkaisevatKortit, bTulos.ratkaisevatKortit);
            if (vertaus != 0) {
                System.out.println("Tasakerroin! Ratkaistaan korkeammalla kortilla:");
                System.out.println("  Pelaaja: " + pTulos.ratkaisevatKortit.get(0));
                System.out.println("  Botti:   " + bTulos.ratkaisevatKortit.get(0));
            }
        }

        if (vertaus > 0) {
            int voitto = laskeVoitto(panos, pTulos);
            pelaaja.lisääRahaa(voitto);
            System.out.println(">>> PELAAJA VOITTAA " + voitto + " €! <<<");
        } else if (vertaus < 0) {
            int voitto = laskeVoitto(panos, bTulos);
            botti.lisääRahaa(voitto);
            System.out.println(">>> BOTTI VOITTAA " + voitto + " €! <<<");
        } else {
            pelaaja.lisääRahaa(panos);
            System.out.println(">>> TASAPELI – panos palautetaan. <<<");
        }

        System.out.println("Pelaajan rahat: " + pelaaja.getRahat() + " €");
        System.out.println("Botin rahat: " + botti.getRahat() + " €");

    }
}