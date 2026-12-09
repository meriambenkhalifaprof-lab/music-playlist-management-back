# Instructions communes pour Copilot

## Avant de toucher au code

Ce projet est un backend de gestion de playlists, en Java 17 et Spring Boot. Il contient un seul module et separe les regles metier du code technique avec une approche DDD.

Commence par lire les classes concernees, le code qui les appelle, leurs tests et `pom.xml`. Fais seulement les changements utiles a la demande. Ne modifie pas le travail existant sans raison, ne renomme pas les packages et ne corrige pas les bugs sans rapport avec la tache.

Ne change pas les versions et n'ajoute pas de dependances sans accord. Si la demande concerne seulement la documentation, ne touche ni au code applicatif ni a la configuration de compilation.

Ce fichier contient les regles communes. Les quatre skills en fin de document expliquent comment les appliquer selon la tache.

## Reperes dans le projet

Les packages Java commencent par `com.backend.playlistApp`. Dans ce tableau, les chemins des couches partent de `src\main\java\com\backend\playlistApp`. Les chemins commencant par `src` partent de la racine du depot.

| Emplacement | Ce qu'on y trouve |
| --- | --- |
| `domain\music` | L'entite `Music`, l'identifiant `MusicId` et le port `MusicRepository` |
| `domain\playlist` | L'agregat `PlayList`, l'identifiant `PlayListId` et le port `PlayListRepository` |
| `domain\playlist\player` | Le lecteur en memoire `Player`, son etat `PlayerState` et les statuts `PlayerStatus` |
| `domain\playlist\shuffle`, `domain\playlist\recommandation` | Les algorithmes metier de melange et de recommandation |
| `application\music`, `application\playList` | Les services et cas d'utilisation, leurs interfaces et le resultat d'export |
| `application\playList\workflow` | La creation d'une playlist avec ajout des recommandations avant lecture |
| `application\exception` | L'exception `RessourceNotFoundException`, dont il faut garder le nom |
| `infra\persistence` | Les entites JPA, repositories Spring Data, mappers et adaptateurs |
| `infra\web` | Les controleurs REST, DTO, mappers et `GlobalExceptionHandler` |
| `infra\web\playlist\mapper` | Les conversions DTO et les formats JSON/M3U/PLS avec `PlayListExportMapper` |
| `src\test\java\com\backend\playlistApp` | Les tests par couche, `support\Fixtures` et `infra\support\InfraFixtures` |
| `src\main\resources\application.yml` | La connexion PostgreSQL, Hibernate avec `ddl-auto: validate` et le profil par defaut `dev` |
| `src\main\resources\application-dev.yml` | L'initialisation du schema avant JPA, seulement en developpement |
| `src\main\resources\db\schema.sql` | Le schema PostgreSQL initial, sans migration automatique des tables existantes |
| `src\test\resources\application-test.yml` | La configuration explicite d'une base PostgreSQL isolee |

Le projet utilise **Java 17**, le parent Spring Boot **3.5.7** et le plugin Maven Spring Boot **3.5.0**. Garde ces deux versions Spring distinctes. Le wrapper utilise **Maven 3.9.11**, avec un wrapper en version **3.3.4**.

Les dependances presentes sont Spring Boot Web, Validation, Data JPA, le pilote PostgreSQL, Lombok optionnel avec traitement des annotations, et `spring-boot-starter-test`. Les tests utilisent JUnit Jupiter, Mockito, AssertJ et Spring Test. Le code applicatif utilise surtout des constructeurs et accesseurs explicites, pas les annotations Lombok.

Testcontainers, H2, Spring Security, les outils de migration, de couverture et de formatage, ainsi que les workflows GitHub Actions, ne sont pas presents dans le depot examine. Ne fais pas comme s'ils existaient et ne les ajoute pas par habitude.

## Ou mettre le code : DDD et separation des couches

Les dependances vont dans ce sens : `infra -> application -> domain`. La couche `infra` peut aussi utiliser directement les types et ports du domaine.

