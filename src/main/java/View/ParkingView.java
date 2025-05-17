package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import Controller.ParkingController;
import Model.Vehicule;
import Util.HybridAStar.Node;

/**
 * Vue principale du simulateur de parking.
 * Cette classe étend {@code JFrame} et affiche l'environnement de stationnement,
 * comprenant la grille, le véhicule, les obstacles, les places de parking ainsi que
 * le chemin planifié calculé par l'algorithme Hybrid A*.
 * Un panneau de contrôle avec deux boutons (« Se garer » et « Reprendre le contrôle »)
 * permet de passer en mode autonome ou manuel.
 *
 */
public class ParkingView extends JFrame {
    
    private JPanel panel;
    private Vehicule vehicule;
    private BufferedImage voitureImg;
    // Obstacle
    private Rectangle[] obstacles;
    private Rectangle[] placesDeParking;

    private List<Node> cheminPlanifie;
    private List<java.awt.geom.Point2D.Double> pathS;

    private ParkingController controller;

    public final int tailleCell = 20;
    

    /**
     * Renvoie le tableau des obstacles.
     *
     * @return un tableau de {@code Rectangle} représentant les obstacles.
     */
    public Rectangle[] getObstacles() {
        return obstacles;
    }

    /**
     * Renvoie le tableau des places de parking.
     *
     * @return un tableau de {@code Rectangle} représentant les places de parking.
     */
    public Rectangle[] getPlacesDeParking() {
        return placesDeParking;
    }

