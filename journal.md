# 15/11/2024 Bernardi

TODO
[ ] Etudier comment compiler le noyau linux
	- https://github.com/torvalds/linux
	- https://www.kernel.org/
	
[ ] Ecrire un document qui detaille comment cloner le source
	code de linux et quelle commande executer pour le compiler
	
[ ] Rechercher comment ajouter un nouveau systeme de gestion
	de fichier à linux ?

	
## 29/11/2024 Degorre

Nouveau sujet proposé : conduite autonome.

Pour l'instant, c'est un peu confus.

Le sujet mériterait de se focaliser seulement sur un des aspects algorithmiques de la conduite autonome (ou d'un sujet proche). Il faut s'assurer que la solution algorithmique existe tout en étant non triviale (faire des recherches), afin d'alimenter un projet de plusieurs mois.

Écrire un sujet autour de cette fonctionnalité.

## 13/12/2024 Degorre

Le sujet est un solveur d'un jeu logique classique. Il semble assez facilement codable avec des techniques de backtracking de base. Probablement un projet trop court.

Préconisation : (encore) changer de sujet.

[ ] Trouver un sujet
[ ] Nettoyer anciens sujets, renommer le dernier README.md

## 22/01/2025 Bernardi

TODO

[ ] GUI qui montre comme un rectangle modelisant un veicule peut se deplacer
	(an avant, an arrière, virer, ...)
	par rapport à un rectagle modelisant une place de parking.

## 12/02/2025 Aubian

/!\ dans la vraie vie, on peut pas trop bouger les roues en étant à l'arrêt, ce serait bien de n'autoriser à bouger les roues qu'en bougeant, et ça change radicalement les solutions.

[ ] Placer quelques obstacles

[ ] Implémenter la visibilité de l'environnement depuis la voiture (potentiellement bloquée par les obstacles)

[ ] Coder A* avec une heuristique simple et une grosse discrétisation de l'espace

[ ] Peut-être que l'étape suivante, c'est de regarder les splines cubiques ?

## 05/03/2025 Aubian

Le A* marche. Mais la voiture ne se déplace pas selon le A* (il y a un bug). La visibilité et les obstacles ont été implémentés. Ils ont commencé à regarder les splines cubiques, c'est bien.

[ ] Corriger votre bug

[ ] Regarder comment faire des trajectoires plus naturelles (splines cubiques est une idée)

[ ] prendre en compte la visibilité, en faire quelque chose (dans A* par exemple)

## 19/03/2025 Aubian

DONE
[X] Bug corrigé

Vous vous êtes renseignés sur les splines cubiques. Problème : c'est très lent parce qu'il faut recalculer plein de tangentes. Mais apparemment, il existe catmul qui fait ceci bien. Ils ont commencé à l'implémenter.

[ ] finir d'implémenter catmul
[ ] modifier les obstacles pour que les voitures doivent serpenter au milieu
[ ] modifier le A* pour éviter les collisions
[ ] prendre en compte la visibilité, en faire quelque chose (dans A* par exemple)
[ ] se débrouiller pour que quand on appuie sur s, l'utilisateur reprenne le contrôle.

## 09/04/2025 Degorre

DONE

[X] finir d'implémenter catmul (mais résultat pas à la hauteur des espérances)
[X] modifier les obstacles pour que les voitures doivent serpenter au milieu
[X] modifier le A* pour éviter les collisions
[X] prendre en compte la visibilité, en faire quelque chose (dans A* par exemple)

TODO

[ ] amélioration Catmull ?
[ ] algorithme de stationnement (notamment les créneaux)
[ ] se débrouiller pour que quand on appuie sur s, l'utilisateur reprenne le contrôle.
