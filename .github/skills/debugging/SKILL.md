---
name: debugging
description: Reproduire un probleme du backend de playlists, trouver sa cause et le corriger avec un test de regression. A utiliser pour une exception, un demarrage impossible, un comportement incorrect ou un test qui echoue.
---

# Debogage

## Quand utiliser ce skill

Quand un probleme demande une vraie recherche de cause : erreur au demarrage, exception, mauvaise reponse HTTP, playlist incorrecte, melange instable ou etat du lecteur inattendu. L'objectif est de comprendre avant de changer le code, pas de tout refactoriser.

## Ce qu'il faut avant de commencer

Lis les [instructions communes](../../copilot-instructions.md) pour les regles du projet, les commandes et les problemes deja connus. Ce skill peut etre utilise sans en charger un autre.

Reunis le resultat attendu, le resultat obtenu, la requete ou action qui declenche le probleme, les identifiants utiles, la trace complete de l'exception et les classes/tests concernes. Note aussi l'environnement.

La recherche dans le code, les logs et un terminal suffisent souvent. Utilise un debogueur s'il est disponible, sans imposer un IDE. Pour executer, il faut Java 17 et Maven ; pour un probleme de base, PostgreSQL isole avec son schema.

Si une information ou un outil manque, indique exactement lequel et demande seulement ce qui est necessaire. Ne dis pas que le bug est reproduit si ce n'est pas le cas.

## Etapes

1. **Decrire le probleme.** Explique ce qui devait se passer et ce qui arrive. Situe l'erreur : compilation, demarrage Spring, HTTP, metier, base ou acces concurrents. Ne recopie pas de secrets.
2. **Verifier le point de depart.** Lis les methodes actuelles avant de te fier aux anciens tests ou a `target`. Separe un blocage deja present, comme une classe absente, du bug signale.
3. **Reproduire simplement.** Choisis un seul test, une petite requete ou un appel direct au domaine avec des donnees controlees. Garde la commande et le resultat. Pour le melange ou le lecteur, note l'etat initial et verifie une regle stable, pas un ordre aleatoire precis.
4. **Suivre le chemin du code.** Pars du controleur si necessaire, puis suis le service applicatif, le domaine et l'adaptateur. Lis toute la chaine des causes de l'exception. Relie les logs aux identifiants ; avec un debogueur, observe les arguments et l'etat avant/apres.
5. **Tester une hypothese a la fois.** Explique la cause supposee et ce qui permet de la confirmer ou de l'ecarter. Exemples utiles : strategie de melange qui modifie son entree, ordre perdu dans un mapper, URI audio nulle, musique absente, etat modifie apres un refus, collection chargee hors transaction ou lecture lancee avant le commit.
6. **Ajouter un test de regression.** Place-le dans la couche la plus proche de la cause. Il doit echouer a cause du bug avant la correction, pas a cause d'une ancienne API ou d'une base indisponible. Si la compilation bloque, indique que le test n'a pas pu etre execute.
7. **Corriger au bon endroit.** Fais une correction limitee mais complete, en gardant les regles metier, l'API et les erreurs prevues. Ne melange pas la correction avec du nettoyage ou des renommages inutiles.
8. **Confirmer le resultat.** Relance le test de regression et les tests lies ensemble, puis rejoue le cas initial si possible. Relis les changements et explique la cause, la correction et les blocages restants.

## Bonnes pratiques et pieges a eviter

Appuie le diagnostic sur des faits. Pour un probleme de transaction, observe le proxy Spring et les donnees reellement sauvegardees : un repository simule ou une annotation ne prouve pas le rollback.

N'ajoute pas de pauses ou de tentatives repetees pour masquer un probleme de concurrence. Ne relance pas un test aleatoire jusqu'a ce qu'il passe. Ne change ni le schema PostgreSQL ni une regle metier pour contourner une erreur. Ne masque pas les exceptions et retire les logs temporaires.

## Resultat attendu

Un diagnostic court avec le cas de reproduction, la cause et les fichiers concernes, une correction si elle est autorisee, et un test de regression. Separe les resultats observes des blocages deja presents. Si la cause reste incertaine, indique l'observation suivante utile au lieu de presenter une supposition comme un fait.

## Points a verifier

- [ ] Le bug est reproduit, ou le blocage est explique precisement.
- [ ] La cause est appuyee par le code ou les observations.
- [ ] Le test de regression echoue bien pour le bug avant correction.
- [ ] La correction est dans la bonne couche et ne change pas le reste.
- [ ] Le cas initial et les tests lies sont resolus, ou notes comme non executes.
- [ ] Les outils/logs temporaires sont retires et le travail existant est conserve.
