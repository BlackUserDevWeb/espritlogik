package com.example.puzzles

import kotlin.math.absoluteValue

data class QuizQuestion(
    val id: String,
    val promptFr: String,
    val choicesFr: List<String>,
    val correctIndex: Int,
    val hintFr: String,
    val explanationFr: String
)

object MathRiddlesEngine {

    private val allLevels: List<List<QuizQuestion>> = listOf(
        // Level 1: Suites simples & arithmétique de base
        listOf(
            QuizQuestion(
                "m1_1",
                "Complétez la suite logique :\n2, 6, 12, 20, 30, ?",
                listOf("40", "42", "44", "38"),
                1,
                "Observez la différence entre chaque nombre consécutif.",
                "Les écarts augmentent de 2 à chaque étape : +4, +6, +8, +10, donc +12 → 30 + 12 = 42."
            ),
            QuizQuestion(
                "m1_2",
                "Un escargot grimpe un mur de 10 mètres. Chaque jour il monte de 3 mètres, et chaque nuit il glisse de 2 mètres. En combien de jours atteint-il le sommet ?",
                listOf("10 jours", "9 jours", "8 jours", "7 jours"),
                2,
                "Le dernier jour, une fois arrivé en haut, il ne glisse plus.",
                "Au bout de 7 jours complets, il est à 7 m. Le 8e jour, il monte de 3 m et atteint 10 m dès la journée !"
            ),
            QuizQuestion(
                "m1_3",
                "Si 5 machines mettent 5 minutes pour fabriquer 5 pièces, combien de temps mettent 100 machines pour fabriquer 100 pièces ?",
                listOf("100 minutes", "20 minutes", "5 minutes", "1 minute"),
                2,
                "Calculez le temps nécessaire pour 1 machine qui fabrique 1 pièce.",
                "Chaque machine travaille en parallèle et met 5 minutes pour produire 1 pièce. Donc 100 machines font 100 pièces en 5 minutes."
            )
        ),
        // Level 2: Équations mentales & proportions
        listOf(
            QuizQuestion(
                "m2_1",
                "Une raquette et une balle coûtent ensemble 11 €. La raquette coûte 10 € de plus que la balle. Combien coûte la balle ?",
                listOf("1,00 €", "0,50 €", "1,50 €", "0,25 €"),
                1,
                "Si la balle coûtait 1 €, l'écart serait de 9 € et non 10 €.",
                "Soit x le prix de la balle : x + (x + 10) = 11 → 2x = 1 → x = 0,50 €."
            ),
            QuizQuestion(
                "m2_2",
                "Complétez la suite :\n3, 5, 9, 17, 33, ?",
                listOf("55", "64", "65", "66"),
                2,
                "Essayez de multiplier par 2 et de soustraire 1.",
                "Chaque terme vaut (précédent × 2) − 1 : 33 × 2 − 1 = 65 (ou écarts +2, +4, +8, +16, +32)."
            ),
            QuizQuestion(
                "m2_3",
                "Un nénuphar double de surface chaque jour sur un lac. Il recouvre tout le lac le 48e jour. Quel jour en recouvrait-il la moitié ?",
                listOf("24e jour", "46e jour", "47e jour", "36e jour"),
                2,
                "Réfléchissez à l'envers à partir du 48e jour.",
                "Puisqu'il double chaque jour, la veille du 48e jour (le 47e jour), il couvrait exactement la moitié du lac."
            )
        ),
        // Level 3: Suites alternées & pourcentages
        listOf(
            QuizQuestion(
                "m3_1",
                "Un article à 100 € augmente de 20 %, puis baisse de 20 %. Quel est son prix final ?",
                listOf("100 €", "96 €", "98 €", "104 €"),
                1,
                "La baisse de 20 % s'applique sur le nouveau prix (120 €), pas sur 100 €.",
                "100 × 1,20 = 120 €, puis 120 × 0,80 = 96 €."
            ),
            QuizQuestion(
                "m3_2",
                "Trouvez l'intrus numérique dans la suite :\n1, 4, 9, 16, 24, 36, 49",
                listOf("9", "16", "24", "49"),
                2,
                "Pensez aux carrés parfaits (n²).",
                "La suite est celle des carrés parfaits (1², 2², 3², 4², 5², 6², 7²). 5² vaut 25 et non 24 !"
            ),
            QuizQuestion(
                "m3_3",
                "Quel est le terme suivant :\n1, 1, 2, 3, 5, 8, 13, ?",
                listOf("18", "20", "21", "24"),
                2,
                "Additionnez les deux nombres précédents.",
                "Suite de Fibonacci : 8 + 13 = 21."
            )
        ),
        // Level 4: Systèmes & âges
        listOf(
            QuizQuestion(
                "m4_1",
                "Marc a 24 ans. Il a deux fois l'âge qu'avait Léa quand Marc avait l'âge que Léa a maintenant. Quel âge a Léa ?",
                listOf("12 ans", "16 ans", "18 ans", "20 ans"),
                2,
                "La différence d'âge reste toujours constante entre deux personnes.",
                "Soit L l'âge de Léa et d = 24 − L l'écart. Quand Marc avait L ans, Léa avait L − d = 2L − 24. On a 24 = 2(2L − 24) → 4L = 72 → L = 18 ans."
            ),
            QuizQuestion(
                "m4_2",
                "Complétez :\n4, 9, 19, 39, 79, ?",
                listOf("149", "158", "159", "169"),
                2,
                "Doublez le terme et ajoutez 1.",
                "79 × 2 + 1 = 159."
            ),
            QuizQuestion(
                "m4_3",
                "Dans un triangle, le deuxième angle est le double du premier, et le troisième est le triple du premier. Combien mesure le plus grand angle ?",
                listOf("60°", "90°", "100°", "120°"),
                1,
                "La somme des angles d'un triangle vaut toujours 180°.",
                "x + 2x + 3x = 180° → 6x = 180° → x = 30°. Le plus grand angle mesure 3 × 30° = 90°."
            )
        ),
        // Level 5: Combinatoire & dénombrement
        listOf(
            QuizQuestion(
                "m5_1",
                "Combien de poignées de main sont échangées si 6 personnes se serrent toutes la main une seule fois ?",
                listOf("12", "15", "30", "36"),
                1,
                "Utilisez la formule n × (n − 1) / 2.",
                "Chaque personne serre 5 mains, et chaque poignée implique 2 personnes : 6 × 5 / 2 = 15."
            ),
            QuizQuestion(
                "m5_2",
                "Combien de fois le chiffre 9 apparaît-il lorsqu'on écrit tous les entiers de 1 à 100 ?",
                listOf("10", "11", "19", "20"),
                3,
                "Comptez séparément le chiffre des unités et celui des dizaines.",
                "10 fois aux unités (9, 19... 99) et 10 fois aux dizaines (90 à 99), soit 20 fois au total."
            ),
            QuizQuestion(
                "m5_3",
                "Complétez la suite :\n2, 3, 5, 7, 11, 13, 17, ?",
                listOf("19", "21", "23", "18"),
                0,
                "Ce sont des nombres qui n'ont que deux diviseurs.",
                "Il s'agit de la suite des nombres premiers. Après 17 vient 19."
            )
        ),
        // Level 6: Vitesse, moyenne & fractions
        listOf(
            QuizQuestion(
                "m6_1",
                "Une voiture fait l'aller à 60 km/h et le retour (même distance) à 40 km/h. Quelle est sa vitesse moyenne sur l'aller-retour ?",
                listOf("50 km/h", "48 km/h", "45 km/h", "52 km/h"),
                1,
                "La moyenne harmonique n'est pas la moyenne arithmétique (50).",
                "Sur 120 km aller + 120 km retour : 2 h à l'aller + 3 h au retour = 5 h pour 240 km → 240 / 5 = 48 km/h."
            ),
            QuizQuestion(
                "m6_2",
                "Si 2/3 d'un nombre valent 24, combien valent 5/6 de ce même nombre ?",
                listOf("28", "30", "32", "36"),
                1,
                "Trouvez d'abord le nombre complet.",
                "Le nombre vaut 24 × 3 / 2 = 36. Donc 5/6 de 36 = 30."
            ),
            QuizQuestion(
                "m6_3",
                "Trouvez le nombre manquant :\n8 → 65, 5 → 26, 7 → 50, 9 → ?",
                listOf("72", "80", "82", "90"),
                2,
                "Regardez le carré du nombre à gauche.",
                "La règle est n² + 1 : 8²+1=65, 5²+1=26, 7²+1=50, donc 9²+1 = 82."
            )
        ),
        // Level 7: Modulo, horloge & cryptarithmes
        listOf(
            QuizQuestion(
                "m7_1",
                "Quelle heure indique une horloge dans 50 heures s'il est actuellement 15 h 00 ?",
                listOf("16 h 00", "17 h 00", "18 h 00", "19 h 00"),
                1,
                "Calculez le reste de 50 divisé par 24.",
                "50 = 2 × 24 + 2 heures. 15 h + 2 h = 17 h 00."
            ),
            QuizQuestion(
                "m7_2",
                "Quel est le dernier chiffre de 7²⁰²⁶ ?",
                listOf("1", "3", "7", "9"),
                3,
                "Observez le cycle des derniers chiffres des puissances de 7.",
                "Cycle des unités de 7ⁿ : 7, 9, 3, 1 (période 4). 2026 = 4 × 506 + 2 → 2e terme du cycle = 9."
            ),
            QuizQuestion(
                "m7_3",
                "Complétez :\n1, 2, 6, 24, 120, ?",
                listOf("600", "720", "840", "240"),
                1,
                "Multipliez par 2, puis 3, puis 4...",
                "Factorielles (n!) : 120 × 6 = 720."
            )
        ),
        // Level 8: Géométrie & aires
        listOf(
            QuizQuestion(
                "m8_1",
                "Si on double la longueur de chaque côté d'un carré, par combien son aire est-elle multipliée ?",
                listOf("2", "3", "4", "8"),
                2,
                "L'aire vaut côté × côté.",
                "(2c)² = 4c². L'aire est multipliée par 4."
            ),
            QuizQuestion(
                "m8_2",
                "Un cube de bois peint en rouge sur toutes ses faces est découpé en 27 petits cubes identiques (3×3×3). Combien de petits cubes n'ont AUCUNE face peinte ?",
                listOf("0", "1", "6", "8"),
                1,
                "Seul l'intérieur caché du cube n'a aucune face peinte.",
                "Un cube 3×3×3 possède exactement 1 seul petit cube central totalement caché au milieu."
            ),
            QuizQuestion(
                "m8_3",
                "Combien de diagonales possède un hexagone convexe (6 côtés) ?",
                listOf("6", "9", "12", "15"),
                1,
                "Formule : n(n − 3) / 2.",
                "Pour n = 6 : 6 × (6 − 3) / 2 = 9 diagonales."
            )
        ),
        // Level 9: Probabilités & logique pure
        listOf(
            QuizQuestion(
                "m9_1",
                "On lance deux dés équilibrés à 6 faces. Quelle est la probabilité d'obtenir une somme égale à 7 ?",
                listOf("1/6", "1/12", "5/36", "7/36"),
                0,
                "Listez les couples (d1, d2) dont la somme vaut 7.",
                "6 couples favorables ((1,6),(2,5),(3,4),(4,3),(5,2),(6,1)) sur 36 possibles = 6/36 = 1/6."
            ),
            QuizQuestion(
                "m9_2",
                "Complétez la suite :\n3, 12, 27, 48, 75, ?",
                listOf("98", "104", "108", "112"),
                2,
                "Divisez tous les termes par 3.",
                "3×1², 3×2², 3×3², 3×4², 3×5², donc 3×6² = 3 × 36 = 108."
            ),
            QuizQuestion(
                "m9_3",
                "Un livre a 100 pages numérotées de 1 à 100. Combien de chiffres faut-il au total pour imprimer tous les numéros de pages ?",
                listOf("189", "190", "192", "200"),
                2,
                "Séparez les pages à 1 chiffre, 2 chiffres et 3 chiffres.",
                "Pages 1–9 : 9×1 = 9 ; pages 10–99 : 90×2 = 180 ; page 100 : 3. Total = 9 + 180 + 3 = 192."
            )
        ),
        // Level 10: Défis experts
        listOf(
            QuizQuestion(
                "m10_1",
                "Quel est le plus petit entier positif qui laisse un reste de 1 quand on le divise par 2, par 3, par 4, par 5 et par 6 ?",
                listOf("31", "61", "121", "49"),
                1,
                "Cherchez le PPCM(2, 3, 4, 5, 6) puis ajoutez 1.",
                "PPCM(2,3,4,5,6) = 60. Donc 60 + 1 = 61."
            ),
            QuizQuestion(
                "m10_2",
                "Complétez la suite :\n1, 11, 21, 1211, 111221, ?",
                listOf("312211", "122111", "311221", "211211"),
                0,
                "Lisez à voix haute les chiffres du terme précédent (« suite de Conway »).",
                "111221 se lit : « trois 1, deux 2, un 1 » → 312211."
            ),
            QuizQuestion(
                "m10_3",
                "Une horloge sonne 6 coups en 5 secondes (intervalles réguliers). En combien de secondes sonne-t-elle 12 coups ?",
                listOf("10 secondes", "11 secondes", "12 secondes", "10,5 secondes"),
                1,
                "6 coups correspondent à 5 intervalles.",
                "5 intervalles prennent 5 secondes → 1 seconde par intervalle. 12 coups = 11 intervalles = 11 secondes."
            )
        )
    )

