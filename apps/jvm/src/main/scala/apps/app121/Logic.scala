package apps
package app121

import apps.app121.Event.{RollDice, SelectionPenalty}
import apps.app121.State
import apps.app121.Phase.*
import apps.app121.View.*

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
    val SHORTCUTCONNECTION: Map[Case, Case] = Map()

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
        ???
