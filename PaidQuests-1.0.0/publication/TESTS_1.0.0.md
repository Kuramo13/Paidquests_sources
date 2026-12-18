# Dernière checklist avant release

## Build (local Windows)
- [ ] Java 21 et `gradlew.bat clean build` réussi.
- [ ] coreChecks et dailyChecks terminent avec OK.
- [ ] Le JAR de la version 1.0.0 existe et contient les métadonnées (licence GPL-3.0-only, 100 quêtes principales, 225 quotidiennes, sept mods requis), le logo et les classes PaidQuests.
- [ ] Aucun JAR de référence à l'intérieur du mod.
- [ ] Le fichier des sources publiques contient le code exact, les ressources, la licence et les instructions de compilation.

## Nouveau serveur vierge / deux joueurs
- [ ] Démarrage avec les versions de référence et les dépendances transitives ; pas d'erreur de chargement/mixin, deux clients se connectent.
- [ ] Test d'un démarrage sans l'un des mods d'objets : NeoForge refuse le chargement avec la dépendance manquante (sur une copie, pas sur le vrai serveur).
- [ ] Setup Aldric et Intendant réussi. Aucun autre PNJ modifié.
- [ ] Quête 1 : objets insuffisants => aucun retrait ; livraison correcte => paiement exact ; deuxième livraison de la même quête refusée.
- [ ] Sacs à dos (Q9) non empilables et four arc-en-ciel vide (Q99) acceptés selon règles déjà validées.
- [ ] Les deux joueurs avancent indépendamment ; menus et titres corrects en multijoueur.
- [ ] Nether verrouillé avant 40, End avant 60. Test des seuils sur copie en mode test ; test OP Survie et OP Créatif.
- [ ] Trois quotidiennes (facile/normale/difficile), ordre des boutons, raccourci HUD, progression, pool des dimensions, paiement et refus de rejeu.
- [ ] Une quotidienne terminée, une active : logout/relogin et redémarrage conservent les états. Test du joueur hors ligne.
- [ ] Vérifier le passage nextday puis realtime : la date revient au jour réel, les missions restent exactement celles en cours, les crédits déjà gagnés restent acquis, aucune validation n'est rejouable. Désactiver le mode test et redémarrer ; vérifier PNJ et date.
- [ ] Vérifier le renouvellement à minuit Paris et l'expiration des quêtes inachevées.

## Mise à jour du serveur existant
- [ ] Sauvegarde monde/config à l'arrêt ; installer le nouveau JAR serveur et clients.
- [ ] Les 2 PNJ restent configurés, pas de setup. Les titres, progression, quêtes en cours et crédits ne bougent pas.
- [ ] Le mode test est désactivé dans la configuration de production ; aucun fichier de calendrier n'est supprimé.

## Publication
- [ ] Dépôt public / sources exactes v1.0.0 accessibles.
- [ ] Logo 512x512 et texte de FICHE_CURSEFORGE prêts.
- [ ] Fichier mod = JAR compilé, Release 1.21.1 NeoForge, 7 dépendances requises.
- [ ] Après approbation : installation depuis le catalogue, génération d'un nouveau code de partage et import vierge testé.

Les validations d'intégration ci-dessus restent à exécuter sur un vrai serveur ; elles ne sont pas présentées comme réussies.