    fun getQuestionsForLevel(level: Int, seedOffset: Int = 0): List<QuizQuestion> {
        val safeLevel = level.coerceIn(1, 30)
        if (safeLevel <= allLevels.size) {
            val idx = ((safeLevel - 1 + seedOffset) % allLevels.size).coerceIn(0, allLevels.lastIndex)
            return allLevels[idx]
        }
        val n = safeLevel + (seedOffset.absoluteValue % 4)
        val next = n + 24
        val perimeter = 4 * n + 8
        val totalObjects = 6 * n
        return listOf(
            QuizQuestion(
                "m${safeLevel}_sequence",
                "Complétez la suite : $n, ${n + 3}, ${n + 8}, ${n + 15}, ?",
                listOf("${n + 22}", "$next", "${n + 26}", "${n + 28}"),
                1,
                "Les écarts augmentent de deux unités à chaque étape.",
                "Les écarts sont +3, +5, +7 puis +9. Le terme suivant est donc $next."
            ),
            QuizQuestion(
                "m${safeLevel}_perimeter",
                "Un rectangle mesure $n cm de largeur et ${n + 4} cm de longueur. Quel est son périmètre ?",
                listOf("${perimeter - 4} cm", "$perimeter cm", "${perimeter + 2} cm", "${perimeter + 4} cm"),
                1,
                "Le périmètre est égal à deux fois la somme de la longueur et de la largeur.",
                "2 × ($n + ${n + 4}) = $perimeter cm."
            ),
            QuizQuestion(
                "m${safeLevel}_objects",
                "Une boîte contient $n billes rouges, ${2 * n} bleues et ${3 * n} vertes. Combien contient-elle de billes au total ?",
                listOf("${5 * n}", "$totalObjects", "${7 * n}", "${8 * n}"),
                1,
                "Additionnez les trois quantités exprimées en fonction de $n.",
                "$n + ${2 * n} + ${3 * n} = $totalObjects billes."
            )
        )
    }
}
