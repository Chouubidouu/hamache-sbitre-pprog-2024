package Controller;

import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import Model.Vehicule;
import Util.AStar;
import Util.CatmullRoomSpline;
import Util.HybridAStar;
import Util.HybridAStar.Node;
import View.ParkingView;

/**
 * Contrôleur de stationnement autonome.
 * Cette classe planifie et suit un chemin lissé entre la position actuelle du véhicule
 * et le centre d'une place de parking sélectionnée. Elle propose un mode manuel (via
 * l'utilisation des touches) et un mode automatique (basé sur l'algorithme Hybrid A* et
 * l'interpolation Catmull-Rom) pour guider le véhicule vers la place.
 * 
 */
public class ParkingController {
    private final ParkingView vue;
    private final Vehicule vehicule;
    private final int TAILLE_CASE;
    private final boolean[] touchesAppuyees = new boolean[256];
    private Timer minuteur;

    private List<Node> cheminPlanifie;
    private List<Point2D.Double> cheminLisse;
    private int indexChemin = 0;
    private int orientationPlace;
    private boolean phaseFinale = false;

    /**
     * Initialise le contrôleur avec la vue et le véhicule.
     * Le constructeur récupère la taille de cellule depuis la vue, installe les écouteurs
     * clavier et démarre le timer de mise à jour, puis associe ce contrôleur à la vue.
     *
     * @param vue      la vue du simulateur de parking.
     * @param vehicule le véhicule à contrôler.
     */
    public ParkingController(ParkingView vue, Vehicule vehicule) {
        this.vue = vue;
        this.vehicule = vehicule;
        // on récupère la constante de taille de cellule définie dans ParkingView
        this.TAILLE_CASE = vue.tailleCell;
        initialiserEcouteurs();
        demarrerMinuteur();
        vue.setControleur(this);
    }

