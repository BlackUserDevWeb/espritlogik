package com.example.puzzles

import kotlin.math.absoluteValue

object PopularRiddlesEngine {

    private val allLevels: List<List<QuizQuestion>> = listOf(
        // Level 1: Classiques intemporels
        listOf(
            QuizQuestion(
                "p1_1",
                "Quel être marche à quatre pattes le matin, à deux pattes à midi et à trois pattes le soir ?",
                listOf("Le singe", "L'être humain", "Le caméléon", "L'ours"),
                1,
                "C'est la célèbre énigme du Sphinx sur les âges de la vie.",
                "L'être humain rampe bébé (matin), marche debout adulte (midi) et s'appuie sur une canne âgé (soir)."
            ),
            QuizQuestion(
                "p1_2",
                "Qu'est-ce qui a des villes mais pas de maisons, des montagnes mais pas d'arbres, et de l'eau mais pas de poissons ?",
                listOf("Un mirage", "Une carte géographique", "Un rêve", "Un tableau"),
                1,
                "C'est un objet plat que l'on déplie en voyage.",
                "Une carte géographique représente villes, reliefs et océans sans être réelle."
            ),
            QuizQuestion(
                "p1_3",
                "Plus j'ai de gardiens, moins je suis en sécurité. Moins j'ai de gardiens, plus je suis gardé. Qui suis-je ?",
                listOf("Un trésor", "Un secret", "Une forteresse", "Un coffre"),
                1,
                "Quand plusieurs personnes le connaissent, il risque d'être révélé.",
                "Un secret : plus de gens le connaissent (« gardent »), plus il risque d'être divulgué."
            )
        ),
        // Level 2: Jeux de mots & sens caché
        listOf(
            QuizQuestion(
                "p2_1",
                "Je suis si fragile que rien qu'en prononçant mon nom, on me brise. Qui suis-je ?",
                listOf("Le verre", "Le silence", "La promesse", "La glace"),
                1,
                "Parler suffit à faire disparaître ce que je suis.",
                "Le silence est rompu dès qu'un mot est prononcé."
            ),
            QuizQuestion(
                "p2_2",
                "Qu'est-ce qui t'appartient, mais que les autres utilisent bien plus souvent que toi ?",
                listOf("Ton téléphone", "Ton prénom", "Ta maison", "Ton parapluie"),
                1,
                "Les gens l'utilisent chaque fois qu'ils s'adressent à toi.",
                "Ton prénom t'appartient, mais ce sont surtout les autres qui le prononcent pour t'appeler."
            ),
            QuizQuestion(
                "p2_3",
                "Plus on m'enlève de la matière, plus je deviens grand. Que suis-je ?",
                listOf("Un nuage", "Un trou", "Un arbre", "Un ballon"),
                1,
                "Pensez à ce qui se passe quand on creuse dans la terre.",
                "Un trou : plus on retire de terre, plus le trou grandit."
            )
        ),
        // Level 3: Logique de famille & temps
        listOf(
            QuizQuestion(
                "p3_1",
                "Un père et son fils ont un accident. Le père décède. À l'hôpital, le chirurgien regarde le garçon et dit : « Je ne peux pas l'opérer, c'est mon fils ! » Comment est-ce possible ?",
                listOf("C'est son père adoptif", "Le chirurgien est sa mère", "C'est une erreur d'identité", "C'est son grand-père"),
                1,
                "Remettez en question vos a priori sur le genre du chirurgien.",
                "Le chirurgien est tout simplement la mère de l'enfant."
            ),
            QuizQuestion(
                "p3_2",
                "Paul regarde une photo et dit : « Je n'ai ni frère ni sœur, mais le père de cet homme est le fils de mon père. » Qui est sur la photo ?",
                listOf("Paul lui-même", "Le père de Paul", "Le fils de Paul", "Le cousin de Paul"),
                2,
                "Puisque Paul n'a ni frère ni sœur, qui est « le fils de mon père » ?",
                "« Le fils de mon père » désigne Paul lui-même. Donc « le père de cet homme est Paul » → c'est le fils de Paul !"
            ),
            QuizQuestion(
                "p3_3",
                "Un médecin te donne 3 pilules à prendre toutes les 30 minutes. Combien de temps durera ton traitement de la première à la dernière pilule ?",
                listOf("1 h 30", "1 h 00", "45 minutes", "2 h 00"),
                1,
                "La première pilule se prend à t = 0 minute.",
                "Pilule 1 à 0 min, Pilule 2 à 30 min, Pilule 3 à 60 min → 1 heure au total."
            )
        ),
        // Level 4: Pesées & mesures
        listOf(
            QuizQuestion(
                "p4_1",
                "Vous avez 8 billes identiques, dont une seule est légèrement plus lourde. Avec une balance à deux plateaux, combien de pesées minimum garantissent de la trouver ?",
                listOf("1 pesée", "2 pesées", "3 pesées", "4 pesées"),
                1,
                "Divisez les billes en 3 groupes : 3, 3 et 2.",
                "1re pesée : 3 contre 3. Si égalité, pesez les 2 restantes (2e pesée). Sinon, prenez le groupe lourd de 3 et pesez 1 contre 1 (2e pesée)."
            ),
            QuizQuestion(
                "p4_2",
                "Comment mesurer exactement 4 litres d'eau avec seulement un seau de 5 litres et un seau de 3 litres (source illimitée) ?",
                listOf("Remplir le 5L à 4/5 à l'œil", "Remplir le 5L, verser dans le 3L, vider le 3L, y verser les 2L restants, remplir le 5L et compléter le 3L", "Remplir le 3L deux fois", "Impossible"),
                1,
                "Il faut transvaser un reste de 2 litres dans le petit seau.",
                "5L → verser 3L (reste 2L). Vider 3L, y mettre les 2L. Remplir 5L et verser 1L pour finir de remplir le 3L : il reste exactement 4L dans le grand seau !"
            ),
            QuizQuestion(
                "p4_3",
                "Dans un tiroir sombre, il y a 10 chaussettes noires et 10 chaussettes blanches mélangées. Combien devez-vous en tirer au minimum pour être SÛR d'avoir une paire assortie ?",
                listOf("2", "3", "11", "12"),
                1,
                "Pensez au principe des tiroirs (pigeonhole principle).",
                "Avec 3 chaussettes tirées parmi 2 couleurs, au moins deux sont forcément de la même couleur !"
            )
        ),
        // Level 5: Énigmes de traversée & interrupteurs
        listOf(
            QuizQuestion(
                "p5_1",
                "Trois interrupteurs en bas commandent trois ampoules à l'étage (invisibles d'en bas). Vous ne pouvez monter à l'étage qu'une seule fois. Comment identifier chaque interrupteur ?",
                listOf("Allumer les 3 et monter", "Allumer le 1 pendant 5 min puis l'éteindre, allumer le 2 et monter", "Allumer 1 et 2 ensemble", "Impossible en un seul trajet"),
                1,
                "Une ampoule produit aussi de la chaleur, pas seulement de la lumière.",
                "L'ampoule allumée correspond au 2 ; celle éteinte mais chaude correspond au 1 ; celle éteinte et froide au 3 !"
            ),
            QuizQuestion(
                "p5_2",
                "Un fermier doit traverser une rivière avec un loup, une chèvre et un chou, mais sa barque ne porte que lui + 1 seul passager. Que doit-il transporter EN PREMIER ?",
                listOf("Le loup", "La chèvre", "Le chou", "N'importe lequel"),
                1,
                "Ne laissez jamais deux éléments incompatibles seuls ensemble.",
                "Il doit d'abord transporter la chèvre, car le loup ne mange pas le chou."
            ),
            QuizQuestion(
                "p5_3",
                "Deux pères et deux fils vont à la pêche. Ils attrapent chacun un poisson, mais n'ont que 3 poissons au total. Pourquoi ?",
                listOf("Un poisson s'est échappé", "Ils sont trois : grand-père, père et fils", "L'un d'eux n'a pas pêché", "Deux poissons étaient trop petits"),
                1,
                "Une même personne peut être à la fois père et fils.",
                "Ils ne sont que 3 personnes : un grand-père (père), son fils (à la fois père et fils) et son petit-fils (fils)."
            )
        ),
        // Level 6: Chevaliers & Menteurs
        listOf(
            QuizQuestion(
                "p6_1",
                "Vous êtes devant deux portes : une mène à la sortie, l'autre au piège. Devant chaque porte un garde : l'un dit toujours la vérité, l'autre ment toujours. Quelle question unique poser à l'un d'eux ?",
                listOf("« Est-ce la bonne porte ? »", "« Quelle porte l'autre garde dirait-il être la bonne ? »", "« Dis-tu la vérité ? »", "« Quelle porte est le piège ? »"),
                1,
                "Enchaînez les deux gardes dans la même question pour obtenir toujours le mensonge.",
                "En demandant « Quelle porte l'autre garde indiquerait-il comme sortie ? », les deux gardes désigneront la mauvaise porte ! Il suffit de prendre l'autre."
            ),
            QuizQuestion(
                "p6_2",
                "Sur une île, A dit : « B ment. » B dit : « C ment. » C dit : « A et B mentent tous les deux. » Qui dit la vérité ?",
                listOf("A uniquement", "B uniquement", "C uniquement", "A et C"),
                1,
                "Testez l'hypothèse que C dise la vérité : cela entraîne une contradiction.",
                "Si C disait vrai, A et B mentiraient, donc A (« B ment ») dirait vrai : contradiction ! Donc C ment, ce qui rend B (« C ment ») véridique, et A (« B ment ») menteur."
            ),
            QuizQuestion(
                "p6_3",
                "Je suis toujours devant vous mais vous ne me verrez jamais. Qui suis-je ?",
                listOf("L'horizon", "Le futur", "Votre ombre", "Le vent"),
                1,
                "C'est une notion temporelle.",
                "Le futur : il est toujours devant nous mais dès qu'il arrive, il devient le présent."
            )
        ),
        // Level 7: Pensée latérale
        listOf(
            QuizQuestion(
                "p7_1",
                "Un homme habite au 15e étage. Chaque matin il prend l'ascenseur jusqu'au rez-de-chaussée. Le soir, il s'arrête au 10e et monte 5 étages à pied, sauf quand il pleut. Pourquoi ?",
                listOf("Il fait du sport", "Il est de petite taille et n'atteint que le bouton 10, sauf avec son parapluie", "L'ascenseur est en panne au-dessus du 10e", "Il rend visite à un ami au 10e"),
                1,
                "Quel objet emporte-t-on uniquement les jours de pluie ?",
                "Il est trop petit pour atteindre le bouton 15, sauf les jours de pluie où il utilise son parapluie pour appuyer dessus !"
            ),
            QuizQuestion(
                "p7_2",
                "Comment peut-on laisser tomber un œuf cru sur un sol en béton sans le casser ?",
                listOf("En le faisant cuire d'abord", "Le sol en béton est très solide, il ne se cassera pas", "En le lâchant de 1 cm", "Impossible"),
                1,
                "Relisez la phrase attentivement : qu'est-ce qui ne se casse pas ?",
                "Un sol en béton est bien trop solide pour être cassé par un œuf !"
            ),
            QuizQuestion(
                "p7_3",
                "Une femme a deux fils nés le même jour, la même année, des mêmes parents, mais ce ne sont pas des jumeaux. Pourquoi ?",
                listOf("Ils sont adoptés", "Ce sont deux membres de triplés", "Erreur d'état civil", "Demi-frères"),
                1,
                "Il peut y avoir un troisième enfant né ce même jour.",
                "Ils font partie de triplés (ou quadruplés) !"
            )
        ),
        // Level 8: Logique de course & calendriers
        listOf(
            QuizQuestion(
                "p8_1",
                "Vous participez à une course. Juste avant l'arrivée, vous doublez le deuxième coureur. Quelle place occupez-vous ?",
                listOf("Première place", "Deuxième place", "Troisième place", "Quatrième place"),
                1,
                "Vous prenez la place de celui que vous venez de dépasser.",
                "Si vous doublez le 2e, vous prenez sa place et devenez donc 2e (le 1er est toujours devant vous)."
            ),
            QuizQuestion(
                "p8_2",
                "Combien de mois dans une année civile comptent 28 jours ?",
                listOf("1 seul", "2", "6", "Tous les 12"),
                3,
                "Attention au piège entre « exactement 28 » et « au moins 28 ».",
                "Tous les 12 mois ont au moins 28 jours !"
            ),
            QuizQuestion(
                "p8_3",
                "Si le lendemain d'hier était jeudi, quel jour serons-nous après-demain ?",
                listOf("Vendredi", "Samedi", "Dimanche", "Jeudi"),
                1,
                "« Le lendemain d'hier » désigne tout simplement aujourd'hui.",
                "Le lendemain d'hier, c'est aujourd'hui (donc jeudi). Après-demain sera donc samedi."
            )
        ),
        // Level 9: Paradoxes & déduction fine
        listOf(
            QuizQuestion(
                "p9_1",
                "Quatre amis (A, B, C, D) ont un chapeau noir ou blanc en file indienne (D voit C, B, A ; C voit B, A ; B voit A ; A ne voit personne). Ils savent qu'il y a 2 noirs et 2 blancs. B et C sont face à un mur qui cache A. Qui peut annoncer sa couleur en premier avec certitude ?",
                listOf("D", "C (si B et A ont même couleur — mais sans voir A, D ne peut pas toujours, sauf si C et B ont même couleur !)", "A", "Personne"),
                1,
                "Si B et C portent la même couleur, D sait immédiatement que les deux autres sont de l'autre couleur. Sinon, C déduit du silence de D...",
                "Si D ne parle pas immédiatement, c'est que B et C ont des couleurs différentes. C, voyant B, sait donc avec certitude qu'il porte la couleur opposée à B !"
            ),
            QuizQuestion(
                "p9_2",
                "Un avion s'écrase pile sur la frontière entre la France et l'Espagne. Où enterre-t-on les survivants ?",
                listOf("En France", "En Espagne", "Moitié-moitié", "Nulle part"),
                3,
                "Relisez attentivement le mot « survivants ».",
                "On n'enterre pas les survivants !"
            ),
            QuizQuestion(
                "p9_3",
                "Quel mot de 5 lettres devient plus court quand on lui ajoute deux lettres ?",
                listOf("Petit", "Court", "Bref", "Mince"),
                1,
                "Pensez au mot lui-même plus « er » ou « e ».",
                "Le mot « court » : si on lui ajoute deux lettres, il devient « plus court » !"
            )
        ),
        // Level 10: Maître des énigmes
        listOf(
            QuizQuestion(
                "p10_1",
                "Vous allumez un feu dans un refuge glacé avec une seule allumette. Vous avez une bougie, une lampe à pétrole et du bois sec. Qu'allumez-vous en premier ?",
                listOf("La bougie", "La lampe à pétrole", "Le bois sec", "L'allumette"),
                3,
                "Sans cette première étape, rien ne peut brûler.",
                "Vous allumez d'abord l'allumette !"
            ),
            QuizQuestion(
                "p10_2",
                "Trois caisses mal étiquetées contiennent « Pommes », « Oranges », et « Pommes & Oranges ». TOUTES les étiquettes sont fausses. En tirant un seul fruit d'une seule caisse, laquelle choisir ?",
                listOf("Pommes", "Oranges", "Pommes & Oranges", "Impossible avec un seul fruit"),
                2,
                "La caisse étiquetée « Pommes & Oranges » ne contient forcément qu'un seul type de fruit.",
                "Tirez dans « Pommes & Oranges ». Si vous tirez une pomme, c'est la caisse « Pommes ». Par élimination (toutes les étiquettes étant fausses), celle marquée « Oranges » contient « Pommes & Oranges » et celle marquée « Pommes » contient « Oranges » !"
            ),
            QuizQuestion(
                "p10_3",
                "Ce qui est dans le passé, qui ne peut être touché, mais qui peut être brisé par un simple regard ou une erreur : qu'est-ce que c'est ?",
                listOf("Un miroir", "La confiance", "Un souvenir", "Le temps"),
                1,
                "C'est un lien précieux entre deux personnes.",
                "La confiance : longue à bâtir, invisible, et brisée en un instant."
            )
        )
    )