`domain` ne doit connaitre ni `application` ni `infra`. `application` ne doit pas connaitre `infra`. Ces deux couches n'utilisent actuellement ni Spring, ni Jakarta, ni les bibliotheques web ou de persistance : garde cette independance.

| Element | Regle a suivre |
| --- | --- |
| Entite | Garder une identite stable et les comportements metier. `Music` valide ses champs a la construction. Ne pas remplacer une entite du domaine par une entite JPA, ni changer sa facon de comparer l'identite. |
| Objet valeur | Utiliser des types immuables comme les records `MusicId` et `PlayListId`. Valider a la construction. Copier les collections : un record ne rend pas automatiquement sa liste immuable. |
| Agregat | Passer par les methodes de `PlayList` pour changer les morceaux, leur ordre ou les metadonnees. Il contient des references `MusicId`, pas un graphe JPA. Verifier les regles avant de modifier l'etat et exposer des copies des collections. |
| Service de domaine | Garder les algorithmes metier en Java simple, comme `PlaylistRecommendation` et `ShufflePlaylist`. Pas de HTTP, JPA, annotations de transaction ou configuration Spring ici. |
| Repository | Declarer les ports dans le domaine et leurs implementations dans `infra\persistence`. Garder `JpaRepository` dans `infra`. Attention : `MusicRepository.findById` renvoie un booleen, alors que `PlayListRepository.findById` renvoie un `Optional<PlayList>`. |
| Service applicatif | Charger les donnees via les ports, appeler le domaine puis sauvegarder si besoin. Resoudre les references du catalogue et les ressources absentes ici. Les regles metier restent dans le domaine ; les DTO HTTP et les formats d'export restent dans `infra`. |
| Assemblage Spring | Injecter les dependances par constructeur dans des champs `final`. Configurer les beans dans `infra`, sans annoter les services metier ou applicatifs. Eviter les doubles declarations de beans. |

`InfraBeanConfig` assemble les services et cree un seul `Player` par application. `PlayListTransactionalFacade` porte les transactions des operations classiques. `CreateRecommendPlayFacade` utilise une transaction propre pour la creation composee, puis lance la lecture seulement apres le commit.

Applique les principes sans compliquer le projet : **SOLID** pour des classes a responsabilite claire, des interfaces ciblees et des implementations remplacables ; **DRY** pour reutiliser les mappers et fonctions existants ; **KISS** pour rester simple ; **YAGNI** pour ne creer que ce qui est necessaire. Pas de classes de base generiques, d'evenements de domaine, de CQRS ou de modules supplementaires sans besoin concret.

## Regles metier a conserver

- Une playlist doit avoir un nom non vide, nettoye avec `strip()`. Sa description peut etre `null`. Pas de doublons dans les morceaux. Un nouvel ordre doit contenir chaque identifiant existant exactement une fois. Une operation refusee ne doit pas modifier la playlist.
- `Music` exige un identifiant, un titre, un artiste, un genre et une URI audio non nulle. Les textes sont nettoyes avec `trim()`. Ne rends pas l'URL audio optionnelle pour faire passer un ancien test.
- La recommandation exclut les morceaux deja presents. Elle normalise les genres avec `strip()` et `Locale.ROOT`, puis trie par frequence decroissante du genre, titre et UUID. La limite du domaine doit etre positive. Cote HTTP, elle va de **1 a 50**, avec **10** par defaut. L'application renvoie actuellement une liste vide pour une playlist vide.
- Le melange ne sauvegarde pas un nouvel ordre dans la playlist et ne doit pas modifier la liste fournie. `ShufflePlaylist` contient directement les deux modes et renvoie des listes immuables. RANDOM melange les morceaux ; SMART evite les artistes consecutifs quand c'est possible. Il n'y a pas de classes de strategies de melange.
- `Player` synchronise ses commandes, copie la file et conserve le morceau courant pendant pause/reprise. Il s'arrete apres le dernier morceau ou avec `stop()`. Une file vide est refusee avant de remplacer l'etat. Le bean est global et unique dans une instance de l'application, pas par utilisateur ni partage entre serveurs.
- L'API des playlists commence par `/api/playlists`. Garde les deux routes de modification des metadonnees, l'en-tete `Location` a la creation, la suppression sans contenu, `no-store` pour le melange, les pieces jointes d'export et l'ordre des morceaux.
- Les exports JSON, M3U et PLS sont construits dans `infra`, via `PlayListExportMapper` et un `switch` dans `PlayListController`. Pas de registre ni de classe par format. Garde le nettoyage CR/LF des libelles, l'encodage ASCII des URI, les types de contenu et les noms de fichiers fixes.
- `PlayListController` regroupe les routes de playlists et l'operation creer-recommander-lire. Ne cree pas un controleur supplementaire pour ce cas d'utilisation. Garde les facades transactionnelles : la creation composee doit commit avant la lecture.
- L'operation composee valide les morceaux initiaux, ajoute les recommandations compatibles et sauvegarde une fois. Elle exige une selection non vide. Un echec de preparation, de sauvegarde ou de commit ne doit pas remplacer la lecture en cours.

