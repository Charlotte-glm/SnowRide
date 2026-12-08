package snowride.donnees;

import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.CategorieEquipement;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Niveau;
import snowride.modele.Piste;
import snowride.modele.TronconPiste;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TypeRemontee;

/**
 * Le petit domaine d'exemple écrit directement (5 points, 4 remontées, 7 pistes).
 * C'est celui chargé au lancement, et il sert aussi dans les tests.
 */
public final class DomaineExemple {
    // classe utilitaire : on ne crée pas d'objet
    private DomaineExemple() {

    }


    /** Construit et renvoie le domaine d'exemple complet. */
    public static DomaineSkiable creer() throws DonneesInvalidesException {
        DomaineSkiable d = new DomaineSkiable("Domaine d'exemple");

        // les points (sommets du graphe)
        Point v = new Point("V", "Village", 1200);
        Point c = new Point("C", "Les Chalets", 1500);
        Point p = new Point("P", "Plateau", 1800);
        Point l = new Point("L", "Col", 1900);
        Point s = new Point("S", "Sommet", 2400);
        d.ajouterPoint(v);
        d.ajouterPoint(c);
        d.ajouterPoint(p);
        d.ajouterPoint(l);
        d.ajouterPoint(s);

        // les remontées : départ en bas, arrivée en haut, capacité en skieurs/h
        d.ajouterLiaison(new Remontee("R1", "Télécabine du Village", v, p, TypeRemontee.TELECABINE, 1800, 8, 2000));
        d.ajouterLiaison(new Remontee("R2", "Télésiège du Sommet", p, s, TypeRemontee.TELESIEGE, 1400, 7, 1200));
        d.ajouterLiaison(new Remontee("R3", "Téléski du Col", c, l, TypeRemontee.TELESKI, 1200, 6, 600));
        d.ajouterLiaison(new Remontee("R4", "Télésiège des Chalets", v, c, TypeRemontee.TELESIEGE, 900, 5, 1500));


        // les pistes, puis leurs tronçons (ici un seul tronçon par piste)
        Piste p1 = new Piste("P1", "Rouge directe", Niveau.ROUGE);
        Piste p2 = new Piste("P2", "Verte des Chalets", Niveau.VERTE);
        Piste p3 = new Piste("P3", "Bleue du Lac", Niveau.BLEUE);
        Piste p4 = new Piste("P4", "Noire du Sommet", Niveau.NOIRE);
        Piste p5 = new Piste("P5", "Rouge des Crêtes", Niveau.ROUGE);
        Piste p6 = new Piste("P6", "Bleue du Sommet", Niveau.BLEUE);
        Piste p7 = new Piste("P7", "Bleue du Col", Niveau.BLEUE);

        d.ajouterPiste(p1);
        d.ajouterPiste(p2);
        d.ajouterPiste(p3);
        d.ajouterPiste(p4);
        d.ajouterPiste(p5);
        d.ajouterPiste(p6);
        d.ajouterPiste(p7);

        d.ajouterLiaison(new TronconPiste("P1-1", p1, p, v, 2500, 5));
        d.ajouterLiaison(new TronconPiste("P2-1", p2, p, c, 2200, 7));
        d.ajouterLiaison(new TronconPiste("P3-1", p3, c, v, 1500, 4));
        d.ajouterLiaison(new TronconPiste("P4-1", p4, s, p, 1600, 4));
        d.ajouterLiaison(new TronconPiste("P5-1", p5, s, p, 2400, 6));
        d.ajouterLiaison(new TronconPiste("P6-1", p6, s, l, 2000, 5));
        d.ajouterLiaison(new TronconPiste("P7-1", p7, l, c, 1800, 4));


        // les équipements rattachés aux points
        d.ajouterEquipement(new Equipement("E1", "Salle hors-sac du Village", CategorieEquipement.SALLE_HORS_SAC, v));
        d.ajouterEquipement(new Equipement("E2", "Sanitaires du Village", CategorieEquipement.SANITAIRES, v));
        d.ajouterEquipement(new Equipement("E3", "Restaurant du Plateau", CategorieEquipement.RESTAURANT, p));

        return d;
    }
}