    fun getQuestionsForLevel(level: Int, seedOffset: Int = 0): List<QuizQuestion> {
        val safeLevel = level.coerceIn(1, 30)
        if (safeLevel <= allLevels.size) {
            val idx = ((safeLevel - 1 + seedOffset) % allLevels.size).coerceIn(0, allLevels.lastIndex)
            return allLevels[idx]
        }
        val people = safeLevel + 2 + (seedOffset.absoluteValue % 3)
        val handshakes = people * (people - 1) / 2
        val ropeCuts = people - 1
        val candlesLit = people - 2
        return listOf(
            QuizQuestion(
                "p${safeLevel}_handshakes",
                "Dans une salle, $people personnes se serrent chacune la main une seule fois. Combien de poignées de main sont échangées ?",
                listOf("$handshakes", "${people * (people - 1)}", "${handshakes + people}", "${people * people}"),
                0,
                "Chaque personne serre la main à toutes les autres, mais chaque poignée ne se compte qu'une fois.",
                "Le nombre de paires parmi $people personnes est n × (n − 1) ÷ 2, soit $handshakes."
            ),
            QuizQuestion(
                "p${safeLevel}_rope",
                "Une corde de $people mètres doit être découpée en morceaux d'un mètre. Combien de coupes faut-il au minimum ?",
                listOf("$people", "$ropeCuts", "${people + 1}", "${2 * people}"),
                1,
                "Pour obtenir plusieurs morceaux, on ne coupe pas après le dernier morceau.",
                "$people morceaux nécessitent $ropeCuts coupes."
            ),
            QuizQuestion(
                "p${safeLevel}_candles",
                "Vous avez $people bougies allumées. Vous en soufflez deux. Combien restent allumées ?",
                listOf("$people", "$candlesLit", "2", "${people - 1}"),
                1,
                "Les deux bougies soufflées ne sont plus allumées.",
                "$people − 2 = $candlesLit bougies restent allumées."
            )
        )
    }
}
