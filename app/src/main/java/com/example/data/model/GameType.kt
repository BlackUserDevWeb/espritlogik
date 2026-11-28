package com.example.data.model

enum class ThemeMode(val labelFr: String) {
    SYSTEM("Système"),
    LIGHT("Clair"),
    DARK("Sombre");

    companion object {
        fun fromString(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class CognitivePillar(val labelFr: String, val shortLabelFr: String) {
    LOGIC("Logique & Déduction", "Logique"),
    NUMERIC("Raisonnement Numérique", "Calcul"),
    STRATEGY("Stratégie & Décision", "Stratégie"),
    VERBAL("Verbal & Pensée Latérale", "Verbal")
}

data class GameNotice(
    val goalFr: String,
    val rulesFr: List<String>,
    val controlsFr: String,
    val scoringFr: String
)

enum class GameType(
    val id: String,
    val titleFr: String,
    val subtitleFr: String,
    val pillar: CognitivePillar,
    val totalLevels: Int = 10,
    val notice: GameNotice
) {
    SUDOKU(
        id = "sudoku",
        titleFr = "Sudoku",
        subtitleFr = "Grille 9×9 de déduction pure",
        pillar = CognitivePillar.LOGIC,
        notice = GameNotice(
            goalFr = "Remplir chaque case vide de la grille 9×9 avec les chiffres de 1 à 9.",
            rulesFr = listOf(
                "Chaque ligne doit contenir tous les chiffres de 1 à 9 sans doublon.",
                "Chaque colonne doit contenir tous les chiffres de 1 à 9 sans doublon.",
                "Chaque bloc 3×3 encadré doit également contenir les chiffres de 1 à 9."
            ),
            controlsFr = "Touchez une case vide puis sélectionnez un chiffre en bas. Activez le mode « Brouillon » pour noter plusieurs candidats.",
            scoringFr = "Score basé sur la rapidité, le niveau et le nombre d'erreurs ou d'indices utilisés."
        )
    ),
    TIC_TAC_TOE(
        id = "tic_tac_toe",
        titleFr = "Morpion Stratégique",
        subtitleFr = "Duels tactiques 3×3 à 5×5 face à l'IA",
        pillar = CognitivePillar.STRATEGY,
        notice = GameNotice(
            goalFr = "Battre l'intelligence artificielle en alignant vos symboles (X) avant qu'elle n'aligne les siens (O).",
            rulesFr = listOf(
                "Niveaux 1 à 3 : Grille 3×3, alignez 3 symboles.",
                "Niveaux 4 à 6 : Grille 4×4, alignez 4 symboles.",
                "Niveaux 7 à 10 : Grille 5×5 avec obstacles bloqués, alignez 4 symboles."
            ),
            controlsFr = "Touchez une case libre pour placer votre X. L'IA réplique immédiatement.",
            scoringFr = "Victoire = 3 étoiles, match nul face à l'IA optimale = 1 étoile et progression débloquée."
        )
    ),
    MINESWEEPER(
        id = "minesweeper",
        titleFr = "Démineur",
        subtitleFr = "Déduction probabiliste sur champ de mines",
        pillar = CognitivePillar.LOGIC,
        notice = GameNotice(
            goalFr = "Révéler toutes les cases sûres de la grille sans déclencher aucune mine.",
            rulesFr = listOf(
                "Le premier clic est toujours sûr.",
                "Un chiffre indique le nombre exact de mines dans les 8 cases voisines.",
                "Placez des drapeaux sur les cases suspectées de contenir une mine."
            ),
            controlsFr = "Basculez entre « Révéler » et « Drapeau » en bas, ou maintenez une case appuyée pour poser un drapeau rapidement.",
            scoringFr = "Plus vous résolvez vite sans exploser, plus le score et l'impact sur votre QI logique sont élevés."
        )
    ),
    HITORI(
        id = "hitori",
        titleFr = "Hitori",
        subtitleFr = "Élimination logique sur grille chiffrée",
        pillar = CognitivePillar.LOGIC,
        notice = GameNotice(
            goalFr = "Noircir certaines cases de la grille pour éliminer les doublons tout en respectant la connectivité.",
            rulesFr = listOf(
                "Aucun chiffre ne peut apparaître plus d'une fois non noirci dans une même ligne ou colonne.",
                "Deux cases noircies ne doivent jamais se toucher horizontalement ou verticalement.",
                "Toutes les cases blanches (non noircies) doivent rester reliées en un seul bloc continu."
            ),
            controlsFr = "Touchez une case pour alterner : Blanc (neutre) → Noirci → Cerclé (confirmé sûr).",
            scoringFr = "La grille se valide automatiquement dès que les 3 règles sont satisfaites."
        )
    ),
    KAKURO(
        id = "kakuro",
        titleFr = "Kakuro",
        subtitleFr = "Mots croisés numériques à sommes",
        pillar = CognitivePillar.NUMERIC,
        notice = GameNotice(
            goalFr = "Remplir les cases blanches avec des chiffres de 1 à 9 afin d'atteindre chaque somme indiquée.",
            rulesFr = listOf(
                "La valeur en haut à droite d'un triangle indique la somme de la séquence horizontale à sa droite.",
                "La valeur en bas à gauche indique la somme de la séquence verticale en dessous.",
                "Un même chiffre ne peut pas être répété au sein d'une même séquence (horizontale ou verticale)."
            ),
            controlsFr = "Sélectionnez une case blanche puis entrez un chiffre de 1 à 9 avec le pavé numérique.",
            scoringFr = "Bonus de précision lorsque vous terminez sans dépasser les sommes autorisées."
        )
    ),
    CROSSWORD(
        id = "crossword",
        titleFr = "Mots Croisés",
        subtitleFr = "Grilles lexicales & culture générale",
        pillar = CognitivePillar.VERBAL,
        notice = GameNotice(
            goalFr = "Compléter toute la grille avec les mots français correspondant aux définitions horizontales et verticales.",
            rulesFr = listOf(
                "Les mots se croisent : chaque lettre partagée aide à trouver le mot perpendiculaire.",
                "Les lettres sont saisies sans accent (É = E, À = A, Ç = C)."
            ),
            controlsFr = "Touchez une case pour la sélectionner (touchez une seconde fois pour basculer Horizontal / Vertical), puis tapez avec le clavier intégré.",
            scoringFr = "Score calculé selon la rapidité et le nombre d'indices utilisés."
        )
    ),
    MATH_RIDDLES(
        id = "math_riddles",
        titleFr = "Énigmes Mathématiques",
        subtitleFr = "Suites logiques, algèbre & géométrie",
        pillar = CognitivePillar.NUMERIC,
        notice = GameNotice(
            goalFr = "Résoudre chaque série de 3 défis mathématiques en identifiant le motif ou la formule exacte.",
            rulesFr = listOf(
                "Analysez les suites de nombres, équations visuelles ou problèmes arithmétiques.",
                "Chaque niveau comporte 3 énigmes progressives."
            ),
            controlsFr = "Entrez votre réponse avec le pavé numérique (ou choisissez parmi les options) puis validez.",
            scoringFr = "Chaque bonne réponse du premier coup rapporte un maximum de points et booste votre pilier Calcul."
        )
    ),
    POPULAR_RIDDLES(
        id = "popular_riddles",
        titleFr = "Énigmes Populaires",
        subtitleFr = "Casse-tête célèbres & pensée latérale",
        pillar = CognitivePillar.VERBAL,
        notice = GameNotice(
            goalFr = "Déjouer les pièges classiques de logique, paradoxes et énigmes populaires.",
            rulesFr = listOf(
                "Lisez attentivement chaque énoncé : chaque mot compte.",
                "Chaque niveau contient 3 énigmes à choix multiples avec explication détaillée."
            ),
            controlsFr = "Sélectionnez la réponse qui vous semble logique. Un indice est disponible si vous hésitez.",
            scoringFr = "Résoudre sans indice et sans erreur maximise votre score verbal."
        )
    ),
    DILEMMA_DECISION(
        id = "dilemma_decision",
        titleFr = "Dilemmes & Décisions",
        subtitleFr = "Théorie des jeux & choix rationnels",
        pillar = CognitivePillar.STRATEGY,
        notice = GameNotice(
            goalFr = "Prendre la décision optimale face à des dilemmes stratégiques, probabilistes ou logiques.",
            rulesFr = listOf(
                "Chaque scénario modélise une situation célèbre (dilemme du prisonnier, Monty Hall, partage optimal, probabilité bayésienne).",
                "Analysez les gains, risques et comportements rationnels pour choisir la meilleure option."
            ),
            controlsFr = "Lisez la mise en situation puis choisissez la stratégie optimale parmi les propositions.",
            scoringFr = "Évalue directement votre pilier Stratégie & Décision dans le calcul du QI."
        )
    ),
    NONOGRAM(
        id = "nonogram",
        titleFr = "Nonogram",
        subtitleFr = "Logimage par indices numériques",
        pillar = CognitivePillar.LOGIC,
        notice = GameNotice(
            goalFr = "Noircir les bonnes cases de la grille pour révéler un motif caché en suivant les indices chiffrés.",
            rulesFr = listOf(
                "Les nombres en bordure indiquent la taille des blocs consécutifs de cases noires dans cette ligne ou colonne.",
                "Par exemple, « 2 1 » signifie un bloc de 2 cases noires, au moins 1 case vide, puis 1 case noire."
            ),
            controlsFr = "Basculez entre « Remplir » et « Croix (X) » pour marquer les cases sûrement vides.",
            scoringFr = "La grille est résolue dès que toutes les cases noires correspondent aux indices."
        )
    );

    companion object {
        fun fromId(id: String): GameType? = entries.firstOrNull { it.id == id }
    }
}

data class IqEstimate(
    val estimatedIq: Int,
    val confidenceLabelFr: String,
    val confidenceProgress: Float,
    val pillarScores: Map<CognitivePillar, Int>,
    val totalScore: Long,
    val totalLevelsCompleted: Int,
    val totalLevelsAvailable: Int,
    val dailyStreak: Int,
    val gamesPlayedCount: Int,
    val iqHistory: List<Int>
)
