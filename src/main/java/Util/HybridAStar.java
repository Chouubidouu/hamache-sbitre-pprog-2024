package Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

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
     * @param grid   grille d’obstacles (true = obstacle)
     * @param sx,sy,stheta position et orientation de départ
     * @param gx,gy,gtheta position et orientation finales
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

    private static double heuristique(Node n, int gx,int gy,int gtheta) {
        double dpos = Math.hypot(gx-n.x, gy-n.y);
        double dtheta = Math.min(Math.abs(gtheta-n.theta), 8-Math.abs(gtheta-n.theta));
        return dpos + dtheta*0.5;
    }
}