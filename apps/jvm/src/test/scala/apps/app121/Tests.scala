package apps.app121

import cs214.webapp.*
import cs214.webapp.utils.WebappSuite
import scala.util.{Success, Failure}

class Tests extends WebappSuite[Event, State, View]:
    val sm = Logic()

    /** Projects a given state for each given player and extracts the [[Playing]] view.
     * 
     * @param userIds 
     *      the given sequence of userIds.
     * @param state 
     *      the given state of the game.
     */
    def projectPlayingViews(userIds: Seq[UserId])(state: State) = 
        userIds
            .map(sm.project(state))
            .map {
            case View.Playing(phase, currentPlayer, positions, pawns, lastDiceRoll) =>
                View.Playing(phase, currentPlayer, positions, pawns, lastDiceRoll)
            case _ =>
                fail("Expected Playing state, but got something else")
            }

     /** Projects the current game view for a specific player. 
      * 
      * @param userIds 
      *      the given userIds.
      * @param state 
      *      the given state of the game.
      */
    def projectSinglePlayerView(userId: UserId)(state: State) =
        val projection = sm.project(state)(userId)
        projection.assertInstanceOf[View.Playing]  

/// ## Initial state
    lazy val initState = sm.init(USER_IDS) //game initialized with all Players
    lazy val initStateOnePlayer = sm.init(Seq(UID0)) //game initialited with a single Player

    test("Jeu de l'oie: Initial state sets the correct first player"):
        val views = projectPlayingViews(USER_IDS)(initState)
        for (view <- views) do{
            view match{
                case View.Playing(_, currentPlayer, _, _, _) =>
                    assertEquals(currentPlayer, UID0)
                case _ =>
                    fail("Expected View.Playing")
            }
        }

    test("Jeu de l'oie: Initial state starts all players at the starting case"):
        val views = projectPlayingViews(USER_IDS)(initState)
        for (view <- views) do{
            view match{
                case View.Playing(_, currentPlayer, positions, _, _) =>
                    val playerPosition = positions(currentPlayer)
                    assertEquals(playerPosition, startCase)
                case _ =>
                    fail("Expected View.Playing")
            }  
        }

