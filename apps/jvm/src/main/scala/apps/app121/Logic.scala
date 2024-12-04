package apps
package app121

import apps.app121.Event.{RollDice, SelectionPenalty}
import apps.app121.State
import apps.app121.Phase.{RandomDice, Penalty, Done}
import apps.app121.View.{Playing, Finished}
import apps.app121.PhaseView.{RollDice, ChoosePenalty, Waiting}

import cs214.webapp.*
import cs214.webapp.server.{StateMachine}

import scala.util.{Failure, Success, Try}



class Logic extends StateMachine[Event, State, View]:
    import Action.* 

    override val appInfo: AppInfo = AppInfo(
        id = "app121",
        name = "Le jeu de l'Oie",
        description = "A small app to play to \" Le jeu de l'oie\"",
        year = 2024
    )

    val PAWNORDER = List("🟥", "🟧", "🟨","🟩", "🟦", "🟪", "🟫", "⬛",  "⬜")
    val SHORTCUTCONNECTION: Map[Case, Case] = Map(9 -> 11, 13->8, 17->23, 22->18, 27 -> 15, 26-> 34, 30-> 33, 40-> 42, 45-> 39, 49->32)

    override val wire = app121.Wire

    override def init(clients: Seq[UserId]): State = 
        State(
            clients.to(Vector),
            clients.map(_ -> 0).toMap,
            SHORTCUTCONNECTION,
            Phase.RandomDice,
            clients.map(e => e -> PAWNORDER(clients.indexOf(e))).toMap
        )

        

    override def transition(state: State)(userId: UserId, event: Event): Try[Seq[Action[State]]]=
        ???

    override def project(state: State)(userId: UserId): View = 
        if(state.phase == Done) then
            getWinner(state) match
                case Some(user) => View.Finished(user)
                case None => throw new IllegalStateException   
        else
            if state.players.head == userId then
                state.phase match
                    case RandomDice => View.Playing(PhaseView.RollDice, state.players.head, state.positions, state.pawns)
                    case Penalty => View.Playing(PhaseView.ChoosePenalty, state.players.head, state.positions, state.pawns)
                    case Done => throw new IllegalStateException()
            else View.Playing(PhaseView.Waiting, state.players.head, state.positions, state.pawns) 
            


    def getWinner(state: State): Option[UserId] = 
        state.positions.find((u, p) => p == 49) match
            case Some((u,p)) => Some(u)
            case None => None
        
        

