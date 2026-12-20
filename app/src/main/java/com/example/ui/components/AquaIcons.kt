package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AquaIcons {

    val BarChart: ImageVector by lazy {
        vector("BarChart") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 9f); horizontalLineTo(8f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(10f, 4f); horizontalLineTo(14f); verticalLineTo(20f); horizontalLineTo(10f); close()
                moveTo(16f, 13f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(16f); close()
            }
        }
    }

    val BarChartOutlined: ImageVector by lazy {
        vector("BarChartOutlined") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 10f); horizontalLineTo(7f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(10.5f, 4f); horizontalLineTo(13.5f); verticalLineTo(20f); horizontalLineTo(10.5f); close()
                moveTo(17f, 13f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(17f); close()
            }
        }
    }

    val MenuBook: ImageVector by lazy {
        vector("MenuBook") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 5f); curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
                curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
                curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
                curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
                verticalLineTo(20.65f); curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
                curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
                curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
                curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
                curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
                curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
                verticalLineTo(6f); curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
                close()
                moveTo(21f, 18.5f); curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
                curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
                verticalLineTo(8f); curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
                curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f); verticalLineTo(18.5f); close()
            }
        }
    }

    val WaterDrop: ImageVector by lazy {
        vector("WaterDrop") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(12f, 2f, 6f, 9f, 6f, 14f)
                curveTo(6f, 17.31f, 8.69f, 20f, 12f, 20f)
                curveTo(15.31f, 20f, 18f, 17.31f, 18f, 14f)
                curveTo(18f, 9f, 12f, 2f, 12f, 2f); close()
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        vector("Lightbulb") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9f, 21f); curveTo(9f, 21.55f, 9.45f, 22f, 10f, 22f); horizontalLineTo(14f)
                curveTo(14.55f, 22f, 15f, 21.55f, 15f, 21f); verticalLineTo(20f); horizontalLineTo(9f); verticalLineTo(21f); close()
                moveTo(12f, 2f); curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f)
                curveTo(5f, 11.38f, 6.19f, 13.47f, 8f, 14.74f)
                verticalLineTo(17f); curveTo(8f, 17.55f, 8.45f, 18f, 9f, 18f); horizontalLineTo(15f)
                curveTo(15.55f, 18f, 16f, 17.55f, 16f, 17f); verticalLineTo(14.74f)
                curveTo(17.81f, 13.47f, 19f, 11.38f, 19f, 9f)
                curveTo(19f, 5.14f, 15.86f, 2f, 12f, 2f); close()
            }
        }
    }

    val HelpOutline: ImageVector by lazy {
        vector("HelpOutline") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11f, 18f); horizontalLineTo(13f); verticalLineTo(16f); horizontalLineTo(11f); verticalLineTo(18f); close()
                moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f); close()
                moveTo(12f, 20f); curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                curveTo(4f, 7.59f, 7.59f, 4f, 12f, 4f)
                curveTo(16.41f, 4f, 20f, 7.59f, 20f, 12f)
                curveTo(20f, 16.41f, 16.41f, 20f, 12f, 20f); close()
                moveTo(12f, 6f); curveTo(9.79f, 6f, 8f, 7.79f, 8f, 10f); horizontalLineTo(10f)
                curveTo(10f, 8.9f, 10.9f, 8f, 12f, 8f)
                curveTo(13.1f, 8f, 14f, 8.9f, 14f, 10f)
                curveTo(14f, 12f, 11f, 11.75f, 11f, 15f); horizontalLineTo(13f)
                curveTo(13f, 12.75f, 16f, 12.5f, 16f, 10f)
                curveTo(16f, 7.79f, 14.21f, 6f, 12f, 6f); close()
            }
        }
    }

    val Quiz: ImageVector by lazy {
        vector("Quiz") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 6f); horizontalLineTo(2f); verticalLineTo(20f)
                curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f); horizontalLineTo(18f); verticalLineTo(20f); horizontalLineTo(4f); verticalLineTo(6f); close()
                moveTo(20f, 2f); horizontalLineTo(8f)
                curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f); verticalLineTo(16f)
                curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f); horizontalLineTo(20f)
                curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
                moveTo(14.01f, 15f); horizontalLineTo(12.99f); verticalLineTo(13.5f); horizontalLineTo(14.01f); verticalLineTo(15f); close()
                moveTo(15.51f, 9.5f); curveTo(15.2f, 10.2f, 14.4f, 10.6f, 14.01f, 11.2f)
                verticalLineTo(12f); horizontalLineTo(12.99f); verticalLineTo(10.8f)
                curveTo(13.3f, 10.1f, 14.2f, 9.7f, 14.5f, 9.1f)
                curveTo(14.9f, 8.3f, 14.3f, 7.5f, 13.5f, 7.5f)
                curveTo(12.7f, 7.5f, 12.1f, 8.1f, 12.1f, 8.8f); horizontalLineTo(10.9f)
                curveTo(10.9f, 7.2f, 12.1f, 6f, 13.5f, 6f)
                curveTo(15.2f, 6f, 16.3f, 7.7f, 15.51f, 9.5f); close()
            }
        }
    }

    val Undo: ImageVector by lazy {
        vector("Undo") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.5f, 8f); curveTo(9.85f, 8f, 7.45f, 8.99f, 5.6f, 10.6f)
                lineTo(2f, 7f); verticalLineTo(16f); horizontalLineTo(11f); lineTo(7.38f, 12.38f)
                curveTo(8.77f, 11.22f, 10.54f, 10.5f, 12.5f, 10.5f)
                curveTo(16.04f, 10.5f, 19.05f, 12.81f, 20.1f, 16f)
                lineTo(22.47f, 15.22f); curveTo(21.08f, 11.03f, 17.15f, 8f, 12.5f, 8f); close()
            }
        }
    }

    val DeleteOutline: ImageVector by lazy {
        vector("DeleteOutline") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f); horizontalLineTo(16f)
                curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f); verticalLineTo(7f); horizontalLineTo(6f); verticalLineTo(19f); close()
                moveTo(8f, 9f); horizontalLineTo(16f); verticalLineTo(19f); horizontalLineTo(8f); verticalLineTo(9f); close()
                moveTo(15.5f, 4f); lineTo(14.5f, 3f); horizontalLineTo(9.5f); lineTo(8.5f, 4f)
                horizontalLineTo(5f); verticalLineTo(6f); horizontalLineTo(19f); verticalLineTo(4f); horizontalLineTo(15.5f); close()
            }
        }
    }

    val CalendarMonth: ImageVector by lazy {
        vector("CalendarMonth") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 4f); horizontalLineTo(18f); verticalLineTo(2f); horizontalLineTo(16f); verticalLineTo(4f)
                horizontalLineTo(8f); verticalLineTo(2f); horizontalLineTo(6f); verticalLineTo(4f); horizontalLineTo(5f)
                curveTo(3.89f, 4f, 3.01f, 4.9f, 3.01f, 6f); verticalLineTo(20f)
                curveTo(3f, 21.1f, 3.89f, 22f, 5f, 22f); horizontalLineTo(19f)
                curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f); verticalLineTo(6f)
                curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f); close()
                moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(10f); horizontalLineTo(19f); verticalLineTo(20f); close()
                moveTo(19f, 8f); horizontalLineTo(5f); verticalLineTo(6f); horizontalLineTo(19f); verticalLineTo(8f); close()
                moveTo(7f, 12f); horizontalLineTo(9f); verticalLineTo(14f); horizontalLineTo(7f); close()
                moveTo(11f, 12f); horizontalLineTo(13f); verticalLineTo(14f); horizontalLineTo(11f); close()
                moveTo(15f, 12f); horizontalLineTo(17f); verticalLineTo(14f); horizontalLineTo(15f); close()
            }
        }
    }

    val EmojiEvents: ImageVector by lazy {
        vector("EmojiEvents") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 5f); horizontalLineTo(17f); verticalLineTo(3f); horizontalLineTo(7f); verticalLineTo(5f); horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f); verticalLineTo(8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f); verticalLineTo(19f); horizontalLineTo(7f); verticalLineTo(21f)
                horizontalLineTo(17f); verticalLineTo(19f); horizontalLineTo(13f); verticalLineTo(15.9f)
                curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f); verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f); close()
                moveTo(5f, 8f); verticalLineTo(7f); horizontalLineTo(7f); verticalLineTo(10.82f)
                curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f); close()
                moveTo(19f, 8f); curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f); verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(8f); close()
            }
        }
    }

    val MonitorHeart: ImageVector by lazy {
        vector("MonitorHeart") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 21.35f); lineTo(10.55f, 20.03f)
                curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
                curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
                curveTo(9.24f, 3f, 10.91f, 3.81f, 12f, 5.09f)
                curveTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f)
                curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
                curveTo(22f, 12.28f, 18.6f, 15.36f, 13.45f, 20.04f); lineTo(12f, 21.35f); close()
            }
        }
    }

    val WarningAmber: ImageVector by lazy {
        vector("WarningAmber") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 5.99f); lineTo(19.53f, 19f); horizontalLineTo(4.47f); lineTo(12f, 5.99f); close()
                moveTo(12f, 2f); lineTo(1f, 21f); horizontalLineTo(23f); lineTo(12f, 2f); close()
                moveTo(13f, 16f); horizontalLineTo(11f); verticalLineTo(18f); horizontalLineTo(13f); verticalLineTo(16f); close()
                moveTo(13f, 10f); horizontalLineTo(11f); verticalLineTo(14f); horizontalLineTo(13f); verticalLineTo(10f); close()
            }
        }
    }

    val QuestionMark: ImageVector by lazy {
        vector("QuestionMark") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.07f, 12.85f); curveTo(11.84f, 11.7f, 13.41f, 11.04f, 14.08f, 9.76f)
                curveTo(14.8f, 8.39f, 13.8f, 6.75f, 12.2f, 6.75f)
                curveTo(10.89f, 6.75f, 9.85f, 7.64f, 9.57f, 8.85f); lineTo(7.46f, 8.31f)
                curveTo(7.98f, 6.13f, 9.91f, 4.5f, 12.2f, 4.5f)
                curveTo(15.27f, 4.5f, 17.5f, 7.33f, 16.36f, 10.22f)
                curveTo(15.72f, 11.85f, 13.78f, 12.56f, 13.17f, 13.82f)
                curveTo(12.97f, 14.23f, 12.89f, 14.66f, 12.89f, 15.35f); horizontalLineTo(10.67f)
                curveTo(10.67f, 14.35f, 10.72f, 13.38f, 11.07f, 12.85f); close()
                moveTo(10.5f, 17.25f); horizontalLineTo(13.0f); verticalLineTo(19.75f); horizontalLineTo(10.5f); close()
            }
        }
    }

    val Tune: ImageVector by lazy {
        vector("Tune") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 17f); verticalLineTo(19f); horizontalLineTo(9f); verticalLineTo(17f); horizontalLineTo(3f); close()
                moveTo(3f, 5f); verticalLineTo(7f); horizontalLineTo(13f); verticalLineTo(5f); horizontalLineTo(3f); close()
                moveTo(13f, 21f); verticalLineTo(19f); horizontalLineTo(21f); verticalLineTo(17f); horizontalLineTo(13f); verticalLineTo(15f)
                horizontalLineTo(11f); verticalLineTo(21f); horizontalLineTo(13f); close()
                moveTo(7f, 9f); verticalLineTo(11f); horizontalLineTo(3f); verticalLineTo(13f); horizontalLineTo(7f); verticalLineTo(15f)
                horizontalLineTo(9f); verticalLineTo(9f); horizontalLineTo(7f); close()
                moveTo(21f, 13f); verticalLineTo(11f); horizontalLineTo(11f); verticalLineTo(13f); horizontalLineTo(21f); close()
                moveTo(15f, 9f); horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(21f); verticalLineTo(5f)
                horizontalLineTo(17f); verticalLineTo(3f); horizontalLineTo(15f); verticalLineTo(9f); close()
            }
        }
    }

    val Language: ImageVector by lazy {
        vector("Language") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 2f); curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.47f, 22f, 11.99f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 11.99f, 2f); close()
                moveTo(18.92f, 8f); horizontalLineTo(15.97f)
                curveTo(15.65f, 6.75f, 15.19f, 5.55f, 14.59f, 4.44f)
                curveTo(16.43f, 5.07f, 17.96f, 6.35f, 18.92f, 8f); close()
                moveTo(12f, 4.04f); curveTo(12.83f, 5.24f, 13.48f, 6.57f, 13.91f, 8f)
                horizontalLineTo(10.09f); curveTo(10.52f, 6.57f, 11.17f, 5.24f, 12f, 4.04f); close()
                moveTo(4.26f, 14f); curveTo(4.1f, 13.36f, 4f, 12.69f, 4f, 12f)
                curveTo(4f, 11.31f, 4.1f, 10.64f, 4.26f, 10f); horizontalLineTo(7.64f)
                curveTo(7.56f, 10.66f, 7.5f, 11.32f, 7.5f, 12f)
                curveTo(7.5f, 12.68f, 7.56f, 13.34f, 7.64f, 14f); horizontalLineTo(4.26f); close()
                moveTo(5.08f, 16f); horizontalLineTo(8.03f)
                curveTo(8.35f, 17.25f, 8.81f, 18.45f, 9.41f, 19.56f)
                curveTo(7.57f, 18.93f, 6.04f, 17.66f, 5.08f, 16f); close()
                moveTo(8.03f, 8f); horizontalLineTo(5.08f)
                curveTo(6.04f, 6.34f, 7.57f, 5.07f, 9.41f, 4.44f)
                curveTo(8.81f, 5.55f, 8.35f, 6.75f, 8.03f, 8f); close()
                moveTo(12f, 19.96f); curveTo(11.17f, 18.76f, 10.52f, 17.43f, 10.09f, 16f)
                horizontalLineTo(13.91f); curveTo(13.48f, 17.43f, 12.83f, 18.76f, 12f, 19.96f); close()
                moveTo(14.34f, 14f); horizontalLineTo(9.66f)
                curveTo(9.57f, 13.34f, 9.5f, 12.68f, 9.5f, 12f)
                curveTo(9.5f, 11.32f, 9.57f, 10.65f, 9.66f, 10f); horizontalLineTo(14.34f)
                curveTo(14.43f, 10.65f, 14.5f, 11.32f, 14.5f, 12f)
                curveTo(14.5f, 12.68f, 14.43f, 13.34f, 14.34f, 14f); close()
                moveTo(14.59f, 19.56f); curveTo(15.19f, 18.45f, 15.65f, 17.25f, 15.97f, 16f)
                horizontalLineTo(18.92f); curveTo(17.96f, 17.65f, 16.43f, 18.93f, 14.59f, 19.56f); close()
                moveTo(16.36f, 14f); curveTo(16.44f, 13.34f, 16.5f, 12.68f, 16.5f, 12f)
                curveTo(16.5f, 11.32f, 16.44f, 10.66f, 16.36f, 10f); horizontalLineTo(19.74f)
                curveTo(19.9f, 10.64f, 20f, 11.31f, 20f, 12f)
                curveTo(20f, 12.69f, 19.9f, 13.36f, 19.74f, 14f); horizontalLineTo(16.36f); close()
            }
        }
    }

    val Shield: ImageVector by lazy {
        vector("Shield") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 1f); lineTo(3f, 5f); verticalLineTo(11f)
                curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
                curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f); verticalLineTo(5f); lineTo(12f, 1f); close()
            }
        }
    }

    val LocalFlorist: ImageVector by lazy {
        vector("LocalFlorist") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 22f); curveTo(16.97f, 22f, 21f, 17.97f, 21f, 13f)
                curveTo(16.03f, 13f, 12f, 17.03f, 12f, 22f); close()
                moveTo(3f, 13f); curveTo(3f, 17.97f, 7.03f, 22f, 12f, 22f)
                curveTo(12f, 17.03f, 7.97f, 13f, 3f, 13f); close()
                moveTo(12f, 2f); curveTo(9.5f, 2f, 7.5f, 4f, 7.5f, 6.5f)
                curveTo(7.5f, 9f, 9.5f, 11f, 12f, 11f)
                curveTo(14.5f, 11f, 16.5f, 9f, 16.5f, 6.5f)
                curveTo(16.5f, 4f, 14.5f, 2f, 12f, 2f); close()
                moveTo(12f, 11f); verticalLineTo(22f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        vector("Palette") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                curveTo(12.83f, 21f, 13.5f, 20.33f, 13.5f, 19.5f)
                curveTo(13.5f, 19.11f, 13.35f, 18.76f, 13.11f, 18.49f)
                curveTo(12.88f, 18.23f, 12.73f, 17.88f, 12.73f, 17.5f)
                curveTo(12.73f, 16.67f, 13.4f, 16f, 14.23f, 16f)
                horizontalLineTo(16f); curveTo(18.76f, 16f, 21f, 13.76f, 21f, 11f)
                curveTo(21f, 6.58f, 16.97f, 3f, 12f, 3f); close()
                moveTo(6.5f, 12f); curveTo(5.67f, 12f, 5f, 11.33f, 5f, 10.5f)
                curveTo(5f, 9.67f, 5.67f, 9f, 6.5f, 9f)
                curveTo(7.33f, 9f, 8f, 9.67f, 8f, 10.5f)
                curveTo(8f, 11.33f, 7.33f, 12f, 6.5f, 12f); close()
                moveTo(9.5f, 8f); curveTo(8.67f, 8f, 8f, 7.33f, 8f, 6.5f)
                curveTo(8f, 5.67f, 8.67f, 5f, 9.5f, 5f)
                curveTo(10.33f, 5f, 11f, 5.67f, 11f, 6.5f)
                curveTo(11f, 7.33f, 10.33f, 8f, 9.5f, 8f); close()
                moveTo(14.5f, 8f); curveTo(13.67f, 8f, 13f, 7.33f, 13f, 6.5f)
                curveTo(13f, 5.67f, 13.67f, 5f, 14.5f, 5f)
                curveTo(15.33f, 5f, 16f, 5.67f, 16f, 6.5f)
                curveTo(16f, 7.33f, 15.33f, 8f, 14.5f, 8f); close()
                moveTo(17.5f, 12f); curveTo(16.67f, 12f, 16f, 11.33f, 16f, 10.5f)
                curveTo(16f, 9.67f, 16.67f, 9f, 17.5f, 9f)
                curveTo(18.33f, 9f, 19f, 9.67f, 19f, 10.5f)
                curveTo(19f, 11.33f, 18.33f, 12f, 17.5f, 12f); close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        vector("Lock") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 8f); horizontalLineTo(17f); verticalLineTo(6f)
                curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
                curveTo(9.24f, 1f, 7f, 3.24f, 7f, 6f); verticalLineTo(8f); horizontalLineTo(6f)
                curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f); verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(10f)
                curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f); close()
                moveTo(12f, 17f); curveTo(10.9f, 17f, 10f, 16.1f, 10f, 15f)
                curveTo(10f, 13.9f, 10.9f, 13f, 12f, 13f)
                curveTo(13.1f, 13f, 14f, 13.9f, 14f, 15f)
                curveTo(14f, 16.1f, 13.1f, 17f, 12f, 17f); close()
                moveTo(15.1f, 8f); horizontalLineTo(8.9f); verticalLineTo(6f)
                curveTo(8.9f, 4.29f, 10.29f, 2.9f, 12f, 2.9f)
                curveTo(13.71f, 2.9f, 15.1f, 4.29f, 15.1f, 6f); verticalLineTo(8f); close()
            }
        }
    }

    private fun vector(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
