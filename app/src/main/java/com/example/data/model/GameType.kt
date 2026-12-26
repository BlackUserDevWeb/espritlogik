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
    val totalLevels: Int = 30,
    val notice: GameNotice
) {
    SUDOKU(
        "sudoku", "Sudoku", "Grilles 9×9 et déduction progressive", CognitivePillar.LOGIC,
        notice = GameNotice(
            "Remplir chaque case vide avec un chiffre de 1 à 9.",
            listOf("Chaque ligne contient les chiffres de 1 à 9 sans doublon.", "Chaque colonne contient les chiffres de 1 à 9 sans doublon.", "Chaque bloc 3×3 contient également les chiffres de 1 à 9."),
            "Touchez une case vide puis choisissez un chiffre. Le mode Brouillon permet de noter des candidats.",
            "Score calculé selon le niveau, le temps, les erreurs et les indices."
        )
    ),
    MORPION(
        "tic_tac_toe", "Morpion", "Duels tactiques contre une intelligence artificielle", CognitivePillar.STRATEGY,
        notice = GameNotice(
            "Aligner vos symboles avant l'adversaire.",
            listOf("Les niveaux débutants utilisent une grille 3×3.", "Les niveaux supérieurs introduisent des grilles et objectifs plus exigeants.", "Une partie nulle ne compte pas comme une victoire, sauf règle de défi explicitement indiquée."),
            "Touchez une case libre pour placer votre X. L'IA joue ensuite.",
            "La victoire rapporte le maximum d'étoiles ; le temps et les erreurs influencent le score."
        )
    ),
    MINESWEEPER(
        "minesweeper", "Démineur", "Déduction sur un champ de mines", CognitivePillar.LOGIC,
        notice = GameNotice(
            "Révéler toutes les cases sûres sans déclencher de mine.",
            listOf("Le premier clic est toujours sûr.", "Chaque nombre indique le nombre de mines dans les huit cases voisines.", "Les drapeaux servent à marquer les mines présumées."),
            "Choisissez Révéler ou Drapeau, puis touchez une case.",
            "La précision, le temps et les indices déterminent le score."
        )
    ),
    CROSSWORD(
        "crossword", "Mots croisés", "Grilles lexicales et définitions", CognitivePillar.VERBAL,
        notice = GameNotice(
            "Compléter la grille avec les mots correspondant aux définitions.",
            listOf("Les mots horizontaux et verticaux se croisent.", "Les lettres sont saisies sans accents.", "Les lettres communes aident à déduire les autres mots."),
            "Sélectionnez une case ou une définition, puis saisissez les lettres.",
            "Le score tient compte de la rapidité, de la précision et des indices."
        )
    ),
    RIDDLES(
        "riddles", "Énigmes et devinettes", "Calcul, logique, observation et pensée latérale", CognitivePillar.VERBAL,
        notice = GameNotice(
            "Résoudre des énigmes variées en identifiant le raisonnement attendu.",
            listOf("Deux familles sont proposées : énigmes mathématiques et devinettes populaires.", "Chaque niveau comporte plusieurs questions progressives.", "Une explication est affichée après chaque réponse."),
            "Lisez l'énoncé, choisissez une réponse et consultez l'explication.",
            "Les bonnes réponses, les erreurs et les indices influencent le score."
        )
    ),
    GAME_2048(
        "game_2048", "2048", "Fusionner les tuiles pour atteindre l'objectif", CognitivePillar.NUMERIC,
        notice = GameNotice(
            "Fusionner les tuiles identiques pour atteindre la valeur cible du niveau.",
            listOf("Un déplacement fait glisser toutes les tuiles dans la même direction.", "Deux tuiles identiques fusionnent en une tuile de valeur double.", "Une fusion ne peut pas être réutilisée pendant le même déplacement.", "La partie se termine lorsqu'aucun déplacement n'est possible."),
            "Glissez dans une direction ou utilisez les commandes directionnelles.",
            "Le score dépend des valeurs fusionnées, de l'objectif et du nombre de déplacements."
        )
    ),
    MEMORY(
        "memory", "Jeu de mémoire", "Retrouver les paires de cartes identiques", CognitivePillar.LOGIC,
        notice = GameNotice(
            "Retrouver toutes les paires de cartes identiques.",
            listOf("Retournez deux cartes par tentative.", "Une paire correcte reste visible.", "Deux cartes différentes se retournent après un court délai."),
            "Touchez une carte, puis une seconde carte.",
            "Le nombre de tentatives et le temps déterminent le score."
        )
    ),
    WORD_SEARCH(
        "word_search", "Mots cachés", "Retrouver les mots dans une grille de lettres", CognitivePillar.VERBAL,
        notice = GameNotice(
            "Retrouver tous les mots de la liste dans la grille.",
            listOf("Les mots peuvent être horizontaux, verticaux ou diagonaux.", "Certains mots peuvent être écrits dans le sens inverse.", "Une lettre peut appartenir à plusieurs mots."),
            "Faites glisser votre doigt du début à la fin d'un mot.",
            "Le score dépend des mots trouvés, du temps et des erreurs."
        )
    ),
    MATCHSTICKS(
        "matchsticks", "Casse-tête des allumettes", "Corriger des équations en déplaçant des allumettes", CognitivePillar.LOGIC,
        notice = GameNotice(
            "Rendre l'équation ou la figure correcte en respectant le nombre de déplacements autorisé.",
            listOf("Chaque niveau indique le nombre exact de déplacements autorisés.", "Une allumette déplacée doit être réutilisée ailleurs.", "La solution doit respecter les règles arithmétiques."),
            "Sélectionnez une allumette, puis sa destination. Validez lorsque l'équation est correcte.",
            "La résolution sans indice et avec le nombre exact de déplacements rapporte le maximum d'étoiles."
        )
    ),
    HANOI(
        "hanoi", "Tour de Hanoï", "Déplacer les disques en respectant les règles", CognitivePillar.STRATEGY,
        notice = GameNotice(
            "Déplacer toute la tour vers la troisième tige.",
            listOf("Un seul disque peut être déplacé à la fois.", "Seul le disque situé au sommet d'une tige peut être déplacé.", "Un grand disque ne peut jamais être posé sur un disque plus petit."),
            "Touchez la tige source, puis la tige de destination.",
            "Le score valorise la résolution et la proximité du nombre minimal de déplacements."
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