## Java 17, Spring Boot et base de donnees

Utilise les records, expressions `switch` et `var` seulement quand ils rendent le code plus clair. Pas de fonctions experimentales, de motifs de records, de threads virtuels ou d'API apres Java 17. Reutilise les identifiants UUID, URI, fabriques et mappers existants. Les listes produites par `List.of`, `List.copyOf` et `Stream.toList()` ne sont pas modifiables.

Suis le style voisin : indentation de quatre espaces, constructeurs explicites et methodes courtes. Garde les noms existants, meme s'ils melangent francais et anglais : `playlistApp`, `application.playList`, `PlayList`, `recommandation`, `executer`. Pour les nouveaux noms, utilise lowerCamelCase pour les variables et methodes, UpperCamelCase pour les types.

Pour **Clean Code**, choisis des noms qui expliquent l'action et une responsabilite claire par methode. Commente seulement ce qui n'est pas evident, par exemple le demarrage apres commit ou une collection suivie par Hibernate. Ne profite pas d'une petite tache pour reformater tout le projet.

Un controleur recoit et valide la requete, convertit les identifiants, delegue puis construit la reponse. Utilise Jakarta Validation sur les DTO web, sans supprimer les validations du domaine pour les autres appelants. Conserve `ProblemDetail` et les codes actuels : **404** pour une ressource absente, **400** pour un argument ou DTO invalide, **409** pour un etat incompatible.

JPA, SQL, le chargement differe des collections et les transactions restent dans `infra`. Garde les tables `playlist`, `music`, `playlist_morceau` et la colonne d'ordre `position`. Modifie les collections gerees par Hibernate sur place avec `replaceMusicIds`, sans remplacer leur instance.

Une transaction sur un adaptateur ne suffit pas a proteger toute une operation charger-modifier-sauvegarder. Si la tache demande cette protection, place le cas d'utilisation complet dans une facade ou un proxy transactionnel d'infrastructure. Mets les lectures en lecture seule et les modifications en transaction d'ecriture. Verifie les appels via le proxy Spring, le rollback, le chargement des collections et les modifications concurrentes. Voir une annotation ne prouve pas qu'une transaction s'execute. N'ajoute pas de verrous, de versionnement ou de changement d'isolation sans besoin prouve.

## Erreurs, logs, securite et performances

Reutilise `RessourceNotFoundException` et les exceptions du domaine quand elles conviennent. N'ajoute pas de `catch` general pour masquer un probleme. Ne transforme pas un echec en resultat vide ou en fausse reussite. Une liste vide reste correcte lorsque le cas d'utilisation la prevoit. N'expose pas de SQL, de trace de pile ou de details internes dans les reponses HTTP.

