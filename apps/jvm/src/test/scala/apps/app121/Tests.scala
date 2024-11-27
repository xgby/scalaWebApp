package apps.app121

import cs214.webapp.*
import cs214.webapp.utils.WebappSuite

class Tests extends WebappSuite[Event, State, View]:
    val sm = Logic() 


/// ## Initial state


/// ## Encoding and decoding
    test("Jeu de l'oie: Different views are not equal"):
        val v1 = View.Finished(UID0)
        val v2 = View.Finished(UID1)
        assertNotEquals(v1, v2)

    test("Jeu de l'oie: Different events of rolling the die are not equal"):
        val e1 = Event.DiceClicked(1)
        val e2 = Event.DiceClicked(2)
        assertNotEquals(e1, e2)    