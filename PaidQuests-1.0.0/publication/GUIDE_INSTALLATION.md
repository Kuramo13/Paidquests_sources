# Installation de PaidQuests 1.0.0

## Configuration de référence

Minecraft Java 1.21.1 ; NeoForge 21.1.268 ; Java 21. Le mod doit être présent sur le serveur et chaque client. Les versions ci-dessous correspondent au pack de référence ; ne pas supposer que d'autres versions ont été testées.

| Mod requis | Version de référence | Rôle |
|---|---|---|
| [Easy NPC](https://www.curseforge.com/minecraft/mc-mods/easy-npc/files/all?version=1.21.1) | 7.22.2, bundle NeoForge 1.21.1 | PNJ et dialogues |
| [Modern Companions](https://www.curseforge.com/minecraft/mc-mods/modern-companions/files/8731953) | 4.60 | Crédits physiques |
| [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks/files/10109389) | 3.26.25.2272 | Quête 9 |
| [Macaw's Furniture](https://www.curseforge.com/minecraft/mc-mods/macaws-furniture/files/7255584) | 3.4.1 | Quête 28 |
| [Iron Furnaces](https://www.curseforge.com/minecraft/mc-mods/iron-furnaces/files/all?version=1.21.1) | 4.3.2 | Quêtes 29 et 99 |
| [Epic Knights: Shields, Armor and Weapons](https://www.curseforge.com/minecraft/mc-mods/epic-knights-armor-and-weapons/files/9238324) | 10.17 | Quête 37 |
| [Alex's Mobs (Unofficial Port)](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-1-21-1-port/files/7528193) | 1.22.17 | Quête 79 |

Installer également les dépendances propres à chacun de ces mods (par exemple Sophisticated Core, Citadel, etc. selon le fichier sélectionné). L'édition exacte d'Alex's Mobs nécessaire est le port 1.21.1, pas le projet original 1.20.1. La liste CurseForge doit pointer vers ces projets.

**Recommandé pour le multijoueur :** [More Dragon Eggs 5.0](https://www.curseforge.com/minecraft/mc-mods/more-dragon-eggs/files/5746086). La quête 80 consomme un œuf du dragon par joueur ; sans renouvellement, le monde vanilla n'offre pas naturellement assez d'œufs pour que tous terminent. Si un autre mod permet déjà ce renouvellement, conserver celui-ci.

Modern Companions doit avoir son système monétaire activé et des valeurs de dénomination permettant les paiements exacts. PaidQuests ne crée pas une nouvelle devise.

## Nouvelle installation

1. Installer tous les mods requis, arrêter le serveur, placer le JAR PaidQuests dans mods sur le serveur et les clients. Démarrer.
2. En OP, dans l'Overworld, créer deux PNJ Easy NPC distincts, nommés Aldric et Intendant par exemple. Une fois la monnaie et les objets requis disponibles, se tenir à moins de 5 blocs d'Aldric, exécuter :

       /paidquests setup @e[name=Aldric,sort=nearest,limit=1,distance=..5]

3. Se placer à moins de 5 blocs de l'Intendant et exécuter :

       /paidquests daily setup @e[name=Intendant,sort=nearest,limit=1,distance=..5]

   Ces commandes remplacent les dialogues/actions du PNJ ciblé. Ne jamais les utiliser sur le marchand PaidClaims ou un PNJ ayant d'autres dialogues à préserver. Adapter les noms aux PNJ réels. Si le setup signale un objet manquant, corriger la dépendance indiquée, puis réessayer.
4. En Survie, parler à Aldric pour débuter l'histoire. Parler à l'Intendant pour choisir et accepter une quotidienne. Après acceptation, le HUD apparaît à gauche ; retour à l'Intendant pour remettre les objets et recevoir la récompense. Dans Options > Contrôles > PaidQuests, réassigner la touche J si elle est en conflit (par exemple Punchy Moves).
5. Les dimensions s'ouvrent aux seuils 40/60, même pour les OP en Survie ; seuls les OP en Créatif ont un contournement. Les joueurs conservent des progressions personnelles. L'histoire est en français.

## Mise à jour depuis 0.7.0/0.7.1

Faire une sauvegarde à serveur arrêté. Remplacer le JAR des deux côtés. Les PNJ existants, titres, missions quotidiennes, crédits et progression sont conservés ; pas de setup supplémentaire. Vérifier le calendrier et les titres après redémarrage. Ne pas supprimer les données joueurs ni `paidquests-daily-test.properties` dans le monde, ni revenir à 0.7.0 ou antérieur après la correction de date.

## Commandes joueur

- `/paidquests status` : progression de l'histoire et accès Nether/End.
- `/paidquests daily status` : date, quêtes du jour, états et prix après interaction avec le PNJ.
- `/paidquests title` : liste des titres.
- `/paidquests title equip` : titre débloqué le plus récent.
- `/paidquests title equip aventurier` (ou chercheur / marcheur / conquerant / heritier).
- `/paidquests title hide` : masquer le titre.

## Administration / test

Par défaut, config/paidquests-test.properties contient enabled=false. Laisser cette valeur en production. Les deux commandes setup restent accessibles aux OP sans mode test.

Sur une copie du serveur, activer enabled=true puis redémarrer pour utiliser :
- `/paidquests admin story reset <joueur>` : remise à zéro de l'histoire.
- `/paidquests admin story set <joueur> <0..100>` : fixer le nombre de quêtes terminées ; ne verse aucune récompense.
- `/paidquests daily admin nextday` : simuler le lendemain pour tous ; expire les missions courantes.
- `/paidquests daily admin realtime` : remettre l'affichage à la date réelle Europe/Paris sans annuler missions, validations ni paiements ; le jour logique est conservé.

Après les tests, restaurer la sauvegarde si les progressions ou paiements de test ne doivent pas être gardés. Si seule la date a été avancée et que les missions doivent être conservées : realtime, vérifier daily status, désactiver le mode test et redémarrer. Ne jamais remettre manuellement le décalage interne à zéro.
