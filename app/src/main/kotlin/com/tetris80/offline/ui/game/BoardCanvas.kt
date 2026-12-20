package com.tetris80.offline.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tetris80.offline.engine.Board
import com.tetris80.offline.engine.EngineUiState
import com.tetris80.offline.engine.TetrominoType
import com.tetris80.offline.ui.theme.TetrisColors

@Composable
fun BoardCanvas(
    state: EngineUiState,
    ghostEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Canvas(
        modifier = modifier
            .aspectRatio(Board.WIDTH.toFloat() / Board.VISIBLE_HEIGHT.toFloat())
            .clip(shape)
            .background(TetrisColors.Surface)
            .border(1.5.dp, TetrisColors.Border, shape)
    ) {
        val cellW = size.width / Board.WIDTH
        val cellH = size.height / Board.VISIBLE_HEIGHT

        // 1. Linee guida griglia discrete
        for (c in 1 until Board.WIDTH) {
            val x = c * cellW
            drawLine(
                color = TetrisColors.GridLine,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
        }
        for (r in 1 until Board.VISIBLE_HEIGHT) {
            val y = r * cellH
            drawLine(
                color = TetrisColors.GridLine,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }

        val clearingSet = state.clearingRows.toSet()

        // 2. Blocchi già posizionati (righe visibili 2..21)
        for (row in Board.BUFFER_ROWS until Board.TOTAL_HEIGHT) {
            val visRow = row - Board.BUFFER_ROWS
            val isClearing = row in clearingSet
            for (col in 0 until Board.WIDTH) {
                val cellId = state.boardCells[row * Board.WIDTH + col]
                if (cellId != 0) {
                    val color = if (isClearing) Color.White else TetrisColors.tetrominoColor(cellId)
                    drawModernBlock(
                        col = col,
                        visRow = visRow,
                        cellW = cellW,
                        cellH = cellH,
                        baseColor = color,
                        alpha = if (isClearing) 0.92f else 1f
                    )
                }
            }
        }

        // 3. Ghost piece opzionale
        val active = state.activePiece
        val ghostRow = state.ghostRow
        if (ghostEnabled && active != null && ghostRow != null && ghostRow != active.row) {
            val ghostColor = TetrisColors.tetrominoColor(active.type.id)
            for (offset in active.type.cells(active.rotation)) {
                val c = active.col + offset.dx
                val r = ghostRow + offset.dy
                val visRow = r - Board.BUFFER_ROWS
                if (visRow in 0 until Board.VISIBLE_HEIGHT && c in 0 until Board.WIDTH) {
                    drawGhostBlock(c, visRow, cellW, cellH, ghostColor)
                }
            }
        }

        // 4. Blocco attivo in caduta (con bordo di avviso se in finestra di grazia allo spawn)
        if (active != null) {
            val color = TetrisColors.tetrominoColor(active.type.id)
            for (offset in active.type.cells(active.rotation)) {
                val c = active.col + offset.dx
                val r = active.row + offset.dy
                val visRow = r - Board.BUFFER_ROWS
                if (visRow in 0 until Board.VISIBLE_HEIGHT && c in 0 until Board.WIDTH) {
                    drawModernBlock(
                        col = c,
                        visRow = visRow,
                        cellW = cellW,
                        cellH = cellH,
                        baseColor = color,
                        alpha = if (state.isGrounded) 0.90f else 1f
                    )
                    if (state.isSpawnBlocked) {
                        val pad = (minOf(cellW, cellH) * 0.06f).coerceAtLeast(1f)
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(c * cellW + pad, visRow * cellH + pad),
                            size = Size((cellW - pad * 2f).coerceAtLeast(2f), (cellH - pad * 2f).coerceAtLeast(2f)),
                            cornerRadius = CornerRadius(minOf(cellW, cellH) * 0.16f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniTetrominoPreview(
    type: TetrominoType,
    boxSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = boxSize * 1.35f, height = boxSize)) {
        val offsets = type.cells(0)
        val minX = offsets.minOf { it.dx }
        val maxX = offsets.maxOf { it.dx }
        val minY = offsets.minOf { it.dy }
        val maxY = offsets.maxOf { it.dy }
        val pieceW = (maxX - minX + 1)
        val pieceH = (maxY - minY + 1)

        val cellSize = minOf(size.width / 4.2f, size.height / 2.6f)
        val startX = (size.width - pieceW * cellSize) / 2f
        val startY = (size.height - pieceH * cellSize) / 2f
        val color = TetrisColors.tetrominoColor(type.id)

        for (offset in offsets) {
            val left = startX + (offset.dx - minX) * cellSize
            val top = startY + (offset.dy - minY) * cellSize
            drawModernBlockAt(
                left = left,
                top = top,
                cellW = cellSize,
                cellH = cellSize,
                baseColor = color,
                alpha = 1f
            )
        }
    }
}

private fun DrawScope.drawModernBlock(
    col: Int,
    visRow: Int,
    cellW: Float,
    cellH: Float,
    baseColor: Color,
    alpha: Float
) {
    drawModernBlockAt(
        left = col * cellW,
        top = visRow * cellH,
        cellW = cellW,
        cellH = cellH,
        baseColor = baseColor,
        alpha = alpha
    )
}

private fun DrawScope.drawModernBlockAt(
    left: Float,
    top: Float,
    cellW: Float,
    cellH: Float,
    baseColor: Color,
    alpha: Float
) {
    val pad = (minOf(cellW, cellH) * 0.06f).coerceAtLeast(1f)
    val w = (cellW - pad * 2f).coerceAtLeast(2f)
    val h = (cellH - pad * 2f).coerceAtLeast(2f)
    val radius = CornerRadius(minOf(w, h) * 0.16f)

    // Corpo principale
    drawRoundRect(
        color = baseColor.copy(alpha = alpha),
        topLeft = Offset(left + pad, top + pad),
        size = Size(w, h),
        cornerRadius = radius
    )

    // Riflesso superiore interno leggero (modern bevel)
    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f * alpha),
        topLeft = Offset(left + pad + w * 0.10f, top + pad + h * 0.08f),
        size = Size(w * 0.80f, h * 0.22f),
        cornerRadius = CornerRadius(radius.x * 0.6f)
    )

    // Bordo inferiore leggermente scuro per profondità
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.22f * alpha),
        topLeft = Offset(left + pad, top + pad + h * 0.78f),
        size = Size(w, h * 0.22f),
        cornerRadius = CornerRadius(radius.x * 0.6f)
    )
}

private fun DrawScope.drawGhostBlock(
    col: Int,
    visRow: Int,
    cellW: Float,
    cellH: Float,
    color: Color
) {
    val pad = (minOf(cellW, cellH) * 0.10f).coerceAtLeast(1.5f)
    val w = (cellW - pad * 2f).coerceAtLeast(2f)
    val h = (cellH - pad * 2f).coerceAtLeast(2f)
    val radius = CornerRadius(minOf(w, h) * 0.16f)

    drawRoundRect(
        color = color.copy(alpha = 0.10f),
        topLeft = Offset(col * cellW + pad, visRow * cellH + pad),
        size = Size(w, h),
        cornerRadius = radius
    )
    drawRoundRect(
        color = color.copy(alpha = 0.42f),
        topLeft = Offset(col * cellW + pad, visRow * cellH + pad),
        size = Size(w, h),
        cornerRadius = radius,
        style = Stroke(width = 2f)
    )
}
