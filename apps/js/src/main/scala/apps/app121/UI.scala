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
        view match
            case Playing(phase, currentPlayer, positions, pawns) =>
                frag(
                    div(
                        cls := "game-container",
                        gameMessage(phase, currentPlayer),
                        dice(phase == PhaseView.RollDice),
                        board(positions, pawns),
                        renderPenalty(currentPlayer, pawns, phase == PhaseView.ChoosePenalty),
                        currentPlayerDisplay(currentPlayer, pawns)
                    )
                )
            case Finished(winnerId) =>
                div(
                    cls := "game-container",
                    h1(s"🎉 $winnerId won! 🎉")
                )

    def gameMessage(phase: PhaseView, currentPlayer: UserId): Frag =
        div(
            cls := "game-message",
            phase match
                case RollDice => "It's your turn! Roll the dice."
                case ChoosePenalty => "Choose which opponent to penalize."
                case Waiting => s"It's $currentPlayer's turn!"
        )

    def dice(show :Boolean) =
        if show then
            div(
                cls := "dice",
                "🎲",
                onclick := { () => sendEvent(Event.RollDice()) }
            )
        else frag()

    def renderPenalty(currentPlayer: UserId, pawns: Map[UserId, Pawn], show :Boolean) =
        if show then
            div(
                cls := "penalty-buttons",
                frag(
                    pawns.toList.filter(_._1 != currentPlayer).map((player, pawn) =>
                        button(
                            cls := "penalty-button",
                            pawn,
                            onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.Player(player))) }
                        )
                    )
                ),
                button(
                    cls := "penalty-button no-one",
                    "No One",
                    onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.NoOne())) }
                )
            )
            else frag()
        
    def currentPlayerDisplay(currentPlayer: UserId, pawns: Map[UserId, Pawn]): Frag =
        div(
            cls := "current-player",
            s"Current Player: ${pawns(currentPlayer)}"
        )

    def board(positions: Map[UserId, Case], pawns: Map[UserId, Pawn]): Frag = {
        val casesPerRow = 10

        val rows = (startCase to endCase)
            .grouped(casesPerRow)
            .zipWithIndex
            .map { case (cases, rowIndex) =>
                val orderedCases = 
                    if (rowIndex % 2 == 0) cases
                    else cases.reverse

                div(
                    cls := s"row row-$rowIndex",
                    orderedCases.map { caseNumber =>
                        div(
                            cls := s"cell cell-$caseNumber",
                            positions.find(_._2 == caseNumber).map { case (playerId, _) =>
                                div(cls := s"pawn player-$playerId", pawns(playerId))
                            }
                        )
                    }
                )
            }

        div(
            cls := "board",
            div(
            cls := "board-container",
                img(src:="/../../../../../static/app121.png", cls := "board-image")
            ),
            rows.toSeq
        )
    }




    override def css: String = super.css +
        """
        | .game-container {
        |     display: flex;
        |     flex-direction: column;
        |     align-items: center;
        |     min-height: 100vh;
        |     text-align: center;
        |  }
        |
        | .board-container {
        |     display: flex;
        |     justify-content: center;
        |     align-items: center;
        |     width: 100%;
        |     height: auto; 
        | }
        |
        | .board-image {
        |     display: block;
        |     max-width: 150%;
        |     height: auto;
        |     margin-left: auto;
        |     margin-right: auto;
        | }
        |
        | .dice {
        |     position: absolute;
        |     top: 22.6%;
        |     left: 82.5%;
        |     display: flex;
        |     align-items: center;
        |     background: #f5f5f5;
        |     border: 2px solid #ccc;
        |     border-radius: 5px;
        |     padding: 20px 40px;
        |     cursor: pointer;
        |     font-size: 75px;
        |     box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.1);
        | }
        |
        | .dice:hover {
        |     background: #eaeaea;
        | }
        |
        | .game-message {
        |    font-size: 20px;
        |    font-weight: bold;
        |    margin-bottom: 20px;
        |    text-align: center;
        | }
        |
        | .current-player {
        |    font-size: 18px;
        |    margin-top: 20px;
        |    text-align: center;
        | }
        """.stripMargin


