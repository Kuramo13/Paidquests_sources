# PaidQuests 1.0.0

Mod de quêtes individuelles pour Minecraft Java 1.21.1 / NeoForge 21.1.268. Dialogues en français. Serveur et clients doivent avoir le mod. Licence GNU GPL v3 uniquement : voir LICENSE.

## Fonctionnalités

- 100 quêtes principales auprès d'Aldric, 5 actes de 20 quêtes, 5 titres et bonus de fin d'acte.
- Titres au-dessus du pseudo et dans la liste TAB ; sélection ou masquage par commande.
- Nether débloqué après 40 quêtes, End après 60. Seuls les OP en Créatif contournent ces restrictions.
- 3 quotidiennes individuelles par jour, tirées à chaque difficulté parmi 225 offres (90 Overworld, 90 Nether, 45 End). Les pools s'ouvrent aux seuils 40 et 60 et conservent aussi les offres précédentes.
- Livraisons d'objets, monnaie physique Modern Companions, récompenses selon l'acte, HUD compact à gauche et touche configurable J.
- Renouvellement à minuit Europe/Paris. Commandes de test OP désactivées par défaut. Correction de la date simulée sans annuler les validations ni les paiements.
- Aucune banque intégrée ; le mod ne crédite pas de carte.

## Installation et mise à jour

Voir [GUIDE_INSTALLATION.md](publication/GUIDE_INSTALLATION.md) pour les 7 dépendances requises, leurs versions de référence, la configuration des deux PNJ et les commandes. En multijoueur, More Dragon Eggs est recommandé pour renouveler la ressource consommée à la quête 80.

Depuis 0.7.0/0.7.1, aucune réinitialisation de progression, de PNJ, de titres ou de quotidiennes. Le protocole réseau reste 6. Mettre à jour le JAR côté serveur ET côté client. Ne pas supprimer paidquests-daily-test.properties du monde et ne pas revenir à 0.7.0 ou antérieur après correction de la date.

## Compiler les sources

Installer Java JDK 21 (vérifier avec `java -version`). Cette version se compile contre les deux bibliothèques de référence suivantes, téléchargées séparément :

- Easy NPC 7.22.2 : `easy_npc-neoforge-1.21.1-7.22.2.jar` (module principal ; s'il est fourni dans le bundle de cette version, extraire le vrai JAR du module avec un gestionnaire d'archives, pas l'intégralité du bundle). Projet officiel : https://www.curseforge.com/minecraft/mc-mods/easy-npc/files/all?version=1.21.1
- Modern Companions 4.60 : `ModernCompanions-4.60.jar` : https://www.curseforge.com/minecraft/mc-mods/modern-companions/files/8731953

Placer ces deux références dans le dossier `libs/` à la racine du projet. Dans l'archive privée de compilation, elles sont déjà présentes. Dans les sources publiques, elles ne sont pas incluses. Les autres mods requis sont référencés par leurs identifiants d'objets et ne sont pas nécessaires pour compiler.

Sur Windows :
```powershell
.\gradlew.bat clean build
```

Sous Linux/macOS :
```sh
bash gradlew clean build
```

Gradle peut avoir besoin d'Internet pour la distribution, le plugin ModDev et les dépendances NeoForge. Vérifier `coreChecks`, `dailyChecks`, puis `BUILD SUCCESSFUL`. JAR : `build/libs/paidquests-1.0.0.jar`. Le code est sous `src/`. Le JAR contient uniquement le mod, ses ressources, la licence et les crédits ; les références compileOnly ne doivent pas être redistribuées à l'intérieur du JAR.

## Publication

Voir [FICHE_CURSEFORGE.md](publication/FICHE_CURSEFORGE.md) : textes prêts à copier, dépendances, licence, changelog, instructions de publication. Publier le JAR seulement après compilation et vérification sur un serveur vierge ainsi qu'en mise à jour. Mettre les sources correspondantes à disposition en même temps que le JAR.

## Validation

Les tests Java indépendants du jeu sont exécutés localement. La compilation NeoForge complète et le test de la version 1.0.0 doivent être réalisés sur la machine de l'administrateur : le réseau de compilation était indisponible dans cet environnement. Voir [TESTS_1.0.0.md](publication/TESTS_1.0.0.md). Les règles de gameplay de 0.7.1 sont inchangées.

Copyright © 2026 Kuramo. Voir LICENSE et NOTICE.md.
