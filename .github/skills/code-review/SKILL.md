---
name: code-review
description: Relire les changements du backend Java 17 pour trouver les bugs, les problemes DDD, de securite, de performance et de tests. A utiliser pour une pull request, un diff ou une revue de fichiers clairement definie, avec des constats classes par gravite.
---

# Revue de code

## Quand utiliser ce skill

Pour relire une pull request, une branche, des changements locaux ou des fichiers precis. Si le perimetre manque, demande-le au lieu d'analyser tout le depot au hasard. La revue ne modifie pas les fichiers, sauf demande distincte de correction.

## Ce qu'il faut avant de commencer

Lis les [instructions communes](../../copilot-instructions.md) pour l'architecture et les problemes connus. Ce skill peut etre utilise seul.

Reunis les versions a comparer ou les fichiers a relire, l'objectif du changement, les classes/tests touches et leurs appelants. Regarde aussi les contrats API/base et les changements de configuration ou de dependances.

L'acces au diff et la recherche dans le code suffisent pour commencer. Java/Maven et une base PostgreSQL isolee ne sont utiles que pour les verifications qui demandent une execution.

## Etapes

1. **Comprendre les changements.** Lis le diff et le code autour. Identifie le comportement voulu et les tests lies. Separe les bugs nouveaux ou aggraves des classes absentes et anciens tests deja connus. Si la revue couvre aussi l'existant, indique-le clairement.
2. **Suivre le comportement.** Verifie le chemin de l'entree a la reponse : conversion, service applicatif, domaine, repository et export si concerne. Cherche les valeurs nulles, identifiants incorrects, doublons, pertes d'ordre, etats modifies apres refus et erreurs masquees.
3. **Relire l'architecture.** Compare les dependances aux regles communes. Cherche Spring/JPA dans le domaine/application, des regles metier dans les controleurs, des listes internes exposees ou des abstractions inutiles. Explique le risque concret ; le melange de noms francais/anglais existants n'est pas un bug.
4. **Examiner l'infrastructure.** Verifie les appels via les proxies, les transactions de lecture/ecriture, les collections Hibernate, le chargement differe, l'ordre sauvegarde, les acces concurrents et les beans. Ne suppose pas qu'une configuration absente fonctionne.
5. **Examiner securite et performances.** Suis les entrees non fiables vers les requetes, erreurs, exports, logs et nouveaux appels sortants. Appuie les droits d'acces sur des exigences connues. Pour les performances, donne un cas concret de lectures repetees, N+1, memoire excessive ou algorithme couteux. Une URI audio stockee ne suffit pas a prouver une SSRF.
6. **Evaluer les tests.** Verifie les limites, erreurs, absence de sauvegarde inutile, stabilite du melange/lecteur et conversions aller-retour. Une garantie de transaction demande une vraie base. Des tests qui ne compilent pas ne prouvent pas le comportement.
7. **Garder les constats solides.** Pour chaque probleme, montre un scenario realiste, la preuve et l'impact. Retire les doublons, preferences de style et risques supposes sans preuve. Si des commandes sont lancees, note aussi leurs limites.
8. **Rendre une revue utile.** Classe par gravite puis confiance. Indique les fichiers/lignes, le scenario, l'impact, une correction ciblee et un exemple de test de regression. S'il n'y a aucun probleme confirme, dis-le sans oublier les limites de la revue.

## Gravite et presentation des constats

| Gravite | Signification |
| --- | --- |
| CRITIQUE | Exposition ou corruption prouvee avec un impact grave et etendu ; a traiter immediatement |
| ELEVEE | Fonction essentielle cassee, risque de securite serieux ou forte menace pour l'integrite des donnees |
| MOYENNE | Comportement incorrect, non-respect des couches ou ralentissement dans un cas realiste |
| FAIBLE | Probleme local de lisibilite ou de maintenance avec une consequence concrete, pas une preference de style |

La confiance va de **1 a 10** et mesure la solidite des preuves, pas la gravite. Mets les hypotheses non confirmees dans les limites, pas dans le tableau des problemes. Un probleme d'architecture n'est pas automatiquement une faille exploitable.

Si des problemes sont trouves, utilise ce format :

| # | Gravite | Fichier | Lignes | Probleme | Confiance |
| --- | --- | --- | --- | --- | --- |
| 1 | ELEVEE | chemin relatif au depot | lignes actuelles | description courte | 9/10 |

Pour chaque ligne, explique le declencheur, l'impact, la preuve, la correction conseillee et un test utile. Precise si le probleme est nouveau, aggrave ou deja present. Une revue ciblee ne garantit pas l'absence de tout risque de securite.

## Bonnes pratiques et pieges a eviter

Reste dans le perimetre et ne modifie pas le code pendant la revue. Pas de reecriture automatique, de mise a jour de dependances, de renommage de packages ou de pourcentage de couverture invente. N'empile pas les remarques pour une seule cause. Ne presente pas l'absence d'authentification comme une nouvelle faille sans exigence d'acces et analyse de l'exposition.

## Resultat attendu

Une revue du perimetre demande, avec des problemes classes et des conseils concrets, ou une indication claire qu'aucun probleme n'a ete confirme. Ajoute les hypotheses, blocages existants et parties non examinees. Ne cree ni correction ni commit sans demande.

## Points a verifier

- [ ] Le perimetre et les versions comparees sont clairs.
- [ ] Chaque constat a un scenario realiste, une preuve et un impact.
- [ ] Les fichiers et lignes correspondent au code relu.
- [ ] Gravite et confiance sont justifiees, sans doublons de cause.
- [ ] Les conclusions restent dans les limites des preuves disponibles.
- [ ] Les problemes existants sont separes des regressions.
- [ ] Les conseils sont cibles et aucun fichier n'a ete modifie.
