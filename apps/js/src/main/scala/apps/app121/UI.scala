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

    /* Initializes the client application instance. */
    def init(userId: UserId, sendMessage: ujson.Value => Unit, target: dom.Element): ClientAppInstance =
        UIInstance(userId, sendMessage, target)

class UIInstance(userId: UserId, sendMessage: ujson.Value => Unit, target: dom.Element) 
    extends WebClientAppInstance[Event, View](userId, sendMessage, target):

    override val wire: AppWire[Event, View] = Wire

    override def render(userId: UserId, view: View): Frag =
        view match
            case Playing(phase, currentPlayer, positions, pawns, lastDiceRoll) =>
                frag(
                    div(
                        cls := "game-container",
                        gameMessage(phase, currentPlayer),
                        dice(phase, lastDiceRoll),
                        board(positions, pawns),
                        renderPenalty(currentPlayer, pawns, phase == PhaseView.ChoosePenalty),
                        currentPlayerDisplay(currentPlayer, pawns),
                        listPlayers(pawns)
                    )
                )
            case Finished(winnerId) => end(winnerId == userId, winnerId)
    
    /* Displays a list of players and their corresponding pawns. */
    def listPlayers(pawns: Map[UserId, Pawn]) =
        div(
            cls := "mapPlayers",
            for
                (user, pawn) <- pawns.toList.sortBy(_._2)
            yield
                div(
                    cls := "player",
                    pawn + " => " + user
                )
        )

    /* Renders a message and image based on whether the current user wins or loses.*/
    def end(win: Boolean, winner: UserId): Frag =
        if win then 
            div(
                cls := "game-container",
                h1("🎉 You win! 🎉"),
                img(
                    cls := "win-image",
                    src:="/../../../../../static/win.png"
                )
            )
        else
            div(
                cls := "game-container",
                h1(s"$winner wins!🫡 You lose.😭"),
                img(
                    cls := "win-image",
                    src:="/../../../../../static/loose.png"
                )
            )

    /* Displays a game status message based on the current phase and active player.*/
    def gameMessage(phase: PhaseView, currentPlayer: UserId): Frag =
        div(
            cls := "game-message",
            phase match
                case RollDice => "It's your turn! Roll the dice."
                case ChoosePenalty => "Choose which opponent to penalize."
                case WaitingDiceRolling | WaitingPenaltyChoice => s"It's $currentPlayer's turn!"

        )

    /* Renders a clickable dice or shows the last dice roll result, depending on the game phase.*/
    def dice(phase :PhaseView, lastDiceRoll: Int) =
        val phaseDice = phase == PhaseView.RollDice
        val phaseNumDice = phase == PhaseView.ChoosePenalty || phase == PhaseView.WaitingPenaltyChoice
        if phaseDice then
            div(
                cls := "dice",
                "🎲",
                onclick := { () => sendEvent(Event.RollDice()) }
            )
        else if (phaseNumDice) then
            div(
                cls := "showDice",
                h1(s"Dice result: $lastDiceRoll"),
            )
        else frag()

    /* Displays penalty options for the current player to select during the penalty phase.
       Only the other players and "noOne" are showed.*/
    def renderPenalty(currentPlayer: UserId, pawns: Map[UserId, Pawn], show :Boolean) =
        if show then
            div(
                cls := "penalty",
                frag(
                    for 
                        (player, pawn) <- pawns.toList.sortBy(_._2)
                        if player != currentPlayer
                    yield
                        button(
                            cls := s"penalty-buttons",
                            pawn,
                            onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.Player(player))) }
                        )
                ),
                button(
                    cls := "penalty-buttons",
                    "No One",
                    onclick := { () => sendEvent(Event.SelectionPenalty(Penalty.NoOne())) }
                )
            )
            else frag()
        
    /* Shows the pawn of the current active player.*/
    def currentPlayerDisplay(currentPlayer: UserId, pawns: Map[UserId, Pawn]): Frag =
        div(
            cls := "current-player",
            s"Current Player: ${pawns(currentPlayer)}"
        )

    /* Generates the game board with positions and pawns displayed in the grid.*/
    def board(positions: Map[UserId, Case], pawns: Map[UserId, Pawn]): Frag = {
        val casesPerRow = 10

        val rows = (startCase to endCase)
            .grouped(casesPerRow)
            .toSeq
            .reverse
            .zipWithIndex
            .map((cases, rowIndex) =>
                val orderedCases = 
                    if (rowIndex % 2 == 0) cases
                    else cases.reverse

                div(
                    cls := "row",
                    orderedCases.map(caseNumber =>
                        div(
                            cls := "cell",
                            div(
                                positions.find(_._2 == caseNumber).map ((playerId, _) =>
                                    div(cls := "pawn", pawns(playerId))
                                )
                            )
                        )
                    )
                )
            )
        div(
            cls := "board",
            img(
                cls := "board-image",
                src:="/../../../../../static/app121.png"
                ),
            div(
                cls := "cases-container",
                rows.toSeq
            )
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
        |  .mapPlayers {
        |    position: absolute;
        |    display: flex;
        |    left: 50%;
        |    transform: translateX(460px);
        |    margin-left: 20px;
        |    margin-bottom: 0px;
        |    height: 420px;
        |    top: 433px;
        |    flex-direction: column;
        |    justify-content: end;
        | }
        |
        |  .player {
        |     align-self: start;
        |     font-size: 33.5px;
        |   }
        |
        |  .win-image {
        |     display: block;
        |     width: 150%;
        |     height: auto;
        |     margin-left: 0px;
        |     margin-right: 0px;
        | }
        |
        | .penalty {
        |     display: flex;
        |     flex-direction: column;
        |     align-items: self-end;
        |     position: absolute;
        |     top: 207px;
        |     right: 50%;
        |     transform: translateX(-460px);
        |     margin-right: 15px;
        | }
        |
        | .penalty-buttons {
        |     background: #f5f5f5;
        |     border: 2px solid #ccc;
        |     border-radius: 5px;
        |     cursor: pointer;
        |     padding: 10px;
        |     margin: 5px;
        |     font-size: 29px;
        | }
        |  .penalty-buttons:hover {
        |     background: #eaeaea;
        |  }
        |
        | .board {
        |     position: relative;
        |     width: 150%; 
        |     height: auto;
        |     display: flex;
        |     justify-content: center;
        |     align-items: center;
        | }
        |
        | .board-image {
        |     display: block;
        |     width: 100%;
        |     height: auto;
        |     margin-left: 0px;
        |     margin-right: 0px;
        | }
        |
        | .cases-container {
        |     position: absolute;
        |     top: 0;
        |     left: 0;
        |     width: 100%;
        |     height: 100%;
        |     display: grid;
        |     grid-template-rows: repeat(5, 1fr);
        | }
        |
        | .row {
        |     display: grid;
        |     grid-template-columns: repeat(10, 1fr);
        | }
        |
        | .cell {
        |     display: flex;
        |     justify-content: center;
        |     align-items: center;
        | }
        |
        | .pawn {
        |     font-size: 40px;
        |     display: flex;
        |     justify-content: center;
        |     align-items: center;
        | }
        | .showDice {
        |     position: absolute;
        |     top: 186px;
        |     left: 50%;
        |     transform: translateX(460px);
        |     margin-left: 20px;
        | }
        |
        | .dice {
        |     position: absolute;
        |     top: 210px;
        |     left: 50%;
        |     transform: translateX(460px);
        |     margin-left: 20px;
        |     background: #f5f5f5;
        |     border: 2px solid #ccc;
        |     border-radius: 5px;
        |     padding: 20px 40px;
        |     cursor: pointer;
        |     font-size: 75px;
        | }
        |
        | .dice:hover {
        |     background: #eaeaea;
        | }
        |
        | .game-message {
        |     font-size: 20px;
        |     font-weight: bold;
        |     margin-bottom: 20px;
        |     text-align: center;
        | }
        |
        | .current-player {
        |     font-size: 30px;
        |     margin-top: 20px;
        |     text-align: center;
        | }
        """.stripMargin


