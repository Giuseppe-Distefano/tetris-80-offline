package com.tetris80.offline.ui.learning

import com.tetris80.offline.engine.TetrominoType

enum class StrategyId {
    RIGHT_WELL,
    FLAT_STACKING,
    SKIMMING,
    TUCK_SLIDE,
    LOOKAHEAD_HOLD,
    DOWNSTACKING,
    HIGH_SPEED_CONTOUR
}

enum class StrategyDifficulty {
    FUNDAMENTAL,
    INTERMEDIATE,
    PRO
}

enum class CellHighlightStyle {
    TARGET_CYAN,
    WARNING_RED,
    GOAL_GOLD
}

data class DemoCellHighlight(
    val col: Int,
    val row: Int,
    val style: CellHighlightStyle
)

/**
 * Singolo fotogramma della demo animata su una mini-griglia 10x10 (righe 0..9, 9 = fondo).
 */
data class DemoFrame(
    val boardRows: List<String>,
    val activeCells: List<Pair<Int, Int>> = emptyList(),
    val activeColorId: Int = 0,
    val highlights: List<DemoCellHighlight> = emptyList(),
    val clearingRows: Set<Int> = emptySet(),
    val heldPiece: TetrominoType? = null,
    val nextPiece: TetrominoType? = null,
    val durationMs: Long = 950L
) {
    /**
     * Restituisce l'id colore (0..7) della cella fissa in (col, row).
     * Codifica caratteri: '.' = 0, 'I'=1, 'O'=2, 'T'=3, 'S'=4, 'Z'=5, 'J'=6, 'L'=7.
     */
    fun fixedCellId(col: Int, row: Int): Int {
        if (row !in boardRows.indices) return 0
        val line = boardRows[row]
        if (col !in line.indices) return 0
        return when (line[col]) {
            'I' -> 1
            'O' -> 2
            'T' -> 3
            'S' -> 4
            'Z' -> 5
            'J' -> 6
            'L' -> 7
            else -> 0
        }
    }
}

data class StrategyDemo(
    val id: StrategyId,
    val difficulty: StrategyDifficulty,
    val frames: List<DemoFrame>
)

object StrategyDemoCatalog {
    const val DEMO_COLS = 10
    const val DEMO_ROWS = 10

    val allDemos: List<StrategyDemo> = listOf(
        rightWellDemo(),
        flatStackingDemo(),
        skimmingDemo(),
        tuckSlideDemo(),
        lookaheadHoldDemo(),
        downstackingDemo(),
        highSpeedContourDemo()
    )

    fun demoFor(id: StrategyId): StrategyDemo = allDemos.first { it.id == id }

    private fun padBoard(bottomRows: List<String>): List<String> {
        val empty = ".........."
        val padCount = (DEMO_ROWS - bottomRows.size).coerceAtLeast(0)
        return List(padCount) { empty } + bottomRows.takeLast(DEMO_ROWS)
    }

    // 1. Right-Well Tetris Stacking
    private fun rightWellDemo(): StrategyDemo {
        val base = padBoard(
            listOf(
                "JLLTTOOSZ.",
                "JTTTLOOSZ.",
                "JJSSLLTTJ.",
                "OOSSZZTTJ."
            )
        )
        val filled = padBoard(
            listOf(
                "JLLTTOOSZI",
                "JTTTLOOSZI",
                "JJSSLLTTJI",
                "OOSSZZTTJI"
            )
        )
        val wellHighlights = (6..9).map { r -> DemoCellHighlight(9, r, CellHighlightStyle.TARGET_CYAN) }
        return StrategyDemo(
            id = StrategyId.RIGHT_WELL,
            difficulty = StrategyDifficulty.FUNDAMENTAL,
            frames = listOf(
                DemoFrame(
                    boardRows = base,
                    activeCells = listOf(9 to 0, 9 to 1, 9 to 2, 9 to 3),
                    activeColorId = 1,
                    highlights = wellHighlights,
                    nextPiece = TetrominoType.T,
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = base,
                    activeCells = listOf(9 to 3, 9 to 4, 9 to 5, 9 to 6),
                    activeColorId = 1,
                    highlights = wellHighlights,
                    nextPiece = TetrominoType.T,
                    durationMs = 700L
                ),
                DemoFrame(
                    boardRows = filled,
                    clearingRows = setOf(6, 7, 8, 9),
                    nextPiece = TetrominoType.T,
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = padBoard(emptyList()),
                    highlights = wellHighlights,
                    nextPiece = TetrominoType.T,
                    durationMs = 950L
                )
            )
        )
    }

