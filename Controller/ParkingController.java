package Controller;

import Model.Vehicule;
import View.ParkingView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.Timer;

import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import Util.AStar;
import Util.AStar.*;
import java.util.List;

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
                if(e.getKeyCode() == KeyEvent.VK_S){
                    planifierChemin();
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

    private void startTimer() {
        temps = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                majMouv();
            }
        });
        temps.start();
    }

   /* private void affichergrille(int [][] grille){
        for(int i=0; i<grille.length; i++){
            for(int j=0; j<grille[0].length; j++){
                System.out.print(grille[i][j] + " ");
            }
            System.out.println();
        }
    }
    */

    private void planifierChemin(){
        int [][] grilleInt = view.grillage();
        //affichergrille(grilleInt);
        int lignes = grilleInt.length;
        int colonnes = grilleInt[0].length;

        boolean[][] grilleBool = new boolean[lignes][colonnes];
        for(int i=0; i<lignes; i++){
            for(int j=0; j<colonnes; j++){
                grilleBool[i][j] = (grilleInt[i][j] == 1);
            }
        } 

        int departX = (int) vehicule.getX() / CELL_SIZE;
        int departY = (int) vehicule.getY() / CELL_SIZE;

        Rectangle parking = view.getParkingDisponible();
        int centreX = parking.x + parking.width / 2;
        int centreY = parking.y + parking.height / 2;
        int arriveeX = centreX / CELL_SIZE;
        int arriveeY = centreY / CELL_SIZE;

        List<Node> cheminPlanifie = AStar.chemin(grilleBool, departX, departY, arriveeX, arriveeY);
        if(cheminPlanifie.isEmpty()){
            System.out.println("Pas de chemin trouvé");
            cheminPlanifie = null;
        } else {
            this.cheminPlanifie = cheminPlanifie;
            cheminIndex = 0;
            System.out.println("Chemin trouvé");
            view.setCheminPlanifie(this.cheminPlanifie);
        }
    }

    private void suivreChemin(){
        if(cheminIndex >= cheminPlanifie.size()){
            // Chemin terminé
            cheminPlanifie = null;
            return;
        }
    
        // Récupération de l'étape actuelle
        Node etape = cheminPlanifie.get(cheminIndex);
        // Conversion des indices de grille en coordonnées
        int cibleX = etape.x * CELL_SIZE + CELL_SIZE / 2;
        int cibleY = etape.y * CELL_SIZE + CELL_SIZE / 2;
    
        // Calcul des distances
        double dx = cibleX - vehicule.getX();
        double dy = cibleY - vehicule.getY();
        double distance = Math.hypot(dx, dy);
    
        // Si le véhicule est proche de la cellule cible, passer à l'étape suivante
        if(distance < 5){
            cheminIndex++;
        } else {
            // Déplacer le véhicule directement vers la cible
            double stepX = dx / distance;
            double stepY = dy / distance;
            double newX = vehicule.getX() + stepX;
            double newY = vehicule.getY() + stepY;

            // Vérifier les collisions avec les obstacles
            vehicule.setPosition(newX, newY);
            if(vehicule.detecCollision(view.getObstacles())){
                // Annuler le déplacement en cas de collision
                vehicule.setPosition(vehicule.getX() - stepX, vehicule.getY() - stepY);
            }
        }
    }
}