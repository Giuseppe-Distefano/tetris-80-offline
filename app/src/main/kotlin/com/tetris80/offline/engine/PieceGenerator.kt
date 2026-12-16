package com.tetris80.offline.engine

import kotlin.random.Random

/**
 * Generatore di pezzi fedele allo stile NES anni '80 (estrazione 0..7 con un singolo
 * reroll su valore sentinella 7 o ripetizione immediata), con coda visibile di 3 pezzi.
 */
class PieceGenerator(
    private val random: Random = Random.Default
) {
    private val allTypes = TetrominoType.entries
    private val queue = ArrayDeque<TetrominoType>(PREVIEW_COUNT + 1)
    private var lastGenerated: TetrominoType? = null

    init {
        refillQueue()
    }

    fun nextPiece(): TetrominoType {
        refillQueue()
        val piece = queue.removeFirst()
        refillQueue()
        return piece
    }

    fun peekNextThree(): List<TetrominoType> {
        refillQueue()
        return queue.take(PREVIEW_COUNT)
    }

    fun reset() {
        queue.clear()
        lastGenerated = null
        refillQueue()
    }

    fun restoreQueue(savedQueue: List<TetrominoType>) {
        queue.clear()
        savedQueue.take(PREVIEW_COUNT).forEach { queue.addLast(it) }
        lastGenerated = queue.lastOrNull()
        refillQueue()
    }

    private fun refillQueue() {
        while (queue.size < PREVIEW_COUNT) {
            queue.addLast(drawNesStyle())
        }
    }

    private fun drawNesStyle(): TetrominoType {
        val roll = random.nextInt(8) // 0..6 = pezzi, 7 = sentinella reroll
        val candidate = if (roll == 7 || allTypes[roll] == lastGenerated) {
            allTypes[random.nextInt(allTypes.size)]
        } else {
            allTypes[roll]
        }
        lastGenerated = candidate
        return candidate
    }

    companion object {
        const val PREVIEW_COUNT = 3
    }
}
