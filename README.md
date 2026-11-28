# Projets d'illustration — Cours JEE (UVBF)

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-11-F7941E)
![Maven](https://img.shields.io/badge/Maven-3.9.9-C71A36?logo=apachemaven&logoColor=white)

Ce dossier rassemble les projets qui accompagnent le cours **Java EE / Jakarta EE** de l'UVBF.
Chaque projet illustre une partie du cours avec une application courte et commentée : on peut la
lancer, la lire, la modifier, et chaque README indique où se trouve chaque notion dans le code.

## Projets

| Partie du cours | Projet | Sujet | Technologies |
|---|---|---|---|
| Partie 2 — Servlets et JSP | [`servlet_jsp/`](servlet_jsp/) | Plateforme simple de gestion de produits | Servlet 6.1, JSP, EL, JSTL |

D'autres projets seront ajoutés au fil du cours pour les parties suivantes.

## Prérequis communs

- **JDK 21** (`java -version` doit afficher 21 ou plus).
- **Maven n'est pas nécessaire** : chaque projet contient le *Maven Wrapper* (`./mvnw`, ou
  `mvnw.cmd` sous Windows) qui télécharge la bonne version au premier lancement.
- Un IDE au choix : IntelliJ IDEA, Eclipse, VS Code (avec l'extension Java) ou NetBeans. Ouvrez le
  dossier du projet (celui qui contient `pom.xml`), pas ce dossier `code/`.

## Lancer un projet

```bash
cd servlet_jsp
./mvnw jetty:run
```

Les instructions détaillées (URL, comptes de démonstration, exercices) sont dans le README de
chaque projet.

## Conventions

- Projets indépendants : un dossier = un projet Maven, sans dépendance entre eux.
- Code, commentaires et interface en français, pour coller au vocabulaire du cours.
- Paquet racine `bf.uvbf.<projet>`.
- Les commentaires renvoient aux sections du cours (`§ 2.3`, `§ 5`…).
- Chaque README contient une section **« Description des concepts »** et des **exercices**.
