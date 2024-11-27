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
  