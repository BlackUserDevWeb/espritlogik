package com.example.puzzles

data class CrosswordClue(
    val number: Int,
    val isHorizontal: Boolean,
    val row: Int,
    val col: Int,
    val answer: String,
    val clueFr: String
)

data class CrosswordPuzzle(
    val level: Int,
    val size: Int,
    val grid: List<Char?>, // null = black square, Char = solution letter A..Z
    val clues: List<CrosswordClue>
)

object CrosswordEngine {

    private fun buildWaffle5x5(
        level: Int,
        r0: String, c0Clue: String, r0Clue: String,
        r2: String, r2Clue: String,
        r4: String, r4Clue: String,
        c0: String,
        c2: String, c2Clue: String,
        c4: String, c4Clue: String
    ): CrosswordPuzzle {
        val matrix = Array(5) { Array<Char?>(5) { null } }
        for (i in 0..4) {
            matrix[0][i] = r0[i]
            matrix[2][i] = r2[i]
            matrix[4][i] = r4[i]
            matrix[i][0] = c0[i]
            matrix[i][2] = c2[i]
            matrix[i][4] = c4[i]
        }
        val flat = matrix.flatMap { it.toList() }
        val clues = listOf(
            CrosswordClue(1, true, 0, 0, r0, r0Clue),
            CrosswordClue(4, true, 2, 0, r2, r2Clue),
            CrosswordClue(5, true, 4, 0, r4, r4Clue),
            CrosswordClue(1, false, 0, 0, c0, c0Clue),
            CrosswordClue(2, false, 0, 2, c2, c2Clue),
            CrosswordClue(3, false, 0, 4, c4, c4Clue)
        )
        return CrosswordPuzzle(level = level, size = 5, grid = flat, clues = clues)
    }