Il n'y a pas de convention de logs propre a l'application. Si un log est utile, utilise SLF4J fourni par Boot, un message parametre et le bon niveau. Ajoute le contexte utile, comme l'operation et l'identifiant. Journalise une erreur inattendue une seule fois au bon endroit et garde sa cause. Pas de `System.out`, de logs d'erreur pour chaque validation attendue ou de donnees sensibles dans les logs.

La configuration de connexion contient des identifiants : ne les recopie jamais dans les fichiers, exemples ou logs. Utilise des variables d'environnement ou une configuration externe en deploiement, et une base isolee pour les tests. Ne touche pas a une base partagee et ne passe pas `ddl-auto` a `create` ou `update` pour contourner un probleme.

Sans profil actif explicite, le profil `dev` applique `db/schema.sql` avant la validation Hibernate. Il cree les tables manquantes, pas une migration des tables existantes. En production, active explicitement un profil non `dev`, par exemple avec `SPRING_PROFILES_ACTIVE=prod`, et prepare le schema avant le demarrage. Ne dirige jamais le profil `dev` vers une base partagee ou de production.

Aucune authentification ou autorisation n'est etablie. Ne presente pas les routes comme protegees et n'invente pas de regles de propriete. Pour une fonction sensible, clarifie les droits, valide les entrees, utilise des parametres de requete lies et garde les secrets hors du code. Une URI audio stockee ou exportee n'implique pas un telechargement par le serveur ; examine le risque SSRF seulement si un appel sortant est ajoute.

Sur les listes, surveille les lectures repetees du catalogue, les requetes N+1 et la memoire. Reutilise un catalogue charge et une recherche par identifiant quand c'est utile, sans perdre l'ordre ou les criteres de tri. Cache, pagination, traitements par lots et nouveaux algorithmes demandent un besoin concret et une decision sur le comportement. Ne suppose pas comment l'etat du lecteur est partage.

## Tests et commandes utiles

Utilise des classes `*Test` sans modificateur `public`, des noms qui decrivent le comportement et le style voisin. Les tests domaine/application sont souvent nommes en francais, ceux d'infrastructure en anglais. Organise chaque test en trois temps : preparer, agir, verifier. Utilise AssertJ, les tests parametres JUnit et `MockitoExtension` pour les dependances. Teste de vrais objets metier, pas un agregat simule.

Les tests HTTP utilisent `MockMvcBuilders` en mode autonome, de vrais mappers et `GlobalExceptionHandler`. Ils ne prouvent pas l'assemblage complet de Spring. Les tests unitaires d'adaptateurs simulent les repositories Spring Data : ils ne prouvent ni SQL, ni ordre en base, ni rollback. `InfraBeanConfigTest` verifie l'assemblage avec `ApplicationContextRunner`. Les tests `@SpringBootTest` utilisent le profil `test` et une vraie base PostgreSQL ; les tests d'integration couvrent le rechargement des morceaux et le rollback apres une ecriture forcee.

Pour tout changement de comportement, couvre les regles metier, les limites, les erreurs et l'absence de sauvegarde non voulue. Utilise des tests unitaires pour le domaine/application et une vraie base PostgreSQL isolee pour la persistance ou les transactions. N'ajoute pas Testcontainers ou H2 par defaut. Testcontainers ne devient une option qu'apres accord et avec Docker disponible. N'invente pas de pourcentage de couverture obligatoire.

Lance les commandes depuis la racine du depot sous Windows, avec un JDK 17 configure via `JAVA_HOME` ou `PATH`. Le premier lancement du wrapper peut demander une connexion reseau.

Pour les tests Spring/integration, configure `PLAYLIST_TEST_DATABASE_URL`, `PLAYLIST_TEST_DATABASE_USERNAME` et `PLAYLIST_TEST_DATABASE_PASSWORD` avec une base dediee. Ne les dirige jamais vers une base partagee ou de production. Le profil `test` applique le schema initial puis laisse Hibernate le valider ; il ne met pas a niveau les tables deja existantes.

