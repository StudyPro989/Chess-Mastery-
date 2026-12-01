package com.example.chess

data class ParsedPgnGame(
    val headers: Map<String, String>,
    val initialFen: String,
    val moves: List<ChessMove>,
    val sanMoves: List<String>,
    val result: String
)

object PgnCodec {

    fun toSan(state: ChessBoardState, move: ChessMove): String {
        val legalMoves = ChessMoveGenerator.generateLegalMoves(state)
        val moving = state.pieceAt(move.from) ?: return move.toUci()
        val next = state.applyMove(move)
        val nextLegal = ChessMoveGenerator.generateLegalMoves(next)
        val inCheck = ChessMoveGenerator.isInCheck(next, next.sideToMove)
        val checkSuffix = when {
            inCheck && nextLegal.isEmpty() -> "#"
            inCheck -> "+"
            else -> ""
        }

        if (move.isCastleKingSide) return "O-O$checkSuffix"
        if (move.isCastleQueenSide) return "O-O-O$checkSuffix"

        val isCapture = state.pieceAt(move.to) != null || move.isEnPassant
        val sb = StringBuilder()

        if (moving.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append(('a' + move.from.file)).append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=').append(move.promotion.sanLetter)
            }
        } else {
            sb.append(moving.type.sanLetter)
            val ambiguous = legalMoves.filter {
                it.to == move.to && it.from != move.from && state.pieceAt(it.from)?.type == moving.type
            }
            if (ambiguous.isNotEmpty()) {
                val sameFile = ambiguous.any { it.from.file == move.from.file }
                val sameRank = ambiguous.any { it.from.rank == move.from.rank }
                if (!sameFile) {
                    sb.append('a' + move.from.file)
                } else if (!sameRank) {
                    sb.append('1' + move.from.rank)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }
        sb.append(checkSuffix)
        return sb.toString()
    }

    fun parseSan(state: ChessBoardState, sanRaw: String): ChessMove? {
        val cleaned = sanRaw.trim().trimEnd('+', '#', '!', '?')
        if (cleaned.isEmpty()) return null
        val legal = ChessMoveGenerator.generateLegalMoves(state)

        if (cleaned == "O-O" || cleaned == "0-0") {
            return legal.firstOrNull { it.isCastleKingSide }
        }
        if (cleaned == "O-O-O" || cleaned == "0-0-0") {
            return legal.firstOrNull { it.isCastleQueenSide }
        }

        // Exact match against generated SAN (ignoring check/mate symbols)
        legal.firstOrNull {
            toSan(state, it).trimEnd('+', '#') == cleaned
        }?.let { return it }

        return null
    }

    fun exportPgn(
        sanMoves: List<String>,
        initialFen: String = ChessBoardState.INITIAL_FEN,
        headers: Map<String, String> = emptyMap(),
        result: String = "*"
    ): String {
        val sb = StringBuilder()
        val defaultHeaders = linkedMapOf(
            "Event" to (headers["Event"] ?: "Chess Mastery Academy Training"),
            "Site" to (headers["Site"] ?: "Chess Mastery Academy"),
            "White" to (headers["White"] ?: "Student"),
            "Black" to (headers["Black"] ?: "Academy Coach"),
            "Result" to result
        )
        headers.forEach { (k, v) -> defaultHeaders[k] = v }
        if (initialFen != ChessBoardState.INITIAL_FEN) {
            defaultHeaders["SetUp"] = "1"
            defaultHeaders["FEN"] = initialFen
        }
        defaultHeaders.forEach { (k, v) ->
            sb.append("[$k \"$v\"]\n")
        }
        sb.append('\n')

        val startState = ChessBoardState.fromFen(initialFen)
        var moveNum = startState.fullMoveNumber
        var isWhite = startState.sideToMove == PieceColor.WHITE
        val moveTokens = mutableListOf<String>()

        sanMoves.forEachIndexed { idx, san ->
            if (isWhite) {
                moveTokens.add("$moveNum. $san")
            } else {
                if (idx == 0) moveTokens.add("$moveNum... $san")
                else moveTokens.add(san)
                moveNum++
            }
            isWhite = !isWhite
        }
        if (result.isNotBlank()) moveTokens.add(result)
        sb.append(moveTokens.joinToString(" "))
        return sb.toString().trim()
    }

    fun importPgn(pgnText: String): Result<ParsedPgnGame> = runCatching {
        val headers = linkedMapOf<String, String>()
        val headerRegex = Regex("""\[([A-Za-z0-9_]+)\s+"([^"]*)"]""")
        headerRegex.findAll(pgnText).forEach { match ->
            headers[match.groupValues[1]] = match.groupValues[2]
        }

        val initialFen = headers["FEN"] ?: ChessBoardState.INITIAL_FEN
        var state = ChessBoardState.fromFen(initialFen)

        var body = pgnText.replace(headerRegex, " ")
        // Strip comments {...} and ; line comments and NAGs $1
        body = body.replace(Regex("""\{[^}]*}"""), " ")
        body = body.replace(Regex(""";[^\n]*"""), " ")
        body = body.replace(Regex("""\$\d+"""), " ")
        // Strip parenthesized variations iteratively
        var prev: String
        do {
            prev = body
            body = body.replace(Regex("""\([^()]*\)"""), " ")
        } while (body != prev)

        val tokens = body.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val parsedMoves = mutableListOf<ChessMove>()
        val sanMoves = mutableListOf<String>()
        var result = headers["Result"] ?: "*"

        for (tok in tokens) {
            if (tok == "1-0" || tok == "0-1" || tok == "1/2-1/2" || tok == "*") {
                result = tok
                break
            }
            // Strip move number prefixes like "1." or "12..." or "1.e4"
            val stripped = tok.replace(Regex("""^\d+\.{1,3}"""), "")
            if (stripped.isBlank()) continue
            val move = parseSan(state, stripped)
                ?: throw IllegalArgumentException("Illegal or unrecognized SAN move '$stripped'")
            val canonicalSan = toSan(state, move)
            parsedMoves.add(move)
            sanMoves.add(canonicalSan)
            state = state.applyMove(move)
        }

        ParsedPgnGame(
            headers = headers,
            initialFen = initialFen,
            moves = parsedMoves,
            sanMoves = sanMoves,
            result = result
        )
    }
}
