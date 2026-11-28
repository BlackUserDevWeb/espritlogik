package com.example.puzzles

object DilemmaEngine {

    private val allLevels: List<List<QuizQuestion>> = listOf(
        // Level 1: Monty Hall & Dilemme du Prisonnier
        listOf(
            QuizQuestion(
                "d1_1",
                "Jeu des 3 portes (Monty Hall) : Vous choisissez la porte A. L'animateur (qui sait où est le trésor) ouvre la porte C qui est vide, puis vous propose de changer pour la porte B. Que devez-vous faire ?",
                listOf(
                    "Garder A (50/50 de chance)",
                    "Changer pour B (double vos chances à 2/3)",
                    "Peu importe, c'est équiprobable",
                    "Tirer à pile ou face"
                ),
                1,
                "Au départ, la porte A n'avait que 1/3 de chance, et les deux autres portaient ensemble 2/3.",
                "En ouvrant une porte vide parmi {B, C}, l'animateur concentre les 2/3 de probabilité sur la porte B. Changer double vos chances de gagner !"
            ),
            QuizQuestion(
                "d1_2",
                "Dilemme du prisonnier (partie UNIQUE sans suite) : Si vous coopérez tous les deux = 1 an chacun. Si vous trahissez et l'autre coopère = vous êtes libre (0 an), lui prend 5 ans. Si tous deux trahissent = 3 ans chacun. Quelle est la stratégie strictement dominante en théorie des jeux ?",
                listOf(
                    "Coopérer par espoir moral",
                    "Trahir (défection)",
                    "Attendre sa réaction",
                    "Alterner aléatoirement"
                ),
                1,
                "Comparez vos gains dans chaque cas possible de l'adversaire.",
                "Que l'autre coopère (0 an < 1 an) ou trahisse (3 ans < 5 ans), trahir vous donne toujours une peine plus faible. C'est l'équilibre de Nash en partie unique."
            )
        ),
        // Level 2: Partage des pirates & Énigme du pont
        listOf(
            QuizQuestion(
                "d2_1",
                "5 pirates rationnels (du plus ancien P5 au plus jeune P1) se partagent 100 pièces d'or. P5 propose un partage ; s'il obtient au moins 50 % des voix (lui inclus), il est adopté, sinon il est jeté par-dessus bord. Que doit proposer P5 pour garder le maximum ?",
                listOf(
                    "100 pour lui, 0 aux autres",
                    "98 pour P5, 0 pour P4, 1 pour P3, 0 pour P2, 1 pour P1",
                    "60 pour P5 et 10 chacun",
                    "51 pour P5 et 49 pour P4"
                ),
                1,
                "Raisonnez par induction à rebours en partant du cas à 2 pirates (P2, P1).",
                "Avec P2 et P1 seuls, P2 propose (100, 0) et gagne. Donc P3 a besoin de P1 : (99, 0, 1). P4 a besoin de P2 : (99, 0, 1, 0). P5 achète donc P3 et P1 pour 1 pièce chacun : (98, 0, 1, 0, 1) !"
            ),
            QuizQuestion(
                "d2_2",
                "Pont nocturne : 4 personnes traversent un pont en 1, 2, 5 et 10 minutes. Max 2 à la fois avec 1 seule torche (vitesse du plus lent). Quel est le temps minimal total ?",
                listOf("19 minutes", "17 minutes", "18 minutes", "21 minutes"),
                1,
                "Les deux plus lents (5 et 10) doivent traverser ENSEMBLE pour ne pas payer 10 + 5 séparément.",
                "(1+2) traversent [2 min], 1 revient [1 min], (5+10) traversent [10 min], 2 revient [2 min], (1+2) traversent [2 min]. Total = 17 minutes !"
            )
        ),
        // Level 3: Probabilité bayésienne & Paradoxe des anniversaires
        listOf(
            QuizQuestion(
                "d3_1",
                "Un test médical détecte une maladie rare (1 personne sur 1 000) avec 99 % de fiabilité (1 % de faux positifs). Vous êtes testé positif. Quelle est la probabilité réelle d'être malade ?",
                listOf("99 %", "50 %", "Environ 9 %", "Environ 90 %"),
                2,
                "Sur 1 000 personnes, 1 est vraiment malade et ~10 personnes saines auront un faux positif.",
                "Théorème de Bayes : sur 1 000 personnes, ~1 vrai positif contre ~10 faux positifs → 1 / 11 ≈ 9 % !"
            ),
            QuizQuestion(
                "d3_2",
                "Dans une pièce, combien de personnes faut-il réunir au minimum pour qu'il y ait plus de 50 % de chances que deux personnes soient nées le même jour de l'année ?",
                listOf("183 personnes", "92 personnes", "23 personnes", "50 personnes"),
                2,
                "Ce qui compte n'est pas votre date précise, mais toutes les paires possibles entre personnes.",
                "Avec 23 personnes, il existe 23×22/2 = 253 paires différentes, dépassant déjà 50,7 % de probabilité !"
            )
        ),
        // Level 4: Théorie des jeux répétés & Concours de beauté de Keynes
        listOf(
            QuizQuestion(
                "d4_1",
                "Concours de Keynes : 100 joueurs choisissent un nombre entre 0 et 100. Gagne celui qui s'approche le plus des 2/3 de la moyenne de tous les choix. En supposant des joueurs parfaitement rationnels, vers quel nombre converge l'équilibre ?",
                listOf("67", "50", "33", "0"),
                3,
                "Personne ne devrait jouer au-dessus de 66,7... donc personne au-dessus de 44,4...",
                "Par élimination itérative des stratégies dominées (2/3 × 100 → 66,7 → 44,4 → ...), l'équilibre théorique unique est 0 !"
            ),
            QuizQuestion(
                "d4_2",
                "Dilemme du prisonnier RÉPÉTÉ (horizon inconnu) : Quelle stratégie simple a remporté les célèbres tournois d'Axelrod ?",
                listOf("Trahir systématiquement", "Coopérer toujours même si trahi", "Donnant-donnant (Tit-for-Tat : coopérer d'abord, puis imiter)", "Jouer au hasard"),
                2,
                "Il faut être bienveillant au départ, réactif en cas de trahison, et indulgent ensuite.",
                "Tit-for-Tat (« Donnant-donnant ») favorise la coopération mutuelle tout en dissuadant l'exploitation."
            )
        ),
        // Level 5: Triage, coût d'opportunité & biais des coûts irrécupérables
        listOf(
            QuizQuestion(
                "d5_1",
                "Vous avez acheté un billet de concert non remboursable à 80 €. Le soir même, une tempête rend le trajet pénible et vous préféreriez rester chez vous. Décision rationnelle ?",
                listOf(
                    "Y aller absolument pour rentabiliser les 80 €",
                    "Rester chez soi si le plaisir attendu ne compense pas l'effort du trajet",
                    "Acheter un second billet",
                    "Tirer au sort"
                ),
                1,
                "Les 80 € sont déjà dépensés quoi qu'il arrive (coût irrécupérable).",
                "Un décideur rationnel ignore les coûts irrécupérables passés et ne compare que les bénéfices et coûts futurs."
            ),
            QuizQuestion(
                "d5_2",
                "Un projet informatique a déjà coûté 1 M€. Un concurrent sort aujourd'hui un produit supérieur gratuit. Continuer coûterait encore 500 k€ pour zéro revenu espéré. Que faire ?",
                listOf(
                    "Investir les 500 k€ pour ne pas perdre le million initial",
                    "Arrêter immédiatement le projet",
                    "Emprunter 1 M€ de plus",
                    "Attendre 2 ans sans rien changer"
                ),
                1,
                "Ne jetez pas de l'argent bon après du mauvais argent.",
                "Arrêter immédiatement évite de perdre 500 k€ supplémentaires (biais des coûts irrécupérables)."
            )
        ),
        // Level 6: Enchères & Dilemme du voyageur
        listOf(
            QuizQuestion(
                "d6_1",
                "Enchère de Vickrey (second prix sous pli fermé) : Un tableau vaut exactement 300 € pour vous. Combien avez-vous intérêt à miser ?",
                listOf("150 € pour faire une bonne affaire", "300 € exactement (votre vraie valeur)", "450 € pour être sûr de gagner", "0 €"),
                1,
                "Vous payez le prix du deuxième meilleur enchérisseur, pas le vôtre.",
                "Dans une enchère au second prix, miser exactement sa vraie valorisation (300 €) est une stratégie dominante."
            ),
            QuizQuestion(
                "d6_2",
                "Paradoxe de Braess : On ajoute une nouvelle route rapide gratuite dans un réseau congestionné où chacun choisit son chemin égoïstement. Que peut-il arriver au temps de trajet global ?",
                listOf(
                    "Il diminue toujours",
                    "Il peut augmenter pour tout le monde",
                    "Il reste strictement identique",
                    "Les voitures s'arrêtent"
                ),
                1,
                "Chaque conducteur optimise son propre trajet, créant un nouvel goulot d'étranglement.",
                "Le paradoxe de Braess montre qu'ajouter une voie peut dégrader l'équilibre de Nash et ralentir tous les usagers !"
            )
        ),
        // Level 7: Dilemme de Newcomb & Risque asymétrique
        listOf(
            QuizQuestion(
                "d7_1",
                "Vous devez choisir entre : Option A = gagner 100 € à coup sûr ; Option B = 50 % de gagner 300 € et 50 % de gagner 0 €. Si vous êtes neutre au risque et pouvez répéter ce choix 100 fois, que choisir ?",
                listOf("Option A (gain garanti)", "Option B (espérance 150 €)", "Aucune différence", "Refuser de jouer"),
                1,
                "Calculez l'espérance mathématique de chaque option.",
                "E(A) = 100 €, E(B) = 0,5 × 300 = 150 €. Sur un grand nombre de tirages, B rapporte 50 % de plus."
            ),
            QuizQuestion(
                "d7_2",
                "Deux enveloppes fermées contiennent l'une X €, l'autre 2X €. Vous ouvrez A et voyez 100 €. Un ami dit : « Si tu changes pour B, tu as 50 % d'avoir 200 € (+100) et 50 % d'avoir 50 € (−50), donc espérance +25 € ! » Où est l'erreur de ce paradoxe ?",
                listOf(
                    "Il n'y a pas d'erreur, changez toujours",
                    "X n'est pas indépendant du montant observé : l'autre enveloppe ne peut pas être 200 et 50 avec la même distribution a priori uniforme sur tout ℝ⁺",
                    "100 € est trop petit",
                    "Les probabilités valent 1/3"
                ),
                1,
                "Si la somme maximale est bornée ou distribuée normalement, observer 100 € modifie la probabilité conditionnelle.",
                "L'erreur consiste à traiter X (si B=50) et 2X (si B=200) comme issus du même X fixe avec probabilité 50/50 sans distribution a priori bornée."
            )
        ),
        // Level 8: Décision sous incertitude & Information
        listOf(
            QuizQuestion(
                "d8_1",
                "Paradoxe de Simpson : Le traitement A réussit mieux chez les cas légers ET mieux chez les cas graves que le traitement B. Pourtant, globalement sur tous les patients réunis, B a un meilleur taux de réussite ! Comment est-ce possible ?",
                listOf(
                    "Erreur de calcul",
                    "A a été administré majoritairement à des cas graves, et B à des cas légers",
                    "B a plus de patients",
                    "C'est mathématiquement impossible"
                ),
                1,
                "C'est un effet de variable confondante liée à la taille des sous-groupes.",
                "Si A traite surtout des cas graves (taux de guérison plus bas) et B surtout des cas légers, la moyenne agrégée favorise B malgré la supériorité de A dans chaque strate !"
            ),
            QuizQuestion(
                "d8_2",
                "Dilemme des deux généraux : A et B doivent attaquer EN MÊME TEMPS pour gagner. S'ils n'attaquent pas ensemble, c'est la défaite. Ils communiquent uniquement par messagers susceptibles d'être capturés. Peuvent-ils atteindre 100 % de certitude commune ?",
                listOf(
                    "Oui avec 2 confirmations",
                    "Oui avec 100 messagers",
                    "Non, jamais de certitude à 100 % en nombre fini de messages",
                    "Oui si B attaque en premier"
                ),
                2,
                "Chaque accusé de réception nécessite lui-même un accusé de réception.",
                "C'est un théorème fondamental des systèmes distribués : aucun protocole fini sur canal non fiable ne garantit la connaissance commune à 100 %."
            )
        ),
        // Level 9: Stratégie multi-agents & Vote
        listOf(
            QuizQuestion(
                "d9_1",
                "Paradoxe de Condorcet : 3 électeurs classent 3 projets : V1 (A>B>C), V2 (B>C>A), V3 (C>A>B). Quel projet gagne les duels à la majorité ?",
                listOf("A bat B et C", "B bat A et C", "Aucun : on obtient un cycle A>B>C>A", "C gagne"),
                2,
                "Comparez A vs B, puis B vs C, puis C vs A.",
                "A bat B (2/3), B bat C (2/3), mais C bat A (2/3) ! Les préférences collectives peuvent être cycliques même si chaque individu est cohérent."
            ),
            QuizQuestion(
                "d9_2",
                "Deux glaciers choisissent leur emplacement sur une plage linéaire [0 ; 100] où les baigneurs sont répartis uniformément et vont au glacier le plus proche. À l'équilibre de Nash (Loi de Hotelling), où se placent-ils ?",
                listOf("À 25 et 75", "Tous les deux au centre (50)", "À 0 et 100", "À 33 et 67"),
                1,
                "Si l'un est à 25, l'autre gagne plus de clients en se rapprochant vers 26... jusqu'au milieu.",
                "À l'équilibre de Hotelling, les deux concurrents se regroupent au centre (50) bien que (25, 75) minimiserait la marche des clients."
            )
        ),
        // Level 10: Allocation optimale & Dilemme final
        listOf(
            QuizQuestion(
                "d10_1",
                "Problème de la secrétaire (arrêt optimal) : Vous recevez 100 candidats un par un sans pouvoir revenir en arrière. Pour maximiser la probabilité de recruter LE meilleur, quelle stratégie adopter ?",
                listOf(
                    "Prendre le premier supérieur à la moyenne",
                    "Observer les ~37 premiers (100/e) sans recruter, puis choisir le premier meilleur que tous ceux observés",
                    "Observer 50 candidats puis choisir",
                    "Attendre le 99e candidat"
                ),
                1,
                "La constante mathématique e (≈ 2,718) intervient : 1/e ≈ 36,8 %.",
                "La règle optimale des 37 % (1/e) garantit environ 36,8 % de chances de recruter exactement le meilleur sur 100 !"
            ),
            QuizQuestion(
                "d10_2",
                "Tragédie des biens communs : 10 éleveurs partagent un pré limité. Ajouter 1 vache rapporte +10 à l'éleveur mais dégrade l'herbe de −2 pour chacun des 10 éleveurs (−20 au total). Que fait l'intérêt individuel non régulé ?",
                listOf(
                    "Personne n'ajoute de vache",
                    "Chacun ajoute des vaches jusqu'à épuiser le pré (+10 > −2)",
                    "Ils s'arrêtent à l'optimum social",
                    "Ils vendent toutes leurs vaches"
                ),
                1,
                "Comparez le gain privé (+10) au coût supporté par l'éleveur seul (−2).",
                "L'éleveur gagne +10 − 2 = +8 net, même si la collectivité perd −10. Sans règles ou quotas partagés, la ressource commune est surexploitée."
            )
        )
    )

    fun getQuestionsForLevel(level: Int, seedOffset: Int = 0): List<QuizQuestion> {
        val idx = ((level - 1 + seedOffset) % allLevels.size).coerceIn(0, allLevels.lastIndex)
        return allLevels[idx]
    }
}
