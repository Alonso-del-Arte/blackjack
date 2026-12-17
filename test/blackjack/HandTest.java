/*
 * Copyright (C) 2026 Alonso del Arte
 *
 * This program is free software: you can redistribute it and/or modify it under 
 * the terms of the GNU General Public License as published by the Free Software 
 * Foundation, either version 3 of the License, or (at your option) any later 
 * version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT 
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS 
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more 
 * details.
 *
 * You should have received a copy of the GNU General Public License along with 
 * this program. If not, see <http://www.gnu.org/licenses/>.
 */
package blackjack;

import static blackjack.DealerTest.RANDOM;
import static blackjack.WagerTest.chooseAmount;
import currency.CurrencyAmount;
import currency.CurrencyChooser;

import java.util.ArrayList;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

import static org.testframe.api.Asserters.assertContainsSame;
import static org.testframe.api.Asserters.assertThrows;

import playingcards.AbridgedDeck;
import playingcards.CardDeck;
import playingcards.CardServer;
import playingcards.CardStream;
import playingcards.PlayingCard;
import playingcards.Rank;
import playingcards.matchers.RankPairSpec;

/**
 * Tests of the Hand class.
 * @author Alonso del Arte
 */
public class HandTest {
    
    private static final int DEFAULT_DECK_QUANTITY = 10;
    
    private static final CardServer SERVER = new CardServer(25);
    
    private static final CardServer EXTRA_SERVER 
            = new CardServer(DEFAULT_DECK_QUANTITY);
    
    private static final Dealer DEALER = new Dealer();
    
    private static final Rank[] RANKS = Rank.values();
    
    private static final Rank[] ROYAL_RANKS 
            = {Rank.JACK, Rank.QUEEN, Rank.KING};
    
    private static final Rank[] ACES_AND_ROYAL_RANKS 
            = {Rank.ACE, Rank.JACK, Rank.QUEEN, Rank.KING};
    
    private static final Currency DOLLARS = Currency.getInstance(Locale.US);
    
    private static final CurrencyAmount HUNDRED_BUCKS 
            = new CurrencyAmount(10000, DOLLARS);
    
    static final Wager DEFAULT_WAGER = new Wager(HUNDRED_BUCKS);
    
    private static final Predicate<PlayingCard> NOT_ACE_PREDICATE 
            = ((card) -> card.getRank().ordinal() > 0);
    
    private static final Predicate<PlayingCard> REGULAR_PIP_CARD_PREDICATE 
            = ((card) -> card.getRank().ordinal() > 0 
                    && card.getRank().ordinal() < 9);
    
    private static final Predicate<PlayingCard> TEN_CARD_PREDICATE 
            = ((card) -> card.getRank().ordinal() > 8);
    
    @BeforeClass
    public static void setUpClass() {
        System.out.println("Card server has " + SERVER.countRemaining() 
                + " cards remaining");
        System.out.println("Extra server has " + EXTRA_SERVER.countRemaining() 
                + " cards remaining");
    }
    
    private static Wager makeWager() {
        CurrencyAmount amount = chooseAmount();
        return new Wager(amount);
    }
    
    private static Set<RankPairSpec> makeRankPairSpecSet() {
        Set<RankPairSpec> pairSpecs 
                = new HashSet<>(BlackJack.DEFAULT_SPLITTABLE_PAIRS);
        int stop = RANKS.length;
        for (int i = 0; i < stop; i++) {
            PlayingCard cardA = SERVER.getNextCard();
            PlayingCard cardB = SERVER.getNextCard();
            RankPairSpec pairSpec = new RankPairSpec(cardA.getRank(), 
                    cardB.getRank());
            pairSpecs.add(pairSpec);
        }
        return pairSpecs;
    }
    
    private static int assessValue(PlayingCard card) {
        return switch (card.getRank()) {
            case ACE -> 11;
            case JACK, QUEEN, KING -> 10;
            default -> card.integerValue();
        };
    }
    
    private static Predicate<PlayingCard> predicateToStayOpen(int value) {
        int threshold = 21 - value;
        return ((card) -> card.integerValue() < threshold);
    }
    
    private static Predicate<PlayingCard> predicateToFallShort(int value) {
        int threshold = 20 - value;
        return ((card) -> card.integerValue() < threshold);
    }
    
    private static Predicate<PlayingCard> predicateForBlackjack(int value) {
        int target = 21 - value;
        return ((card) -> card.integerValue() == target);
    }
    
    private static Predicate<PlayingCard> predicateForBust(int value) {
        int target = 21 - value;
        return ((card) -> card.integerValue() > target && !card.isOf(Rank.ACE));
    }
    
