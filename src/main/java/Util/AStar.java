package Util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;

/**
 * Implémente l'algorithme A* pour la recherche de chemin dans une grille.
 * La classe offre également une méthode permettant d'élargir les obstacles dans la grille
 * afin de tenir compte de la taille d'un véhicule.
 * 
 */
public class AStar{

    // classe interne les noeuds represente une cellule de la grille 
    public static class Node{
        public int x, y;
        public double g; // cout cumulé
        public double h; // heuristique 
        public double f; // f=g+h
        public Node parent;
    
        public Node(int x, int y){
            this.x = x;
            this.y = y;
        }

        /**
         * Compare ce nœud avec un autre objet pour vérifier s'ils représentent la même cellule.
         *
         * @param obj l'objet à comparer
         * @return {@code true} si l'objet est un Node avec les mêmes coordonnées, {@code false} sinon
         */
        @Override
        public boolean equals(Object obj){
            if(!(obj instanceof Node)) return false;
            Node other = (Node) obj;
            return this.x == other.x && this.y == other.y;
        }

        @Override
        public int hashCode(){
            return Objects.hash(x,y);
        }
}

    // Heuristique de Manhattan (simple)
    /**
     *  Calcule la distance de Manhattan entre deux noeuds
     * @param a Noeud a
     * @param b Noeud b
     * @return la distance de Manhattan entre a et b
     */
    public static double heuristique(Node a, Node b){
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    /**
     * Calcule un chemin entre un point de départ et un point d'arrivée dans une grille donnée
     * en utilisant l'algorithme A*.
     * La grille doit être fournie sous forme d'un tableau 2D de booléens où {@code true}
     * représente un obstacle et {@code false} une cellule libre.
     *
     * @param grille   la grille de recherche (true = obstacle, false = libre)
     * @param debutX   coordonnée x du point de départ
     * @param debutY   coordonnée y du point de départ
     * @param arriveeX coordonnée x du point d'arrivée
     * @param arriveeY coordonnée y du point d'arrivée
     * @return une liste de {@code Node} représentant le chemin trouvé, ou une liste vide s'il n'existe pas de chemin
     */
    public static List<Node> chemin(boolean [][] grille, int debutX, int debutY, int arriveeX, int arriveeY){
        // Initialisation des noeuds de départ et d'arrivée
        Node depart = new Node(debutX, debutY);
        Node arrivee = new Node(arriveeX, arriveeY);

        int nbRows = grille.length;          // Nombre de lignes (y)
        int nbCols = grille[0].length; 

        PriorityQueue<Node> ouvert = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f)); // trier par f croissant
        HashSet<Node> ferme = new HashSet<>();

        depart.g = 0;
        depart.h = heuristique(depart, arrivee);
        depart.f = depart.g + depart.h;
        ouvert.add(depart);

        while(!ouvert.isEmpty()){
            Node courant = ouvert.poll();
            if(courant.equals(arrivee)){
                List<Node> chemin = new ArrayList<>();
                Node noeud = courant;
                while(noeud != null){
                    chemin.add(0,noeud);
                    noeud = noeud.parent;
                }
                return chemin;
            }
            ferme.add(courant);
            
            // Déplacement en 4 directions
            int [][] directions = {{0,1}, {1,0}, {0,-1}, {-1,0}};
            for(int [] d : directions){
                int newX = courant.x + d[0];
                int newY = courant.y + d[1];
                
                // Vérification : newX correspond à la colonne, newY à la ligne
                if(newX < 0 || newX >= nbCols || newY < 0 || newY >= nbRows) continue; // Hors de la grille
                if(grille[newY][newX]) continue; // Obstacle
                
                Node voisin = new Node(newX, newY);
                if(ferme.contains(voisin)) continue;
                
                double cout = courant.g + 1; // coût uniforme entre les cellules
                boolean dejaOuvert = ouvert.contains(voisin);
                if(!dejaOuvert || cout < voisin.g){
                    voisin.g = cout;
                    voisin.h = heuristique(voisin, arrivee);
                    voisin.f = voisin.g + voisin.h;
                    voisin.parent = courant;
                    if(!dejaOuvert) ouvert.add(voisin);
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Élargit les obstacles dans la grille en fonction de la taille du véhicule.
     * Pour chaque cellule contenant un obstacle dans la grille d'origine,
     * les cellules environnantes sont également marquées comme obstacles afin
     * d'éviter que le véhicule ne passe trop près d'un obstacle.
     *
     * @param grille          la grille d'origine (true = obstacle, false = libre)
     * @param largeurVoiture  largeur du véhicule exprimée en nombre de cellules
     * @param hauteurVoiture  hauteur du véhicule exprimée en nombre de cellules
     * @return une nouvelle grille où les obstacles ont été élargis
     */
    public static boolean[][] elargirObstacles(boolean[][] grille, int largeurVoiture, int hauteurVoiture) {
        int nbRows = grille.length;
        int nbCols = grille[0].length;
        boolean[][] nouvelleGrille = new boolean[nbRows][nbCols];

        // Copier la grille d'origine
        for (int i = 0; i < nbRows; i++) {
            System.arraycopy(grille[i], 0, nouvelleGrille[i], 0, nbCols);
        }

        // Parcourir la grille et élargir les obstacles
        for (int y = 0; y < nbRows; y++) {
            for (int x = 0; x < nbCols; x++) {
                if (grille[y][x]) { // Si c'est un obstacle
                    // Marquer les cellules autour comme obstacles
                    for (int dy = -hauteurVoiture / 2; dy <= hauteurVoiture / 2; dy++) {
                        for (int dx = -largeurVoiture / 2; dx <= largeurVoiture / 2; dx++) {
                            int newY = y + dy;
                            int newX = x + dx;
                            if (newX >= 0 && newX < nbCols && newY >= 0 && newY < nbRows) {
                                nouvelleGrille[newY][newX] = true;
                            }
                        }
                    }
                }
            }
        }

        return nouvelleGrille;
    }

}

