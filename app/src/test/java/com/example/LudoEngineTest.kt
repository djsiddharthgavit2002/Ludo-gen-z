package com.example

import com.example.data.LocalMatchSnapshot
import com.example.data.SavedGameDoc
import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.game.PlayerColor
import com.example.game.VoiceEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

    private val names = listOf("Red", "Blue", "Green", "Yellow")

    @Test
    fun `active turn order cycles Red and Green`() {
        assertEquals(listOf(PlayerColor.RED, PlayerColor.GREEN), PlayerColor.ACTIVE_PLAYERS)
        assertEquals(PlayerColor.GREEN, PlayerColor.RED.nextActive())
        assertEquals(PlayerColor.RED, PlayerColor.GREEN.nextActive())
        assertEquals(PlayerColor.RED, PlayerColor.fromActiveIndex(0))
        assertEquals(PlayerColor.RED, PlayerColor.fromActiveIndex(1))
        assertEquals(PlayerColor.GREEN, PlayerColor.fromActiveIndex(2))
        assertEquals(PlayerColor.RED, PlayerColor.fromActiveIndex(3))
    }

    @Test
    fun `initial board creates 8 tokens for Red and Green only`() {
        val tokens = LudoEngine.createInitialTokens()
        assertEquals(8, tokens.size)
        assertEquals(listOf(0, 1, 2, 3, 8, 9, 10, 11), tokens.map { it.id })
        assertTrue(tokens.all { it.owner in PlayerColor.ACTIVE_PLAYERS && it.step == -1 })
    }

    @Test
    fun `player needs 6 to deploy token from home base and gets extra turn on 6`() {
        val tokens = LudoEngine.createInitialTokens()
        for (roll in 1..5) {
            assertTrue(LudoEngine.getMovableTokenIds(tokens, PlayerColor.RED, roll).isEmpty())
        }
        assertEquals(setOf(0, 1, 2, 3), LudoEngine.getMovableTokenIds(tokens, PlayerColor.RED, 6))

        val move = LudoEngine.applyMove(tokens, tokenId = 0, PlayerColor.RED, 6, names)
        assertEquals(0, move.updatedTokens.first { it.id == 0 }.step)
        assertTrue(move.extraTurnGranted)
        assertEquals(PlayerColor.RED, move.nextPlayer)
    }

    @Test
    fun `both human players take manual alternating turns and move tokens accurately`() {
        var tokens = LudoEngine.createInitialTokens()
        // Deploy one token for each active player using 6
        tokens = LudoEngine.applyMove(tokens, 0, PlayerColor.RED, 6, names).updatedTokens
        tokens = LudoEngine.applyMove(tokens, 8, PlayerColor.GREEN, 6, names).updatedTokens

        val redMove = LudoEngine.applyMove(tokens, 0, PlayerColor.RED, 5, names)
        assertEquals(5, redMove.updatedTokens.first { it.id == 0 }.step)
        assertEquals(PlayerColor.GREEN, redMove.nextPlayer)

        val greenMove = LudoEngine.applyMove(redMove.updatedTokens, 8, PlayerColor.GREEN, 3, names)
        assertEquals(3, greenMove.updatedTokens.first { it.id == 8 }.step)
        assertEquals(PlayerColor.RED, greenMove.nextPlayer)
    }

    @Test
    fun `capturing opponent on non-safe square sends opponent token home`() {
        val tokens = LudoEngine.createInitialTokens().map {
            when (it.id) {
                0 -> it.copy(step = 24) // Red moves +4 -> step 28 (global track 28)
                8 -> it.copy(step = 2)  // Green sits at global track (26 + 2) = 28 (non-safe)
                else -> it
            }
        }
        val result = LudoEngine.applyMove(tokens, 0, PlayerColor.RED, 4, names)
        assertEquals(1, result.capturedTokens.size)
        assertEquals(8, result.capturedTokens.first().id)
        assertEquals(-1, result.updatedTokens.first { it.id == 8 }.step)
        assertEquals(VoiceEvent.CAPTURED_OPPONENT, result.voiceEvent)
    }

    @Test
    fun `safe squares protect Green tokens from capture`() {
        // Test neutral star cell (global 34) and Green start cell (global 26)
        val starTokens = LudoEngine.createInitialTokens().map {
            when (it.id) {
                0 -> it.copy(step = 31) // +3 -> global 34 (star safe)
                8 -> it.copy(step = 8)  // Green global (26 + 8) = 34
                else -> it
            }
        }
        val starResult = LudoEngine.applyMove(starTokens, 0, PlayerColor.RED, 3, names)
        assertTrue(starResult.capturedTokens.isEmpty())
        assertEquals(8, starResult.updatedTokens.first { it.id == 8 }.step)

        val startSafeTokens = LudoEngine.createInitialTokens().map {
            when (it.id) {
                0 -> it.copy(step = 23) // +3 -> global 26 (Green start safe)
                8 -> it.copy(step = 0)  // Green at global 26
                else -> it
            }
        }
        val startResult = LudoEngine.applyMove(startSafeTokens, 0, PlayerColor.RED, 3, names)
        assertTrue(startResult.capturedTokens.isEmpty())
        assertEquals(0, startResult.updatedTokens.first { it.id == 8 }.step)
    }

    @Test
    fun `exact dice roll required to reach finish and 4 finished tokens win the game`() {
        val nearWinTokens = LudoEngine.createInitialTokens().map {
            when (it.id) {
                8, 9, 10 -> it.copy(step = LudoBoardGeometry.MAX_STEP)
                11 -> it.copy(step = 54) // Needs exact 2 to reach 56
                else -> it
            }
        }

        // Rolling 3 overshoots 56 -> not movable
        assertTrue(LudoEngine.getMovableTokenIds(nearWinTokens, PlayerColor.GREEN, 3).isEmpty())

        // Rolling 2 finishes token 11 -> Green wins!
        val winResult = LudoEngine.applyMove(nearWinTokens, 11, PlayerColor.GREEN, 2, names)
        assertTrue(winResult.reachedHome)
        assertNotNull(winResult.winner)
        assertEquals(PlayerColor.GREEN, winResult.winner)
        assertEquals(VoiceEvent.WON_GAME, winResult.voiceEvent)
        assertEquals(4, LudoEngine.finishedCount(winResult.updatedTokens, PlayerColor.GREEN))
    }

    @Test
    fun `board geometry has 52 unique outer cells and 5 unique home stretch cells per player`() {
        assertEquals(52, LudoBoardGeometry.MAIN_TRACK.size)
        assertEquals(52, LudoBoardGeometry.MAIN_TRACK.toSet().size)
        PlayerColor.entries.forEach { color ->
            val stretch = LudoBoardGeometry.HOME_STRETCH_CELLS.getValue(color)
            assertEquals(5, stretch.size)
            assertTrue(stretch.none { it in LudoBoardGeometry.MAIN_TRACK })
        }
        assertNull(LudoBoardGeometry.getGlobalTrackIndex(PlayerColor.RED, 51))
    }

    @Test
    fun `player name and token step sanitization preserves Green token ids across 16-slot schema`() {
        val sanitizedNames = SavedGameDoc.sanitizePlayerNames(listOf("  Alice  ", "", "LongPlayerNameExceedingTwentyChars", "Bob"))
        assertEquals("Alice", sanitizedNames[0])
        assertEquals("Blue", sanitizedNames[1])
        assertEquals(20, sanitizedNames[2].length)
        assertEquals("Bob", sanitizedNames[3])

        val sanitizedSteps = SavedGameDoc.sanitizeTokenSteps(listOf(-5L, 60L, 12L))
        assertEquals(16, sanitizedSteps.size)
        assertEquals(-1L, sanitizedSteps[0])
        assertEquals(56L, sanitizedSteps[1])
        assertEquals(12L, sanitizedSteps[2])
        assertEquals(-1L, sanitizedSteps[15])

        val snapshotSteps = List(16) { idx ->
            when (idx) {
                0 -> 14
                8 -> 22
                11 -> 56
                else -> -1
            }
        }
        val restoredTokens = LocalMatchSnapshot(tokenSteps = snapshotSteps).toTokenStates()
        assertEquals(8, restoredTokens.size)
        assertEquals(14, restoredTokens.first { it.id == 0 }.step)
        assertEquals(22, restoredTokens.first { it.id == 8 }.step)
        assertEquals(56, restoredTokens.first { it.id == 11 }.step)
    }
}
