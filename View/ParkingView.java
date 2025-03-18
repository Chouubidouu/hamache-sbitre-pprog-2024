package View;

import Controller.ParkingController;
import Model.Vehicule;
import Util.AStar.Node;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.List;
import javax.swing.*;

public class ParkingView extends JFrame {
    
    private JPanel panel;
    private Vehicule vehicule;
    private Rectangle parking1;
    private Rectangle parking2;
    private Rectangle parking3;
    private Rectangle parkingEpi1;
    private Rectangle parkingEpi2;

    private Rectangle[] obstacles;

    private List<Node> cheminPlanifie;
    private List<java.awt.geom.Point2D.Double> pathS;

    private ParkingController controller;

    // taille de chaque cellule de la grille
    public final int tailleCell = 20;
    
    public Rectangle[] getObstacles() {
        return obstacles;
    }

    public ParkingView() {
       initialisationFrame();
       initialisationComponent();
       this.controller = new ParkingController(this, vehicule);
       add(panel);
       setVisible(true);
    }

     // Setter pour le chemin (à appeler depuis ParkingController)
     public void setCheminPlanifie(List<Node> chemin) {
        this.cheminPlanifie = chemin;
    }

    private void initialisationFrame() {
        setTitle("Simulateur Parking");
        setSize(600,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initialisationComponent() {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Dessiner la grille sur l'affichage
                dessinerGrille(g2d);

                // Dessiner les places de parking en créneau
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parking1.x, parking1.y, parking1.width, parking1.height);
                g2d.fillRect(parking2.x, parking2.y, parking2.width, parking2.height);
                g2d.fillRect(parking3.x, parking3.y, parking3.width, parking3.height);

                // Dessiner les places en épi
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parkingEpi1.x, parkingEpi1.y, parkingEpi1.width, parkingEpi1.height);
                g2d.fillRect(parkingEpi2.x, parkingEpi2.y, parkingEpi2.width, parkingEpi2.height);

                // Dessiner le véhicule
                g2d.setColor(Color.BLACK);
                AffineTransform oldTransform = g2d.getTransform();

                // Positionner et tourner le véhicule
                g2d.translate(vehicule.getX(), vehicule.getY());
                g2d.rotate(Math.toRadians(vehicule.getAngle()));
                g2d.fillRect(-15, -25, 50, 30); // Carrosserie

                // Roues arrière (fixes)
                g2d.setColor(Color.DARK_GRAY);
                g2d.fillRect(-15, -25, 10, 5);
                g2d.fillRect(-15, 0, 10, 5);                

                // Roue avant gauche
                AffineTransform roueGauche = g2d.getTransform();
                g2d.translate(25, -25);
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(roueGauche);

                // Roue avant droite
                AffineTransform roueDroite = g2d.getTransform();
                g2d.translate(25, 0);
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(roueDroite);

                // Restaurer la transformation d'origine
                g2d.setTransform(oldTransform);

                // Dessiner les obstacles avec bordure pour bien les visualiser
                for (Rectangle obstacle : obstacles) {
                    if(vehicule .estVisible(obstacle)){
                        g2d.setColor(Color.RED);
                    } else {
                        g2d.setColor(new Color(100, 0, 0, 100)); // Rouge semi-transparent

                    }
                    g2d.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
                    
                    // Ajouter une bordure noire pour bien voir l'obstacle
                    g2d.setColor(Color.BLACK);
                    g2d.drawRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
                    g2d.setColor(Color.RED); // Remettre la couleur rouge
                }

                int[][] grille = grillage();
                int lignes = grille.length;
                int colonnes = grille[0].length;
                g2d.setColor(new Color(50, 50, 50, 200)); // Gris foncé
                // Parcourir la grille et remplir les cases où grille[i][j] == 1
                for (int i = 0; i < lignes; i++) {
                    for (int j = 0; j < colonnes; j++) {
                        if (grille[i][j] == 1) {
                            g2d.setColor(new Color(50, 50, 50, 200)); // Gris foncé
                            g2d.fillRect(j * tailleCell, i * tailleCell, tailleCell, tailleCell);
                        }
                    }
                }

                // Afficher le chemin de Spline (en vert)
                if(pathS != null && !pathS.isEmpty()) {
                    g2d.setColor(Color.GREEN);
                    for (Point2D.Double p : pathS) {
                        int x = (int) p.getX() - tailleCell / 4;
                        int y = (int) p.getY() - tailleCell / 4;
                        g2d.fillOval(x, y, tailleCell/2, tailleCell/2);
                    }
                    // Relier les points par des lignes
                    for (int i = 1; i < pathS.size(); i++) {
                        int x1 = (int) pathS.get(i-1).getX();
                        int y1 = (int) pathS.get(i-1).getY();
                        int x2 = (int) pathS.get(i).getX();
                        int y2 = (int) pathS.get(i).getY();
                        g2d.drawLine(x1, y1, x2, y2);
                    }
                }else if (cheminPlanifie != null && !cheminPlanifie.isEmpty()) {  // Afficher le chemin de A* (en bleu)
                    g2d.setColor(Color.BLUE);
                    // Dessiner les points du chemin
                    for (Node n : cheminPlanifie) {
                        int x = n.x * tailleCell + tailleCell / 4;
                        int y = n.y * tailleCell + tailleCell / 4;
                        g2d.fillOval(x, y, tailleCell/2, tailleCell/2);
                    }
                    // Relier les points par des lignes
                    for (int i = 1; i < cheminPlanifie.size(); i++){
                        int x1 = cheminPlanifie.get(i-1).x * tailleCell + tailleCell / 2;
                        int y1 = cheminPlanifie.get(i-1).y * tailleCell + tailleCell / 2;
                        int x2 = cheminPlanifie.get(i).x * tailleCell + tailleCell / 2;
                        int y2 = cheminPlanifie.get(i).y * tailleCell + tailleCell / 2;
                        g2d.drawLine(x1, y1, x2, y2);
                    }
                }

            }
        };

        vehicule = new Vehicule(250, 400, 0);
        parking1 = new Rectangle(100, 200, 35, 60);
        parking2 = new Rectangle(100, 270, 35, 60);
        parking3 = new Rectangle(100, 340, 35, 60);
        parkingEpi1 = new Rectangle(300, 100, 60, 35);
        parkingEpi2 = new Rectangle(300, 170, 60, 35) ;
        obstacles = new Rectangle[]{
            new Rectangle(200, 250, 25, 30), 
            new Rectangle(385, 140, 28, 22),
            new Rectangle(450, 220, 50, 14),
            new Rectangle(235, 120, 44, 44),
            new Rectangle(190, 210, 72, 10),
            new Rectangle(300, 210, 33, 56),
              
        };
    }
    
    public void deplacements(KeyAdapter adapter) {
        super.addKeyListener(adapter);
    }

    // fonctions grilles pour les algorithmes
    public int[][] grillage(){
        int ligne = this.getHeight() / tailleCell;
        int colonne = this.getWidth() / tailleCell;
        int[][] grille = new int[ligne][colonne];
        for(int i=0; i<ligne; i++){
            for(int j=0; j<colonne; j++){
                // chaque cellule qu'on regarde on la transforme sous forme de rectangle
                Rectangle cellule = new Rectangle(j*tailleCell, i*tailleCell, tailleCell, tailleCell);
                for(Rectangle obs : obstacles){
                    if(cellule.intersects(obs)){
                        grille[i][j] = 1;
                        break;
                    }
                }
            }
        }
        return grille;
    }

    private void dessinerGrille(Graphics2D g2d) {
        int lignes = this.getHeight() / tailleCell;
        int colonnes = this.getWidth() / tailleCell;
        // Utilisation d'une couleur semi-transparente pour la grille
        g2d.setColor(new Color(0, 0, 0, 50));
        // Tracer les lignes horizontales
        for (int i = 0; i <= lignes; i++) {
            g2d.drawLine(0, i * tailleCell, colonnes * tailleCell, i * tailleCell);
        }
        // Tracer les lignes verticales
        for (int j = 0; j <= colonnes; j++) {
            g2d.drawLine(j * tailleCell, 0, j * tailleCell, lignes * tailleCell);
        }
    }

    public Rectangle getParkingDisponible() {
        return parking1;
    }

    public void setCheminPlanifieS(List<Point2D.Double> chemin) {
        this.pathS = chemin;
        repaint();
    }

}