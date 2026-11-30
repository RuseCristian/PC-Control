package com.example.pccontrol.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object PcIcons {
    private fun createOutlinedVector(
        name: String,
        builder: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(builder).build()
    }

    val Computer: ImageVector by lazy {
        createOutlinedVector("Computer") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f)
                lineTo(20f, 6f)
                lineTo(20f, 15f)
                lineTo(4f, 15f)
                close()
                moveTo(2f, 18f)
                lineTo(22f, 18f)
                moveTo(12f, 15f)
                lineTo(12f, 18f)
            }
        }
    }

    val ComputerAdd: ImageVector by lazy {
        createOutlinedVector("ComputerAdd") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Centered Monitor screen
                moveTo(4f, 6f)
                lineTo(20f, 6f)
                lineTo(20f, 15f)
                lineTo(4f, 15f)
                close()
                // Stand & Base
                moveTo(12f, 15f)
                lineTo(12f, 18f)
                moveTo(6f, 18f)
                lineTo(18f, 18f)
                // Plus sign on top-right
                moveTo(20f, 1f)
                lineTo(20f, 7f)
                moveTo(17f, 4f)
                lineTo(23f, 4f)
            }
        }
    }

    val Cpu: ImageVector by lazy {
        createOutlinedVector("Cpu") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 7f)
                lineTo(17f, 7f)
                lineTo(17f, 17f)
                lineTo(7f, 17f)
                close()
                moveTo(9f, 1f)
                lineTo(9f, 4f)
                moveTo(15f, 1f)
                lineTo(15f, 4f)
                moveTo(9f, 20f)
                lineTo(9f, 23f)
                moveTo(15f, 20f)
                lineTo(15f, 23f)
                moveTo(1f, 9f)
                lineTo(4f, 9f)
                moveTo(1f, 15f)
                lineTo(4f, 15f)
                moveTo(20f, 9f)
                lineTo(23f, 9f)
                moveTo(20f, 15f)
                lineTo(23f, 15f)
            }
        }
    }

    val Memory: ImageVector by lazy {
        createOutlinedVector("Memory") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 5f)
                lineTo(21f, 5f)
                lineTo(21f, 19f)
                lineTo(3f, 19f)
                close()
                moveTo(6f, 9f)
                lineTo(9f, 9f)
                moveTo(6f, 12f)
                lineTo(9f, 12f)
                moveTo(6f, 15f)
                lineTo(9f, 15f)
                moveTo(15f, 9f)
                lineTo(18f, 9f)
                moveTo(15f, 12f)
                lineTo(18f, 12f)
                moveTo(15f, 15f)
                lineTo(18f, 15f)
            }
        }
    }

    val Storage: ImageVector by lazy {
        createOutlinedVector("Storage") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f)
                lineTo(20f, 4f)
                lineTo(20f, 10f)
                lineTo(4f, 10f)
                close()
                moveTo(4f, 14f)
                lineTo(20f, 14f)
                lineTo(20f, 20f)
                lineTo(4f, 20f)
                close()
                moveTo(7f, 7f)
                lineTo(8f, 7f)
                moveTo(7f, 17f)
                lineTo(8f, 17f)
            }
        }
    }

    val Wifi: ImageVector by lazy {
        createOutlinedVector("Wifi") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19f)
                lineTo(12.01f, 19f)
                moveTo(8.5f, 15.5f)
                quadTo(12f, 12f, 15.5f, 15.5f)
                moveTo(5f, 12f)
                quadTo(12f, 5f, 19f, 12f)
            }
        }
    }

    val Power: ImageVector by lazy {
        createOutlinedVector("Power") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                lineTo(12f, 12f)
                moveTo(18.36f, 5.64f)
                arcTo(9f, 9f, 0f, true, true, 5.64f, 5.64f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        createOutlinedVector("Lock") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 11f)
                lineTo(19f, 11f)
                lineTo(19f, 21f)
                lineTo(5f, 21f)
                close()
                moveTo(8f, 11f)
                lineTo(8f, 7f)
                arcTo(4f, 4f, 0f, false, true, 16f, 7f)
                lineTo(16f, 11f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        createOutlinedVector("Refresh") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(23f, 4f)
                lineTo(23f, 10f)
                lineTo(17f, 10f)
                moveTo(1f, 20f)
                lineTo(1f, 14f)
                lineTo(7f, 14f)
                moveTo(3.51f, 9f)
                arcTo(9f, 9f, 0f, false, true, 18.36f, 5.64f)
                lineTo(23f, 10f)
                moveTo(1f, 14f)
                lineTo(5.64f, 18.36f)
                arcTo(9f, 9f, 0f, false, false, 20.49f, 15f)
            }
        }
    }

    val Search: ImageVector by lazy {
        createOutlinedVector("Search") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 19f)
                arcTo(8f, 8f, 0f, true, false, 11f, 3f)
                arcTo(8f, 8f, 0f, true, false, 11f, 19f)
                close()
                moveTo(21f, 21f)
                lineTo(16.65f, 16.65f)
            }
        }
    }

    val Clear: ImageVector by lazy {
        createOutlinedVector("Clear") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }
    }

    val Bolt: ImageVector by lazy {
        createOutlinedVector("Bolt") {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(11f, 21f)
                lineTo(13f, 13f)
                lineTo(18f, 13f)
                lineTo(12f, 3f)
                lineTo(10f, 11f)
                lineTo(5f, 11f)
                close()
            }
        }
    }

    val Speed: ImageVector by lazy {
        createOutlinedVector("Speed") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 14f)
                lineTo(16f, 8f)
                moveTo(4.93f, 19.07f)
                arcTo(10f, 10f, 0f, true, true, 19.07f, 19.07f)
            }
        }
    }

    val ArrowDown: ImageVector by lazy {
        createOutlinedVector("ArrowDown") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(19f, 12f)
                lineTo(12f, 19f)
                lineTo(5f, 12f)
            }
        }
    }

    val ArrowUp: ImageVector by lazy {
        createOutlinedVector("ArrowUp") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19f)
                lineTo(12f, 5f)
                moveTo(5f, 12f)
                lineTo(12f, 5f)
                lineTo(19f, 12f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        createOutlinedVector("Settings") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f)
                arcTo(3f, 3f, 0f, true, false, 12f, 9f)
                arcTo(3f, 3f, 0f, true, false, 12f, 15f)
                close()
                moveTo(19.4f, 15f)
                arcTo(7.5f, 7.5f, 0f, false, false, 19.4f, 9f)
                lineTo(21.5f, 7.5f)
                lineTo(19.5f, 4f)
                lineTo(17f, 5.2f)
                arcTo(7.5f, 7.5f, 0f, false, false, 14.5f, 3.8f)
                lineTo(14f, 1f)
                lineTo(10f, 1f)
                lineTo(9.5f, 3.8f)
                arcTo(7.5f, 7.5f, 0f, false, false, 7f, 5.2f)
                lineTo(4.5f, 4f)
                lineTo(2.5f, 7.5f)
                lineTo(4.6f, 9f)
                arcTo(7.5f, 7.5f, 0f, false, false, 4.6f, 15f)
                lineTo(2.5f, 16.5f)
                lineTo(4.5f, 20f)
                lineTo(7f, 18.8f)
                arcTo(7.5f, 7.5f, 0f, false, false, 9.5f, 20.2f)
                lineTo(10f, 23f)
                lineTo(14f, 23f)
                lineTo(14.5f, 20.2f)
                arcTo(7.5f, 7.5f, 0f, false, false, 17f, 18.8f)
                lineTo(19.5f, 20f)
                lineTo(21.5f, 16.5f)
                close()
            }
        }
    }

    val Plus: ImageVector by lazy {
        createOutlinedVector("Plus") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        createOutlinedVector("Edit") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 20f)
                lineTo(21f, 20f)
                moveTo(16.5f, 3.5f)
                arcTo(2.121f, 2.121f, 0f, false, true, 19.5f, 6.5f)
                lineTo(7f, 19f)
                lineTo(3f, 19f)
                lineTo(3f, 15f)
                close()
            }
        }
    }

    val DragHandle: ImageVector by lazy {
        createOutlinedVector("DragHandle") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(9f, 6f)
                lineTo(9f, 6.01f)
                moveTo(9f, 12f)
                lineTo(9f, 12.01f)
                moveTo(9f, 18f)
                lineTo(9f, 18.01f)
                moveTo(15f, 6f)
                lineTo(15f, 6.01f)
                moveTo(15f, 12f)
                lineTo(15f, 12.01f)
                moveTo(15f, 18f)
                lineTo(15f, 18.01f)
            }
        }
    }

    val Key: ImageVector by lazy {
        createOutlinedVector("Key") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 2f)
                lineTo(12f, 11f)
                moveTo(15.5f, 7.5f)
                lineTo(18f, 10f)
                moveTo(13f, 5f)
                lineTo(15.5f, 7.5f)
                moveTo(8f, 11f)
                arcTo(5f, 5f, 0f, true, true, 3f, 16f)
                arcTo(5f, 5f, 0f, false, true, 8f, 11f)
                close()
            }
        }
    }

    val User: ImageVector by lazy {
        createOutlinedVector("User") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 21f)
                arcTo(8f, 8f, 0f, false, false, 4f, 21f)
                moveTo(12f, 11f)
                arcTo(4f, 4f, 0f, true, false, 12f, 3f)
                arcTo(4f, 4f, 0f, false, false, 12f, 11f)
                close()
            }
        }
    }

    val Tag: ImageVector by lazy {
        createOutlinedVector("Tag") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.59f, 13.41f)
                lineTo(13.41f, 20.59f)
                arcTo(2f, 2f, 0f, false, true, 10.58f, 20.59f)
                lineTo(3f, 13f)
                lineTo(3f, 3f)
                lineTo(13f, 3f)
                lineTo(20.59f, 10.58f)
                arcTo(2f, 2f, 0f, false, true, 20.59f, 13.41f)
                close()
                moveTo(7f, 7f)
                lineTo(7.01f, 7f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        createOutlinedVector("Palette") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                arcTo(3.5f, 3.5f, 0f, false, false, 18.5f, 8.5f)
                lineTo(16f, 8.5f)
                arcTo(2f, 2f, 0f, false, true, 14f, 6.5f)
                arcTo(2f, 2f, 0f, false, true, 16f, 4.5f)
                lineTo(16.5f, 4.5f)
                arcTo(10f, 10f, 0f, false, false, 12f, 2f)
                close()
                moveTo(6f, 12f)
                lineTo(6.01f, 12f)
                moveTo(8f, 7f)
                lineTo(8.01f, 7f)
                moveTo(12f, 5f)
                lineTo(12.01f, 5f)
            }
        }
    }

    val Lan: ImageVector by lazy {
        createOutlinedVector("Lan") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 20f)
                lineTo(22f, 20f)
                moveTo(12f, 14f)
                lineTo(12f, 20f)
                moveTo(6f, 14f)
                lineTo(6f, 20f)
                moveTo(18f, 14f)
                lineTo(18f, 20f)
                moveTo(8f, 4f)
                lineTo(16f, 4f)
                lineTo(16f, 10f)
                lineTo(8f, 10f)
                close()
                moveTo(12f, 10f)
                lineTo(12f, 14f)
            }
        }
    }

    val FolderOpen: ImageVector by lazy {
        createOutlinedVector("FolderOpen") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 19f)
                lineTo(20.3f, 10.5f)
                arcTo(2f, 2f, 0f, false, false, 18.3f, 9f)
                lineTo(5.7f, 9f)
                arcTo(2f, 2f, 0f, false, false, 3.7f, 10.5f)
                lineTo(2f, 19f)
                close()
                moveTo(2f, 19f)
                lineTo(2f, 5f)
                arcTo(2f, 2f, 0f, false, true, 4f, 3f)
                lineTo(9f, 3f)
                lineTo(11f, 6f)
                lineTo(20f, 6f)
                arcTo(2f, 2f, 0f, false, true, 22f, 8f)
                lineTo(22f, 9f)
            }
        }
    }

    val Document: ImageVector by lazy {
        createOutlinedVector("Document") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 2f)
                lineTo(6f, 2f)
                arcTo(2f, 2f, 0f, false, false, 4f, 4f)
                lineTo(4f, 20f)
                arcTo(2f, 2f, 0f, false, false, 6f, 22f)
                lineTo(18f, 22f)
                arcTo(2f, 2f, 0f, false, false, 20f, 20f)
                lineTo(20f, 8f)
                close()
                moveTo(14f, 2f)
                lineTo(20f, 8f)
                moveTo(14f, 2f)
                lineTo(14f, 8f)
                lineTo(20f, 8f)
                moveTo(8f, 13f)
                lineTo(16f, 13f)
                moveTo(8f, 17f)
                lineTo(14f, 17f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        createOutlinedVector("Sliders") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 21f)
                lineTo(4f, 14f)
                moveTo(4f, 10f)
                lineTo(4f, 3f)
                moveTo(12f, 21f)
                lineTo(12f, 12f)
                moveTo(12f, 8f)
                lineTo(12f, 3f)
                moveTo(20f, 21f)
                lineTo(20f, 16f)
                moveTo(20f, 12f)
                lineTo(20f, 3f)
                moveTo(1f, 14f)
                lineTo(7f, 14f)
                moveTo(9f, 8f)
                lineTo(15f, 8f)
                moveTo(17f, 16f)
                lineTo(23f, 16f)
            }
        }
    }

    val Hashtag: ImageVector by lazy {
        createOutlinedVector("Hashtag") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9f)
                lineTo(20f, 9f)
                moveTo(4f, 15f)
                lineTo(20f, 15f)
                moveTo(10f, 3f)
                lineTo(8f, 21f)
                moveTo(16f, 3f)
                lineTo(14f, 21f)
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        createOutlinedVector("Lightbulb") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f)
                lineTo(15f, 18f)
                moveTo(10f, 22f)
                lineTo(14f, 22f)
                moveTo(15f, 14f)
                arcTo(7f, 7f, 0f, true, false, 9f, 14f)
            }
        }
    }

    val Gpu: ImageVector by lazy {
        createOutlinedVector("Gpu") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 6f)
                lineTo(22f, 6f)
                lineTo(22f, 18f)
                lineTo(2f, 18f)
                close()
                moveTo(6f, 12f)
                arcTo(3f, 3f, 0f, true, true, 12f, 12f)
                arcTo(3f, 3f, 0f, true, true, 6f, 12f)
                moveTo(14f, 12f)
                arcTo(3f, 3f, 0f, true, true, 20f, 12f)
                arcTo(3f, 3f, 0f, true, true, 14f, 12f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        createOutlinedVector("ArrowLeft") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
        }
    }

    val Check: ImageVector by lazy {
        createOutlinedVector("Check") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        createOutlinedVector("Trash") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 6f)
                lineTo(21f, 6f)
                moveTo(19f, 6f)
                lineTo(19f, 20f)
                arcTo(2f, 2f, 0f, false, true, 17f, 22f)
                lineTo(7f, 22f)
                arcTo(2f, 2f, 0f, false, true, 5f, 20f)
                lineTo(5f, 6f)
                moveTo(8f, 6f)
                lineTo(8f, 4f)
                arcTo(2f, 2f, 0f, false, true, 10f, 2f)
                lineTo(14f, 2f)
                arcTo(2f, 2f, 0f, false, true, 16f, 4f)
                lineTo(16f, 6f)
            }
        }
    }

    val Windows: ImageVector by lazy {
        createOutlinedVector("Windows") {
            path(
                fill = SolidColor(Color.White)
            ) {
                moveTo(3f, 11f)
                lineTo(10.5f, 11f)
                lineTo(10.5f, 3.5f)
                lineTo(3f, 4.5f)
                close()
                moveTo(11.5f, 11f)
                lineTo(21f, 11f)
                lineTo(21f, 2.5f)
                lineTo(11.5f, 3.5f)
                close()
                moveTo(3f, 12f)
                lineTo(10.5f, 12f)
                lineTo(10.5f, 19.5f)
                lineTo(3f, 18.5f)
                close()
                moveTo(11.5f, 12f)
                lineTo(21f, 12f)
                lineTo(21f, 20.5f)
                lineTo(11.5f, 19.5f)
                close()
            }
        }
    }

    val Linux: ImageVector by lazy {
        createOutlinedVector("Linux") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 17f)
                lineTo(10f, 11f)
                lineTo(4f, 5f)
                moveTo(12f, 19f)
                lineTo(20f, 19f)
            }
        }
    }

    val Apple: ImageVector by lazy {
        createOutlinedVector("Apple") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(3f, 3f, 0f, false, false, 14f, 5f)
                moveTo(18.5f, 13f)
                arcTo(4f, 4f, 0f, false, true, 16f, 20f)
                arcTo(6f, 6f, 0f, false, true, 12f, 18f)
                arcTo(6f, 6f, 0f, false, true, 8f, 20f)
                arcTo(4f, 4f, 0f, false, true, 5.5f, 13f)
                arcTo(5f, 5f, 0f, false, true, 12f, 9f)
                arcTo(5f, 5f, 0f, false, true, 18.5f, 13f)
            }
        }
    }

    val Terminal: ImageVector by lazy {
        createOutlinedVector("Terminal") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 17f)
                lineTo(10f, 11f)
                lineTo(4f, 5f)
                moveTo(12f, 19f)
                lineTo(20f, 19f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        createOutlinedVector("Sparkles") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Large 4-point star on left
                moveTo(10f, 3f)
                lineTo(11.5f, 7.5f)
                lineTo(16f, 9f)
                lineTo(11.5f, 10.5f)
                lineTo(10f, 15f)
                lineTo(8.5f, 10.5f)
                lineTo(4f, 9f)
                lineTo(8.5f, 7.5f)
                close()
                // Small star top right
                moveTo(18f, 3f)
                lineTo(18.8f, 5.2f)
                lineTo(21f, 6f)
                lineTo(18.8f, 6.8f)
                lineTo(18f, 9f)
                lineTo(17.2f, 6.8f)
                lineTo(15f, 6f)
                lineTo(17.2f, 5.2f)
                close()
                // Small star bottom right
                moveTo(16f, 14f)
                lineTo(16.8f, 16.2f)
                lineTo(19f, 17f)
                lineTo(16.8f, 17.8f)
                lineTo(16f, 20f)
                lineTo(15.2f, 17.8f)
                lineTo(13f, 17f)
                lineTo(15.2f, 16.2f)
                close()
            }
        }
    }

    val Info: ImageVector by lazy {
        createOutlinedVector("Info") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 22f)
                arcTo(10f, 10f, 0f, true, false, 12f, 2f)
                arcTo(10f, 10f, 0f, true, false, 12f, 22f)
                close()
                moveTo(12f, 11f)
                lineTo(12f, 17f)
                moveTo(12f, 7f)
                lineTo(12.01f, 7f)
            }
        }
    }

    val Calculator: ImageVector by lazy {
        createOutlinedVector("Calculator") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer body
                moveTo(5f, 3f)
                lineTo(19f, 3f)
                lineTo(19f, 21f)
                lineTo(5f, 21f)
                close()
                // Screen
                moveTo(8f, 6f)
                lineTo(16f, 6f)
                // Key grid lines
                moveTo(8f, 11f); lineTo(10f, 11f)
                moveTo(14f, 11f); lineTo(16f, 11f)
                moveTo(8f, 15f); lineTo(10f, 15f)
                moveTo(14f, 15f); lineTo(16f, 15f)
                moveTo(8f, 19f); lineTo(16f, 19f)
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        createOutlinedVector("SkipPrevious") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // First arrow pointing left
                moveTo(11f, 17f)
                lineTo(5f, 12f)
                lineTo(11f, 7f)
                // Second arrow pointing left
                moveTo(19f, 17f)
                lineTo(13f, 12f)
                lineTo(19f, 7f)
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        createOutlinedVector("SkipNext") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // First arrow pointing right
                moveTo(5f, 7f)
                lineTo(11f, 12f)
                lineTo(5f, 17f)
                // Second arrow pointing right
                moveTo(13f, 7f)
                lineTo(19f, 12f)
                lineTo(13f, 17f)
            }
        }
    }

    val Play: ImageVector by lazy {
        createOutlinedVector("Play") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 5f)
                lineTo(19f, 12f)
                lineTo(8f, 19f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        createOutlinedVector("Pause") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 5f)
                lineTo(7f, 19f)
                moveTo(17f, 5f)
                lineTo(17f, 19f)
            }
        }
    }

    val VolumeHigh: ImageVector by lazy {
        createOutlinedVector("VolumeHigh") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Speaker body
                moveTo(11f, 5f)
                lineTo(6f, 9f)
                lineTo(2f, 9f)
                lineTo(2f, 15f)
                lineTo(6f, 15f)
                lineTo(11f, 19f)
                close()
                // Inner arc
                moveTo(15.5f, 8.5f)
                arcTo(5f, 5f, 0f, false, true, 15.5f, 15.5f)
                // Outer arc
                moveTo(19f, 5f)
                arcTo(9f, 9f, 0f, false, true, 19f, 19f)
            }
        }
    }

    val VolumeMute: ImageVector by lazy {
        createOutlinedVector("VolumeMute") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Speaker body
                moveTo(11f, 5f)
                lineTo(6f, 9f)
                lineTo(2f, 9f)
                lineTo(2f, 15f)
                lineTo(6f, 15f)
                lineTo(11f, 19f)
                close()
                // X mark
                moveTo(21f, 9f)
                lineTo(15f, 15f)
                moveTo(15f, 9f)
                lineTo(21f, 15f)
            }
        }
    }

    val Minus: ImageVector by lazy {
        createOutlinedVector("Minus") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }
}
