---
name: tdd-and-testing
description: Ecrire des tests utiles avec JUnit 5, Mockito et Spring en suivant le cycle rouge-vert-refactorisation. A utiliser pour une nouvelle fonction, une correction, des tests manquants ou des tests d'integration PostgreSQL.
---

# TDD et tests

## Quand utiliser ce skill

Quand il faut changer un comportement, ajouter un test de regression ou choisir comment tester une regle metier, un service, une API ou la persistance. Une demande de tests seuls ne permet pas de modifier du code sans rapport.

## Ce qu'il faut avant de commencer

Lis les [instructions communes](../../copilot-instructions.md) pour les conventions, outils et blocages connus. Ce skill ne demande pas d'en charger un autre.

Lis le besoin, le code actuel, ses appelants, le test voisin, les donnees de test partagees et `pom.xml`. JUnit Jupiter, Mockito, AssertJ et Spring Test sont deja fournis.

Il faut Java 17 et Maven pour executer. Les vrais tests de base demandent PostgreSQL isole et un schema pret. Testcontainers et H2 sont absents : ne les ajoute pas par defaut. Testcontainers demande un accord sur la dependance et Docker disponible.

## Etapes

1. **Transformer le besoin en exemples.** Choisis un cas normal, les limites, les entrees invalides, les ressources absentes et les actions qui ne doivent pas avoir lieu. Clarifie les contradictions avec les anciens tests avant de fixer le resultat attendu.
2. **Choisir le bon niveau.** Java simple pour le domaine ; vrais objets metier et ports simules pour l'application ; vrais mappers et validations pour les conversions ; MockMvc autonome pour HTTP. Utilise un contexte Spring pour l'assemblage et une vraie base pour SQL et transactions.
3. **Preparer peu de donnees, mais des donnees valides.** Reutilise `InfraFixtures` ou `Fixtures` avec les API actuelles. Fournis une URI audio valide. Fixe les UUID pour tester un tri, cree un nouveau `Player` par test et verifie aussi que le melange accepte une liste immuable sans la modifier.
4. **Rouge : ecrire un test qui echoue.** Nomme le comportement, prepare l'etat, appelle la methode publique et verifie le resultat et les effets utiles. Lance le test cible. L'echec doit venir du comportement manquant, pas de la compilation ou de l'environnement. Maven compile tous les tests avant de les selectionner : un blocage n'est pas une phase rouge reussie.
5. **Vert : faire passer le test.** Si la modification du code est autorisee, ecris la solution la plus simple qui couvre vraiment le besoin. Ne diminue pas les assertions et ne contourne pas les validations pour obtenir du vert.
6. **Refactorisation : rendre le code plus clair.** Retire la duplication et simplifie les noms ou la preparation sans changer le comportement. Garde le test vert. Reutilise les outils existants plutot que de creer une abstraction sans besoin.
7. **Completer les cas utiles.** Ajoute les limites et erreurs du tableau ci-dessous. Verifie qu'une entree refusee ne sauvegarde rien et ne modifie pas l'etat. Ne verifie pas tous les appels internes si cela n'apporte aucune garantie metier.
8. **Lancer et expliquer.** Regroupe les tests lies dans une commande. Elargis seulement si necessaire. Pour la base, force l'ecriture puis vide le contexte de persistance avant de recharger les donnees. Explique ce que les tests prouvent et ce qui reste non execute.

## Cas importants pour ce projet

| Partie | Ce qu'il faut couvrir |
| --- | --- |
| Playlist | Nom nul/vide, nettoyage du nom, description nulle, doublons, retrait absent, ordre complet, copies des listes et etat intact apres refus |
| Application | Playlist/musique absente, resolution dans le bon ordre, erreur de repository propagee, sauvegarde attendue et aucune sauvegarde apres refus ou melange |
| Recommandation | Exclusion des morceaux presents, casse/espaces du genre, tri par frequence puis titre/UUID, limite positive, bornes HTTP 1 et 50, defaut 10, selection vide |
| Melange | Aucun morceau perdu ou duplique, RANDOM/SMART, artistes normalises et effectifs inegaux, artiste repetitif, entree et ordre de la playlist conserves |
| Lecteur | Arret initial, lecture/pause/reprise/suivant, remplacement de file, arret final, file vide refusee sans perdre l'etat et copie de la file |
| HTTP et export | Codes, corps et en-tetes, UUID/JSON invalide, validation avant delegation, `ProblemDetail`, ordre et type d'export, pieces jointes, nettoyage CR/LF et encodage des URI |
| Persistance | Conversion aller-retour, ordre/retrait apres rechargement, collections chargees au bon moment et rollback reel du cas d'utilisation complet |

## Bonnes pratiques et pieges a eviter

Les tests d'integration existants utilisent `@SpringBootTest` et `@ActiveProfiles("test")`, avec les variables `PLAYLIST_TEST_DATABASE_*`. Une base dediee est obligatoire. Pour un test de persistance plus cible, `@DataJpaTest` avec `@AutoConfigureTestDatabase(replace = NONE)` reste une option, pas la convention actuelle. Annule/nettoie seulement les donnees du test et ferme les ressources.

Pour tester la transaction d'un cas d'utilisation complet, appelle le vrai bean d'infrastructure via le proxy Spring avec une vraie base. Construire l'objet a la main ou lire ses annotations ne prouve pas le rollback.

Garde des tests rapides et independants. Pas de pauses, de telechargements audio, d'ordre aleatoire impose, de simulation de l'objet teste, de simulations permissives partout ou de tests desactives. Un melange peut parfois garder le meme ordre : teste les garanties, pas la chance. Ne confonds pas un test avec des mocks et un vrai test de base.

## Resultat attendu

Des tests qui expliquent le comportement et, si autorise, le code qui les fait passer. Resume le cycle rouge-vert-refactorisation, les commandes et resultats, les regles couvertes et les limites. Ne presente pas une erreur de compilation comme un test execute.

## Points a verifier

- [ ] Les attentes correspondent au besoin et aux API actuelles.
- [ ] La phase rouge echoue pour la bonne raison, ou le blocage est explique.
- [ ] La phase verte passe sans affaiblir les assertions.
- [ ] Les donnees, le niveau du test et les effets verifies sont adaptes.
- [ ] Les tests du melange et du lecteur sont stables et independants.
- [ ] Les tests de persistance rechargent de vraies donnees si necessaire.
- [ ] La refactorisation reste ciblee et les limites sont indiquees.
