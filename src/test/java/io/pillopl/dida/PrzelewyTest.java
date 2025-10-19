package io.pillopl.dida;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


// Zakładamy, że klasy Użytkownik, Przelew, SystemUżytkowników i Poczekalnia są w tym samym pakiecie
class PrzelewyTest {

    private SystemUżytkowników system;
    private Poczekalnia poczekalnia;

    @BeforeEach
    void setUp() {
        system = new SystemUżytkowników();
        poczekalnia = new Poczekalnia();
    }

    @Test
    void testPojedynczyPrzelewMożliwyDoWykonania() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 100);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 50);

        // when
        Przelew przelew = new Przelew(brejli, kuba, 70);
        poczekalnia.dodaj(przelew);

        // then
        assertEquals(30, brejli.stanSrodkow());
        assertEquals(120, kuba.stanSrodkow());
    }

    @Test
    void testPojedynczyPrzelewNiewykonalny() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 20);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 50);

        // when
        Przelew przelew = new Przelew(brejli, kuba, 70);
        poczekalnia.dodaj(przelew);

        // then
        assertEquals(20, brejli.stanSrodkow());
        assertEquals(50, kuba.stanSrodkow());
        assertEquals(1, poczekalnia.liczbaPrzelewowWKolejce());
    }

    @Test
    void testBrakPętliWPrzetwarzaniuPoczekalni() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 10);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 0);
        Użytkownik dida = system.dodajUżytkownika("Dida", 0);

        poczekalnia.dodaj(new Przelew(brejli, kuba, 20));
        poczekalnia.dodaj(new Przelew(kuba, dida, 10));
        poczekalnia.dodaj(new Przelew(dida, brejli, 5));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(3, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(10, brejli.stanSrodkow());
        assertEquals(0, kuba.stanSrodkow());
        assertEquals(0, dida.stanSrodkow());
    }

    @Test
    void testCyklWPrzetwarzaniuPoczekalni() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 10);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 10);
        Użytkownik manias = system.dodajUżytkownika("Manias", 100);

        poczekalnia.dodaj(new Przelew(brejli, kuba, 11));
        poczekalnia.dodaj(new Przelew(kuba, manias, 11));
        poczekalnia.dodaj(new Przelew(manias, brejli, 101));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(0, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(100, brejli.stanSrodkow());
        assertEquals(10, kuba.stanSrodkow());
        assertEquals(10, manias.stanSrodkow());
    }

    @Test
    void testWielokrotnyUżytkownikWPrzelewachOczekujących() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 50);
        Użytkownik manias = system.dodajUżytkownika("Manias", 0);
        Użytkownik dida = system.dodajUżytkownika("Dida", 0);

        poczekalnia.dodaj(new Przelew(brejli, manias, 60));
        poczekalnia.dodaj(new Przelew(manias, brejli, 50));
        poczekalnia.dodaj(new Przelew(brejli, dida, 60));
        poczekalnia.dodaj(new Przelew(dida, brejli, 50));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(0, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(30, brejli.stanSrodkow());
        assertEquals(10, manias.stanSrodkow());
        assertEquals(10, dida.stanSrodkow());
    }

    @Test
    void testCyklZDebetem() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 0, -50);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 0);
        Użytkownik manias = system.dodajUżytkownika("Manias", 100);

        poczekalnia.dodaj(new Przelew(brejli, kuba, 50)); // debet
        poczekalnia.dodaj(new Przelew(kuba, manias, 50));
        poczekalnia.dodaj(new Przelew(manias, brejli, 100));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(0, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(50, brejli.stanSrodkow());
        assertEquals(0, kuba.stanSrodkow());
        assertEquals(50, manias.stanSrodkow());
    }

    @Test
    void testBrakCykluZDebetem() {
        // given
        Użytkownik brejli = system.dodajUżytkownika("Brejli", 0, -50);
        Użytkownik kuba = system.dodajUżytkownika("Kuba", 0);
        Użytkownik dida = system.dodajUżytkownika("Dida", 0);

        poczekalnia.dodaj(new Przelew(brejli, kuba, 50)); // debet
        poczekalnia.dodaj(new Przelew(kuba, dida, 10));
        poczekalnia.dodaj(new Przelew(dida, brejli, 5));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(0, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(-45, brejli.stanSrodkow());
        assertEquals(40, kuba.stanSrodkow());
        assertEquals(5, dida.stanSrodkow());
    }

    @Test
    void testDebetNaStyk() {
        // given
        Użytkownik manias = system.dodajUżytkownika("Manias", 10, -20);
        Użytkownik dida = system.dodajUżytkownika("Dida", 0);

        // when
        poczekalnia.dodaj(new Przelew(manias, dida, 30)); // dokładnie do limitu

        // then
        assertEquals(-20, manias.stanSrodkow());
        assertEquals(30, dida.stanSrodkow());
    }

    @Test
    void testCyklMinimalnyDziękiDebetowi() {
        // given
        Użytkownik a = system.dodajUżytkownika("A", 0, -10);
        Użytkownik b = system.dodajUżytkownika("B", 0);

        poczekalnia.dodaj(new Przelew(a, b, 10)); // możliwe tylko przez debet
        poczekalnia.dodaj(new Przelew(b, a, 10));

        // when
        poczekalnia.przetwórz();

        // then
        assertEquals(0, poczekalnia.liczbaPrzelewowWKolejce());
        assertEquals(0, a.stanSrodkow());
        assertEquals(0, b.stanSrodkow());
    }
}
