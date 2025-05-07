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
        // Récupérer la meilleure place accessible
        Rectangle parking = selectMeilleurParking();
        if (parking == null) {
            System.out.println("Aucune place de parking accessible trouvée.");
            return;
        }
        
        int centreX = parking.x + parking.width / 2;
        int centreY = parking.y + parking.height / 2;
        int arriveeX = centreX / CELL_SIZE;
        int arriveeY = centreY / CELL_SIZE;
        
        int[][] grilleInt = view.grillage();
        int lignes = grilleInt.length;
        int colonnes = grilleInt[0].length;
        boolean[][] grilleBool = new boolean[lignes][colonnes];
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                grilleBool[i][j] = (grilleInt[i][j] == 1);
            }
        }
        
        int largeurVoiture = (int) Math.ceil(vehicule.getLongueur() / (double) CELL_SIZE);
        int hauteurVoiture = (int) Math.ceil(vehicule.getLargeur() / (double) CELL_SIZE);
        boolean[][] grilleElargie = AStar.elargirObstacles(grilleBool, largeurVoiture, hauteurVoiture);
        
        double decalage = vehicule.getLongueur() / 2.0;
        double frontX = vehicule.getX() + decalage * Math.cos(Math.toRadians(vehicule.getAngle()));
        double frontY = vehicule.getY() + decalage * Math.sin(Math.toRadians(vehicule.getAngle()));
        int departX = (int) (frontX / CELL_SIZE);
        int departY = (int) (frontY / CELL_SIZE);

        List<Node> path = AStar.chemin(grilleElargie, departX, departY, arriveeX, arriveeY);
        if (path.isEmpty()) {
            System.out.println("Pas de chemin trouvé vers la meilleure place.");
            this.cheminPlanifie = null;
        } else {
            // Optionnel : lisser le chemin avec Catmull-Rom si vous le souhaitez
            List<Point2D.Double> rawPath = new ArrayList<>();
            for (Node node : path) {
                double x = node.x * CELL_SIZE + CELL_SIZE / 2.0;
                double y = node.y * CELL_SIZE + CELL_SIZE / 2.0;
                rawPath.add(new Point2D.Double(x, y));
            }
            List<Point2D.Double> smoothPath = CatmullRoomSpline.interpolation(rawPath, 10);
            view.setCheminPlanifieS(smoothPath);
            this.cheminPlanifie = path;
            cheminIndex = 0;
            System.out.println("Chemin trouvé vers la meilleure place (lissé).");
        }
        
        if (temps == null || !temps.isRunning()) {
            startTimer();
        }
    }

    private Rectangle selectMeilleurParking() {
        // On récupère la liste des places de parking depuis la vue.
        Rectangle[] places = view.getPlacesDeParking(); 
        if (places == null || places.length == 0) {
            return null;
        }
        
        // Récupérer la grille et la convertir en booléen
        int[][] grilleInt = view.grillage();
        int lignes = grilleInt.length;
        int colonnes = grilleInt[0].length;
        boolean[][] grilleBool = new boolean[lignes][colonnes];
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                grilleBool[i][j] = (grilleInt[i][j] == 1);
            }
        }
        
        // Élargir les obstacles selon la taille de la voiture
        int largeurVoiture = (int) Math.ceil(vehicule.getLongueur() / (double) CELL_SIZE);
        int hauteurVoiture = (int) Math.ceil(vehicule.getLargeur() / (double) CELL_SIZE);
        boolean[][] grilleElargie = AStar.elargirObstacles(grilleBool, largeurVoiture, hauteurVoiture);
        
        // Calculer la position de départ (avant du véhicule)
        double decalage = vehicule.getLongueur() / 2.0;
        double frontX = vehicule.getX() + decalage * Math.cos(Math.toRadians(vehicule.getAngle()));
        double frontY = vehicule.getY() + decalage * Math.sin(Math.toRadians(vehicule.getAngle()));
        int departX = (int) (frontX / CELL_SIZE);
        int departY = (int) (frontY / CELL_SIZE);
        
        Rectangle best = null;
        int bestCost = Integer.MAX_VALUE;
        
        // Pour chaque place, calculer le chemin et conserver celle dont le coût est le plus faible.
        for (Rectangle r : places) {
            int centreX = r.x + r.width / 2;
            int centreY = r.y + r.height / 2;
            int arriveeX = centreX / CELL_SIZE;
            int arriveeY = centreY / CELL_SIZE;
            List<Node> path = AStar.chemin(grilleElargie, departX, departY, arriveeX, arriveeY);
            if (!path.isEmpty() && path.size() < bestCost) {
                bestCost = path.size();
                best = r;
            }
        }
        return best;
    }

    private void suivreChemin() {
        if (cheminIndex >= cheminPlanifie.size()) { // Chemin terminé
            cheminPlanifie = null;
            return;
        }
        
        // Récupération de la cellule cible et conversion en coordonnées (centre)
        Node etape = cheminPlanifie.get(cheminIndex);
        int cibleX = etape.x * CELL_SIZE + CELL_SIZE / 2;
        int cibleY = etape.y * CELL_SIZE + CELL_SIZE / 2;
        
        // Calcul du vecteur vers le centre de la cellule et de la distance
        double dx = cibleX - vehicule.getX();
        double dy = cibleY - vehicule.getY();
        double distance = Math.hypot(dx, dy);
        
        // Calcul de l'angle désiré (direction vers le centre de la cellule)
        double targetAngle = Math.toDegrees(Math.atan2(dy, dx));
        double currentAngle = vehicule.getAngle();
        // Normaliser la différence d'angle entre -180° et 180°
        double angleDiff = ((targetAngle - currentAngle + 180) % 360) - 180;
        
        // Si la déviation est trop grande, tourner progressivement
        double toleranceAngle = 3; // Tolérance en degrés
        double rotationStep = 5;   // Pas de rotation par tick
        if (Math.abs(angleDiff) > toleranceAngle) {
            if (angleDiff > 0) {
                currentAngle += Math.min(rotationStep, angleDiff);
            } else {
                currentAngle -= Math.min(rotationStep, Math.abs(angleDiff));
            }
            vehicule.tourner(currentAngle);
        }
        
        // Déterminer la vitesse en fonction de l'angle (plus faible en virage)
        double step = (Math.abs(angleDiff) > toleranceAngle) ? 1 : Math.min(2, distance);
        
        // Utiliser l'angle mis à jour pour avancer en simultané
        double newX = vehicule.getX() + step * Math.cos(Math.toRadians(currentAngle));
        double newY = vehicule.getY() + step * Math.sin(Math.toRadians(currentAngle));
        vehicule.setPosition(newX, newY);
        
        // Si le véhicule est très proche de la cible, passer au point suivant
        if (distance < 5) {
            vehicule.setPosition(cibleX, cibleY);
            cheminIndex++;
        } else {
            // En cas de collision, annuler le déplacement
            if (vehicule.detecCollision(view.getObstacles())) {
                vehicule.setPosition(vehicule.getX() - step * Math.cos(Math.toRadians(currentAngle)),
                                       vehicule.getY() - step * Math.sin(Math.toRadians(currentAngle)));
            }
        }
    }

    

}