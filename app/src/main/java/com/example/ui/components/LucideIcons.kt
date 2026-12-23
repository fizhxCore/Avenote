package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Consistent 24dp Lucide-style outline icon set with crisp 1.75f stroke weight,
 * rounded caps, and rounded joins.
 */
object LucideIcons {
    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private fun ImageVector.Builder.stroke(pathBuilder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathBuilder
        )
    }

    val Folder: ImageVector by lazy {
        icon("LucideFolder") {
            stroke {
                moveTo(20f, 20f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineTo(8f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                horizontalLineToRelative(-7.9f)
                arcToRelative(2f, 2f, 0f, false, true, -1.69f, -0.9f)
                lineTo(9.6f, 3.9f)
                arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                horizontalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(13f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                close()
            }
        }
    }

    val FileText: ImageVector by lazy {
        icon("LucideFileText") {
            stroke {
                moveTo(15f, 2f)
                horizontalLineTo(6f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(16f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(12f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineTo(7f)
                close()
            }
            stroke {
                moveTo(14f, 2f)
                verticalLineToRelative(4f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(4f)
            }
            stroke { moveTo(10f, 9f); horizontalLineTo(8f) }
            stroke { moveTo(16f, 13f); horizontalLineTo(8f) }
            stroke { moveTo(16f, 17f); horizontalLineTo(8f) }
        }
    }

    val StickyNote: ImageVector by lazy {
        icon("LucideStickyNote") {
            stroke {
                moveTo(16f, 3f)
                horizontalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(14f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(14f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineTo(8f)
                close()
            }
            stroke {
                moveTo(15f, 3f)
                verticalLineToRelative(4f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(4f)
            }
        }
    }

    val Users: ImageVector by lazy {
        icon("LucideUsers") {
            stroke {
                moveTo(16f, 21f)
                verticalLineToRelative(-2f)
                arcToRelative(4f, 4f, 0f, false, false, -4f, -4f)
                horizontalLineTo(6f)
                arcToRelative(4f, 4f, 0f, false, false, -4f, 4f)
                verticalLineToRelative(2f)
            }
            stroke {
                moveTo(13f, 7f)
                arcToRelative(4f, 4f, 0f, true, true, -8f, 0f)
                arcToRelative(4f, 4f, 0f, true, true, 8f, 0f)
            }
            stroke {
                moveTo(22f, 21f)
                verticalLineToRelative(-2f)
                arcToRelative(4f, 4f, 0f, false, false, -3f, -3.87f)
            }
            stroke {
                moveTo(16f, 3.13f)
                arcToRelative(4f, 4f, 0f, false, true, 0f, 7.75f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("LucideSettings") {
            stroke {
                moveTo(12.22f, 2f)
                horizontalLineToRelative(-0.44f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(0.18f)
                arcToRelative(2f, 2f, 0f, false, true, -1f, 1.73f)
                lineToRelative(-0.43f, 0.25f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
                lineToRelative(-0.15f, -0.08f)
                arcToRelative(2f, 2f, 0f, false, false, -2.73f, 0.73f)
                lineToRelative(-0.22f, 0.38f)
                arcToRelative(2f, 2f, 0f, false, false, 0.73f, 2.73f)
                lineToRelative(0.15f, 0.1f)
                arcToRelative(2f, 2f, 0f, false, true, 1f, 1.72f)
                verticalLineToRelative(0.51f)
                arcToRelative(2f, 2f, 0f, false, true, -1f, 1.74f)
                lineToRelative(-0.15f, 0.09f)
                arcToRelative(2f, 2f, 0f, false, false, -0.73f, 2.73f)
                lineToRelative(0.22f, 0.38f)
                arcToRelative(2f, 2f, 0f, false, false, 2.73f, 0.73f)
                lineToRelative(0.15f, -0.08f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
                lineToRelative(0.43f, 0.25f)
                arcToRelative(2f, 2f, 0f, false, true, 1f, 1.73f)
                verticalLineTo(20f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(0.44f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineToRelative(-0.18f)
                arcToRelative(2f, 2f, 0f, false, true, 1f, -1.73f)
                lineToRelative(0.43f, -0.25f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
                lineToRelative(0.15f, 0.08f)
                arcToRelative(2f, 2f, 0f, false, false, 2.73f, -0.73f)
                lineToRelative(0.22f, -0.39f)
                arcToRelative(2f, 2f, 0f, false, false, -0.73f, -2.73f)
                lineToRelative(-0.15f, -0.08f)
                arcToRelative(2f, 2f, 0f, false, true, -1f, -1.74f)
                verticalLineToRelative(-0.5f)
                arcToRelative(2f, 2f, 0f, false, true, 1f, -1.74f)
                lineToRelative(0.15f, -0.09f)
                arcToRelative(2f, 2f, 0f, false, false, 0.73f, -2.73f)
                lineToRelative(-0.22f, -0.38f)
                arcToRelative(2f, 2f, 0f, false, false, -2.73f, -0.73f)
                lineToRelative(-0.15f, 0.08f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
                lineToRelative(-0.43f, -0.25f)
                arcToRelative(2f, 2f, 0f, false, true, -1f, -1.73f)
                verticalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                close()
            }
            stroke {
                moveTo(15f, 12f)
                arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
                arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        icon("LucidePlus") {
            stroke { moveTo(5f, 12f); horizontalLineToRelative(14f) }
            stroke { moveTo(12f, 5f); verticalLineToRelative(14f) }
        }
    }

    val Search: ImageVector by lazy {
        icon("LucideSearch") {
            stroke {
                moveTo(19f, 11f)
                arcToRelative(8f, 8f, 0f, true, true, -16f, 0f)
                arcToRelative(8f, 8f, 0f, true, true, 16f, 0f)
            }
            stroke { moveTo(21f, 21f); lineToRelative(-4.35f, -4.35f) }
        }
    }

    val X: ImageVector by lazy {
        icon("LucideX") {
            stroke { moveTo(18f, 6f); lineTo(6f, 18f) }
            stroke { moveTo(6f, 6f); lineToRelative(12f, 12f) }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        icon("LucideArrowLeft") {
            stroke { moveTo(12f, 19f); lineToRelative(-7f, -7f); lineToRelative(7f, -7f) }
            stroke { moveTo(19f, 12f); horizontalLineTo(5f) }
        }
    }

    val ArrowRight: ImageVector by lazy {
        icon("LucideArrowRight") {
            stroke { moveTo(5f, 12f); horizontalLineToRelative(14f) }
            stroke { moveTo(12f, 5f); lineToRelative(7f, 7f); lineToRelative(-7f, 7f) }
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        icon("LucideArrowUpRight") {
            stroke { moveTo(7f, 7f); horizontalLineToRelative(10f); verticalLineToRelative(10f) }
            stroke { moveTo(7f, 17f); lineTo(17f, 7f) }
        }
    }

    val MoreHorizontal: ImageVector by lazy {
        icon("LucideMoreHorizontal") {
            stroke { moveTo(13f, 12f); arcToRelative(1f, 1f, 0f, true, true, -2f, 0f); arcToRelative(1f, 1f, 0f, true, true, 2f, 0f) }
            stroke { moveTo(20f, 12f); arcToRelative(1f, 1f, 0f, true, true, -2f, 0f); arcToRelative(1f, 1f, 0f, true, true, 2f, 0f) }
            stroke { moveTo(6f, 12f); arcToRelative(1f, 1f, 0f, true, true, -2f, 0f); arcToRelative(1f, 1f, 0f, true, true, 2f, 0f) }
        }
    }

    val PenLine: ImageVector by lazy {
        icon("LucidePenLine") {
            stroke { moveTo(12f, 20f); horizontalLineToRelative(9f) }
            stroke {
                moveTo(16.376f, 3.622f)
                arcToRelative(1f, 1f, 0f, false, true, 3.002f, 3.002f)
                lineTo(7.368f, 18.635f)
                arcToRelative(2f, 2f, 0f, false, true, -0.855f, 0.506f)
                lineToRelative(-2.872f, 0.838f)
                arcToRelative(0.5f, 0.5f, 0f, false, true, -0.62f, -0.62f)
                lineToRelative(0.838f, -2.872f)
                arcToRelative(2f, 2f, 0f, false, true, 0.506f, -0.854f)
                close()
            }
        }
    }

    val Trash2: ImageVector by lazy {
        icon("LucideTrash2") {
            stroke { moveTo(3f, 6f); horizontalLineToRelative(18f) }
            stroke { moveTo(19f, 6f); verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(7f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(6f) }
            stroke { moveTo(8f, 6f); verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(2f) }
            stroke { moveTo(10f, 11f); verticalLineToRelative(6f) }
            stroke { moveTo(14f, 11f); verticalLineToRelative(6f) }
        }
    }

    val Download: ImageVector by lazy {
        icon("LucideDownload") {
            stroke { moveTo(21f, 15f); verticalLineToRelative(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineToRelative(-4f) }
            stroke { moveTo(7f, 10f); lineToRelative(5f, 5f); lineToRelative(5f, -5f) }
            stroke { moveTo(12f, 15f); verticalLineTo(3f) }
        }
    }

    val Upload: ImageVector by lazy {
        icon("LucideUpload") {
            stroke { moveTo(21f, 15f); verticalLineToRelative(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineToRelative(-4f) }
            stroke { moveTo(17f, 8f); lineToRelative(-5f, -5f); lineToRelative(-5f, 5f) }
            stroke { moveTo(12f, 3f); verticalLineToRelative(12f) }
        }
    }

    val Pin: ImageVector by lazy {
        icon("LucidePin") {
            stroke { moveTo(12f, 17f); verticalLineToRelative(5f) }
            stroke {
                moveTo(9f, 10.76f)
                arcToRelative(2f, 2f, 0f, false, true, -1.11f, 1.79f)
                lineToRelative(-1.78f, 0.9f)
                arcTo(2f, 2f, 0f, false, false, 5f, 15.24f)
                verticalLineTo(16f)
                arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                horizontalLineToRelative(12f)
                arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                verticalLineToRelative(-0.76f)
                arcToRelative(2f, 2f, 0f, false, false, -1.11f, -1.79f)
                lineToRelative(-1.78f, -0.9f)
                arcTo(2f, 2f, 0f, false, true, 15f, 10.76f)
                verticalLineTo(7f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                arcToRelative(2f, 2f, 0f, false, false, 0f, -4f)
                horizontalLineTo(8f)
                arcToRelative(2f, 2f, 0f, false, false, 0f, 4f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                close()
            }
        }
    }

    val Bold: ImageVector by lazy {
        icon("LucideBold") {
            stroke {
                moveTo(6f, 12f)
                horizontalLineToRelative(9f)
                arcToRelative(4f, 4f, 0f, false, true, 0f, 8f)
                horizontalLineTo(7f)
                arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
                verticalLineTo(5f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                horizontalLineToRelative(7f)
                arcToRelative(4f, 4f, 0f, false, true, 0f, 8f)
            }
        }
    }

    val Italic: ImageVector by lazy {
        icon("LucideItalic") {
            stroke { moveTo(19f, 4f); horizontalLineToRelative(-9f) }
            stroke { moveTo(14f, 20f); horizontalLineTo(5f) }
            stroke { moveTo(15f, 4f); lineTo(9f, 20f) }
        }
    }

    val Undo2: ImageVector by lazy {
        icon("LucideUndo2") {
            stroke { moveTo(9f, 14f); lineTo(4f, 9f); lineToRelative(5f, -5f) }
            stroke { moveTo(4f, 9f); horizontalLineToRelative(10.5f); arcToRelative(5.5f, 5.5f, 0f, false, true, 5.5f, 5.5f); arcToRelative(5.5f, 5.5f, 0f, false, true, -5.5f, 5.5f); horizontalLineTo(11f) }
        }
    }

    val Redo2: ImageVector by lazy {
        icon("LucideRedo2") {
            stroke { moveTo(15f, 14f); lineToRelative(5f, -5f); lineToRelative(-5f, -5f) }
            stroke { moveTo(20f, 9f); horizontalLineTo(9.5f); arcTo(5.5f, 5.5f, 0f, false, false, 4f, 14.5f); arcTo(5.5f, 5.5f, 0f, false, false, 9.5f, 20f); horizontalLineTo(13f) }
        }
    }

    val Maximize2: ImageVector by lazy {
        icon("LucideMaximize2") {
            stroke { moveTo(15f, 3f); horizontalLineToRelative(6f); verticalLineToRelative(6f) }
            stroke { moveTo(9f, 21f); horizontalLineTo(3f); verticalLineToRelative(-6f) }
            stroke { moveTo(21f, 3f); lineToRelative(-7f, 7f) }
            stroke { moveTo(3f, 21f); lineToRelative(7f, -7f) }
        }
    }

    val Minimize2: ImageVector by lazy {
        icon("LucideMinimize2") {
            stroke { moveTo(4f, 14f); horizontalLineToRelative(6f); verticalLineToRelative(6f) }
            stroke { moveTo(20f, 10f); horizontalLineToRelative(-6f); verticalLineTo(4f) }
            stroke { moveTo(14f, 10f); lineToRelative(7f, -7f) }
            stroke { moveTo(3f, 21f); lineToRelative(7f, -7f) }
        }
    }

    val PanelRight: ImageVector by lazy {
        icon("LucidePanelRight") {
            stroke {
                moveTo(5f, 3f)
                horizontalLineToRelative(14f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(14f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                close()
            }
            stroke { moveTo(15f, 3f); verticalLineToRelative(18f) }
        }
    }

    val Check: ImageVector by lazy {
        icon("LucideCheck") {
            stroke { moveTo(20f, 6f); lineTo(9f, 17f); lineToRelative(-5f, -5f) }
        }
    }

    val CheckCircle2: ImageVector by lazy {
        icon("LucideCheckCircle2") {
            stroke { moveTo(22f, 12f); arcToRelative(10f, 10f, 0f, true, true, -20f, 0f); arcToRelative(10f, 10f, 0f, true, true, 20f, 0f) }
            stroke { moveTo(9f, 12f); lineToRelative(2f, 2f); lineToRelative(4f, -4f) }
        }
    }

    val RefreshCw: ImageVector by lazy {
        icon("LucideRefreshCw") {
            stroke { moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, false, true, 9f, -9f); arcToRelative(9.75f, 9.75f, 0f, false, true, 6.74f, 2.74f); lineTo(21f, 8f) }
            stroke { moveTo(21f, 3f); verticalLineToRelative(5f); horizontalLineToRelative(-5f) }
            stroke { moveTo(21f, 12f); arcToRelative(9f, 9f, 0f, false, true, -9f, 9f); arcToRelative(9.75f, 9.75f, 0f, false, true, -6.74f, -2.74f); lineTo(3f, 16f) }
            stroke { moveTo(8f, 16f); horizontalLineTo(3f); verticalLineToRelative(5f) }
        }
    }

    val Sun: ImageVector by lazy {
        icon("LucideSun") {
            stroke { moveTo(16f, 12f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f) }
            stroke { moveTo(12f, 2f); verticalLineToRelative(2f) }
            stroke { moveTo(12f, 20f); verticalLineToRelative(2f) }
            stroke { moveTo(4.93f, 4.93f); lineToRelative(1.41f, 1.41f) }
            stroke { moveTo(17.66f, 17.66f); lineToRelative(1.41f, 1.41f) }
            stroke { moveTo(2f, 12f); horizontalLineToRelative(2f) }
            stroke { moveTo(20f, 12f); horizontalLineToRelative(2f) }
            stroke { moveTo(6.34f, 17.66f); lineToRelative(-1.41f, 1.41f) }
            stroke { moveTo(19.07f, 4.93f); lineToRelative(-1.41f, 1.41f) }
        }
    }

    val Moon: ImageVector by lazy {
        icon("LucideMoon") {
            stroke {
                moveTo(12f, 3f)
                arcToRelative(6f, 6f, 0f, false, false, 9f, 9f)
                arcToRelative(9f, 9f, 0f, true, true, -9f, -9f)
                close()
            }
        }
    }

    val Monitor: ImageVector by lazy {
        icon("LucideMonitor") {
            stroke {
                moveTo(4f, 3f)
                horizontalLineToRelative(16f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(10f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                close()
            }
            stroke { moveTo(8f, 21f); horizontalLineToRelative(8f) }
            stroke { moveTo(12f, 17f); verticalLineToRelative(4f) }
        }
    }

    val TypeIcon: ImageVector by lazy {
        icon("LucideType") {
            stroke { moveTo(4f, 7f); verticalLineTo(4f); horizontalLineToRelative(16f); verticalLineToRelative(3f) }
            stroke { moveTo(9f, 20f); horizontalLineToRelative(6f) }
            stroke { moveTo(12f, 4f); verticalLineToRelative(16f) }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        icon("LucideShieldCheck") {
            stroke {
                moveTo(20f, 13f)
                curveToRelative(0f, 5f, -3.5f, 7.5f, -7.66f, 8.95f)
                arcToRelative(1f, 1f, 0f, false, true, -0.67f, -0.01f)
                curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f)
                verticalLineTo(6f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                curveToRelative(2f, 0f, 4.5f, -1.2f, 6.24f, -2.72f)
                arcToRelative(1.17f, 1.17f, 0f, false, true, 1.52f, 0f)
                curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                close()
            }
            stroke { moveTo(9f, 12f); lineToRelative(2f, 2f); lineToRelative(4f, -4f) }
        }
    }

    val DatabaseBackup: ImageVector by lazy {
        icon("LucideDatabase") {
            stroke { moveTo(21f, 5f); arcToRelative(9f, 3f, 0f, true, true, -18f, 0f); arcToRelative(9f, 3f, 0f, true, true, 18f, 0f) }
            stroke { moveTo(3f, 5f); verticalLineToRelative(14f); arcToRelative(9f, 3f, 0f, false, false, 18f, 0f); verticalLineTo(5f) }
            stroke { moveTo(3f, 12f); arcToRelative(9f, 3f, 0f, false, false, 18f, 0f) }
        }
    }

    val Clock: ImageVector by lazy {
        icon("LucideClock") {
            stroke { moveTo(22f, 12f); arcToRelative(10f, 10f, 0f, true, true, -20f, 0f); arcToRelative(10f, 10f, 0f, true, true, 20f, 0f) }
            stroke { moveTo(12f, 6f); verticalLineToRelative(6f); lineToRelative(4f, 2f) }
        }
    }

    val Home: ImageVector by lazy {
        icon("LucideHome") {
            stroke { moveTo(15f, 21f); verticalLineToRelative(-8f); arcToRelative(1f, 1f, 0f, false, false, -1f, -1f); horizontalLineToRelative(-4f); arcToRelative(1f, 1f, 0f, false, false, -1f, 1f); verticalLineToRelative(8f) }
            stroke {
                moveTo(3f, 10f)
                arcToRelative(2f, 2f, 0f, false, true, 0.709f, -1.528f)
                lineToRelative(7f, -5.999f)
                arcToRelative(2f, 2f, 0f, false, true, 2.582f, 0f)
                lineToRelative(7f, 5.999f)
                arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                verticalLineToRelative(9f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                close()
            }
        }
    }

    val Camera: ImageVector by lazy {
        icon("LucideCamera") {
            stroke {
                moveTo(14.5f, 4f)
                horizontalLineToRelative(-5f)
                lineTo(7f, 7f)
                horizontalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(9f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(16f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineTo(9f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                horizontalLineToRelative(-3f)
                close()
            }
            stroke {
                moveTo(12f, 16f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("LucideChevronRight") {
            stroke {
                moveTo(9f, 18f)
                lineToRelative(6f, -6f)
                lineToRelative(-6f, -6f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        icon("LucideSparkles") {
            stroke {
                moveTo(12f, 3f)
                lineToRelative(1.9f, 5.8f)
                lineTo(19.7f, 10.7f)
                lineToRelative(-5.8f, 1.9f)
                lineTo(12f, 18.4f)
                lineToRelative(-1.9f, -5.8f)
                lineTo(4.3f, 10.7f)
                lineToRelative(5.8f, -1.9f)
                close()
            }
            stroke {
                moveTo(19f, 3f)
                verticalLineToRelative(4f)
                moveTo(17f, 5f)
                horizontalLineToRelative(4f)
            }
        }
    }

    val Tag: ImageVector by lazy {
        icon("LucideTag") {
            stroke {
                moveTo(12.586f, 2.586f)
                arcTo(2f, 2f, 0f, false, false, 11.172f, 2f)
                horizontalLineTo(4f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(7.172f)
                arcToRelative(2f, 2f, 0f, false, false, 0.586f, 1.414f)
                lineToRelative(8.704f, 8.704f)
                arcToRelative(2.426f, 2.426f, 0f, false, false, 3.42f, 0f)
                lineToRelative(6.58f, -6.58f)
                arcToRelative(2.426f, 2.426f, 0f, false, false, 0f, -3.42f)
                close()
            }
            stroke {
                moveTo(7.5f, 7.5f)
                arcToRelative(0.75f, 0.75f, 0f, true, true, -0.01f, 0f)
            }
        }
    }
}
