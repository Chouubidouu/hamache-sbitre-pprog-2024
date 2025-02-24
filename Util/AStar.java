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

}

