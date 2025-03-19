package Util;

import java.util.*;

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

}

