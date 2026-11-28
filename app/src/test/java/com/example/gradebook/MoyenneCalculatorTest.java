package com.example.gradebook;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.model.TypeNote;
import com.example.gradebook.util.MoyenneCalculator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MoyenneCalculatorTest {

    private static Note note(String etudiantId, String matiereId, double valeur) {
        return new Note("", etudiantId, matiereId, TypeNote.DS, valeur, null);
    }

    private final List<Matiere> matieres = Arrays.asList(
            new Matiere("m1", "Maths", 3.0),
            new Matiere("m2", "Physique", 2.0));

    @Test
    public void testCalculMoyenneMatiereSimple() {
        List<Note> notes = Arrays.asList(note("e1", "m1", 14), note("e1", "m1", 16));
        assertEquals(15.0, MoyenneCalculator.calculerMoyenneMatiere(notes), 0.01);
    }

    @Test
    public void testCalculMoyenneMatiereVide() {
        assertNull(MoyenneCalculator.calculerMoyenneMatiere(new ArrayList<Note>()));
    }

    @Test
    public void testCalculMoyenneGeneralePonderee() {
        List<Note> notes = Arrays.asList(note("e1", "m1", 10), note("e1", "m2", 15));
        assertEquals(12.0, MoyenneCalculator.calculerMoyenneGenerale(notes, matieres), 0.01);
    }

    @Test
    public void testMoyenneGeneraleIgnoreLesMatieresSansNote() {
        List<Note> notes = Arrays.asList(note("e1", "m2", 15));
        assertEquals(15.0, MoyenneCalculator.calculerMoyenneGenerale(notes, matieres), 0.01);
        assertNull(MoyenneCalculator.calculerMoyenneGenerale(new ArrayList<Note>(), matieres));
    }

    @Test
    public void testStatistiquesDeClasse() {
        List<Note> notes = Arrays.asList(
                note("e1", "m1", 10), note("e1", "m2", 15),
                note("e2", "m1", 8));
        // e1 : 12, e2 : 8
        assertEquals(10.0, MoyenneCalculator.calculerMoyenneClasse(notes, matieres), 0.01);
        assertEquals(15.0, MoyenneCalculator.meilleureNote(notes), 0.01);
        assertEquals(8.0, MoyenneCalculator.plusFaibleNote(notes), 0.01);
    }

    @Test
    public void testStatistiquesSansNote() {
        List<Note> aucune = new ArrayList<>();
        assertNull(MoyenneCalculator.calculerMoyenneClasse(aucune, matieres));
        assertNull(MoyenneCalculator.meilleureNote(aucune));
        assertNull(MoyenneCalculator.plusFaibleNote(aucune));
    }

    @Test
    public void testArrondiADeuxDecimales() {
        assertEquals(13.33, MoyenneCalculator.arrondir(40.0 / 3), 0.0001);
    }

    @Test
    public void testMentionAdmisEtAjourne() {
        assertEquals("Admis", MoyenneCalculator.obtenirMention(10.0));
        assertEquals("Admis", MoyenneCalculator.obtenirMention(14.5));
        assertEquals("Ajourné", MoyenneCalculator.obtenirMention(9.99));
        assertEquals("Non évalué", MoyenneCalculator.obtenirMention(null));
    }
}