    // 2. Flat Stacking & Avoiding Dependencies
    private fun flatStackingDemo(): StrategyDemo {
        val jagged = padBoard(
            listOf(
                "....T.....",
                "...TTT..L.",
                "..JJ.OO.L.",
                "SSJJ.OOLL."
            )
        )
        val flatBase = padBoard(
            listOf(
                "JJ..OOLL..",
                "SSJJOOLLT."
            )
        )
        val flatAfter = padBoard(
            listOf(
                "JJTTTOOLL.",
                "SSJJOOLLT."
            )
        )
        return StrategyDemo(
            id = StrategyId.FLAT_STACKING,
            difficulty = StrategyDifficulty.FUNDAMENTAL,
            frames = listOf(
                DemoFrame(
                    boardRows = jagged,
                    highlights = listOf(
                        DemoCellHighlight(4, 8, CellHighlightStyle.WARNING_RED),
                        DemoCellHighlight(4, 9, CellHighlightStyle.WARNING_RED),
                        DemoCellHighlight(4, 6, CellHighlightStyle.WARNING_RED)
                    ),
                    durationMs = 1100L
                ),
                DemoFrame(
                    boardRows = flatBase,
                    activeCells = listOf(2 to 4, 3 to 4, 4 to 4, 3 to 5),
                    activeColorId = 3,
                    highlights = listOf(
                        DemoCellHighlight(2, 8, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(3, 8, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 900L
                ),
                DemoFrame(
                    boardRows = flatBase,
                    activeCells = listOf(2 to 8, 3 to 8, 4 to 8, 3 to 7),
                    activeColorId = 3,
                    durationMs = 800L
                ),
                DemoFrame(
                    boardRows = flatAfter,
                    highlights = (0..8).map { c -> DemoCellHighlight(c, 7, CellHighlightStyle.GOAL_GOLD) },
                    durationMs = 1100L
                )
            )
        )
    }

    // 3. Skimming / Controlled Line Burns
    private fun skimmingDemo(): StrategyDemo {
        val messy = padBoard(
            listOf(
                "..TT......",
                "JJTTTLLOO.",
                "JJSSLLLOO.",
                "OOSSZZTTJ.",
                "OOLLZZTTJ."
            )
        )
        val burning = padBoard(
            listOf(
                "..TT......",
                "JJTTTLLOOJ",
                "JJSSLLLOOJ",
                "OOSSZZTTJ.",
                "OOLLZZTTJ."
            )
        )
        val cleanAfter = padBoard(
            listOf(
                "..TT......",
                "OOSSZZTTJ.",
                "OOLLZZTTJ."
            )
        )
        return StrategyDemo(
            id = StrategyId.SKIMMING,
            difficulty = StrategyDifficulty.INTERMEDIATE,
            frames = listOf(
                DemoFrame(
                    boardRows = messy,
                    activeCells = listOf(9 to 2, 9 to 3, 9 to 4, 8 to 4),
                    activeColorId = 6,
                    highlights = listOf(
                        DemoCellHighlight(9, 6, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(9, 7, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = burning,
                    clearingRows = setOf(6, 7),
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = cleanAfter,
                    highlights = listOf(
                        DemoCellHighlight(9, 8, CellHighlightStyle.GOAL_GOLD),
                        DemoCellHighlight(9, 9, CellHighlightStyle.GOAL_GOLD)
                    ),
                    durationMs = 1100L
                )
            )
        )
    }

    // 4. Tucks & Lock-Delay Slides
    private fun tuckSlideDemo(): StrategyDemo {
        val overhang = padBoard(
            listOf(
                "OOJJJ.....",
                "OO..JTTZZL"
            )
        )
        val tucked = padBoard(
            listOf(
                "OOJJJ.....",
                "OOSSJTTZZL"
            )
        )
        val cleared = padBoard(
            listOf(
                "OOJJJ....."
            )
        )
        return StrategyDemo(
            id = StrategyId.TUCK_SLIDE,
            difficulty = StrategyDifficulty.INTERMEDIATE,
            frames = listOf(
                DemoFrame(
                    boardRows = overhang,
                    activeCells = listOf(5 to 5, 6 to 5, 4 to 6, 5 to 6),
                    activeColorId = 4,
                    highlights = listOf(
                        DemoCellHighlight(2, 9, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(3, 9, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = overhang,
                    activeCells = listOf(5 to 8, 6 to 8, 4 to 9, 5 to 9),
                    activeColorId = 4,
                    highlights = listOf(
                        DemoCellHighlight(2, 9, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(3, 9, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 850L
                ),
                DemoFrame(
                    boardRows = overhang,
                    activeCells = listOf(3 to 8, 4 to 8, 2 to 9, 3 to 9),
                    activeColorId = 4,
                    highlights = listOf(
                        DemoCellHighlight(2, 9, CellHighlightStyle.GOAL_GOLD),
                        DemoCellHighlight(3, 9, CellHighlightStyle.GOAL_GOLD)
                    ),
                    durationMs = 850L
                ),
                DemoFrame(
                    boardRows = tucked,
                    clearingRows = setOf(9),
                    durationMs = 900L
                ),
                DemoFrame(
                    boardRows = cleared,
                    durationMs = 900L
                )
            )
        )
    }

    // 5. Next-3 Lookahead & Hold Synergy
    private fun lookaheadHoldDemo(): StrategyDemo {
        val almostReady = padBoard(
            listOf(
                "JJJ...OOZ.",
                "JLLTTOOSZ.",
                "JJSSLLTTJ.",
                "OOSSZZTTJ."
            )
        )
        val ready = padBoard(
            listOf(
                "JJJTTTOOZ.",
                "JLLTTOOSZ.",
                "JJSSLLTTJ.",
                "OOSSZZTTJ."
            )
        )
        val tetris = padBoard(
            listOf(
                "JJJTTTOOZI",
                "JLLTTOOSZI",
                "JJSSLLTTJI",
                "OOSSZZTTJI"
            )
        )
        return StrategyDemo(
            id = StrategyId.LOOKAHEAD_HOLD,
            difficulty = StrategyDifficulty.INTERMEDIATE,
            frames = listOf(
                DemoFrame(
                    boardRows = almostReady,
                    activeCells = listOf(3 to 2, 4 to 2, 5 to 2, 6 to 2),
                    activeColorId = 1,
                    heldPiece = null,
                    nextPiece = TetrominoType.T,
                    highlights = listOf(
                        DemoCellHighlight(3, 6, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(4, 6, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(5, 6, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 1000L
                ),
                DemoFrame(
                    boardRows = almostReady,
                    activeCells = listOf(3 to 6, 4 to 6, 5 to 6, 4 to 5),
                    activeColorId = 3,
                    heldPiece = TetrominoType.I,
                    nextPiece = TetrominoType.O,
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = ready,
                    activeCells = listOf(9 to 2, 9 to 3, 9 to 4, 9 to 5),
                    activeColorId = 1,
                    heldPiece = TetrominoType.O,
                    nextPiece = TetrominoType.L,
                    highlights = (6..9).map { r -> DemoCellHighlight(9, r, CellHighlightStyle.GOAL_GOLD) },
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = tetris,
                    clearingRows = setOf(6, 7, 8, 9),
                    heldPiece = TetrominoType.O,
                    nextPiece = TetrominoType.L,
                    durationMs = 1000L
                )
            )
        )
    }

    // 6. Downstacking & Digging to Holes
    private fun downstackingDemo(): StrategyDemo {
        val buried = padBoard(
            listOf(
                "OOJJ..LLZ.",
                "OOJTTOOSZ.",
                "JJSS.LTTJL"
            )
        )
        val clearTop = padBoard(
            listOf(
                "OOJJTTLLZJ",
                "OOJTTOOSZJ",
                "JJSS.LTTJL"
            )
        )
        val uncovered = padBoard(
            listOf(
                "JJSS.LTTJL"
            )
        )
        val filled = padBoard(
            listOf(
                "JJSSILTTJL"
            )
        )
        return StrategyDemo(
            id = StrategyId.DOWNSTACKING,
            difficulty = StrategyDifficulty.PRO,
            frames = listOf(
                DemoFrame(
                    boardRows = buried,
                    highlights = listOf(
                        DemoCellHighlight(4, 9, CellHighlightStyle.WARNING_RED),
                        DemoCellHighlight(4, 7, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(5, 7, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 1050L
                ),
                DemoFrame(
                    boardRows = clearTop,
                    clearingRows = setOf(7, 8),
                    highlights = listOf(DemoCellHighlight(4, 9, CellHighlightStyle.WARNING_RED)),
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = uncovered,
                    activeCells = listOf(4 to 5, 4 to 6, 4 to 7, 4 to 8),
                    activeColorId = 1,
                    highlights = listOf(DemoCellHighlight(4, 9, CellHighlightStyle.GOAL_GOLD)),
                    durationMs = 950L
                ),
                DemoFrame(
                    boardRows = filled,
                    clearingRows = setOf(9),
                    durationMs = 950L
                )
            )
        )
    }

    // 7. High-Level Center-High Contour
    private fun highSpeedContourDemo(): StrategyDemo {
        val pyramid = padBoard(
            listOf(
                "...TTTT...",
                "..JJOOLL..",
                ".SSJJOOLL.",
                "SSZZTTJJL."
            )
        )
        return StrategyDemo(
            id = StrategyId.HIGH_SPEED_CONTOUR,
            difficulty = StrategyDifficulty.PRO,
            frames = listOf(
                DemoFrame(
                    boardRows = pyramid,
                    activeCells = listOf(4 to 1, 5 to 1, 4 to 2, 5 to 2),
                    activeColorId = 2,
                    highlights = listOf(
                        DemoCellHighlight(0, 8, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(1, 8, CellHighlightStyle.TARGET_CYAN),
                        DemoCellHighlight(9, 8, CellHighlightStyle.TARGET_CYAN)
                    ),
                    durationMs = 900L
                ),
                DemoFrame(
                    boardRows = pyramid,
                    activeCells = listOf(2 to 3, 3 to 3, 2 to 4, 3 to 4),
                    activeColorId = 2,
                    durationMs = 750L
                ),
                DemoFrame(
                    boardRows = pyramid,
                    activeCells = listOf(0 to 6, 1 to 6, 0 to 7, 1 to 7),
                    activeColorId = 2,
                    highlights = listOf(
                        DemoCellHighlight(0, 7, CellHighlightStyle.GOAL_GOLD),
                        DemoCellHighlight(1, 7, CellHighlightStyle.GOAL_GOLD)
                    ),
                    durationMs = 1050L
                )
            )
        )
    }
}
