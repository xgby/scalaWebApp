package apps.app121

import cs214.webapp.*
import cs214.webapp.client.*
import cs214.webapp.client.graphics.WebClientAppInstance
import org.scalajs.dom
import scalatags.JsDom.all.*

import scala.scalajs.js.annotation.{JSExportAll, JSExportTopLevel}

import PhaseView.*
import View.*
import javax.swing.colorchooser.AbstractColorChooserPanel

@JSExportTopLevel("app121")
object UI extends WSClientApp:
    def appId: String = "app121"
    def uiId: String = "html"

    def init(userId: UserId, sendMessage: ujson.Value => Unit, target: dom.Element): ClientAppInstance =
        UIInstance(userId, sendMessage, target)

class UIInstance(userId: UserId, sendMessage: ujson.Value => Unit, target: dom.Element) 
    extends WebClientAppInstance[Event, View](userId, sendMessage, target):

    override val wire: AppWire[Event, View] = Wire


    override def render(userId: UserId, view: View): Frag =
        frag(
        h2(b("jeu de l'oie: "), "move forward to the last box!"),
        renderView(view)
        )

    def renderView(view: View): Frag = view match
        case Playing(phase, currentPlayer, positions, pawns) =>
            frag(
                p(i(phase match
                case RollDice => "It's your turn! Roll the dice."
                case ChoosePenalty => f"Choose wich opponent to penalize."
                case Waiting => f"It's $currentPlayer turn!"
                )),
                if phase == RollDice then dice() else frag(),
                if phase == ChoosePenalty then penalty(currentPlayer, positions.keys.toList, pawns) else frag(),
                renderBoard(positions, pawns)
            )
        case Finished(winnerId) => 
            frag(
                p(
                cls := "finished",
                f"$winnerId won!"
                )
            )
    def dice() =
        div(
            cls := "dice",
            "🎲",
            onclick := { () => sendEvent(Event.RollDice()) }
        )
    def penalty(currentPlayer: UserId, players: List[UserId], pawns: Map[UserId, Pawn]) =
        div(
            cls := "penaltys",
            for
                player <- players
                if player != currentPlayer
            yield div(
                cls := player,
                pawns(player),
                onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.Player(player))) }
            ),
            div(
                cls := "noOne",
                "no One",
                onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.NoOne())) }
            )
        )

    def renderBoard(positions: Map[UserId, Case], pawns: Map[UserId, Pawn]) =
        p(
            cls := "board",
            
        )


///  override def css: String = super.css +
