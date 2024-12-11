package apps.app121

import cs214.webapp.* 
import scala.util.{Failure, Success, Try}
import ujson.* 

object Wire extends  AppWire[Event, View]:
    import Event.* 
    import View.*
    import Penalty.*
    

    override object eventFormat extends WireFormat[Event]:
        override def encode(event: Event): Value = 
            event match
                case RollDice() => Obj("type" -> "RollDice")
                case SelectionPenalty(pen) =>
                    pen match
                        case Player(userId) => Obj("type" -> "Penalty","target" -> userId )
                        case NoOne() => Obj("type" -> "Penalty", "target" -> "")
                    
            

        override def decode(js: Value): Try[Event] = 
            Try:
                js("type").str match
                    case "RollDice" => RollDice()
                    case "Penalty" => 
                        js("target").str match
                            case "" => SelectionPenalty(NoOne())
                            case _ => SelectionPenalty(Player(js("target").str))
                    case _ => throw DecodingException(f"Unexpected event: $js")

    override object viewFormat extends WireFormat[View]:
        val positionWire = MapWire(StringWire, IntWire)
        val pawnWire = MapWire(StringWire, StringWire)

        override def encode(view: View): Value = 
           view match
            case Playing(phase, currentPlayer, positions, pawns, lastDiceRoll) =>
                Obj(
                    "type"-> "Playing",
                    "phase" -> PhaseViewFormat.encode(phase),
                    "currentPlayer" -> currentPlayer,
                    "positions" -> positionWire.encode(positions),
                    "pawns" -> pawnWire.encode(pawns),
                    "lastDiceRoll" -> lastDiceRoll
                )

            case Finished(winnerId) => Obj("type" -> "Finished", "winnerId" -> winnerId)
           

        override def decode(js: Value): Try[View] = 
            Try:
                js("type").str match
                    case "Playing" =>
                        Playing(
                            PhaseViewFormat.decode(js("phase")).get,
                            currentPlayer = js("currentPlayer").str,
                            positionWire.decode(js("positions")).get,
                            pawnWire.decode(js("pawns")).get,
                            lastDiceRoll = js("lastDiceRoll").num.toInt
                        )
                    case "Finished" =>
                        Finished(js("winnerId").str)
                    case _ => throw DecodingException(f"Unexpected view: $js")


    object PhaseViewFormat extends WireFormat[PhaseView]:
        import PhaseView.*
        override def encode(phaseView: PhaseView): Value = 
            phaseView match
                case RollDice => Obj("type" -> "RollDice")
                case ChoosePenalty => Obj("type" -> "ChoosePenalty")
                case WaitingDiceRolling => Obj("type" -> "WaitingDiceRolling")
                case WaitingPenaltyChoice => Obj("type" -> "WaitingPenaltyChoice")
            

        override def decode(js: Value): Try[PhaseView]= 
            Try:
                js("type").str match
                    case "RollDice" => PhaseView.RollDice
                    case "ChoosePenalty" => PhaseView.ChoosePenalty
                    case "WaitingDiceRolling" => PhaseView.WaitingDiceRolling
                    case "WaitingPenaltyChoice" => PhaseView.WaitingPenaltyChoice
                    case _ => throw DecodingException(f"Unexpected phase view $js")