| But | Commande |
| --- | --- |
| Voir les versions Java et Maven | `java -version` et `.\mvnw.cmd -v` |
| Compiler le code de production | `.\mvnw.cmd -q -DskipTests compile` |
| Nettoyer les anciennes classes apres suppression ou fusion de controleurs | `.\mvnw.cmd clean compile` |
| Lancer ensemble des tests lies | `.\mvnw.cmd -q "-Dtest=MusicEntityMapperTest,PlayListEntityMapperTest" test` |
| Lancer tous les tests si necessaire | `.\mvnw.cmd -q test` |
| Produire le livrable si demande | `.\mvnw.cmd -q package` |
| Demarrer avec PostgreSQL et le schema prets | `.\mvnw.cmd spring-boot:run` |

Adapte les noms de tests a la tache. Maven compile **tous** les tests avant d'appliquer `-Dtest` : choisir un test ne contourne pas les anciennes API. Pendant `package`, `-DskipTests` evite leur execution, pas leur compilation. Commence par la verification ciblee utile. Distingue un bug metier d'un probleme de compilation ou d'environnement ; ne cache pas un blocage en excluant les tests.

## Routes ajoutees pour les exigences du PDF

| Operation | Route |
| --- | --- |
| Catalogue des morceaux | `GET /api/musics` |
| Etat du lecteur global | `GET /api/player` |
| Commandes du lecteur | `POST /api/player/play/{id}`, `/pause`, `/resume`, `/next`, `/stop` |
| Export | `GET /api/playlists/{id}/export?format=json`, `m3u` ou `pls` |
| Creer, recommander et lire | `POST /api/playlists/create-recommend-play` |

La creation composee attend `name`, une `description` optionnelle, `musicIds` non vide et une `limit` optionnelle, de 1 a 50, valant 10 par defaut. Elle renvoie la playlist, les recommandations ajoutees et l'etat du lecteur, avec le code 201 et un en-tete `Location`.

## Points a confirmer et limites

Les classes d'infrastructure initialement absentes sont maintenant fournies. N'utilise pas les anciennes signatures `PlayList.creer`, `reconstituer`, `MusicId.newMorceauId` ou `Player.Etat` dans de nouveaux tests : pars des API actuelles et des fonctions de test partagees. Les fichiers generes dans `target` ne prouvent pas que le code actuel compile.

Le texte du PDF a ete fourni dans la conversation, sans pagination. Il ne definit pas une matrice de compatibilite entre genres : la recommandation garde donc le meme genre normalise comme regle par defaut, derriere `RecommendationStrategy`. PLS fournit le format standard supplementaire. A la demande de l'utilisateur, le melange a ete ramene a RANDOM et SMART dans une seule classe.

Le lecteur reste en memoire : son etat disparait au redemarrage et n'est pas synchronise entre plusieurs serveurs. La creation composee committe sa propre transaction avant la lecture ; cela ne constitue pas une transaction distribuee entre PostgreSQL et la memoire.

Le service RAG etait indisponible ; l'utilisateur a autorise explicitement la poursuite avec le texte fourni et le code. Les tests de base exigent un environnement PostgreSQL isole configure. Ne declare pas une execution reussie sans resultat observable et demande une decision precise si l'environnement ou une contradiction bloque la tache.

## Skills disponibles

Charge le skill utile a la tache. Les regles communes restent ici pour ne pas les recopier partout. Les noms de fichiers et les champs YAML `name` et `description` suivent le format Copilot.

- [Debogage](skills/debugging/SKILL.md) : reproduire un probleme, trouver sa cause et le corriger avec un test de regression.
- [TDD et tests](skills/tdd-and-testing/SKILL.md) : ecrire un test qui echoue, le faire passer puis simplifier le code.
- [Revue de code](skills/code-review/SKILL.md) : analyser des changements et classer les problemes avec des preuves.
- [Developpement Spring Boot](skills/spring-boot-developer/SKILL.md) : realiser une fonction complete en respectant les couches.

Format officiel : [instructions du depot](https://docs.github.com/en/copilot/how-tos/configure-custom-instructions/add-repository-instructions) et [skills Copilot](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/customize-cloud-agent/add-skills).
