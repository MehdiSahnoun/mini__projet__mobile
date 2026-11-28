package com.example.gradebook;

import static org.junit.Assert.assertEquals;

import com.example.gradebook.model.Etudiant;
import com.example.gradebook.util.EtudiantFusion;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EtudiantFusionTest {

    private static Etudiant etudiant(String id, String nom, String prenom, String uid) {
        return new Etudiant(id, nom, prenom, "ET-" + id, "INFO-3A", uid);
    }

    @Test
    public void testCompteAvecFicheNApparaitQuUneFois() {
        List<Etudiant> fiches = Arrays.asList(etudiant("f1", "Alami", "Karim", "u1"));
        List<Etudiant> comptes = Arrays.asList(etudiant("u1", "Alami", "Karim", "u1"));

        List<Etudiant> resultat = EtudiantFusion.fusionner(fiches, comptes);

        assertEquals(1, resultat.size());
        assertEquals("f1", resultat.get(0).getId());
    }

    @Test
    public void testFicheSansUidReconnueParSonIdentifiant() {
        List<Etudiant> fiches = Arrays.asList(etudiant("u1", "Alami", "Karim", null));
        List<Etudiant> comptes = Arrays.asList(etudiant("u1", "Alami", "Karim", "u1"));

        assertEquals(1, EtudiantFusion.fusionner(fiches, comptes).size());
    }

    @Test
    public void testTriParNomPuisPrenomSansTenirCompteDeLaCasse() {
        List<Etudiant> fiches = Arrays.asList(
                etudiant("1", "trabelsi", "Amira", null),
                etudiant("2", "Benali", "Youssef", null));
        List<Etudiant> comptes = Arrays.asList(etudiant("3", "Benali", "amine", "3"));

        List<Etudiant> resultat = EtudiantFusion.fusionner(fiches, comptes);

        assertEquals("3", resultat.get(0).getId());
        assertEquals("2", resultat.get(1).getId());
        assertEquals("1", resultat.get(2).getId());
    }

    @Test
    public void testRecherche() {
        List<Etudiant> liste = Arrays.asList(
                etudiant("1", "Haddad", "Omar", null),
                etudiant("2", "Mansouri", "Sarah", null));

        assertEquals(2, EtudiantFusion.rechercher(liste, "  ").size());
        assertEquals(1, EtudiantFusion.rechercher(liste, "SARAH").size());
        assertEquals(1, EtudiantFusion.rechercher(liste, "et-1").size());
        assertEquals(2, EtudiantFusion.rechercher(liste, "info").size());
        assertEquals(new ArrayList<Etudiant>(), EtudiantFusion.rechercher(liste, "zzz"));
    }
}
