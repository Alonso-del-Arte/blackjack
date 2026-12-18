# Blackjack variants

There are a lot of variants of blackjack, even if we ignore individual casino 
variations regarding what pairs may be split, how many decks are used, what the 
payouts are and whether or not a dealer must stand on a soft 17.

The game that I'm focusing on in this project, described in [the game rules 
document](GameRules.md), is sometimes called "American blackjack." It's what you 
can expect to play at most casinos in the United States.

Everything else described in this document is a variant. But if the only 
deviation in how the game is played in a given casino is a 6:5 payout instead of 
a 3:2 payout for natural blackjack, I don't consider that a separate variant.

I am vaguely aware of variants with Jokers. It doesn't seem to be a given that 
the Jokers would be wild, which could theoretically give a player an advantage. 
But casinos always find a way to erode such advantages. Or at least limit them, 
such as, for example, putting in only one Joker in a 6-deck shoe.

## Atlantic City blackjack

This variant, which first emerged in Atlantic City casinos, allows late 
surrender, in which you can give up half the bet of a bad hand rather than play 
the hand to the grueling end. For example, your hand's value is 15, the dealer 
is showing a Ten of Clubs and you believe you will bust if you take another 
card. If the dealer doesn't have natural blackjack, then you may surrender half 
your wager and keep the other half, instead of losing your whole wager when the 
dealer stands on something higher than 15.

Also, you can split pairs thrice, which might in some cases be a better way to 
cope with a bad hand (such as a pair of Eights). 

Payout for natural blackjack is 6 to 5, rather than 3 to 2, depending on the 
casino. Though it has been a general trend for casinos to get stingier with 
payouts overall.

## Blackjack Switch&reg;

Each player gets two hands, each with the same wager. But the thing that sets 
this game apart from other blackjack games is that a player can switch cards 
between hands. To compensate for this player advantage, the dealer doesn't bust 
on 22.

Upon sitting down at the Blackjack Switch table, a player makes two identical 
wagers. The dealer gives the player two pairs of cards for a total of four 
cards.

The dealer is expected to give the cards in such a way that the second card of 
each hand is clearly on top of the first card dealt. The second card of the hand 
is then called the "top" card, which is confusing because because one might 
misunderstand and think "top" card refers to the card with the higher value.

For example, suppose you get a Queen of Clubs and a Three of Diamonds in one 
hand, with the Three of Diamonds as the top card of that hand, and an Eight of 
Clubs and a Jack of Spades, with the Jack of Spades as the top card of that 
hand. In the latter hand, the Jack of Spades is both the top card and the 
higher-valued card of the two, whereas in the former the Three of Diamonds is 
the top card even though it has a lower value than the first card of that hand.

Just as in regular blackjack, only the dealer may touch the cards. To request 
the top cards be switched, say "switch" or make a switch hand signal to the 
dealer. In the example from the previous paragraph, you would have a hand with a 
Queen of Clubs and a Jack of Spades (for a total value of 20) and a hand with an 
Eight of Clubs and a Three of Diamonds (for a total value of 11).

The game then proceeds conceptually the same as regular blackjack in which a 
player has two hands due to splitting, even though splitting would not give 
cards such as the ones in the example here.

This means the player then plays the two hands separately. In the example, you 
might decide to stand on the hand with two royals, as another card has a high 
probability of going bust. But you might decide to get another card for your 
hand with two pip cards, as the worst that could happen with that one is that 
you only barely increase the value of that hand.

Obviously switching is not allowed if either of a player's two hands are a 
natural blackjack. Presumably switching is always otherwise allowed even if the 
two top cards are of the same value, though perhaps players would have enough 
sense to not ask for a switch in that situation.

I'm guessing that splitting is allowed for hands that would be allowed to be 
split at the casino's regular blackjack tables, but then the switching option 
would be off the table.

## European blackjack

This variant originated in European casinos. The dealer at first only has a face 
up card, and it is only right before settling bets that the dealer takes a 
second card.

You might come across this variant at Canadian casinos.

## Perfect pairs

If a player's first two cards are of the same value or they're both royal cards, 
that player wins a side bet.

## Spanish 21

Standard decks are used but with the Tens removed. This makes natural blackjack 
harder to get, but when you do get blackjack, you win even if the dealer also 
has natural blackjack. If you get to 21 by three or more cards, you also beat 
the dealer, unless the dealer happens to have natural blackjack, in which case 
the dealer wins.

The payout for natural blackjack in Spanish 21 is 3:2, as it would be unfair to 
reduce it to 6:5 given that natural blackjack is harder to get in this variant.

Note that Spanish 21 is a registered trademark of Masque Publishing since 2001, 
renewed in 2020. I don't have a Spanish 21 license. While I don't discourage you 
from using my software package to play Spanish 21, I don't encourage that 
either. Look in the `AbridgedDeck` class.

## Vegas Strip blackjack

Not quite understanding how this one differs from standard blackjack...

### Central Las Vegas Strip blackjack

Nor am I sure how this one differs from "regular" Vegas Strip blackjack...