    private static Hand makeBustedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
        int value = assessValue(card);
        hand.add(card);
        card = CardStream.giveCard(NOT_ACE_PREDICATE);
        value += assessValue(card);
        hand.add(card);
        while (value < 13) {
            Predicate<PlayingCard> predicate = predicateToFallShort(value);
            card = CardStream.giveCard(predicate);
            value += assessValue(card);
            hand.add(card);
        }
        Predicate<PlayingCard> predicate = predicateForBust(value);
        hand.add(CardStream.giveCard(predicate));
        return hand;
    }
    
    private static Hand makeBustedHandAuxConstructor() {
        PlayingCard firstCard = CardStream.giveCard(NOT_ACE_PREDICATE);
        int value = assessValue(firstCard);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
        value += assessValue(card);
        hand.add(card);
        while (value < 13) {
            Predicate<PlayingCard> predicate = predicateToFallShort(value);
            card = CardStream.giveCard(predicate);
            value += assessValue(card);
            hand.add(card);
        }
        Predicate<PlayingCard> predicate = predicateForBust(value);
        hand.add(CardStream.giveCard(predicate));
        return hand;
    }
    
    @Test
    public void testToStringInitial() {
        Hand hand = new Hand(DEFAULT_WAGER);
        String expected = "()";
        String actual = hand.toString().replace(" ", "");
        assertEquals(expected, actual);
    }
    
    @Test
    public void testToStringInitialAuxConstructor() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String expected = "(" + firstCard.toString() + ")";
        String actual = hand.toString().replace(" ", "");
        assertEquals(expected, actual);
    }
    
    @Test
    public void testToString() {
        System.out.println("toString");
        Hand hand = new Hand(DEFAULT_WAGER);
        List<PlayingCard> cards = new ArrayList<>(11);
        int roughValueCount = 0;
        do {
            PlayingCard card = SERVER.getNextCard();
            hand.add(card);
            cards.add(card);
            roughValueCount += card.integerValue();
            String intermediate = cards.toString().replace(" ", "");
            String expected = "(" + intermediate
                    .substring(1, intermediate.length() - 1) + ")";
            String actual = hand.toString().replace(" ", "");
            assertEquals(expected, actual);
        } while (roughValueCount < 21);
    }
    
    @Test
    public void testToStringFromAuxConstructor() {
        PlayingCard firstCard = EXTRA_SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        List<PlayingCard> cards = new ArrayList<>(11);
        cards.add(firstCard);
        int roughValueCount = firstCard.integerValue();
        do {
            PlayingCard card = EXTRA_SERVER.getNextCard();
            hand.add(card);
            cards.add(card);
            roughValueCount += card.integerValue();
            String intermediate = cards.toString().replace(" ", "");
            String expected = "(" + intermediate
                    .substring(1, intermediate.length() - 1) + ")";
            String actual = hand.toString().replace(" ", "");
            assertEquals(expected, actual);
        } while (roughValueCount < 21);
    }
    
    /**
     * Test of the getWager function, of the Hand class.
     */
    @Test
    public void testGetWager() {
        System.out.println("getWager");
        int cents = RANDOM.nextInt(65536) + 64;
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount amount = new CurrencyAmount(cents, currency);
        Wager expected = new Wager(amount);
        Hand hand = new Hand(expected);
        Wager actual = hand.getWager();
        assertEquals(expected, actual);
    }
    
    @Test
    public void testGetWagerFromAuxConstructorInstance() {
        int cents = RANDOM.nextInt(65536) + 64;
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount amount = new CurrencyAmount(cents, currency);
        Wager expected = new Wager(amount);
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(expected, firstCard);
        Wager actual = hand.getWager();
        assertEquals(expected, actual);
    }
    
    @Test
    public void testCardsValueNewEmptyHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        int expected = 0;
        int actual = hand.cardsValue();
        String message = "Empty hand should have value 0";
        assertEquals(message, expected, actual);
    }
    
    /**
     * Test of the cardsValue function, of the Hand class.
     */
    @Test
    public void testCardsValue() {
        System.out.println("cardsValue");
        CardDeck deck = new AbridgedDeck(ACES_AND_ROYAL_RANKS);
        deck.shuffle();
        Hand instance = new Hand(DEFAULT_WAGER);
        int expected = 0;
        do {
            PlayingCard card = deck.getNextCard();
            instance.add(card);
            expected += card.integerValue();
            int actual = instance.cardsValue();
            String message = "Reckoning value of " + instance.toString();
            assertEquals(message, expected, actual);
        } while (expected < 21);
    }
    
    /**
     * Another test of the cardsValue function, of the Hand class. Two Aces 
     * valued at 11 each would mean the hand has gone bust. However, when a hand 
     * has two Aces, one or both of them should be revalued at 1, so that the 
     * hand's value is then less than 22.
     */
    @Test
    public void testTwoAcesDoNotBust() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        hand.add(ace);
        ace = CardStream.giveCard(Rank.ACE);
        hand.add(ace);
        int value = hand.cardsValue();
        assert value < 22 : "Two Aces shouldn't bust";
    }
    
    /**
     * Another test of the cardsValue function, of the Hand class. The court 
     * cards should each be valued at 10.
     */
    @Test
    public void testCourtCardsAreTenEach() {
        final int expected = 10;
        for (Rank rank : ROYAL_RANKS) {
            Hand hand = new Hand(DEFAULT_WAGER);
            PlayingCard card = EXTRA_SERVER.giveCard(rank);
            hand.add(card);
            int actual = hand.cardsValue();
            String message = "Getting value of " + card.toString() 
                    + " in a blackjack hand";
            assertEquals(message, expected, actual);
        }
    }
    
    /**
     * Test of the isSplittable function, of the Hand class.
     */
    @Test
    public void testIsSplittable() {
        System.out.println("isSplittableHand");
        Set<RankPairSpec> pairSpecs = makeRankPairSpecSet();
        Dealer dealer = new Dealer(pairSpecs);
        int maxPairs = 39;
        for (int i = 0; i < maxPairs; i++) {
            PlayingCard cardA = EXTRA_SERVER.getNextCard();
            PlayingCard cardB = EXTRA_SERVER.getNextCard();
            Hand hand = new Hand(DEFAULT_WAGER);
            hand.add(cardA);
            hand.add(cardB);
            RankPairSpec pairSpec = new RankPairSpec(cardA.getRank(), 
                    cardB.getRank());
            boolean expected = pairSpecs.contains(pairSpec);
            boolean actual = hand.isSplittable(dealer);
            String msg = "Since test dealer is said to " 
                    + (expected ? "allow" : "not allow") + " splitting " 
                    + pairSpec.toString() + ", player should " 
                    + (expected ? "" : "not") + " be allowed to split " 
                    + hand.toString();
            assert expected == actual : msg;
        }
    }
    
    @Test
    public void testAuxConstructorInstanceIsSplittable() {
        Set<RankPairSpec> pairSpecs = makeRankPairSpecSet();
        Dealer dealer = new Dealer(pairSpecs);
        int maxPairs = 39;
        for (int i = 0; i < maxPairs; i++) {
            PlayingCard firstCard = SERVER.getNextCard();
            Hand hand = new Hand(DEFAULT_WAGER, firstCard);
            PlayingCard card = SERVER.getNextCard();
            hand.add(card);
            RankPairSpec pairSpec = new RankPairSpec(firstCard.getRank(), 
                    card.getRank());
            boolean expected = pairSpecs.contains(pairSpec);
            boolean actual = hand.isSplittable(dealer);
            String msg = "Since test dealer is said to " 
                    + (expected ? "allow" : "not allow") + " splitting " 
                    + pairSpec.toString() + ", player should " 
                    + (expected ? "" : "not") + " be allowed to split " 
                    + hand.toString();
            assert expected == actual : msg;
        }
    }
    
    /**
     * Another test of the split function, of the Hand class.
     */
    @Test
    public void testCanNotSplitNewHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        String msg = "Shouldn't be able to split " + hand.toString() 
                + " with wager " + DEFAULT_WAGER.toString();
        Throwable t = assertThrows(() -> {
            Hand splitOff = hand.split(DEALER);
            System.out.println("Somehow created " + splitOff.toString() 
                    + " valued at " + splitOff.cardsValue() 
                    + " from new hand with no cards");
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoSplitNewHandAuxConstructorInstance() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "Shouldn't be able to split " + hand.toString() 
                + " with wager " + DEFAULT_WAGER.toString();
        Throwable t = assertThrows(() -> {
            Hand splitOff = hand.split(DEALER);
            System.out.println("Somehow created " + splitOff.toString() 
                    + " valued at " + splitOff.cardsValue() 
                    + " from hand with just one card");
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoSplitHandWithJustOneCard() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = SERVER.getNextCard();
        hand.add(card);
        String msg = "Shouldn't be able to split " + hand.toString() 
                + " with wager " + DEFAULT_WAGER.toString();
        Throwable t = assertThrows(() -> {
            Hand splitOff = hand.split(DEALER);
            System.out.println("Somehow created " + splitOff.toString() 
                    + " valued at " + splitOff.cardsValue() 
                    + " from hand with just one card");
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoSplitHandWithJustOneCardAuxConstructor() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "Shouldn't be able to split " + hand.toString() 
                + " with wager " + DEFAULT_WAGER.toString();
        Throwable t = assertThrows(() -> {
            Hand splitOff = hand.split(DEALER);
            System.out.println("Somehow created " + splitOff.toString() 
                    + " valued at " + splitOff.cardsValue() 
                    + " from hand with just one card");
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    private static void assertCanSplit(Hand hand, Dealer dealer) {
        String msg = "Asserting that " + hand.toString() 
                + " may be split according to " + dealer.toString();
        List<PlayingCard> expected = new ArrayList<>(hand.cards);
        assert expected.size() == 2 : "Hand should only have two cards";
        Hand splitOffHand = hand.split(dealer);
        List<PlayingCard> cardsA = new ArrayList<>(hand.cards);
        List<PlayingCard> cardsB = new ArrayList<>(splitOffHand.cards);
        String message = "Right after split, hand should only have one card";
        assert cardsA.size() == 1 : message;
        assert cardsB.size() == 1 : message;
        List<PlayingCard> actual = new ArrayList<>(cardsA);
        actual.addAll(cardsB);
        assertContainsSame(expected, actual, msg);
    }
    
    private static void assertCanNotSplit(Hand hand, Dealer dealer) {
        String prevHandStr = hand.toString();
        String msg = "Trying to split " + prevHandStr 
                + " should cause an exception";
        Throwable t = assertThrows(() -> {
            Hand splitOffHand = hand.split(dealer);
            System.out.println(msg + ", not given " + splitOffHand.toString());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        String containsMsg = "Exception message should contain \"" + prevHandStr 
                + "\"";
        assert excMsg.contains(prevHandStr) : containsMsg;
        System.out.println("\"" + excMsg + "\"");
    }
    
    /**
     * Test of the split function, of the Hand class.
     */
    @Test
    public void testSplit() {
        System.out.println("split");
        Set<RankPairSpec> pairSpecs = makeRankPairSpecSet();
        Dealer dealer = new Dealer(pairSpecs);
        for (Rank firstCardRank : RANKS) {
            PlayingCard firstCard = CardStream.giveCard(firstCardRank);
            for (Rank secondCardRank : RANKS) {
                PlayingCard secondCard = CardStream.giveCard(secondCardRank);
                Hand hand = new Hand(DEFAULT_WAGER);
                hand.add(firstCard);
                hand.add(secondCard);
                RankPairSpec pairSpec = new RankPairSpec(firstCardRank, 
                        secondCardRank);
                boolean maySplit = pairSpecs.contains(pairSpec);
                if (maySplit) {
                    assertCanSplit(hand, dealer);
                } else {
                    assertCanNotSplit(hand, dealer);
                }
            }
        }
    }
    
    @Test
    public void testSplitAuxConstructorInstance() {
        Set<RankPairSpec> pairSpecs = makeRankPairSpecSet();
        Dealer dealer = new Dealer(pairSpecs);
        for (Rank firstCardRank : RANKS) {
            PlayingCard firstCard = CardStream.giveCard(firstCardRank);
            for (Rank secondCardRank : RANKS) {
                Hand hand = new Hand(DEFAULT_WAGER, firstCard);
                PlayingCard secondCard = CardStream.giveCard(secondCardRank);
                hand.add(secondCard);
                RankPairSpec pairSpec = new RankPairSpec(firstCardRank, 
                        secondCardRank);
                boolean maySplit = pairSpecs.contains(pairSpec);
                if (maySplit) {
                    assertCanSplit(hand, dealer);
                } else {
                    assertCanNotSplit(hand, dealer);
                }
            }
        }
    }
    
    /**
     * Another test of the split function, of the Hand class. When a hand is 
     * split, the wager should also be split among the hands.
     */
    @Test
    public void testSplitOffHandHasSameWager() {
        int cents = RANDOM.nextInt(1000, 100000);
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount expected = new CurrencyAmount(cents, currency);
        Wager wager = new Wager(expected);
        Hand firstHand = new Hand(wager);
        PlayingCard firstCard = SERVER.getNextCard();
        Rank rank = firstCard.getRank();
        PlayingCard secondCard = CardStream.giveCard(rank);
        firstHand.add(firstCard);
        firstHand.add(secondCard);
        String originalHandLabel = firstHand.toString();
        Hand secondHand = firstHand.split(DEALER);
        String msgPart = " split off from " + originalHandLabel 
                + " should have " + expected.toString() + " wager";
        Wager splitWager = firstHand.getWager();
        String message = "Hand " + firstHand.toString() + msgPart;
        CurrencyAmount actual = splitWager.getAmount();
        assertEquals(message, expected, actual);
        message = "Hand " + secondHand.toString() + msgPart;
        splitWager = secondHand.getWager();
        actual = splitWager.getAmount();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testSplitOffHandHasSameWagerAuxConstructor() {
        int cents = RANDOM.nextInt(1000, 100000);
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount expected = new CurrencyAmount(cents, currency);
        Wager originalWager = new Wager(expected);
        PlayingCard firstCard = SERVER.getNextCard();
        Hand firstHand = new Hand(originalWager, firstCard);
        Rank rank = firstCard.getRank();
        PlayingCard secondCard = SERVER.giveCard(rank);
        firstHand.add(secondCard);
        String originalHandLabel = firstHand.toString();
        Hand secondHand = firstHand.split(DEALER);
        String msgPart = " split off from " + originalHandLabel 
                + " should have " + expected.toString() + " wager";
        Wager splitWager = firstHand.getWager();
        String message = "Hand " + firstHand.toString() + msgPart;
        CurrencyAmount actual = splitWager.getAmount();
        assertEquals(message, expected, actual);
        message = "Hand " + secondHand.toString() + msgPart;
        splitWager = secondHand.getWager();
        actual = splitWager.getAmount();
        assertEquals(message, expected, actual);
    }
    
    /**
     * Test of the isWinning function of the Hand class.
     */
    @Test
    public void testIsWinning() {
        System.out.println("isWinning");
        Hand winningHand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        winningHand.add(ace);
        winningHand.add(tenCard);
        String msg = ace.toString() + " and " + tenCard.toString() 
                + " should be considered a winning hand";
        assert winningHand.isWinning() : msg;
    }
    
    @Test
    public void testIsWinningAuxConstructorInstanceStartWithAce() {
        PlayingCard firstCard = CardStream.giveCard(Rank.ACE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        String msg = hand.toString() + " should be considered a winning hand";
        assert hand.isWinning() : msg;
    }
    
    @Test
    public void testIsWinningAuxConstructorInstanceStartWithTenCard() {
        PlayingCard firstCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(Rank.ACE);
        hand.add(card);
        String msg = hand.toString() + " should be considered a winning hand";
        assert hand.isWinning() : msg;
    }
    
    @Test
    public void testOpenHandIsNotWinningHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        int value = 0;
        while (value < 21) {
            String msg = "Hand " + hand.toString() 
                    + " should not be a winning hand";
            assert !hand.isWinning() : msg;
            PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
            hand.add(card);
            value += assessValue(card);
        }
    }
    
    @Test
    public void testOpenHandAuxConstructorIsNotWinningHand() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        int value = assessValue(firstCard);
        while (value < 21) {
            String msg = "Hand " + hand.toString() 
                    + " should not be a winning hand";
            assert !hand.isWinning() : msg;
            PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
            hand.add(card);
            value += assessValue(card);
        }
    }
    
    @Test
    public void testBustedHandIsNotWinningHand() {
        Hand hand = makeBustedHand();
        String msg = "Hand " + hand.toString() 
                + " should not be considered a winning hand";
        assert !hand.isWinning() : msg;
    }

    @Test
    public void testBustedHandAuxConstructorInstanceIsNotWinningHand() {
        Hand hand = makeBustedHandAuxConstructor();
        String msg = "Hand " + hand.toString() 
                + " should not be considered a winning hand";
        assert !hand.isWinning() : msg;
    }

    /**
     * Test of the isBusted function of the Hand class.
     */
    @Test
    public void testIsBusted() {
        System.out.println("isBusted");
        Hand hand = makeBustedHand();
        String msg = "Hand " + hand.toString() 
                + " should be considered a busted hand";
        assert hand.isBusted() : msg;
    }
    
    @Test
    public void testIsBustedAuxConstructor() {
        Hand hand = makeBustedHandAuxConstructor();
        String msg = "Hand " + hand.toString() 
                + " should be considered a busted hand";
        assert hand.isBusted() : msg;
    }

    @Test
    public void testWinningHandIsNotBustedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        String msg = ace.toString() + " and " + tenCard.toString() 
                + " should not be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testWinningHandIsNotBustedHandAuxConstructorAceFirst() {
        PlayingCard firstCard = CardStream.giveCard(Rank.ACE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(tenCard);
        String msg = hand.toString() + " shouldn't be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testWinningHandIsNotBustedHandAuxConstructorTenCardFirst() {
        PlayingCard firstCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        hand.add(ace);
        String msg = hand.toString() + " shouldn't be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testNewHandIsNotBustedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        String msg = "New hand should not be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testNewHandAuxConstructorIsNotBustedHand() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "New hand with just " + firstCard.toString()
                + " should not be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testOpenHandIsNotBustedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = SERVER.getNextCard();
        hand.add(card);
        String msg = "Hand with just " + card.toString() 
                + " should not be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testOpenHandAuxConstructorIsNotBustedHand() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        Predicate<PlayingCard> predicate 
                = predicateToStayOpen(firstCard.integerValue());
        PlayingCard card = CardStream.giveCard(predicate);
        hand.add(card);
        String msg = "Hand " + hand.toString() 
                + " should not be considered a busted hand";
        assert !hand.isBusted() : msg;
    }
    
    @Test
    public void testWinningHandIsClosedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        String msg = ace.toString() + " and " + tenCard.toString() 
                + " should be considered a closed hand";
        assert hand.isClosed() : msg;
    }
    
    @Test
    public void testOpenHandIsNotClosedHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = SERVER.getNextCard();
        hand.add(card);
        String msg = "Hand with just " + card.toString()
                + " should not be considered a closed hand";
        assert !hand.isClosed() : msg;
    }
    
    @Test
    public void testBustedHandIsClosedHand() {
        Hand bustedHand = makeBustedHand();
        String msg = "Hand " + bustedHand.toString() 
                + " should be considered a closed hand";
        assert bustedHand.isClosed() : msg;
    }

    @Test
    public void testBustedHandIsClosedHandAuxConstructor() {
        Hand bustedHand = makeBustedHandAuxConstructor();
        String msg = "Hand " + bustedHand.toString() 
                + " should be considered a closed hand";
        assert bustedHand.isClosed() : msg;
    }

    @Test
    public void testNaturalBlackJackIsNotOpenHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        String msg = ace.toString() + " and " + tenCard.toString() 
                + " should not be considered an open hand";
        assert !hand.isOpen() : msg;
    }
    
    @Test
    public void testNaturalBlackJackIsNotOpenHandAuxConstructorAceFirst() {
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        Hand hand = new Hand(DEFAULT_WAGER, ace);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(tenCard);
        String msg = hand.toString() + " should not be considered an open hand";
        assert !hand.isOpen() : msg;
    }
    
    @Test
    public void testNaturalBlackJackIsNotOpenHandAuxConstructorTenFirst() {
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        Hand hand = new Hand(DEFAULT_WAGER, tenCard);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        hand.add(ace);
        String msg = hand.toString() + " should not be considered an open hand";
        assert !hand.isOpen() : msg;
    }
    
    /**
     * Test of isOpen function of the Hand class.
     */
    @Test
    public void testIsOpen() {
        System.out.println("isOpen");
        Hand openHand = new Hand(DEFAULT_WAGER);
        PlayingCard card = SERVER.getNextCard();
        openHand.add(card);
        String msg = "Hand with just " + card.toString()
                + " should be considered an open hand";
        assert openHand.isOpen() : msg;
    }
    
    @Test
    public void testIsOpenAuxConstructor() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand openHand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "Hand with just " + firstCard.toString()
                + " should be considered an open hand";
        assert openHand.isOpen() : msg;
    }
    
    @Test
    public void testBustedHandIsNotOpenHand() {
        Hand hand = makeBustedHand();
        String msg = "Hand " + hand.toString() 
                + " should not be considered an open hand";
        assert !hand.isOpen() : msg;
    }
    
    @Test
    public void testBustedHandIsNotOpenHandAuxConstructor() {
        Hand hand = makeBustedHandAuxConstructor();
        String msg = "Hand " + hand.toString() 
                + " should not be considered an open hand";
        assert !hand.isOpen() : msg;
    }
    
    @Test
    public void testOpenClosedCorrespondence() {
        Hand hand = new Hand(DEFAULT_WAGER);
        String msgPart = "Open flag should be opposite of closed flag for ";
        while (hand.cardsValue() < 21) {
            hand.add(CardStream.giveCard(NOT_ACE_PREDICATE));
            String msg = msgPart + hand.toString();
            assert hand.isOpen() == !hand.isClosed() : msg;
        }
    }
    
    @Test
    public void testOpenClosedCorrespondenceAuxConstructor() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msgPart = "Open flag should be opposite of closed flag for ";
        while (hand.cardsValue() < 21) {
            hand.add(SERVER.getNextCard());
            String msg = msgPart + hand.toString();
            assert hand.isOpen() == !hand.isClosed() : msg;
        }
    }
    
    @Test
    public void testNewHandShouldNotBeSettledHand() {
        Hand hand = new Hand(DEFAULT_WAGER);
        String msg = "New hand should not be a settled hand";
        assert !hand.isSettled() : msg;
    }
    
    @Test
    public void testNewHandAuxConstructorShouldNotBeSettledHand() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "New hand with just " + firstCard.toString() 
                + " should not be a settled hand";
        assert !hand.isSettled() : msg;
    }
    
    @Test
    public void testMarkNaturalBlackjackSettled() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard firstCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(firstCard);
        PlayingCard secondCard = CardStream.giveCard(Rank.ACE);
        hand.add(secondCard);
        hand.markSettled(Wager.Outcome.NATURAL_BLACKJACK);
        String msg = "Hand with " + firstCard.toString() + " and " 
                + secondCard.toString() 
                + " was marked settled, should be recognized as settled";
        assert hand.isSettled() : msg;
    }

    @Test
    public void testMarkNaturalBlackjackSettledAuxConstructorAceFirst() {
        PlayingCard firstCard = CardStream.giveCard(Rank.ACE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        hand.markSettled(Wager.Outcome.NATURAL_BLACKJACK);
        String msg = "Hand with " + firstCard.toString() + " and " 
                + card.toString() 
                + " was marked settled, should be recognized as settled";
        assert hand.isSettled() : msg;
    }

    @Test
    public void testMarkNaturalBlackjackSettledAuxConstructorTenFirst() {
        PlayingCard firstCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(Rank.ACE);
        hand.add(card);
        hand.markSettled(Wager.Outcome.NATURAL_BLACKJACK);
        String msg = "Hand with " + firstCard.toString() + " and " 
                + card.toString() 
                + " was marked settled, should be recognized as settled";
        assert hand.isSettled() : msg;
    }
    
    @Test
    public void testMarkSettledBlackjackMoreThanTwoCards() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        int value = assessValue(card);
        hand.add(card);
        card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        value += assessValue(card);
        hand.add(card);
        if (value == 10) {
            card = CardStream.giveCard(Rank.TWO);
            value += 2;
            hand.add(card);
        }
        if (value < 12) {
            card = CardStream.giveCard(TEN_CARD_PREDICATE);
            value += 10;
            hand.add(card);
        }
        if (value < 21) {
            Predicate<PlayingCard> predicate = predicateForBlackjack(value);
            card = CardStream.giveCard(predicate);
            hand.add(card);
        }
        hand.markSettled(Wager.Outcome.BLACKJACK);
        String msg = "Hand " + hand.toString() 
                + " was marked settled, should be recognized as such";
        assert hand.isSettled() : msg;
    }
    
    @Test
    public void testMarkSettledBlackjackMoreThanTwoCardsAuxConstructor() {
        PlayingCard firstCard = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        int value = assessValue(firstCard);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        value += assessValue(card);
        hand.add(card);
        if (value == 10) {
            card = CardStream.giveCard(Rank.TWO);
            value += 2;
            hand.add(card);
        }
        if (value < 12) {
            card = CardStream.giveCard(TEN_CARD_PREDICATE);
            value += 10;
            hand.add(card);
        }
        if (value < 21) {
            Predicate<PlayingCard> predicate = predicateForBlackjack(value);
            card = CardStream.giveCard(predicate);
            hand.add(card);
        }
        hand.markSettled(Wager.Outcome.BLACKJACK);
        String msg = "Hand " + hand.toString() 
                + " was marked settled, should be recognized as such";
        assert hand.isSettled() : msg;
    }
    
    @Test
    public void testMarkBustedHandSettled() {
        Hand hand = makeBustedHand();
        hand.markSettled(Wager.Outcome.BUST);
        String msg = "Hand " + hand.toString() 
                + " was marked settled, should be recognized as such";
        assert hand.isSettled() : msg;
    }

    @Test
    public void testMarkBustedHandSettledAuxConstructor() {
        Hand hand = makeBustedHandAuxConstructor();
        hand.markSettled(Wager.Outcome.BUST);
        String msg = "Hand " + hand.toString() 
                + " was marked settled, should be recognized as such";
        assert hand.isSettled() : msg;
    }

    /**
     * Test of the add procedure, of the Hand class.
     */
    @Test
    public void testAdd() {
        System.out.println("add");
        PlayingCard card = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER);
        hand.add(card);
        String msg = "Value should be greater than 0 after adding " 
                + card.toString();
        int value = hand.cardsValue();
        assert value > 0 : msg;
    }
    
    /**
     * Another test of the add procedure, of the Hand class.
     */
    @Test
    public void testCanNotAddSameCardTwice() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = SERVER.getNextCard();
        hand.add(card);
        String msg = "Should not be able to add " + card.toString() + " (@" 
                + Integer.toHexString(System.identityHashCode(card)) 
                + ") to hand twice";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + " but now hand is " + hand.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testCanNotAddSameCardTwiceAuxConstructorInstance() {
        PlayingCard firstCard = SERVER.getNextCard();
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        String msg = "Should not be able to add " + firstCard.toString() + " (@" 
                + Integer.toHexString(System.identityHashCode(firstCard)) 
                + ") to hand twice";
        Throwable t = assertThrows(() -> {
            hand.add(firstCard);
            System.out.println(msg + " but now hand is " + hand.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    /**
     * Another test of the add procedure, of the Hand class.
     */
    @Test
    public void testNoAddCardAfterWinning() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
        String msg = "Trying to add " + card.toString() + " to " 
                + hand.toString() + " should cause an exception";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + ", not reassessed hand value to " 
                    + hand.cardsValue());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoAddCardAfterWinningAuxConstructorInstanceAceFirst() {
        PlayingCard firstCard = CardStream.giveCard(Rank.ACE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(tenCard);
        PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
        String msg = "Trying to add " + card.toString() + " to " 
                + hand.toString() + " should cause an exception";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + ", not reassessed hand value to " 
                    + hand.cardsValue());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoAddCardAfterWinningAuxConstructorInstanceTenFirst() {
        PlayingCard firstCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        Hand hand = new Hand(DEFAULT_WAGER, firstCard);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        hand.add(ace);
        PlayingCard card = CardStream.giveCard(NOT_ACE_PREDICATE);
        String msg = "Trying to add " + card.toString() + " to " 
                + hand.toString() + " should cause an exception";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + ", not reassessed hand value to " 
                    + hand.cardsValue());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testNoAddCardAfterBusting() {
        Hand hand = makeBustedHand();
        PlayingCard card = SERVER.getNextCard();
        String msg = "Trying to add " + card.toString() + " to hand " 
                + hand.toString() + " should cause exception";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + ", not made hand " + hand.toString());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        String s = card.toASCIIString();
        String containsMsg = "Exception message should contain \"" + s + "\"";
        assert excMsg.contains(s) : containsMsg;
    }
    
    @Test
    public void testNoAddCardAfterBustingAuxConstructor() {
        Hand hand = makeBustedHandAuxConstructor();
        PlayingCard card = SERVER.getNextCard();
        String msg = "Trying to add " + card.toString() + " to hand " 
                + hand.toString() + " should cause exception";
        Throwable t = assertThrows(() -> {
            hand.add(card);
            System.out.println(msg + ", not made hand " + hand.toString());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        String s = card.toASCIIString();
        String containsMsg = "Exception message should contain \"" + s + "\"";
        assert excMsg.contains(s) : containsMsg;
    }
    
    @Test
    public void testNoSettlementBeforeMarkingSettled() {
        Hand hand = new Hand(DEFAULT_WAGER);
        PlayingCard card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        hand.add(card);
        card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        hand.add(card);
        String msg = "Since hand " + hand.toString() 
                + " is not settled, getting settlement should cause exception";
        Throwable t = assertThrows(() -> {
            Wager.Settlement badSettlement = hand.getSettlement();
            System.out.println(msg + ", not given " + badSettlement.toString());
        }, IllegalStateException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testGetSettlement() {
        System.out.println("getSettlement");
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        Wager.Outcome expected = Wager.Outcome.NATURAL_BLACKJACK;
        hand.markSettled(expected);
        Wager.Settlement settlement = hand.getSettlement();
        Wager.Outcome actual = settlement.getOutcome();
        String message = "Outcome for settling " + hand.toString() 
                + " should be " + expected.toString();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testGetSettlementAmountForNaturalBlackjack() {
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard ace = CardStream.giveCard(Rank.ACE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(ace);
        hand.add(tenCard);
        hand.markSettled(Wager.Outcome.NATURAL_BLACKJACK);
        Wager.Settlement settlement = hand.getSettlement();
        CurrencyAmount expected = Wager.Outcome.NATURAL_BLACKJACK
                .payoutFunction.apply(wager.getAmount());
        CurrencyAmount actual = settlement.getAmount();
        String message = "Getting settlement for wager of " + wager.toString() 
                + " on natural blackjack";
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testGetSettlementPlainBlackjack() {
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        hand.add(tenCard);
        int value = card.integerValue() + 10;
        if (value == 20) {
            hand.add(CardStream.giveCard(Rank.ACE));
        } else {
            Predicate<PlayingCard> predicate = predicateForBlackjack(value);
            card = CardStream.giveCard(predicate);
            hand.add(card);
        }
        Wager.Outcome expected = Wager.Outcome.BLACKJACK;
        hand.markSettled(expected);
        Wager.Settlement settlement = hand.getSettlement();
        Wager.Outcome actual = settlement.getOutcome();
        String message = "Outcome for settling " + hand.toString() 
                + " should be " + expected.toString();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testGetSettlementAmountForPlainBlackjack() {
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard card = CardStream.giveCard(REGULAR_PIP_CARD_PREDICATE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        hand.add(tenCard);
        int value = card.integerValue() + 10;
        if (value == 20) {
            hand.add(CardStream.giveCard(Rank.ACE));
        } else {
            Predicate<PlayingCard> predicate = predicateForBlackjack(value);
            card = CardStream.giveCard(predicate);
            hand.add(card);
        }
        hand.markSettled(Wager.Outcome.BLACKJACK);
        Wager.Settlement settlement = hand.getSettlement();
        CurrencyAmount expected = Wager.Outcome.BLACKJACK
                .payoutFunction.apply(wager.getAmount());
        CurrencyAmount actual = settlement.getAmount();
        String message = "Getting settlement for wager of " + wager.toString() 
                + " on plain blackjack hand " + hand.toString();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testGetSettlementBetterScore() {
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard card = CardStream.giveCard(TEN_CARD_PREDICATE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        hand.add(tenCard);
        Wager.Outcome expected = Wager.Outcome.BETTER_SCORE;
        hand.markSettled(expected);
        Wager.Settlement settlement = hand.getSettlement();
        Wager.Outcome actual = settlement.getOutcome();
        String message = "Outcome for settling " + hand.toString() 
                + " should be " + expected.toString();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testGetSettlementAmountForBetterScore() {
        Wager wager = makeWager();
        Hand hand = new Hand(wager);
        PlayingCard card = CardStream.giveCard(TEN_CARD_PREDICATE);
        PlayingCard tenCard = CardStream.giveCard(TEN_CARD_PREDICATE);
        hand.add(card);
        hand.add(tenCard);
        hand.markSettled(Wager.Outcome.BETTER_SCORE);
        Wager.Settlement settlement = hand.getSettlement();
        CurrencyAmount expected = Wager.Outcome.BETTER_SCORE
                .payoutFunction.apply(wager.getAmount());
        CurrencyAmount actual = settlement.getAmount();
        String message = "Getting settlement for wager of " + wager.toString() 
                + " on hand " + hand.toString();
        assertEquals(message, expected, actual);
    }
    
    @Test
    public void testPrimaryConstructorRejectsNullWager() {
        String msg = "Constructor should reject null wager";
        Throwable t = assertThrows(() -> {
            Hand badInstance = new Hand(null);
            System.out.println(msg + ", not create instance " 
                    + badInstance.getClass().getName() + "@" 
                    + Integer.toHexString(System
                            .identityHashCode(badInstance)));
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testAuxConstructorRejectsNullWager() {
        PlayingCard firstCard = SERVER.getNextCard();
        String msg = "Constructor should reject " + firstCard.toString() 
                + " with null wager";
        Throwable t = assertThrows(() -> {
            Hand badInstance = new Hand(null, firstCard);
            System.out.println(msg + ", not create instance " 
                    + badInstance.getClass().getName() + "@" 
                    + Integer.toHexString(System
                            .identityHashCode(badInstance)));
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testAuxConstructorRejectsNullCard() {
        int cents = RANDOM.nextInt(65536) + 64;
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount amount = new CurrencyAmount(cents, currency);
        Wager wager = new Wager(amount);
        String msg = "Constructor should reject " + wager.toString() 
                + " with null card";
        Throwable t = assertThrows(() -> {
            Hand badInstance = new Hand(wager, null);
            System.out.println(msg + ", not create instance " 
                    + badInstance.getClass().getName() + "@" 
                    + Integer.toHexString(System
                            .identityHashCode(badInstance)));
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testAuxConstructorRequiresNonInsuranceWager() {
        int cents = RANDOM.nextInt(65536) + 64;
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount amount = new CurrencyAmount(cents, currency);
        Wager wager = new Wager(amount, true);
        PlayingCard firstCard = SERVER.getNextCard();
        String msg = "Constructor should reject " + wager.toString() 
                + " because it's an insurance wager";
        Throwable t = assertThrows(() -> {
            Hand badInstance = new Hand(wager, firstCard);
            System.out.println(msg + ", not create instance " 
                    + badInstance.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testPrimaryConstructorRequiresNonInsuranceWager() {
        int cents = RANDOM.nextInt(65536) + 64;
        Currency currency = CurrencyChooser.chooseCurrency();
        CurrencyAmount amount = new CurrencyAmount(cents, currency);
        Wager wager = new Wager(amount, true);
        String msg = "Constructor should reject " + wager.toString() 
                + " because it's an insurance wager";
        Throwable t = assertThrows(() -> {
            Hand badInstance = new Hand(wager);
            System.out.println(msg + ", not create instance " 
                    + badInstance.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @AfterClass
    public static void tearDownClass() {
        System.out.println("Card server has " + SERVER.countRemaining() 
                + " cards remaining");
        System.out.println("Extra server has " + EXTRA_SERVER.countRemaining() 
                + " cards remaining");
    }
    
}
