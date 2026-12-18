import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Luokka edustaa korttipakkaa

public class Deck {
    private List<Card> cards = new ArrayList<>(); // oliokokoelma
    private Random random = new Random();

    public Deck() {
        createDeck();
        shuffle();
    }

    // Uuden pakan luominen
    private void createDeck() {
        String[] suits = { "Hertta", "Pata", "Ruutu", "Risti" };
        String[] ranks = {
            "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"
        };

        for (String suit : suits) {
            for (String rank : ranks) {
                cards.add(new Card(suit, rank));
            }
        }
    }
    // pakan sekoitus
    public void shuffle() {
        Collections.shuffle(cards, random);
    }
    // pakasta nostaminen
    public Card drawCard() {
        Card card = cards.get(0);
        cards.remove(0);
        return card;
    }
}