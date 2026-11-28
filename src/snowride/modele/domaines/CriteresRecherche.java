package snowride.modele.domaines;

import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.Remontee;
import snowride.modele.TronconPiste;
import snowride.modele.TypeRemontee;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class CriteresRecherche {
    private final Critere critere;
    private Niveau niveauMax = Niveau.NOIRE;
    private final Set<TypeRemontee> typesExclus = EnumSet.noneOf(TypeRemontee.class);
    private final Set<Installation> installationsEvitees = new HashSet<>();


    public CriteresRecherche(Critere critere) {
        if (critere == null) {
            throw new IllegalArgumentException("Un critère de recherche est obligatoire");
        }
        this.critere = critere;
    }

    public Critere getCritere() {
        return critere;
    }

    public Niveau getNiveauMax() {
        return niveauMax;
    }


    public void setNiveauMax(Niveau niveauMax) {
        if (niveauMax == null) {
            throw new IllegalArgumentException("Le niveau maximal ne peut pas être absent");
        }
        this.niveauMax = niveauMax;
    }


    public void exclureType(TypeRemontee type) {
        typesExclus.add(type);
    }

    public Set<TypeRemontee> getTypesExclus() {
        return Collections.unmodifiableSet(typesExclus);
    }


    public void eviter(Installation installation) {
        installationsEvitees.add(installation);
    }

    public Set<Installation> getInstallationsEvitees() {
        return Collections.unmodifiableSet(installationsEvitees);
    }


    public boolean estAutorisee(Liaison l) {
        if (!l.estOuverte()) {
            return false;
        }
        if (l instanceof TronconPiste t) {
            return t.getNiveau().estAccessiblePour(niveauMax)
                    && !installationsEvitees.contains(t.getPiste());
        }
        if (l instanceof Remontee r) {
            return !typesExclus.contains(r.getType())
                    && !installationsEvitees.contains(r);
        }
        return true;
    }
}