    /**
     * Installe les écouteurs clavier pour les modes manuel et automatique.
     * Les touches A et S sont utilisées respectivement pour lancer la planification 
     * du chemin automatique et pour arrêter l'autonomie et revenir au mode manuel.
     */
    private void initialiserEcouteurs() {
        vue.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                touchesAppuyees[e.getKeyCode()] = true;
                if (e.getKeyCode() == KeyEvent.VK_A) planifierChemin();
                if (e.getKeyCode() == KeyEvent.VK_S) arreterAutonomie();
            }
            @Override public void keyReleased(KeyEvent e) {
                touchesAppuyees[e.getKeyCode()] = false;
                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    vehicule.redresserRoues();
                }
            }
        });
    }

    /**
     * Démarre la boucle de mise à jour des mouvements du véhicule.
     * Le timer se déclenche toutes les 20 millisecondes pour mettre à jour
     * le mouvement en mode manuel ou automatique.
     */
    private void demarrerMinuteur() {
        minuteur = new Timer(20, e -> mettreAJourMouvements());
        minuteur.start();
    }

    /**
     * Arrête le mode automatique et réinitialise le chemin planifié.
     * Cette méthode réinitialise les chemins planifiés et lissés, remet l'indice
     * d'itinéraire à zéro, réactive le contrôle manuel et demande un repaint.
     */
    public void arreterAutonomie() {
        cheminPlanifie = null;
        cheminLisse   = null;
        indexChemin   = 0;
        phaseFinale   = false;
        vue.setCheminPlanifie(null);
        vue.repaint();
        System.out.println("Arrêt de l'autonomie – contrôle manuel réactivé");
    }

    /**
     * Met à jour les mouvements du véhicule en mode manuel ou automatique.
     * En l'absence d'un chemin planifié, les commandes clavier permettent de déplacer
     * manuellement le véhicule (avancer, reculer, tourner). Sinon, le véhicule suit
     * le chemin lissé planifié.
     */
    private void mettreAJourMouvements() {
        boolean aBouge = false;

        // Mode manuel si pas de chemin auto en cours
        if (cheminPlanifie == null || cheminPlanifie.isEmpty()) {
            if (touchesAppuyees[KeyEvent.VK_UP] || touchesAppuyees[KeyEvent.VK_A]) {
                vehicule.avancer(5, vue.getObstacles()); aBouge = true;
            }
            if (touchesAppuyees[KeyEvent.VK_DOWN]) {
                vehicule.reculer(5, vue.getObstacles()); aBouge = true;
            }
            if (touchesAppuyees[KeyEvent.VK_LEFT] &&
               (touchesAppuyees[KeyEvent.VK_UP] || touchesAppuyees[KeyEvent.VK_DOWN])) {
                vehicule.tournerRouesAvant(-5); aBouge = true;
            }
            if (touchesAppuyees[KeyEvent.VK_RIGHT] &&
               (touchesAppuyees[KeyEvent.VK_UP] || touchesAppuyees[KeyEvent.VK_DOWN])) {
                vehicule.tournerRouesAvant(5); aBouge = true;
            }
        }

        // Mode auto : suivre le chemin lissé
        if (cheminLisse != null && indexChemin < cheminLisse.size()) {
            suivreChemin(); aBouge = true;
        }
        if (aBouge) {
            vue.repaint();
        }
    }

    /**
     * Planifie un chemin depuis la position actuelle du véhicule jusqu'au centre de la place de parking.
     * La méthode convertit d'abord la grille issue de la vue en tableau booléen et élargit les obstacles
     * en fonction de la taille du véhicule. Elle détermine ensuite la position de départ (à l'avant du véhicule)
     * et, pour chaque place de parking disponible, calcule le chemin via l'algorithme Hybrid A*.
     * Le chemin le plus court (en coût) est sélectionné, lissé avec une interpolation centripète de Catmull-Rom,
     * puis assigné à la vue.
     */
    public void planifierChemin() {
        int[][] grilleInt = vue.grillage();
        int lignes = grilleInt.length;
        int colonnes = grilleInt[0].length;

        // Convertir la grille en booléen
        boolean[][] grilleBool = new boolean[lignes][colonnes];
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                grilleBool[i][j] = (grilleInt[i][j] == 1);
            }
        }

        // Élargir les obstacles en fonction de la taille de la voiture
        int largeurVoiture = (int) Math.ceil(vehicule.getLongueur() / (double) TAILLE_CASE);
        int hauteurVoiture = (int) Math.ceil(vehicule.getLargeur() / (double) TAILLE_CASE);
        boolean[][] grilleElargie = AStar.elargirObstacles(grilleBool, largeurVoiture, hauteurVoiture);

        // Position de départ
        double decalage = vehicule.getLongueur() / 2.0;
        double frontX = vehicule.getX() + decalage * Math.cos(Math.toRadians(vehicule.getAngle()));
        double frontY = vehicule.getY() + decalage * Math.sin(Math.toRadians(vehicule.getAngle()));

        int departX = (int) (frontX / TAILLE_CASE);
        int departY = (int) (frontY / TAILLE_CASE);

        // Orientation de départ (en multiples de 45°)
        int stheta = (int) Math.round(vehicule.getAngle() / 45.0) % 8;

        // On teste chaque place et on choisit le meilleur chemin (coût minimal)
        Rectangle[] parkings = vue.getPlacesDeParking();
        List<Node> meilleurChemin = null;
        double meilleurCout = Double.MAX_VALUE;
        int meilleureOrientation = 0;

        for (Rectangle parking : parkings) {
            int centreX = parking.x + parking.width / 2;
            int centreY = parking.y + parking.height / 2;
            int arriveeX = centreX / TAILLE_CASE;
            int arriveeY = centreY / TAILLE_CASE;

            int orientationPlaceLocale = parking.width >= parking.height ? 0 : 90;
            int gtheta = orientationPlaceLocale / 45;

            List<Node> chemin = HybridAStar.chemin(
                grilleElargie,
                departX, departY, stheta,
                arriveeX, arriveeY, gtheta
            );
            if (chemin == null || chemin.isEmpty()) continue;

            // Calcul du coût du chemin (distance totale)
            double cout = 0;
            for (int i = 1; i < chemin.size(); i++) {
                Node a = chemin.get(i - 1);
                Node b = chemin.get(i);
                double dx = (b.x - a.x) * TAILLE_CASE;
                double dy = (b.y - a.y) * TAILLE_CASE;
                cout += Math.hypot(dx, dy);
            }

            if (cout < meilleurCout) {
                meilleurCout = cout;
                meilleurChemin = chemin;
                meilleureOrientation = orientationPlaceLocale;
            }
        }

        if (meilleurChemin == null) {
            System.out.println("Aucun chemin hybride trouvé vers une place.");
            cheminLisse = null;
            return;
        }

        // On retient le meilleur chemin et son orientation
        cheminPlanifie = meilleurChemin;
        orientationPlace = meilleureOrientation;

        // Conversion en rawPath + lissage spline
        List<Point2D.Double> rawPath = new ArrayList<>();
        for (Node hn : cheminPlanifie) {
            double x = hn.x * TAILLE_CASE + TAILLE_CASE / 2.0;
            double y = hn.y * TAILLE_CASE + TAILLE_CASE / 2.0;
            rawPath.add(new Point2D.Double(x, y));
        }
        cheminLisse = CatmullRoomSpline.interpolationCentripetal(rawPath, 10);
        indexChemin = 0;
        vue.setCheminPlanifie(cheminPlanifie);
        vue.repaint();
        System.out.println("Chemin hybride optimal sélectionné et lissé.");
    }

    /**
     * Suit le chemin planifié étape par étape pour guider le véhicule.
     * Si le véhicule se rapproche suffisamment du dernier point du chemin,
     * il finalise le stationnement en positionnant le véhicule au centre de la place
     * et en appliquant l'orientation finale. Sinon, il avance vers le point courant
     * du chemin en effectuant une rotation progressive.
     */
    private void suivreChemin(){

        if (cheminPlanifie == null || cheminPlanifie.isEmpty()) {
                return;
            }

        if (indexChemin >= cheminPlanifie.size()) {
            phaseFinale = true;
            return;
        }

        // 1) Si plus de points, on finalise le stationnement
        HybridAStar.Node last = cheminPlanifie.get(cheminPlanifie.size() - 1);
        double finalX = last.x * TAILLE_CASE + TAILLE_CASE / 2.0;
        double finalY = last.y * TAILLE_CASE + TAILLE_CASE / 2.0;
        double distFinal = Point2D.distance(vehicule.getX(), vehicule.getY(), finalX, finalY);
        if(distFinal < 4) {
            Rectangle parking = vue.getParkingDisponible();
            if (parking == null) {
                arreterAutonomie();
                return;
            }

            // Centre exact de la place
            double centreX = parking.getX() + parking.getWidth() / 2.0;
            double centreY = parking.getY() + parking.getHeight() / 2.0;

            // Appliquer orientation (0, 90, 180, 270)
            vehicule.tourner(orientationPlace);

            // Centrage sans décalage
            vehicule.setPosition(centreX, centreY);
            vehicule.redresserRoues();
            arreterAutonomie();

            return;
        }

                // Si je m'approche d'un point et quil me fait pas vrmt changé de direction je next
        while (indexChemin < cheminPlanifie.size() - 1) {
            Node n = cheminPlanifie.get(indexChemin);
            double cx = n.x * TAILLE_CASE + TAILLE_CASE / 2.0;
            double cy = n.y * TAILLE_CASE + TAILLE_CASE / 2.0;
            double d = Point2D.distance(cx, cy, vehicule.getX(), vehicule.getY());
            if (d < 8) {
                indexChemin++; // trop proche, on passe au suivant
            } else break;
        }

        // 2) Sinon, on suit le chemin comme avant…
        Node etape = cheminPlanifie.get(indexChemin);
        int cibleX = etape.x * TAILLE_CASE + TAILLE_CASE / 2;
        int cibleY = etape.y * TAILLE_CASE + TAILLE_CASE / 2;
        double dx = cibleX - vehicule.getX();
        double dy = cibleY - vehicule.getY();
        double distance = Math.hypot(dx, dy);

        // dès qu'on est proche de l'étape, on passe à la suivante
        if(distance < 5){
                   // seuil pour passer au suivant
            indexChemin++;
            return;
        }

        // rotation progressive
        double targetAngle = Math.toDegrees(Math.atan2(dy, dx));
        double currentAngle = vehicule.getAngle();
        double angleDiff = ((targetAngle - currentAngle + 540) % 360) - 180;
        double ratio = Math.min(1.0, Math.abs(angleDiff) / 45.0); // normalisé
        double easing = Math.sin(ratio * Math.PI / 2); // ease-out
        double rotationStep = easing * angleDiff * 0.2; // facteur d'ajustement
        double newAngle = currentAngle + rotationStep;
        vehicule.tourner(newAngle);


        // avancée
        double step = Math.min(2, distance);
        double newX = vehicule.getX() + step * Math.cos(Math.toRadians(currentAngle));
        double newY = vehicule.getY() + step * Math.sin(Math.toRadians(currentAngle));
        vehicule.setPosition(newX, newY);

        

    }

    

}