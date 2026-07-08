package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun QrCodeView(text: String, modifier: Modifier = Modifier) {
    val size = 16
    val hash = text.hashCode()
    val random = java.util.Random(hash.toLong())
    
    // Create a 16x16 QR grid deterministically
    val grid = Array(size) { x ->
        BooleanArray(size) { y ->
            // Corner check for standard finder patterns
            val isTopLeft = x < 4 && y < 4
            val isTopRight = x >= size - 4 && y < 4
            val isBottomLeft = x < 4 && y >= size - 4
            
            if (isTopLeft || isTopRight || isBottomLeft) {
                // 4x4 Finder Pattern Logic
                val px = if (isTopLeft) x else if (isTopRight) x - (size - 4) else x
                val py = if (isTopLeft) y else if (isTopRight) y else y - (size - 4)
                
                // Outer border or center dot
                (px == 0 || px == 3 || py == 0 || py == 3) || (px == 1.5.toInt() && py == 1.5.toInt()) || (px == 1 && py == 1) || (px == 2 && py == 2) || (px == 1 && py == 2) || (px == 2 && py == 1)
            } else {
                // Random pattern for other blocks
                random.nextBoolean()
            }
        }
    }

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val cellSize = this.size.width / size
        
        // Draw crisp background white
        drawRect(color = Color.White)
        
        // Draw data blocks
        for (x in 0 until size) {
            for (y in 0 until size) {
                if (grid[x][y]) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x * cellSize, y * cellSize),
                        size = Size(cellSize + 0.3f, cellSize + 0.3f) // Tiny bleed to prevent rendering seams
                    )
                }
            }
        }
        
        // Center accent anchor block to represent 'AccessPass' secure verification
        val mid = size / 2
        drawRect(
            color = Color(0xFF2F80ED), // Electric AccessPass Blue
            topLeft = Offset((mid - 1) * cellSize, (mid - 1) * cellSize),
            size = Size(cellSize * 2, cellSize * 2)
        )
    }
}
