//Luokka edustaa yhtä pelikorttia johon kuuluu arvo sekä maa

public class Card implements Comparable<Card> {
    private String suit;
    private String rank;

// konstruktori luo uuden kortin annetulla maalla ja arvolla.
    public Card(String suit, String rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public String getSuit() { return suit; }
    public String getRank() { return rank; }

// Palauttaa kortin arvon pokerijärjestyksessä numerona: A = 14, K = 13, Q = 12, J = 11,

    public int getRankNumber() {
        switch (rank) {
            case "A": return 14;
            case "K": return 13;
            case "Q": return 12;
            case "J": return 11;
            default: return Integer.parseInt(rank);
        }
    }

// Vertaa tätä korttia toiseen korttiin arvon perusteella.
// Palauttaa negatiivisen, nollan tai positiivisen luvun sen mukaan,
// onko tämä kortti pienempi, yhtä suuri vai suurempi kuin toinen.
// Tämä mahdollistaa korttien automaattisen lajittelun (Comparable).

    @Override
    public int compareTo(Card toinen) {
        return Integer.compare(this.getRankNumber(), toinen.getRankNumber());
    }

    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}