    private val puzzles: List<CrosswordPuzzle> = listOf(
        buildWaffle5x5(
            level = 1,
            r0 = "LIVRE", r0Clue = "Ouvrage imprimé que l'on lit",
            r2 = "MERCI", r2Clue = "Mot de gratitude et de politesse",
            r4 = "ELEVE", r4Clue = "Personne qui suit un enseignement",
            c0 = "LAMPE", c0Clue = "Appareil qui produit de la lumière",
            c2 = "VERRE", c2Clue = "Récipient transparent pour boire",
            c4 = "EPICE", c4Clue = "Condiment aromatique comme la cannelle"
        ),
        buildWaffle5x5(
            level = 2,
            r0 = "POMME", r0Clue = "Fruit croquant du verger",
            r2 = "RADIO", r2Clue = "Moyen de diffusion par ondes sonores",
            r4 = "ETAPE", r4Clue = "Stade ou halte d'un long parcours",
            c0 = "PORTE", c0Clue = "Panneau mobile permettant d'entrer",
            c2 = "MEDIA", c2Clue = "Support d'information (presse, TV...)",
            c4 = "ECOLE", c4Clue = "Établissement dédié à l'instruction"
        ),
        buildWaffle5x5(
            level = 3,
            r0 = "CHAOS", r0Clue = "Désordre complet et confusion",
            r2 = "ARIDE", r2Clue = "Sec et stérile comme un désert",
            r4 = "PIECE", r4Clue = "Salle d'un logement ou monnaie",
            c0 = "CHAMP", c0Clue = "Terrain agricole à ciel ouvert",
            c2 = "ACIDE", c2Clue = "Substance piquante au pH inférieur à 7",
            c4 = "SCENE", c4Clue = "Plateau sur lequel jouent les acteurs"
        ),
        buildWaffle5x5(
            level = 4,
            r0 = "MONTS", r0Clue = "Reliefs élevés, sommets au pluriel",
            r2 = "RENNE", r2Clue = "Cerf arctique qui tire le traîneau du Père Noël",
            r4 = "NUAGE", r4Clue = "Masse cotonneuse flottant dans le ciel",
            c0 = "MARIN", c0Clue = "Navigateur travaillant en mer",
            c2 = "NINJA", c2Clue = "Guerrier furtif du Japon féodal",
            c4 = "SIEGE", c4Clue = "Meuble conçu pour s'asseoir"
        ),
        buildWaffle5x5(
            level = 5,
            r0 = "TACOS", r0Clue = "Galettes mexicaines garnies (pluriel)",
            r2 = "ONCLE", r2Clue = "Frère de votre père ou de votre mère",
            r4 = "SONGE", r4Clue = "Rêve nocturne ou pensée poétique",
            c0 = "TROIS", c0Clue = "Nombre entier entre deux et quatre",
            c2 = "COCON", c2Clue = "Enveloppe de soie tissée par la chenille",
            c4 = "STELE", c4Clue = "Monument de pierre dressé et gravé"
        ),
        buildWaffle5x5(
            level = 6,
            r0 = "FABLE", r0Clue = "Court récit allégorique avec une morale",
            r2 = "ENJEU", r2Clue = "Ce que l'on risque dans une partie",
            r4 = "ROUTE", r4Clue = "Voie goudronnée reliant deux villes",
            c0 = "FLEUR", c0Clue = "Organe coloré et parfumé d'une plante",
            c2 = "BIJOU", c2Clue = "Objet précieux porté en parure",
            c4 = "ETUDE", c4Clue = "Analyse approfondie d'un sujet"
        ),
        buildWaffle5x5(
            level = 7,
            r0 = "PHASE", r0Clue = "Étape précise d'un cycle évolutif",
            r2 = "EVITA", r2Clue = "Contourna habilement un obstacle (passé simple)",
            r4 = "ECRIT", r4Clue = "Texte rédigé sur papier ou écran",
            c0 = "POETE", c0Clue = "Artiste qui compose en vers",
            c2 = "ACIER", c2Clue = "Alliage résistant de fer et de carbone",
            c4 = "ETANT", c4Clue = "Participe présent du verbe être"
        ),
        buildWaffle5x5(
            level = 8,
            r0 = "FILMS", r0Clue = "Œuvres du septième art (pluriel)",
            r2 = "EVEIL", r2Clue = "Moment où l'on sort du sommeil",
            r4 = "RESTE", r4Clue = "Ce qui demeure après une division ou soustraction",
            c0 = "FLEUR", c0Clue = "Éclosion végétale aux pétales colorés",
            c2 = "LIENS", c2Clue = "Attaches ou connexions hypertextes",
            c4 = "SOLDE", c4Clue = "Réduction de prix ou reliquat d'un compte"
        ),
        buildWaffle5x5(
            level = 9,
            r0 = "GALET", r0Clue = "Pierre polie par l'eau sur la plage",
            r2 = "ROSES", r2Clue = "Fleurs épineuses très parfumées",
            r4 = "EPEES", r4Clue = "Armes blanches d'escrime (pluriel)",
            c0 = "GARDE", c0Clue = "Action de veiller ou de protéger",
            c2 = "LISSE", c2Clue = "Surface régulière sans aspérité",
            c4 = "TESTS", c4Clue = "Épreuves de vérification ou examens"
        ),
        buildWaffle5x5(
            level = 10,
            r0 = "OMBRE", r0Clue = "Zone obscure derrière un objet éclairé",
            r2 = "JOUET", r2Clue = "Objet destiné à amuser les enfants",
            r4 = "THEME", r4Clue = "Sujet principal développé dans une œuvre",
            c0 = "OBJET", c0Clue = "Chose concrète que l'on peut toucher",
            c2 = "BOULE", c2Clue = "Sphère utilisée à la pétanque",
            c4 = "ENTRE", c4Clue = "Préposition situant au milieu de deux bornes"
        )
    )

    fun getPuzzle(level: Int, seedOffset: Int = 0): CrosswordPuzzle {
        val safeLevel = level.coerceIn(1, 30)
        val idx = ((safeLevel - 1 + seedOffset) % puzzles.size).coerceIn(0, puzzles.lastIndex)
        var puzzle = puzzles[idx]
        repeat((safeLevel - 1) / 10) {
            puzzle = rotateClockwise(puzzle)
        }
        return puzzle.copy(level = safeLevel)
    }

    private fun rotateClockwise(puzzle: CrosswordPuzzle): CrosswordPuzzle {
        val size = puzzle.size
        val rotated = MutableList<Char?>(size * size) { null }
        for (row in 0 until size) {
            for (col in 0 until size) {
                rotated[col * size + (size - 1 - row)] = puzzle.grid[row * size + col]
            }
        }
        val clues = puzzle.clues.map { clue ->
            val length = clue.answer.length
            if (clue.isHorizontal) {
                clue.copy(
                    isHorizontal = false,
                    row = clue.col,
                    col = size - 1 - clue.row
                )
            } else {
                clue.copy(
                    isHorizontal = true,
                    row = clue.col,
                    col = size - 1 - (clue.row + length - 1),
                    answer = clue.answer.reversed()
                )
            }
        }
        return CrosswordPuzzle(puzzle.level, size, rotated, clues)
    }

    fun isSolved(puzzle: CrosswordPuzzle, entries: Map<Int, Char>): Boolean {
        for (i in puzzle.grid.indices) {
            val expected = puzzle.grid[i] ?: continue
            val actual = entries[i]?.uppercaseChar() ?: return false
            if (actual != expected) return false
        }
        return true
    }
}
