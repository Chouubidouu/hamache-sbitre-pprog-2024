
projet de "la Voiture rouge"

le sujet : 

pour donner une description, c'est un jeu où il y a une voiture placé au milieu
avec plein d'autres voitures autour pouvant se deplacer horizontalement et verticalement.
le but est de faire bouger les voitures afin de faire sortir celle en rouge placé au milieu


la problematique : 

comment concevoir un programme qui serait capable de résoudre des configurations simples et complexes de ce jeu 
en trouvant une solution optimale qui serait un nombre de mouvement minimum.
tout cela en explorant des techniques avancées pour améliorer l'eficacité.

Objectifs : 

résoudre des configurations simples et complexes du jeu 
Évaluer la vitesse et l’efficacité des algorithmes sur des configurations variées.
explorer et comparer plusieurs algorithmes :
    les algorithmes :
        cas de base : on a les parcours de recherche en profondeur, recherche en largeur
            garantissant une solution en regardant chaque voiture blocante mais un systeme qui est tres couteux.
        
        A* : pour implementer une solution avec des heuristiques comme le nombre de voiture blocant directement la voiture rouge

        cas avancés : 
            IDA* hybride entre la recherche en profondeur et A* qui limite la memoire 

            Recuit simulé :
                Appliquer des transitions aléatoires de mouvements et utiliser une probabilité décroissante pour accepter des solutions moins bonnes

        Algorithmes génétiques :
	        Représenter chaque solution comme une séquence de mouvements.
	        Utiliser des techniques de croisement et de mutation pour générer de nouvelles solutions.
	        Mesurer la qualité des solutions avec une fonction de fitness (distance de la voiture rouge à la sortie, nombre de mouvements inutiles, etc.).
         
        Recherche Monte Carlo (MCTS - Monte Carlo Tree Search)
            Une méthode utilisée dans les jeux complexes comme le Go. MCTS simule
            aléatoirement des séquences de mouvements à partir de l’état actuel
            pour évaluer les actions les plus prometteuses.
   
non-trivial : 

le probleme de ce jeu est NP-COMPLET
il est difficile de trouver une solution optimale lorsque la taille augmente

Exploration de plusieurs techniques :
Le projet nécessite l’implémentation d’algorithmes variés, allant de la recherche exacte (DFS, BFS, A*) à des techniques plus avancées comme les heuristiques, le recuit simulé et les algorithmes génétiques.

Comparaison des performances :
	Comment les algorithmes exacts (comme A*) se comportent sur des cas simples.
    Pourquoi les heuristiques et les métaheuristiques (recuit simulé, algorithmes génétiques) deviennent nécessaires dans les cas complexes.

Application des concepts :
    Ce projet combine théorie et pratique, offrant une opportunité d’appliquer des concepts de programmation, d’intelligence artificielle et d’analyse de complexité à un problème ludique et visuel.
