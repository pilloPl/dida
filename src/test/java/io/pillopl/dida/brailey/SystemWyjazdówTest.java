package io.pillopl.dida.brailey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SystemWyjazdówTest {

    private SystemWyjazdów system;
    private Użytkownik użytkownik;

    @BeforeEach
    void setUp() {
        system = new SystemWyjazdów();
        użytkownik = system.dodajUżytkownika("Janek");
    }

    @Test
    void testDodawanieWyjazdu() {
        Wyjazd wyjazd = system.stwórzWyjazd("Wyjazd do Włoch", "Rzym", "Włochy", 5);
        assertNotNull(wyjazd);
        assertEquals("Wyjazd do Włoch", wyjazd.getNazwa());
        assertEquals(5, wyjazd.getPojemnosc());
    }

    @Test
    void testZapisNaWyjazd() {
        Wyjazd wyjazd = system.stwórzWyjazd("Wyjazd do Włoch", "Rzym", "Włochy", 1);
        system.zapiszUczestnikaNaWyjazd(użytkownik, wyjazd);
        assertEquals(1, wyjazd.liczbaUczestników());
    }

    @Test
    void testZapisNaPełnyWyjazd() {
        Wyjazd wyjazd = system.stwórzWyjazd("Wyjazd do Włoch", "Rzym", "Włochy", 1);
        system.zapiszUczestnikaNaWyjazd(użytkownik, wyjazd);
        Użytkownik nowyUżytkownik = system.dodajUżytkownika("DIDA");
        boolean rezultat = system.zapiszUczestnikaNaWyjazd(nowyUżytkownik, wyjazd);
        assertFalse(rezultat);
    }
}