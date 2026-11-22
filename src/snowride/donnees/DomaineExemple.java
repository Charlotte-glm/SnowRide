package snowride.donnees;

import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.CategorieEquipement;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Niveau;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TypeRemontee;

public final class DomaineExemple {
    private DomaineExemple() {

    }


    public static DomaineSkiable creer() throws DonneesInvalidesException {
        DomaineSkiable d = new DomaineSkiable("Domaine d'exemple");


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


        d.ajouterLiaison(new Remontee("R1", "Télécabine du Village", v, p, TypeRemontee.TELECABINE, 1800, 8));
        d.ajouterLiaison(new Remontee("R2", "Télésiège du Sommet", p, s, TypeRemontee.TELESIEGE, 1400, 7));
        d.ajouterLiaison(new Remontee("R3", "Téléski du Col", c, l, TypeRemontee.TELESKI, 1200, 6));
        d.ajouterLiaison(new Remontee("R4", "Télésiège des Chalets", v, c, TypeRemontee.TELESIEGE, 900, 5));


        d.ajouterLiaison(new Piste("P1", "Rouge directe", p, v, Niveau.ROUGE, 2500, 5));
        d.ajouterLiaison(new Piste("P2", "Verte des Chalets", p, c, Niveau.VERTE, 2200, 7));
        d.ajouterLiaison(new Piste("P3", "Bleue du Lac", c, v, Niveau.BLEUE, 1500, 4));
        d.ajouterLiaison(new Piste("P4", "Noire du Sommet", s, p, Niveau.NOIRE, 1600, 4));
        d.ajouterLiaison(new Piste("P5", "Rouge des Crêtes", s, p, Niveau.ROUGE, 2400, 6));
        d.ajouterLiaison(new Piste("P6", "Bleue du Sommet", s, l, Niveau.BLEUE, 2000, 5));
        d.ajouterLiaison(new Piste("P7", "Bleue du Col", l, c, Niveau.BLEUE, 1800, 4));


        d.ajouterEquipement(new Equipement("E1", "Salle hors-sac du Village", CategorieEquipement.SALLE_HORS_SAC, v));
        d.ajouterEquipement(new Equipement("E2", "Sanitaires du Village", CategorieEquipement.SANITAIRES, v));
        d.ajouterEquipement(new Equipement("E3", "Restaurant du Plateau", CategorieEquipement.RESTAURANT, p));

        return d;
    }
}
