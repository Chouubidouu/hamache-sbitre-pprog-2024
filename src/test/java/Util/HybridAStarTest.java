package Util;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

class HybridAStarTest {

    @Test
    void testNodeEqualsAndHashCode() {
        HybridAStar.Node n1 = new HybridAStar.Node(1, 2, 3);
        HybridAStar.Node n2 = new HybridAStar.Node(1, 2, 3);
        HybridAStar.Node n3 = new HybridAStar.Node(1, 2, 4);

        assertEquals(n1, n2, "Deux nœuds aux mêmes x, y, theta doivent être égaux");
        assertEquals(n1.hashCode(), n2.hashCode(), "Les hashCodes doivent être identiques pour des nœuds égaux");
        assertNotEquals(n1, n3, "Nœuds avec theta différent ne doivent pas être égaux");
    }

    @Test
    void testSimplePathOnEmptyGrid() {
        // grille 5×5 vide
        int rows = 5, cols = 5;
        boolean[][] grid = new boolean[rows][cols];
        // start en (0,0,theta=0), goal en (4,4,theta=0)
        List<HybridAStar.Node> path =
            HybridAStar.chemin(grid, 0, 0, 0, 4, 4, 0);
        assertNotNull(path, "Le chemin ne doit pas être null");
        assertFalse(path.isEmpty(), "Le chemin ne doit pas être vide");
        HybridAStar.Node last = path.get(path.size() - 1);
        assertEquals(4, last.x);
        assertEquals(4, last.y);
        assertEquals(0, last.theta);
    }
}
