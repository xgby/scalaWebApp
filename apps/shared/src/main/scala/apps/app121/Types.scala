package apps.app121

import cs214.webapp.UserId

/** Represents the different types of events that can occur during the game. */
enum Event:
  /** Event triggered when a user clicks on the die.*/
  case RollDice()

  /** Event triggered when a penalty needs to be selected.
    *
    * @param player
    *   The player affected by the penalty.
    */
  case SelectionPenalty(player: Penalty)

/** Represents the penalty applied to a player. */
enum Penalty:
  /** A penalty applied to a specific player.
    *
    * @param id
    *   The identifier of the penalized player.
    */
  case Player(id: UserId)

  /** Indicates that no penalty is applied. */
  case NoOne()

/** Type alias for representing the index of a case on the board. */
type Case = Int

/** Type alias for representing the pawn of the player. */
type Pawn = String

/** The starting case on the game board. */
val startCase = 1

/** The ending case on the game board. */
val endCase = 50

/** Represents the different phases of the game. */
enum Phase:
  /** The phase where the die is rolled randomly. */
  case RandomDice

  /** The phase where penalties are applied. */
  case Penalty

  /** The phase where the game is completed. */
  case Done

/** Represents the state of the game at any point in time.
  *
  * @param players
  *   A vector of players participating in the game.
  * @param positions
  *   A mapping of players to their current positions on the board.
  * @param connections
  *   A mapping of board cases to their linked cases.
  * @param phase
  *   The current phase of the game.
  * @param pawns
  *   A mapping of players to their current pawn colors.
  */
case class State(
    players: Vector[UserId],
    positions: Map[UserId, Case],
    connections: Map[Case, Case],
    phase: Phase,
    pawns: Map[UserId, Pawn],
    lastDiceRoll: Int
)

/** Represents the viewable state of the game. */
enum View:
  /** The game is ongoing.
    *
    * @param phase
    *   The current phase of the game.
    * @param currentPlayer
    *   The player whose turn it is.
    * @param positions
    *   The positions of all players on the game board.
    * @param pawns
    *   The color of the pawns of all players on the game board.
    * 
    */
  case Playing(phase: PhaseView, currentPlayer: UserId, positions: Map[UserId, Case], pawns: Map[UserId, Pawn], lastDiceRoll: Int)

  /** The game has concluded.
    *
    * @param winnerId
    *   The identifier of the winning player.
    */
  case Finished(winnerId: UserId)

/** Represents the viewable phases of the game. */
enum PhaseView:
  /** The phase where the player rolls the die. */
  case RollDice

  /** The phase where a penalty must be chosen. */
  case ChoosePenalty

  /** The phase whene another player's turn is in progress, and it must roll the dice */
  case WaitingDiceRolling

  /** The phase when another player see the dice roll result and wait the choice of the penalty*/
  case WaitingPenaltyChoice
