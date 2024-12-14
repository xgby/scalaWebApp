# Team 121

## Team members

```
 - Bignens Angéline - 371991, angeline.bignens@epfl.ch
 - Blanc Grégory Vincent - 355539, gregory.blanc@epfl.ch
 - Brasey Michaël - 356228, michael.brasey@epfl.ch
```
## Game Rules

Each player takes turns rolling the die and moves their pawn forward according to the number shown on the die. If a player lands on a box with a ladder, they may move their pawn along it. However, if they land on a box with a hole, they descend to its lower end. If the new box is already occupied, the player moves forward by one additional box. If an infinite loop occurs, the player will move to the highest box plus one.

To win, the player must land exactly on box 50. Otherwise, they move backward by the remaining number.

At the end of each turn, the player has the option to impose a penalty on another player. If they choose to do so, they can select any opponent to move backward by one box. If the new box is already occupied, the opponent moves back one additional box.

## How to play

The game is played in turns:
    At the beginning of their turn, the current player must press the die button to move forward.
    At the end of their turn, they can choose to impose a penalty by clicking on one of the buttons representing each a pawn of one of the opponents or on the "NoOne" button to avoid penalizing anyone.

![](apps/jvm/src/main/resources/www/static/app121.png)

## Original Proposal

### User stories

Jeu de l'oie:
    As a player, I can roll a die during my turn. After rolling, the player can decide whether to impose a penalty on another player and, if so, choose which player to penalize.

### Requirements

During each turn, the current player rolls a die, which generates a random number between 1 and 6. When a die is rolled, the player then moves forward the corresponding number of box on the board. If the player lands on a special box, the game applies unique effects: landing on a ladder propels the player forward to the end of the ladder, while landing on a hole sends the player backward to its other side.

After the movement is resolved, the player has the option to impose a penalty on another player. If they choose to do so, they can select any opponent to move backward by one box. When the penalty decision is made—or if no penalty is applied—the turn ends, and current player passes the hand to the next player. The game continues until one player reaches box number 50, securing victory and ending the game.

To roll a die, select a player to penalize, or choose not to impose a penalty, there are clickable buttons.

### Roles

Angéline will do the tests, Michaël the backend and Grégory the frontend.

### Mock-ups

![](mockups/app121.png)