    /**
     * Construit la vue principale du simulateur de parking.
     * 
     * Charge l'image du véhicule, initialise la frame, les composants, l'environnement,
     * ajoute le panel principal et le panneau de contrôle, puis crée le contrôleur associé.
     * 
     */
    public ParkingView() {
        try {
            voitureImg = ImageIO.read(
              getClass().getResource("/images/voiture.png")
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
        initialisationFrame();
        initialisationComponent();
        environnementReel();
        // Ajout boutons en bas à droite
        add(panel, BorderLayout.CENTER);
        initControlPanel();
        this.controller = new ParkingController(this, vehicule);
        setVisible(true);
    }

    /**
     * Définit le chemin planifié calculé en interne (appelé depuis le contrôleur).
     *
     * @param chemin une liste de {@code Node} représentant le chemin planifié.
     */  
    public void setCheminPlanifie(List<Node> chemin) {
        this.cheminPlanifie = chemin;
    }

    /**
     * Initialise les paramètres de la frame (titre, fermeture, taille maximale, position, etc.).
     */
    private void initialisationFrame() {
        setTitle("Simulateur Parking");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /**
     * Initialise le panneau principal de la vue.
     * 
     * Le panneau est un JPanel personnalisé qui dessine l'environnement de stationnement,
     * y compris le véhicule, les places de parking, les obstacles et la grille.
     */
    private void initialisationComponent() {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Dessiner les places de parking
                for(Rectangle place : placesDeParking) {
                    g2d.setColor(Color.gray);
                    g2d.fillRect(place.x, place.y, place.width, place.height);
                }

                // Dessiner le véhicule
                //g2d.setColor(Color.);
                if (voitureImg != null) {
                    AffineTransform old = g2d.getTransform();
                    g2d.translate(vehicule.getX(), vehicule.getY());
                    g2d.rotate(Math.toRadians(vehicule.getAngle()));
                    // dessine l’image à sa taille réelle ou redimensionnée
                    int w = 60;
                    int h = 40;
                    g2d.drawImage(voitureImg, -w/2, -h/2, w, h, null);
                    g2d.setTransform(old);
                }
                
                // Sauvegarder la transformation actuelle
                AffineTransform oldTransform = g2d.getTransform();

                // Positionner et orienter le véhicule
                g2d.translate(vehicule.getX(), vehicule.getY());
                g2d.rotate(Math.toRadians(vehicule.getAngle()));
                //g2d.fillRect(-25, -15, 50, 30); // Carrosserie centrée
        
                // Roues arrière (fixes)
                g2d.setColor(Color.RED);
                g2d.fillRect(-25, -15, 10, 5);  // Roue arrière gauche 
                g2d.fillRect(-25, 10, 10, 5);   // Roue arrière droite 

                // Dessiner les roues avant (avec rotation pour le braquage)
                // Positionner la roue avant gauche
                AffineTransform transformFrontLeft = g2d.getTransform();
                g2d.translate(15, -15); // Ajustement : positionnement légèrement en retrait
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(transformFrontLeft);

                // Positionner la roue avant droite
                AffineTransform transformFrontRight = g2d.getTransform();
                g2d.translate(15, 10); // Ajustement : positionnement légèrement en retrait
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(transformFrontRight);

                // Restaurer la transformation d'origine
                g2d.setTransform(oldTransform);

                // Dessiner les obstacles 
                for (Rectangle obstacle : obstacles) {
                    if(vehicule .estVisible(obstacle)){
                        g2d.setColor(Color.RED);
                    } else {
                        g2d.setColor(new Color(100, 0, 0, 100)); // Rouge semi-transparent
                    }
                    g2d.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
                }

                if (cheminPlanifie != null && !cheminPlanifie.isEmpty()) {
                    g2d.setColor(new Color(255, 255, 255, 200)); // Blanc semi-transparent
                    // Dessiner les points du chemin
                    for (Node n : cheminPlanifie) {
                        int x = n.x * tailleCell + tailleCell / 4;
                        int y = n.y * tailleCell + tailleCell / 4;
                        g2d.fillOval(x, y, tailleCell / 2, tailleCell / 2);
                    }
                    // Relier les points par des lignes
                    for (int i = 1; i < cheminPlanifie.size(); i++) {
                        int x1 = cheminPlanifie.get(i - 1).x * tailleCell + tailleCell / 2;
                        int y1 = cheminPlanifie.get(i - 1).y * tailleCell + tailleCell / 2;
                        int x2 = cheminPlanifie.get(i).x * tailleCell + tailleCell / 2;
                        int y2 = cheminPlanifie.get(i).y * tailleCell + tailleCell / 2;
                        g2d.drawLine(x1, y1, x2, y2);
                    }
                }
            }
        };
        panel.setFocusable(true);  // Permettre au panel de recevoir le focus
        panel.requestFocusInWindow();

        // Position initiale du véhicule (par exemple, au centre de l'écran)
        vehicule = new Vehicule(250, 400, 0);
    }
    
    /**
     * Ajoute un {@code KeyAdapter} à la vue pour gérer les déplacements manuels.
     *
     * @param adapter l'adaptateur de touches à ajouter
     */
    public void deplacements(KeyAdapter adapter) {
        super.addKeyListener(adapter);
    }

    /**
     * Initialise l'environnement réel avec les places de parking et les obstacles.
     * Les places de parking et obstacles sont définis ici avec leurs dimensions et
     * positions réalistes.    
     */
    private void environnementReel() {
        // Création de plusieurs places de parking réalistes avec les dimensions d'origine
        placesDeParking = new Rectangle[]{
            new Rectangle(170, 160, 35, 60),   
            new Rectangle(170, 230, 35, 60),   
            new Rectangle(320, 70, 60, 35),    
            new Rectangle(400, 70, 60, 35),
            new Rectangle(240, 460, 60, 35),   
            new Rectangle(520, 460, 60, 35),   
            new Rectangle(660, 260, 35, 60),
            new Rectangle(660, 330, 35, 60),
            
           
        };
        // Définition d'obstacles réalistes et variés, disposés de façon un peu aléatoire tout en laissant des passages
        obstacles = new Rectangle[]{
            new Rectangle(50, 50, 20, 500),  

            new Rectangle(300, 200, 20, 100), 
            new Rectangle(400, 200, 20, 100), 

            new Rectangle(100, 100, 50, 50), 
            new Rectangle(650, 100, 50, 50),  
            new Rectangle(100, 450, 50, 50),  
            new Rectangle(650, 450, 50, 50),  

            new Rectangle(200, 300, 40, 40), 
            new Rectangle(500, 300, 40, 40),  
            new Rectangle(350, 400, 100, 20), 
            new Rectangle(250, 150, 20, 100), 
            new Rectangle(450, 150, 20, 100), 
            new Rectangle(300, 500, 200, 10), 
            new Rectangle(300, 50, 200, 10),  

            new Rectangle(800, 50, 20, 500)
        };
        
    }

/**
     * Génère et retourne la grille utilisée par les algorithmes de recherche de chemin.
     * La grille est construite à partir des dimensions de la vue, avec chaque cellule
     * de taille {@code tailleCell}. Une cellule intersectant un obstacle se voit attribuer
     * la valeur 1.
     *
     * @return un tableau 2D d'entiers représentant la grille (1 = obstacle, 0 = libre)
     */    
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

    /**
     * Trace la grille sur le panneau, avec des lignes semi-transparentes.
     *
     * @param g2d l'objet {@code Graphics2D} utilisé pour le dessin
     */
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

    /**
     * Renvoie la place de parking la plus proche du véhicule.
     * La distance est calculée par rapport au centre de chaque place.
     *
     * @return un {@code Rectangle} correspondant à la place de parking la plus proche,
     *         ou {@code null} s'il n'y a aucune place disponible.
     */
    public Rectangle getParkingDisponible() {
        if (placesDeParking == null || placesDeParking.length == 0) {
            return null; // Aucune place disponible
        }
        Rectangle placeProche = null;
        double distanceMin = Double.MAX_VALUE;

        for (Rectangle place : placesDeParking) {
            // Calculer la distance entre le véhicule et le centre de la place
            double centrePlaceX = place.getX() + place.getWidth() / 2;
            double centrePlaceY = place.getY() + place.getHeight() / 2;
            double distance = Math.hypot(vehicule.getX() - centrePlaceX, vehicule.getY() - centrePlaceY);

            // Mettre à jour la place la plus proche si une distance plus petite est trouvée
            if (distance < distanceMin) {
                distanceMin = distance;
                placeProche = place;
            }
        }
        return placeProche;
    }

    /**
     * Définit le chemin lissé (résultat d'une interpolation, par exemple Catmull-Rom) à afficher.
     *
     * @param chemin une liste de {@code Point2D.Double} représentant le chemin lissé
     */
    public void setCheminPlanifieS(List<Point2D.Double> chemin) {
        this.pathS = chemin;
        repaint();
    }

    /**
     * Initialise le panneau de contrôle (boutons) placé en bas de la fenêtre.
     * Deux boutons sont créés :
     * Se garer lance la planification du chemin via le contrôleur.
     * Reprendre le contrôle (affiché sur deux lignes) réactive le mode manuel.
     * Les boutons n'acceptent pas le focus afin de laisser le clavier contrôlé par la vue.
     */
    private void initControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        controlPanel.setOpaque(false);
        controlPanel.setFocusable(false);

        JButton btnSeGarer = new JButton("Se garer");
        JButton btnReprendre = new JButton("Prendre la main");
        btnReprendre.setText("<html>Reprendre<br>le contrôle</html>");

        btnSeGarer.setFocusable(false);
        btnReprendre.setFocusable(false);

        // Agrandir les boutons
        btnSeGarer.setPreferredSize(new Dimension(200, 60));
        btnReprendre.setPreferredSize(new Dimension(200, 60));

        // Texte en gros
        btnSeGarer.setFont(new Font("Arial", Font.BOLD, 24));
        btnReprendre.setFont(new Font("Arial", Font.BOLD, 24));

        // Actions liées au contrôleur
        btnSeGarer.addActionListener(e -> {
            if(controller != null) {
                controller.planifierChemin();
            }
            SwingUtilities.invokeLater(() -> ParkingView.this.requestFocusInWindow());
        });
        btnReprendre.addActionListener(e -> {
            if(controller != null) {
                controller.arreterAutonomie();
            }
            SwingUtilities.invokeLater(() -> ParkingView.this.requestFocusInWindow());
        });

        controlPanel.add(btnSeGarer);
        controlPanel.add(btnReprendre);
        getContentPane().add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Définit le contrôleur de la vue.
     *
     * @param ctrl le {@code ParkingController} à associer à cette vue
     */
    public void setControleur(ParkingController ctrl) {
        this.controller = ctrl;
    }
}