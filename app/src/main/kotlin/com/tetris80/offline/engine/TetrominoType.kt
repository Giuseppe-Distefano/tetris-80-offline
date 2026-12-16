package com.tetris80.offline.engine

data class CellOffset(val dx: Int, val dy: Int)

/**
 * I 7 Tetramini classici con stati di rotazione oraria fedeli allo standard
 * Nintendo Rotation System (1989) e micro wall-kick orizzontale sui bordi.
 */
enum class TetrominoType(
    val id: Int,
    private val rotations: Array<Array<CellOffset>>
) {
    I(
        id = 1,
        rotations = arrayOf(
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1), CellOffset(3, 1)),
            arrayOf(CellOffset(2, 0), CellOffset(2, 1), CellOffset(2, 2), CellOffset(2, 3)),
            arrayOf(CellOffset(0, 2), CellOffset(1, 2), CellOffset(2, 2), CellOffset(3, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2), CellOffset(1, 3))
        )
    ),
    O(
        id = 2,
        rotations = arrayOf(
            arrayOf(CellOffset(1, 0), CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1))
        )
    ),
    T(
        id = 3,
        rotations = arrayOf(
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1), CellOffset(1, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(0, 1), CellOffset(1, 1), CellOffset(1, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(2, 1), CellOffset(1, 2))
        )
    ),
    S(
        id = 4,
        rotations = arrayOf(
            arrayOf(CellOffset(1, 1), CellOffset(2, 1), CellOffset(0, 2), CellOffset(1, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(2, 1), CellOffset(2, 2)),
            arrayOf(CellOffset(1, 1), CellOffset(2, 1), CellOffset(0, 2), CellOffset(1, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(2, 1), CellOffset(2, 2))
        )
    ),
    Z(
        id = 5,
        rotations = arrayOf(
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(1, 2), CellOffset(2, 2)),
            arrayOf(CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1), CellOffset(1, 2)),
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(1, 2), CellOffset(2, 2)),
            arrayOf(CellOffset(2, 0), CellOffset(1, 1), CellOffset(2, 1), CellOffset(1, 2))
        )
    ),
    J(
        id = 6,
        rotations = arrayOf(
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1), CellOffset(2, 2)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2), CellOffset(0, 2)),
            arrayOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(2, 0), CellOffset(1, 1), CellOffset(1, 2))
        )
    ),
    L(
        id = 7,
        rotations = arrayOf(
            arrayOf(CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1), CellOffset(0, 2)),
            arrayOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2)),
            arrayOf(CellOffset(2, 0), CellOffset(0, 1), CellOffset(1, 1), CellOffset(2, 1)),
            arrayOf(CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2), CellOffset(2, 2))
        )
    );

    fun cells(rotation: Int): Array<CellOffset> = rotations[Math.floorMod(rotation, 4)]

    fun wallKickOffsets(): IntArray = when (this) {
        I -> intArrayOf(0, -1, 1, -2, 2)
        O -> intArrayOf(0)
        else -> intArrayOf(0, -1, 1)
    }

    companion object {
        fun fromId(id: Int): TetrominoType? = entries.firstOrNull { it.id == id }
        fun fromNameOrDefault(name: String): TetrominoType =
            entries.firstOrNull { it.name == name } ?: T
    }
}

data class ActivePiece(
    val type: TetrominoType,
    val col: Int,
    val row: Int,
    val rotation: Int = 0
) {
    fun absoluteCells(): List<Pair<Int, Int>> =
        type.cells(rotation).map { (dx, dy) -> (col + dx) to (row + dy) }

    fun moved(dCol: Int = 0, dRow: Int = 0): ActivePiece =
        copy(col = col + dCol, row = row + dRow)

    fun rotatedClockwise(kickDx: Int = 0): ActivePiece =
        copy(col = col + kickDx, rotation = (rotation + 1) % 4)
}
