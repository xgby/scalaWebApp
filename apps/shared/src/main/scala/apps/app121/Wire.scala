package apps.app121

import cs214.webapp.* 
import scala.util.{Failure, Success, Try}

object Wire extends  AppWire[Event, View]:
    import Event.* 
    import View.* 
    import ujson.* 

    override object eventFormat extends WireFormat[Event]:
        override def encode(event: Event): Value = 
            ???

        override def decode(js: Value): Try[Event] = 
            ???

    object viewFormat extends WireFormat[View]:
        override def encode(view: View): Value = 
            ???

        override def decode(js: Value): Try[View] = 
            ???

    object PhaseViewFormat extends WireFormat[PhaseView]:
        override def encode(view: PhaseView): Value = 
            ???

        override def decode(js: Value): Try[PhaseView] = 
            ???
