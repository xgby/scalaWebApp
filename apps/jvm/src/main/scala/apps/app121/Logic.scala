package apps
package app121

import apps.app121.Event.{RollDice, SelectionPenalty}
import apps.app121.State
import apps.app121.Phase.{RandomDice, Penalty, Done}
import apps.app121.View.{Playing, Finished}
import apps.app121.PhaseView.{RollDice, ChoosePenalty, WaitingDiceRolling, WaitingPenaltyChoice}
import apps.app121.Penalty.{Player, NoOne}

import cs214.webapp.*
import cs214.webapp.server.{StateMachine}

import scala.util.{Failure, Success, Try}
import scala.util.Random
import scala.annotation.targetName



class Logic extends StateMachine[Event, State, View]:
    import Action.* 

    override val appInfo: AppInfo = AppInfo(
        id = "app121",
        name = "Le jeu de l'Oie",
        description = "A small app to play to \" Le jeu de l'oie\"",
        year = 2024
    )

    val PAWNORDER = List("🟪","🟥", "🟩","🟦","🟨","⬛","🟧","⬜", "🟫")
    val SHORTCUTCONNECTION: Map[Case, Case] = Map(9 -> 11, 13->8, 17->23, 22->18, 27 -> 15, 26-> 34, 30-> 33, 40-> 42, 45-> 39, 49->32)
    val randomGen = new Random()
    val MOVEWHENPENALTY:Int = -1;

    override val wire = app121.Wire

    override def init(clients: Seq[UserId]): State = 
        require(clients.size <= PAWNORDER.size, "There are too many players, you can have maximum 9 players")
        State(
            clients.to(Vector),
            clients.map(_ -> 1).toMap,
            SHORTCUTCONNECTION,
            Phase.RandomDice,
            clients.map(e => e -> PAWNORDER(clients.indexOf(e))).toMap,
            0
        )

        

    override def transition(state: State)(userId: UserId, event: Event): Try[Seq[Action[State]]]= 
        Try:
            (state.phase, event) match
                case (Done, _) => throw IllegalMoveException("Game ended")
                case (RandomDice, SelectionPenalty(targetedPlayer)) => throw IllegalMoveException("You must roll dice, not select a penalty")
                case (Penalty, Event.RollDice()) => throw IllegalMoveException("You must select a penalty, not roll the dice")
                case (RandomDice, Event.RollDice()) =>
                    if(state.players.head != userId) then throw NotYourTurnException()
                    else
                        val diceRoll = randomGen.nextInt(6) + 1
                        val newPosition = computeNewPosition(
                            state.positions(userId), 
                            diceRoll,
                            state.positions.filter((u,p) => u!= userId),
                            state.connections
                            )
                        newPosition match
                            case 50 => Seq(Render(state.copy(positions = state.positions + (userId -> newPosition), phase = Done, lastDiceRoll = diceRoll)))
                            case _ => Seq(Render(state.copy(positions = state.positions + (userId -> newPosition), phase = Penalty, lastDiceRoll = diceRoll)))
                            
                case (Penalty, SelectionPenalty(targetedPlayer)) =>
                    if(state.players.head != userId) then throw NotYourTurnException()
                    else
                        targetedPlayer match
                            case NoOne() => Seq(Render(state.copy(players = state.players.tail:+(state.players.head), phase = RandomDice)))
                            case Player(targetedPlayerId) =>
                                val newPosition = computeNewPosition(
                                    state.positions(targetedPlayerId),
                                    MOVEWHENPENALTY,
                                    state.positions.filter((u,p) => u!= targetedPlayerId),
                                    state.connections
                                )
                                Seq(Render(state.copy(
                                    positions = state.positions + (targetedPlayerId -> newPosition),
                                    players = state.players.tail:+ state.players.head,
                                    phase = RandomDice)
                                    )
                                )

    override def project(state: State)(userId: UserId): View = 
        if(state.phase == Done) then
            getWinner(state) match
                case Some(user) => View.Finished(user)
                case None => throw new IllegalMoveException("No winner but the game is finished")   
        else
            if state.players.head == userId then
                state.phase match
                    case RandomDice => View.Playing(PhaseView.RollDice, state.players.head, state.positions, state.pawns, state.lastDiceRoll)
                    case Penalty => View.Playing(PhaseView.ChoosePenalty, state.players.head, state.positions, state.pawns, state.lastDiceRoll)
                    case Done => throw new IllegalStateException()
            else 
                state.phase match
                    case RandomDice => View.Playing(PhaseView.WaitingDiceRolling, state.players.head, state.positions, state.pawns, state.lastDiceRoll)
                    case Penalty => View.Playing(PhaseView.WaitingPenaltyChoice, state.players.head, state.positions, state.pawns, state.lastDiceRoll)
                    case Done => throw new IllegalStateException()
                
                
            

    /* 
        Determine if a player has won the game (someone is on the case 50)

        Return a option
            Some if a winner is found
            None is nobody won yet
     */
    def getWinner(state: State): Option[UserId] = 
        state.positions.find((u, p) => p == 50) match
            case Some((u,p)) => Some(u)
            case None => None
    
    /* 
        Compute the new position. 

        Move rules:
            The new position can't be the same as another player (We move one more until we get a valid position)
            When we arrive on a hole or a ladder, we take it.
            If we reach the position 1, we stop to move. If we go beyond the case 50, we go back the remaining number of move
            If we enter into a cycle, we put the player to the highest case in the cycle + 1

        Require:
            the current position must be on the range [1:50]
            The move must be in the possible range [-6:6]
            
        Return:
            The new position for the position and the nb of move given in parameter
     */
    def computeNewPosition(currentPosition: Int, nbCaseToMove: Int, OtherPlayersPositions: Map[UserId, Case], paths:Map[Case, Case] ): Int =
        {
        require(currentPosition >=1 && currentPosition <= 50)
        require(nbCaseToMove >= (-6) && nbCaseToMove <=6)
        def computeNewPositionRecur(currentPositionRecur: Int, nbCaseToMoveRecur: Int, alreadyVisitedPosition: List[Case]): Int = 
            val newPosition: Int = currentPositionRecur + nbCaseToMoveRecur
            //Check if we are in a cycle
            if (alreadyVisitedPosition.contains(newPosition)) then computeNewPositionRecur(alreadyVisitedPosition.max() + 1, 0, List.empty)
            else
                val alreadyVisitedPositionUpdated = newPosition :: alreadyVisitedPosition
                if(newPosition> 50) then 
                    computeNewPositionRecur(50, 50- newPosition, alreadyVisitedPositionUpdated)
                else
                    if(OtherPlayersPositions.exists((u,p) => p == newPosition)) then
                        if(nbCaseToMove >= 0)  then 
                            computeNewPositionRecur(newPosition, 1, alreadyVisitedPositionUpdated)
                        else computeNewPositionRecur(newPosition, -1, alreadyVisitedPositionUpdated)
                    else
                        if(paths.contains(newPosition)) then
                            computeNewPositionRecur(paths(newPosition), 0,alreadyVisitedPositionUpdated)
                        else
                            if(newPosition<= 1) then
                                1
                            else
                                newPosition
        computeNewPositionRecur(currentPosition, nbCaseToMove, List.empty)
        }.ensuring(newPosition => newPosition>=1 && newPosition <=50)