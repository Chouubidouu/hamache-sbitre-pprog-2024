package Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Implémente l'algorithme Hybrid A* pour la recherche de chemin dans une grille
 * en tenant compte de l'orientation du véhicule.
 * Cet algorithme étend l'A* classique en ajoutant une dimension d'orientation (theta).
 * Chaque nœud est défini par ses coordonnées x, y et une orientation discrète (theta)
 * qui prend des valeurs de 0 à 7 (correspondant à des incréments de 45°).
 * 
 */
public class HybridAStar {
    public static class Node {
        public int x, y, theta;    // theta = 0..7 pour 8 orientations (45° par incrément)
        public double g, h, f;
        public Node parent;
        public Node(int x, int y, int theta) {
            this.x = x; this.y = y; this.theta = theta;
        }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Node)) return false;
            Node n = (Node)o;
            return x==n.x && y==n.y && theta==n.theta;
        }
        @Override public int hashCode() {
            return Objects.hash(x,y,theta);
        }
    }

    /**
     * Calcule un chemin entre une position de départ et une position d'arrivée dans la grille
     * en utilisant l'algorithme Hybrid A*.
     * La grille d'obstacles est fournie sous la forme d'un tableau 2D de booléens
     * (true indique la présence d'un obstacle). L'algorithme tient compte de l'orientation en
     * ajoutant la dimension theta lors de la recherche.
     *
     * @param grid   grille d’obstacles (true = obstacle)
     * @param sx     coordonnée x de départ
     * @param sy     coordonnée y de départ
     * @param stheta orientation de départ (0 à 7)
     * @param gx     coordonnée x de l’objectif
     * @param gy     coordonnée y de l’objectif
     * @param gtheta orientation finale souhaitée (0 à 7)
     * @return une liste de {@code Node} représentant le chemin trouvé,
     *         ou une liste vide si aucun chemin n'est trouvé
     */
    public static List<Node> chemin(boolean[][] grid,
                                    int sx,int sy,int stheta,
                                    int gx,int gy,int gtheta) {
        int rows = grid.length, cols = grid[0].length;
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n->n.f));
        Set<Node> closed = new HashSet<>();

        Node start = new Node(sx,sy,stheta);
        start.g = 0;
        start.h = heuristique(start, gx, gy, gtheta);
        start.f = start.h;
        open.add(start);
        
        // rotation gauche, tout droit, droite
        int[] dtheta = {-1, 0, 1};      // tourner à gauche, tout droit, droite
        double rotCost  = 0.5;          // coût de 45° de rotation
        double moveCost = 1.0;          // coût d’une cellule de translation

        while(!open.isEmpty()) {
            Node cur = open.poll();
            if(cur.x==gx && cur.y==gy && cur.theta==gtheta) {
                List<Node> path = new ArrayList<>();
                for(Node p=cur; p!=null; p=p.parent) path.add(0,p);
                return path;
            }
            closed.add(cur);

            for (int dt : dtheta) {
                int nt = (cur.theta + dt + 8) % 8;
                double ang = Math.toRadians(nt * 45);
                int nx = cur.x + (int) Math.round(Math.cos(ang));
                int ny = cur.y + (int) Math.round(Math.sin(ang));
                // vérifiez validité et collision
                if (nx >= 0 && nx < cols && ny >= 0 && ny < rows && !grid[ny][nx]) {
                    Node next = new Node(nx, ny, nt);
                    double cost = cur.g + moveCost + Math.abs(dt) * rotCost;
                    if (updateNode(cur, next, cost, gx, gy, gtheta, open)) {
                        // rien d’autre
                    }
                }
            }
        }
        return Collections.emptyList();
    }

    /**
     * Met à jour les valeurs d'un nœud enfant et l'insère dans la file ouverte si besoin.
     *
     * @param parent le nœud parent depuis lequel le nœud enfant est généré
     * @param child  le nœud enfant à mettre à jour
     * @param ng     le nouveau coût cumulé du nœud enfant
     * @param gx     coordonnée x de la position d'arrivée
     * @param gy     coordonnée y de la position d'arrivée
     * @param gtheta orientation finale souhaitée (0 à 7)
     * @param open   la file de priorité représentant l'ensemble des nœuds ouverts
     * @return {@code true} si le nœud enfant a été mis à jour, {@code false} sinon
     */
    private static boolean updateNode(Node parent, Node child, double ng,
                                      int gx,int gy,int gtheta,
                                      PriorityQueue<Node> open) {
        boolean inOpen = open.contains(child);
        if(!inOpen || ng < child.g) {
            child.g = ng;
            child.h = heuristique(child, gx,gy,gtheta);
            child.f = child.g + child.h;
            child.parent = parent;
            if(!inOpen) open.add(child);
            return true;
        }
        return false;
    }

    /**
     * Calcule l'heuristique pour un nœud donné en fonction de la position et de l'orientation
     * finale souhaitée.
     * L'heuristique combine la distance euclidienne entre la position actuelle et la position d'arrivée
     * ainsi qu'une pénalité en fonction de la différence d'orientation.
     *
     * @param n      le nœud dont l'heuristique doit être calculée
     * @param gx     coordonnée x de l'objectif
     * @param gy     coordonnée y de l'objectif
     * @param gtheta orientation finale souhaitée (0 à 7)
     * @return la valeur heuristique pour le nœud {@code n}
     */
    private static double heuristique(Node n, int gx,int gy,int gtheta) {
        double dpos = Math.hypot(gx-n.x, gy-n.y);
        double dtheta = Math.min(Math.abs(gtheta-n.theta), 8-Math.abs(gtheta-n.theta));
        return dpos + dtheta*0.5;
    }
}