/// ## Playing state

    /**
      * Rolls the die for a given Player.
      * 
      * @param state
      *     the given state of the game.
      * @param userId
      *     the player for which we want to roll the die.
      */
    def rollDie(state: State, userId: UserId): State =

        //Check that the view is valid
        sm.project(state)(userId) match {
            case View.Playing(PhaseView.RollDice, currentPlayer, _, _, _) =>
                if (currentPlayer != userId) {
                    fail(s"It is not your turn! Current player is $currentPlayer.")
                }
            case _ =>
                fail("The game state is not in a valid View.Playing phase in RollDie")
        }

        //Check that the transition is correct
        sm.transition(state)(userId, Event.RollDice()) match {
            case Success(actions) => //When the transition has succeed
                actions.collectFirst { 
                    case Action.Render(updateState) => updateState 
                }.getOrElse {fail("No valid Action.Render found after rolling the die")}

            case Failure(exception) => //When the transition has failed
                fail(s"RollDie transition failed for user $userId: ${exception.getMessage}")
            }

    /**
      * Choose a penalty for a given Player.
      * 
      * @param state
      *     the given state of the game.
      * @param userId
      *     the player for which we want to make him choose a penalty ( he will always select NoOne ).
      */
    def chooseAPlayerPenalty(state: State, userId: UserId): State =

        //Check that the view is valid
        sm.project(state)(userId) match {
            case View.Playing(PhaseView.ChoosePenalty, currentPlayer, _, _, _) =>
                if (currentPlayer != userId) {
                    fail(s"It is not your turn! Current player is $currentPlayer.")
                }
            case _ =>
                fail("The game state is not in a valid View.Playing phase in choose a Player a Penalty")
        }

        //Check that the transition is correct
        sm.transition(state)(userId, Event.SelectionPenalty(Penalty.NoOne())) match {
            case Success(actions) => //When the transition has succeed
                actions.collectFirst { 
                    case Action.Render(updateState) => updateState 
                }.getOrElse {fail("No valid Action.Render found after choosing a penalty")}

            case Failure(exception) => //When the transition has failed
                fail(s"SelectionPenalty transition failed for user $userId: ${exception.getMessage}")
            }    
    
    /**
      * Play an entire game with one player.
      * 
      * @param initState
      *     the given state of the game.
      * @param userId
      *     the player that plays the game.
      */
    def playEntireGame(initState: State, userId: UserId): State =
        var currentState = initState
    
        while (currentState.phase != Phase.Done) {
            currentState.phase match {
                case Phase.RandomDice =>
                    // Roll the dice if the game is in the RandomDice phase
                    currentState = rollDie(currentState, userId)
                
                case Phase.Penalty =>
                    // Choose the penalty if the game is in the Penalty phase
                    currentState = chooseAPlayerPenalty(currentState, userId)
            
                case _ =>
                    fail(s"Unexpected phase: ${currentState.phase}")
            }
        }
        currentState

    test("Jeu de l'oie: The player should roll the die and move accordingly"):
        val stateAfterRoll = rollDie(initState, UID0)
        val newPosition = stateAfterRoll.positions(UID0)
        // Ensure the position has changed and is within bounds
        assert(newPosition > startCase && newPosition <= endCase)

    
    test("Jeu de l'oie: Penalty phase should be triggered after a roll dice event"):
        val rollDieTry = sm.transition(initState)(UID0, Event.RollDice())
    
        // Unwrap the Try
        rollDieTry match {
            case Success(actions) =>
                val updatedState = actions.collectFirst {
                    case Action.Render(state) => state
                }.getOrElse {fail("Transition did not result in a valid state")}

                // Project the updated state to the player's view (UID0)
                val view = projectSinglePlayerView(UID0)(updatedState)
                // Project the updated state to the player's view (UID1)
                val view2 = projectSinglePlayerView(UID1)(updatedState)
            
                assertEquals(view.phase, PhaseView.ChoosePenalty)
                assertEquals(view2.phase, PhaseView.WaitingPenaltyChoice)

            case Failure(exception) =>
                fail("Transition failed in rollDieTry")
        }

    test("Jeu de l'oie: RollDice phase should be triggered after a penalty event"):
        //the first Event is Roll a die
        val firstRoll =  sm.transition(initState)(UID0, Event.RollDice())
    
        // Unwrap the Try
        firstRoll match {
            case Success(actions) =>
                val rollState = actions.collectFirst {
                    case Action.Render(state) => state
                }.getOrElse {fail("Transition did not result in a valid state")}
        
                //the second event is appling a penalty
                val penaltyTry = sm.transition(rollState)(UID0, Event.SelectionPenalty(Penalty.Player(UID1)))        

                // Unwrap the Try
                penaltyTry match {
                    case Success(actions) =>
                        val updatedState = actions.collectFirst {
                            case Action.Render(state) => state
                        }.getOrElse {fail("Transition did not result in a valid state")}

                        // Project the updated state to the player's view (UID0)
                        val view = projectSinglePlayerView(UID0)(updatedState)
                        // Project the updated state to the player's view (UID1)
                        val view2 = projectSinglePlayerView(UID1)(updatedState)
            
                        assertEquals(view.phase, PhaseView.WaitingDiceRolling)
                        assertEquals(view2.phase, PhaseView.RollDice)

                    case Failure(exception) =>
                        fail("Transition failed in penaltryTry")
                }
            case Failure(exception) =>
                fail("Transition failed in firstRoll")    
        }    
      
/// ## End game state
    test("Jeu de l'oie: Game should end when a player reaches the end case"):
        val finalState = playEntireGame(initStateOnePlayer, UID0)

        assert(finalState.phase == Phase.Done)
        assert(finalState.positions(UID0) == endCase)


/// ## Additional tests
    test("Jeu de l'oie: The game should work with different players"):
        for
            n <- 1 to USER_IDS.length
            c <- USER_IDS.combinations(n)
            if c.contains(UID1)
        do
            playEntireGame(sm.init(Seq(UID1)),UID1)

    test("Jeu de l'oie: A player can't play when another player roll a die"):
        sm.transition(initState)(UID1, Event.RollDice()) match {
            case Success(_) =>
                fail("Player UID1 should not be allowed to roll a die when it's not his turn")
            case Failure(_) => () // The transition should fail, because UID1 is not allowed to play
        }     


/// ## Encoding and decoding
    test("Jeu de l'oie: Different views are not equal"):
        val v1 = View.Finished(UID0)
        val v2 = View.Finished(UID1)
        assertNotEquals(v1, v2) 

    test("Jeu de l'oie: Event wire"):
        val events = Seq(
            Event.RollDice(),
            Event.SelectionPenalty(Penalty.Player(UID0)),
            Event.SelectionPenalty(Penalty.NoOne())
        )
        for event <- events do
            event.testEventWire
          
    test("Jeu de l'oie: View wire"):
        for
            n <- 1 to USER_IDS.length
            userIds = USER_IDS.take(n)
        yield{
            for 
                u <- userIds 
            yield{
                val s = playEntireGame(sm.init(Seq(u)), u)
                sm.project(s)(u).testViewWire
            }
        }