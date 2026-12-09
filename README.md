# LeafGeologie

Application Android native LeafVibe consacrée à la géologie.

## Socle technique
- Kotlin 2.0.21
- Jetpack Compose et Material 3
- Android Gradle Plugin 8.7.3
- Java 17, Gradle 8.9
- Compile SDK 35, minSdk 26

## Première version 0.1.0
- Catalogue local de minéraux (données de démonstration pédagogiques)
- Recherche par nom, formule, famille et description
- Filtres par famille minérale et dureté de Mohs
- Fiches détaillées : couleur, dureté, éclat, densité, trace et clivage
- Favoris persistés localement
- Carnet géologique avec sauvegarde automatique locale
- Export des favoris et du carnet au format JSON via le partage Android

L'application fonctionne hors connexion. Les données minéralogiques constituent un catalogue de départ et doivent être enrichies et relues avant un usage scientifique spécialisé.

## Compilation
Le workflow GitHub Actions `.github/workflows/android.yml` compile l'APK debug avec Java 17, Android SDK 35 et Gradle 8.9. L'artefact est publié sous le nom `LeafGeologie-debug`.
