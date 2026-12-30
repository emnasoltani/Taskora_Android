MYTASK — VERSION AMÉLIORÉE (Kotlin + XML)
========================================

FONCTIONNALITÉS
---------------
- Tableau de bord avec compteurs : total, terminées et en cours
- Barre de progression des tâches terminées
- Ajout, modification et suppression avec confirmation
- Case à cocher pour terminer une tâche
- Recherche instantanée par titre, description ou catégorie
- Filtres : Toutes / En cours / Terminées
- Date limite choisie avec un calendrier Android
- Catégories : Études, Travail, Personnel, Santé, Autre
- Priorités : Basse, Moyenne, Haute
- Stockage local persistant avec SharedPreferences + JSON
- Compatibilité avec les anciennes tâches de la version 1.0

OUVRIR LE PROJET
----------------
1. Décompresser Taskora_Android.zip.
2. Dans Android Studio : File > Open.
3. Choisir le dossier Taskora_Android contenant settings.gradle.kts.
4. Attendre Gradle Sync.
5. Sélectionner un émulateur ou connecter un téléphone Android.
6. Cliquer sur Run.

CRÉER UN APK
------------
Build > Build Bundle(s) / APK(s) > Build APK(s).
Le fichier se trouve dans :
app/build/outputs/apk/debug/app-debug.apk

IMPORTANT
---------
Le projet source a été mis à jour et vérifié au niveau de la structure et des fichiers.
Il n'a pas été compilé dans cet environnement (Android SDK/Gradle Android non disponibles).
Après ouverture dans Android Studio, lancer Gradle Sync puis Run pour vérifier le build
sur votre configuration Android Studio.
