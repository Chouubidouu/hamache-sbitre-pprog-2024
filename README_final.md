Simulateur de Stationnement Autonome

L’objectif principal est d’implémenter un simulateur de stationnement autonome, sans recours à des API préexistantes, 
en se concentrant sur des algorithmes clés qui résolvent des sous-problèmes complexes. 
Le projet couvre les trois grandes étapes nécessaires : perception, planification et contrôle, 
avec une implémentation rigoureuse des algorithmes pour chaque partie.

le but est avec : 
l'angle de braquage des roues 
la vitesse adaptée
l'environnement 
l'espace du stationnement de la place et de la voiture 
implementer des algorithmes capable de verifier et de simuler le stationnement d'une voiture dans un espace simple ou complexe 

    Créer un simulateur complet de stationnement autonome, intégrant :
	1.	Perception pour détecter et classer les places de stationnement.
	2.	Planification de trajectoire réalisable pour manœuvrer vers la place.
	3.	Contrôle du véhicule pour suivre précisément la trajectoire.
	4.	Replanification dynamique pour s’adapter aux obstacles imprévus.

Objectifs Intermédiaires
	1.	Détection et classification des places :
	•	Implémenter des algorithmes non triviaux comme la transformée de Hough pour les lignes ou clustering de nuages de points pour une analyse 3D des espaces.
	2.	Planification optimale des trajectoires :
	•	Implémenter l’algorithme Hybrid A* pour générer des trajectoires cinématiquement faisables en tenant compte du rayon de braquage.
            • Optimisation Hybrid A* : Introduire des heuristiques spécifiques pour réduire l’espace de recherche (par exemple, Theta* pour permettre des trajectoires optimisées).
	•	Affiner les trajectoires avec splines cubiques pour assurer leur continuité.
	3.	Contrôle précis :
	•	Mettre en place un Model Predictive Control (MPC) pour optimiser l’angle de braquage et la vitesse tout en respectant les contraintes physiques.
	4.	Replanification dynamique :
	•	Implémenter Dynamic Window Approach (DWA) pour ajuster localement la trajectoire en cas d’obstacles.



