package com.example.gradebook;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.gradebook.util.Validators;

import org.junit.Test;

public class ValidatorsTest {

    @Test
    public void testNoteEntre0Et20() {
        assertTrue(Validators.isValidNote("0"));
        assertTrue(Validators.isValidNote("12.5"));
        assertTrue(Validators.isValidNote("20"));
        assertFalse(Validators.isValidNote("-1"));
        assertFalse(Validators.isValidNote("20.01"));
        assertFalse(Validators.isValidNote(""));
        assertFalse(Validators.isValidNote("12,5"));
        assertFalse(Validators.isValidNote("NaN"));
    }

    @Test
    public void testCoefficientPositif() {
        assertTrue(Validators.isValidCoefficient("1.5"));
        assertFalse(Validators.isValidCoefficient("0"));
        assertFalse(Validators.isValidCoefficient("-2"));
        assertFalse(Validators.isValidCoefficient("abc"));
        assertFalse(Validators.isValidCoefficient("Infinity"));
    }

    @Test
    public void testEmail() {
        assertTrue(Validators.isValidEmail(" prof@ecole.tn "));
        assertFalse(Validators.isValidEmail("prof@ecole"));
        assertFalse(Validators.isValidEmail("prof.ecole.tn"));
    }

    @Test
    public void testChampsNonVides() {
        assertTrue(Validators.isNotEmpty("a", "b"));
        assertFalse(Validators.isNotEmpty("a", "   "));
    }
}
