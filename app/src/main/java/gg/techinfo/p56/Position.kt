package gg.techinfo.p56

val positionDepart = listOf(
    "rnbqkbnr",
    "pppppppp",
    "........",
    "........",
    "........",
    "........",
    "PPPPPPPP",
    "RNBQKBNR"
)

fun symbole(c: Char): String = when (c) {
    'K', 'k' -> "♚"
    'Q', 'q' -> "♛"
    'R', 'r' -> "♜"
    'B', 'b' -> "♝"
    'N', 'n' -> "♞"
    'P', 'p' -> "♟"
    else -> ""
}

fun estBlanc(c: Char): Boolean = c.isUpperCase()