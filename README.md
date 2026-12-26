# EspritLogik Pro

EspritLogik est une application Android native de casse-têtes et d'entraînement cognitif ludique. Les jeux et la progression fonctionnent localement, sans connexion Internet.

## Catalogue

L'application propose 10 jeux, avec 30 niveaux par jeu :

1. Sudoku
2. Morpion
3. Démineur
4. Mots croisés
5. Énigmes et devinettes
6. 2048
7. Jeu de mémoire
8. Mots cachés
9. Casse-tête des allumettes
10. Tour de Hanoï

Les niveaux utilisent une progression hybride : contenus préparés pour les énigmes et les grilles lexicales, génération déterministe pour les jeux qui s'y prêtent.

## Technologies

- Kotlin
- Jetpack Compose et Material 3
- Navigation Compose
- ViewModel et StateFlow
- Room pour les données locales
- Kotlin Coroutines

## Ouvrir et compiler

Prérequis : Android Studio, JDK 21 et Android SDK 36.

```bash
gradle :app:testDebugUnitTest --no-daemon
gradle :app:assembleDebug --no-daemon
```

L'APK Debug est généré dans :

`app/build/outputs/apk/debug/app-debug.apk`

## Signature Release

La configuration Gradle utilise une clé de signature stable. Les variables d'environnement suivantes sont attendues pour une Release signée :

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_PASSWORD`

Le keystore doit correspondre à celui utilisé pour les versions précédemment distribuées si une mise à jour par-dessus une installation existante est souhaitée. Ne jamais committer le keystore ni ses mots de passe.

## Progression

La progression, les scores, l'historique et les défis quotidiens sont enregistrés localement. L'indice cognitif affiché est un indicateur ludique calculé à partir des résultats de jeu ; il ne constitue pas une mesure clinique ou scientifique du QI.

## Identité Android

L'identifiant d'application est conservé :

`com.aistudio.espritlogik.m7k3qp`
