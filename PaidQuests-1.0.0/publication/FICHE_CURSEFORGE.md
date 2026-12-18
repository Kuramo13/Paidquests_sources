# PaidQuests — fiche de publication (copier/coller)

Créer un projet via https://authors.curseforge.com/ après validation du build et des tests.

## Champs du projet

- Project name : PaidQuests (vérifier que le nom est disponible).
- Game : Minecraft.
- Class : Mods.
- Main category : Adventure and RPG.
- Autre catégorie : Server Utility, si proposée.
- Environment : Client & Server.
- License : GNU General Public License version 3 (GPLv3 / GPL-3.0-only).
- Logo : PaidQuests-Logo-512.png (ou paidquests-logo.png du dossier src/main/resources ; 512 × 512 pixels, original).
- Source : URL du dépôt public que tu auras créé avec les sources propres de la version 1.0.0. Ne pas inventer d'URL.
- Summary : A French-language adventure quest system with 100 story quests, 225 daily offers, player titles and dimension unlocks.

## Description (à copier dans Description)

# PaidQuests — An adventure worth rewarding

PaidQuests is a quest progression mod for Minecraft 1.21.1 multiplayer servers, built around Easy NPC and the physical currency system of Modern Companions.

**Features**
- 100 story quests across 5 acts. Meet Aldric, deliver resources, earn credits and unlock titles.
- Five collectible player titles, visible above your character and in the TAB player list. Equip any unlocked title or hide it.
- Progression-based dimension access: Nether after 40 story quests and End after 60.
- Three daily quests per player (easy, normal, hard), drawn individually from 225 possible resource deliveries in the Overworld, Nether and End. New regions and higher rewards unlock as players progress.
- Compact, collapsible daily quest tracker with a configurable key (J by default).
- Daily reset at midnight in the Europe/Paris time zone.
- Physical currency rewards through Modern Companions, individual progression and server-side validation.
- Optional administrator test commands for story progression and daily calendar testing, disabled by default.

**Installation**
Requires Minecraft Java 1.21.1, NeoForge 21.1.268 and Java 21. Install on both server and clients. The quest dialogues and in-game messages are currently in French.

Required mods: Easy NPC 7.22.2, Modern Companions 4.60, Sophisticated Backpacks, Macaw's Furniture, Iron Furnaces, Epic Knights and Alex's Mobs (Unofficial Port for 1.21.1). Install their own dependencies as well. For multiplayer, renewable dragon eggs (e.g. More Dragon Eggs) are strongly recommended because story quest 80 consumes an egg.

To set up the NPCs, create two separate Easy NPC characters in the Overworld:
1. Stand within 5 blocks of Aldric as an operator and run: `/paidquests setup @e[name=Aldric,sort=nearest,limit=1,distance=..5]`
2. Stand within 5 blocks of your daily quest NPC named Intendant and run: `/paidquests daily setup @e[name=Intendant,sort=nearest,limit=1,distance=..5]`

Use dedicated NPCs; setup replaces their existing dialogues and actions. Rename the selectors if your NPCs use different names. The Modern Companions currency system must be enabled.

Use `/paidquests status`, `/paidquests daily status` and `/paidquests title` to view your progression, daily quests and titles.

**En français**
PaidQuests propose une aventure de 100 quêtes scénarisées et 225 objectifs quotidiens possibles. Progresse auprès d'Aldric, débloque le Nether et l'End, gagne des crédits physiques, équipe des titres et retrouve chaque jour de nouvelles missions auprès de l'Intendant. Le mod ne crée pas de banque ni de monnaie supplémentaire. Les quêtes sont individuelles et adaptées à ton avancement dans l'histoire. Compatible avec la configuration de référence indiquée ci-dessus.

Licensed under GNU GPLv3. PaidQuests integrates Easy NPC and Modern Companions; they are separate projects and not bundled in the mod.

## Upload du fichier principal

- File : build/libs/paidquests-1.0.0.jar (après BUILD SUCCESSFUL et test).
- Display name : PaidQuests 1.0.0 - NeoForge 1.21.1.
- Release type : Release (une fois validé en jeu).
- Game version : 1.21.1 uniquement.
- Modloader : NeoForge uniquement.
- Related projects : sélectionner les sept projets ci-dessous comme Required Dependency. More Dragon Eggs en Optional Dependency/recommandé, pas obligatoire.
  - [Easy NPC](https://www.curseforge.com/minecraft/mc-mods/easy-npc) — ID 559312
  - [Modern Companions](https://www.curseforge.com/minecraft/mc-mods/modern-companions) — ID 1391597
  - [Sophisticated Backpacks](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks) — ID 422301
  - [Macaw's Furniture](https://www.curseforge.com/minecraft/mc-mods/macaws-furniture) — ID 359540
  - [Iron Furnaces](https://www.curseforge.com/minecraft/mc-mods/iron-furnaces) — ID 237664
  - [Epic Knights: Shields, Armor and Weapons](https://www.curseforge.com/minecraft/mc-mods/epic-knights-armor-and-weapons) — ID 509041
  - [Alex's Mobs (Unofficial Port)](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-1-21-1-port) — ID 1415721
  - Optional : [More Dragon Eggs](https://www.curseforge.com/minecraft/mc-mods/more-dragon-eggs) — ID 358700

## Changelog (copier dans Changelog)

# PaidQuests 1.0.0 — First public release

- Complete 100-quest story across 5 acts.
- Five equipable player titles, displayed above players and in TAB.
- Nether / End progression gates.
- 225 daily quest offers spanning all three vanilla dimensions, three difficulty levels and progression-scaled physical rewards.
- Collapsible HUD, configurable key, individual progress and midnight Paris reset.
- Administrator test controls, including real-date correction without resetting completed daily quests or issuing duplicate rewards.
- GPLv3 licensing, original project logo, dependency declarations and installation instructions.
- Gameplay, saved data and network protocol preserved from the previous 0.7.1 development version.

## Sources et procédure de mise en ligne

1. Ne publier ni le ZIP privé contenant les JAR de référence, ni le contenu de libs, ni le serveur ou ses données.
2. Créer un dépôt public (par exemple GitHub), importer le dossier extrait de l'archive **PaidQuests-1.0.0-Sources.zip** à la racine du dépôt, garder LICENSE, NOTICE.md, src, Gradle et README. Créer un tag/release v1.0.0, conserver cette version exacte. Mettre le lien du dépôt et idéalement du tag de la version dans la description CurseForge. Le code et les instructions de compilation doivent être accessibles en même temps que le binaire. Les sources sont sous GPL-3.0-only, décision validée par l'auteur.
3. Déposer uniquement le JAR compilé comme fichier principal de mod. Déclarer les dépendances et attendre la modération. Vérifier le lien des sources avant publication. Ne pas prétendre avoir testé des versions de Minecraft/NeoForge non vérifiées.
4. Une fois approuvé, retirer le JAR local du profil CurseForge et réinstaller PaidQuests depuis le catalogue à la même version. Générer un nouveau code de profil et tester l'import sur une instance vierge, y compris les bonnes versions de dépendances.
5. Pour les mises à jour suivantes, publier un nouveau numéro de version, ses sources correspondantes et le changelog.

Documentation CurseForge :
- https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project
- https://support.curseforge.com/support/solutions/articles/9000199552-overview-of-the-project-submission-page
