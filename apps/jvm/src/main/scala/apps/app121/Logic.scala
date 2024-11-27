package apps
package app121

import apps.app121.Event.{DiceClicked, SelectionPenalty}
import apps.app121.State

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

    override val wire = app121.Wire

    override def init(clients: Seq[UserId]): State = 
        ???

    override def transition(state: State)(userId: UserId, event: Event): Try[Seq[Action[State]]]=
        ???

    override def project(state: State)(userId: UserId): View = 
        ???
