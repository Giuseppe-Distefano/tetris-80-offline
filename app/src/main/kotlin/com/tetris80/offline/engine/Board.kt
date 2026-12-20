package com.tetris80.offline.engine

/**
 * Griglia logica 10x22: righe 0..1 buffer superiore invisibile, righe 2..21 visibili.
 * Utilizza un IntArray lineare per evitare allocazioni durante il loop di rendering.
 */
class Board(
    private val cells: IntArray = IntArray(TOTAL_CELLS)
) {
    init {
        require(cells.size == TOTAL_CELLS) {
            "Board size must be $TOTAL_CELLS, got ${cells.size}"
        }
    }

    fun getCell(col: Int, row: Int): Int {
        if (col !in 0 until WIDTH || row !in 0 until TOTAL_HEIGHT) return -1
        return cells[row * WIDTH + col]
    }

    fun setCell(col: Int, row: Int, value: Int) {
        if (col in 0 until WIDTH && row in 0 until TOTAL_HEIGHT) {
            cells[row * WIDTH + col] = value
        }
    }

    fun clear() {
        cells.fill(0)
    }

    fun isWithinBounds(piece: ActivePiece): Boolean {
        for (offset in piece.type.cells(piece.rotation)) {
            val c = piece.col + offset.dx
            val r = piece.row + offset.dy
            if (c < 0 || c >= WIDTH || r < 0 || r >= TOTAL_HEIGHT) {
                return false
            }
        }
        return true
    }

    fun isValidPosition(piece: ActivePiece): Boolean {
        for (offset in piece.type.cells(piece.rotation)) {
            val c = piece.col + offset.dx
            val r = piece.row + offset.dy
            if (c < 0 || c >= WIDTH || r < 0 || r >= TOTAL_HEIGHT) {
                return false
            }
            if (cells[r * WIDTH + c] != 0) {
                return false
            }
        }
        return true
    }

    fun lockPiece(piece: ActivePiece) {
        for (offset in piece.type.cells(piece.rotation)) {
            val c = piece.col + offset.dx
            val r = piece.row + offset.dy
            if (c in 0 until WIDTH && r in 0 until TOTAL_HEIGHT) {
                cells[r * WIDTH + c] = piece.type.id
            }
        }
    }

    fun findFullRows(): List<Int> {
        val full = mutableListOf<Int>()
        for (r in 0 until TOTAL_HEIGHT) {
            var isFull = true
            val rowStart = r * WIDTH
            for (c in 0 until WIDTH) {
                if (cells[rowStart + c] == 0) {
                    isFull = false
                    break
                }
            }
            if (isFull) full.add(r)
        }
        return full
    }

    fun clearRows(rowsToClear: List<Int>): Int {
        if (rowsToClear.isEmpty()) return 0
        val clearSet = rowsToClear.toHashSet()
        var writeRow = TOTAL_HEIGHT - 1
        for (readRow in (TOTAL_HEIGHT - 1) downTo 0) {
            if (readRow !in clearSet) {
                if (writeRow != readRow) {
                    System.arraycopy(
                        cells,
                        readRow * WIDTH,
                        cells,
                        writeRow * WIDTH,
                        WIDTH
                    )
                }
                writeRow--
            }
        }
        for (r in writeRow downTo 0) {
            cells.fill(0, r * WIDTH, (r + 1) * WIDTH)
        }
        return rowsToClear.size
    }

    fun computeGhostRow(piece: ActivePiece): Int {
        var testRow = piece.row
        while (isValidPosition(piece.copy(row = testRow + 1))) {
            testRow++
        }
        return testRow
    }

    fun snapshotCells(): IntArray = cells.copyOf()

    fun toIntList(): List<Int> = cells.toList()

    companion object {
        const val WIDTH = 10
        const val BUFFER_ROWS = 2
        const val VISIBLE_HEIGHT = 20
        const val TOTAL_HEIGHT = BUFFER_ROWS + VISIBLE_HEIGHT
        const val TOTAL_CELLS = WIDTH * TOTAL_HEIGHT

        fun fromIntList(list: List<Int>): Board {
            require(list.size == TOTAL_CELLS) {
                "Invalid serialized board length: ${list.size}"
            }
            return Board(list.toIntArray())
        }
    }
}
