package Util;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import Util.AStar.Node;




class AStarTest {

    @Test
    void testCheminSimpleSansObstacle() {
        boolean[][] grille = new boolean[5][5]; // grille vide

        List<Node> chemin = AStar.chemin(grille, 0, 0, 4, 0);

        assertNotNull(chemin);
        assertFalse(chemin.isEmpty(), "Le chemin ne doit pas être vide");
        assertEquals(5, chemin.size(), "Chemin horizontal simple : 5 étapes");

        Node start = chemin.get(0);
        Node end = chemin.get(chemin.size() - 1);
        assertEquals(0, start.x);
        assertEquals(0, start.y);
        assertEquals(4, end.x);
        assertEquals(0, end.y);
    }

    @Test
    void testCheminAvecObstacle() {
        boolean[][] grille = new boolean[5][5];
        grille[0][2] = true; // obstacle au milieu

        List<Node> chemin = AStar.chemin(grille, 0, 0, 4, 0);

        assertNotNull(chemin);
        assertFalse(chemin.isEmpty(), "Le chemin doit exister même avec un obstacle");
        assertTrue(chemin.size() > 5, "Le chemin doit être plus long à cause du détour");
    }

    @Test
    void testPasDeCheminPossible() {
        boolean[][] grille = new boolean[3][3];
        grille[0][1] = true;
        grille[1][0] = true;
        grille[1][2] = true;
        grille[2][1] = true;

        List<Node> chemin = AStar.chemin(grille, 1, 1, 0, 0);

        assertNotNull(chemin);
        assertTrue(chemin.isEmpty(), "Aucun chemin ne doit être trouvé : le départ est enfermé");
    }

    @Test
    void testElargirObstacles() {
        boolean[][] grille = new boolean[5][5];
        grille[2][2] = true; // obstacle au centre

        boolean[][] elargie = AStar.elargirObstacles(grille, 3, 3);

        // Toutes les cellules autour de (2,2) doivent être marquées comme obstacle
        for (int y = 1; y <= 3; y++) {
            for (int x = 1; x <= 3; x++) {
                assertTrue(elargie[y][x], "Cellule (" + x + "," + y + ") doit être élargie en obstacle");
            }
        }
    }

    @Test
    void testHeuristiqueManhattan() {
        Node a = new Node(0, 0);
        Node b = new Node(3, 4);
        double h = AStar.heuristique(a, b);
        assertEquals(7.0, h, 1e-6, "Manhattan de (0,0) à (3,4) = 7");
    }
}