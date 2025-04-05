package Controller;

import Model.Vehicule;
import View.ParkingView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;

import javax.swing.Timer;

import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import Util.AStar;
import Util.AStar.*;
import Util.CatmullRoomSpline;

import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;

public class ParkingController {
    private ParkingView view;
    private Vehicule vehicule;
    private boolean[] keysPressed = new boolean[256]; // Stocke l'état des touches
    private Timer temps;

    private List<Node> cheminPlanifie;
    private int cheminIndex = 0;
    private final int CELL_SIZE;


    public ParkingController(ParkingView view, Vehicule vehicule) {
        this.view = view;
        this.vehicule = vehicule;
        this.CELL_SIZE = view.tailleCell;
        Listener();
        startTimer();
    }

    private void Listener() {
        view.deplacements(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keysPressed[e.getKeyCode()] = true;
                // Declencher le stationnement autonome
                if(e.getKeyCode() == KeyEvent.VK_A){
                    planifierChemin();
                }

                // Stopper le stationnement autonome
                if(e.getKeyCode() == KeyEvent.VK_S){
                    stopAutonomie();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keysPressed[e.getKeyCode()] = false;

                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    vehicule.redresserRoues(); // Remettre les roues droites
                }
            }
        });
    }

    private void majMouv(){
        boolean mouvement = false;

        if((cheminPlanifie == null || cheminPlanifie.isEmpty()) && keysPressed[KeyEvent.VK_UP]) {
            vehicule.avancer(5,view.getObstacles());
            mouvement = true;
        }
        if((cheminPlanifie == null || cheminPlanifie.isEmpty()) && keysPressed[KeyEvent.VK_DOWN]) {
            vehicule.reculer(5,view.getObstacles());
            mouvement = true;
        }
        if((cheminPlanifie == null || cheminPlanifie.isEmpty()) && ((keysPressed[KeyEvent.VK_LEFT] && keysPressed[KeyEvent.VK_UP]) || ( keysPressed[KeyEvent.VK_LEFT] && keysPressed[KeyEvent.VK_DOWN]))) {
            vehicule.tournerRouesAvant(-5);
            mouvement = true;
        }
        if((cheminPlanifie == null || cheminPlanifie.isEmpty()) && ((keysPressed[KeyEvent.VK_RIGHT] && keysPressed[KeyEvent.VK_UP]) || ( keysPressed[KeyEvent.VK_RIGHT] && keysPressed[KeyEvent.VK_DOWN]))) {
            vehicule.tournerRouesAvant(5);
            mouvement = true;
        }
        if(cheminPlanifie != null && !cheminPlanifie.isEmpty()){
            suivreChemin();
            mouvement = true;
        }

        if(mouvement) {
            view.repaint();
        }
    }

    private void stopAutonomie(){
        if(temps != null && temps.isRunning()){
            temps.stop();
        }
        cheminPlanifie = null;
        System.out.println("Arrêt de l'autonomie");
    }

    private void startTimer() {
        temps = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                majMouv();
            }
        });
        temps.start();
    }

    /*private void affichergrille(int [][] grille){
        for(int i=0; i<grille.length; i++){
            for(int j=0; j<grille[0].length; j++){
                System.out.print(grille[i][j] + " ");
            }
            System.out.println();
        }
    }*/
    

    private void planifierChemin() {
        int[][] grilleInt = view.grillage();
        int lignes = grilleInt.length;
        int colonnes = grilleInt[0].length;

        // Convertir la grille en booléen (true = obstacle, false = libre)
        boolean[][] grilleBool = new boolean[lignes][colonnes];
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                grilleBool[i][j] = (grilleInt[i][j] == 1);
            }
        }

        // Élargir les obstacles en fonction de la taille de la voiture
        int largeurVoiture = (int) Math.ceil(vehicule.getLongueur() / (double) CELL_SIZE);
        int hauteurVoiture = (int) Math.ceil(vehicule.getLargeur() / (double) CELL_SIZE);
        boolean[][] grilleElargie = AStar.elargirObstacles(grilleBool, largeurVoiture, hauteurVoiture);

        // Calculer la position de départ (avant du véhicule)
        double decalage = vehicule.getLongueur() / 2.0;
        double frontX = vehicule.getX() + decalage * Math.cos(Math.toRadians(vehicule.getAngle()));
        double frontY = vehicule.getY() + decalage * Math.sin(Math.toRadians(vehicule.getAngle()));

        int departX = (int) (frontX / CELL_SIZE);
        int departY = (int) (frontY / CELL_SIZE);

        // Calculer la position d'arrivée (centre de la place de parking)
        Rectangle parking = view.getParkingDisponible();
        if (parking == null) {
            System.out.println("Aucune place de parking disponible.");
            return;
        }
        int centreX = parking.x + parking.width / 2;
        int centreY = parking.y + parking.height / 2;
        int arriveeX = centreX / CELL_SIZE;
        int arriveeY = centreY / CELL_SIZE;

        // Calculer le chemin avec A*
        List<Node> cheminPlanifie = AStar.chemin(grilleElargie, departX, departY, arriveeX, arriveeY);
        if (cheminPlanifie.isEmpty()) {
            System.out.println("Pas de chemin trouvé.");
            this.cheminPlanifie = null;
        } else {
            // Conversion des nœuds de grille en points (coordonnées en pixels)
            List<Point2D.Double> rawPath = new ArrayList<>();
            for (Node node : cheminPlanifie) {
                double x = node.x * CELL_SIZE + CELL_SIZE / 2.0;
                double y = node.y * CELL_SIZE + CELL_SIZE / 2.0;
                rawPath.add(new Point2D.Double(x, y));
            }

            // Lisser le chemin avec Catmull-Rom Spline
            List<Point2D.Double> smoothPath = CatmullRoomSpline.interpolation(rawPath, 10);
            view.setCheminPlanifieS(smoothPath);
            this.cheminPlanifie = cheminPlanifie;
            cheminIndex = 0;
            System.out.println("Chemin trouvé (lissé).");
        }

        // Relancer le Timer s'il n'est pas en cours d'exécution
        if (temps == null || !temps.isRunning()) {
            startTimer();
        }
    }


    private void suivreChemin(){
        if(cheminIndex >= cheminPlanifie.size()){ // Chemin terminé
            cheminPlanifie = null;
            return;
        }
        
        // Récupération de la cellule cible et conversion en coordonnées (centre)
        Node etape = cheminPlanifie.get(cheminIndex);
        // Conversion des indices de grille en coordonnées
        int cibleX = etape.x * CELL_SIZE + CELL_SIZE / 2;
        int cibleY = etape.y * CELL_SIZE + CELL_SIZE / 2;
        
        // Calcul du vecteur vers le centre de la cellule et de la distance
        double dx = cibleX - vehicule.getX();
        double dy = cibleY - vehicule.getY();
        double distance = Math.hypot(dx, dy);
        
        // Calcul de l'angle désiré (direction vers le centre de la cellule)
        double targetAngle = Math.toDegrees(Math.atan2(dy, dx));
        double currentAngle = vehicule.getAngle();
        // Normalisation de la différence entre -180° et 180°
        double angleDiff = ((targetAngle - currentAngle + 180) % 360) - 180;
        
        // Gestion de la rotation pour un virage (par exemple de 90°)
        double toleranceAngle = 3; // tolérance d'alignement en degrés
        if(Math.abs(angleDiff) > toleranceAngle){
            // Rotation incrémentale
            double rotationStep = 5; // rotation de 5° par tick (ajustable)
            if(angleDiff > 0){
                currentAngle += Math.min(rotationStep, angleDiff);
            } else {
                currentAngle -= Math.min(rotationStep, Math.abs(angleDiff));
            }
            vehicule.tourner(currentAngle);
            // On attend que le véhicule soit bien orienté avant d'avancer
            return;
        }
        
        // Une fois orienté correctement (même si cela nécessite un virage de 90°), on avance vers le centre de la cellule
        if(distance < 5){
            // La position est considérée comme alignée sur la cellule
            vehicule.setPosition(cibleX, cibleY);
            cheminIndex++;
        } else {
            double step = Math.min(2, distance); // déplacement progressif (2 pixels max par tick)
            double newX = vehicule.getX() + step * Math.cos(Math.toRadians(vehicule.getAngle()));
            double newY = vehicule.getY() + step * Math.sin(Math.toRadians(vehicule.getAngle()));
            vehicule.setPosition(newX, newY);
            if(vehicule.detecCollision(view.getObstacles())){
                // Annuler le déplacement en cas de collision
                vehicule.setPosition(vehicule.getX() - step * Math.cos(Math.toRadians(vehicule.getAngle())),
                                    vehicule.getY() - step * Math.sin(Math.toRadians(vehicule.getAngle())));
            }
        }
    }

    

}