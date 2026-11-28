package com.example.gradebook.util;

import com.example.gradebook.model.Etudiant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EtudiantFusion {

    /**
     * Liste des étudiants = toutes les fiches de la collection "etudiants"
     * + les comptes de rôle ETUDIANT qui n'ont pas encore de fiche,
     * triés par nom puis prénom.
     */
    public static List<Etudiant> fusionner(List<Etudiant> fiches, List<Etudiant> comptes) {
        Map<String, Etudiant> fusion = new LinkedHashMap<>();

        // 1. Les fiches présentes dans la collection "etudiants"
        for (Etudiant fiche : fiches) {
            String uid = fiche.getUid();
            boolean aUnCompte = uid != null && !uid.trim().isEmpty();
            fusion.put(aUnCompte ? uid : fiche.getId(), fiche);
        }

        // 2. Les comptes ETUDIANT qui n'ont pas encore de fiche
        for (Etudiant compte : comptes) {
            if (!contientCompte(fusion, compte.getUid())) {
                fusion.put(compte.getUid(), compte);
            }
        }

        List<Etudiant> resultat = new ArrayList<>(fusion.values());
        Collections.sort(resultat, new Comparator<Etudiant>() {
            @Override
            public int compare(Etudiant a, Etudiant b) {
                int parNom = minuscules(a.getNom()).compareTo(minuscules(b.getNom()));
                if (parNom != 0) {
                    return parNom;
                }
                return minuscules(a.getPrenom()).compareTo(minuscules(b.getPrenom()));
            }
        });
        return resultat;
    }

    /** Filtre par nom, prénom, numéro ou classe. Un texte vide garde tout. */
    public static List<Etudiant> rechercher(List<Etudiant> etudiants, String texte) {
        if (texte.trim().isEmpty()) {
            return new ArrayList<>(etudiants);
        }
        String recherche = minuscules(texte);
        List<Etudiant> resultat = new ArrayList<>();
        for (Etudiant e : etudiants) {
            if (minuscules(e.getNom()).contains(recherche)
                    || minuscules(e.getPrenom()).contains(recherche)
                    || minuscules(e.getNumeroEtudiant()).contains(recherche)
                    || minuscules(e.getClasse()).contains(recherche)) {
                resultat.add(e);
            }
        }
        return resultat;
    }

    private static boolean contientCompte(Map<String, Etudiant> fusion, String uid) {
        for (Etudiant e : fusion.values()) {
            if (uid.equals(e.getUid()) || uid.equals(e.getId())) {
                return true;
            }
        }
        return false;
    }

    private static String minuscules(String texte) {
        return texte.toLowerCase(Locale.ROOT);
    }
}
