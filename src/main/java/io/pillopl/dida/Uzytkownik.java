package io.pillopl.dida;// Klasa użytkownika

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.*;


class Użytkownik {
    private int numer;
    private String nazwa;
    private int środki;
    private int limitDebetu;  // np. -50 oznacza, że może zejść do -50

    Użytkownik(int numer, String nazwa, int środki) {
        this(numer, nazwa, środki, 0);  // Domyślnie brak debetu
    }

    Użytkownik(int numer, String nazwa, int środki, int limitDebetu) {
        this.numer = numer;
        this.nazwa = nazwa;
        this.środki = środki;
        this.limitDebetu = limitDebetu;
    }

    public String toString() {
        return String.format("[%d: %s, %d PLN, limit: %d PLN]", numer, nazwa, środki, limitDebetu);
    }

    public int stanSrodkow() {
        return środki;
    }

    public void zasil(int kwota) {
        this.środki = środki + kwota;
    }

    public void obciaz(int kwota) {

        this.środki = środki - kwota;
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getLimitDebetu() {
        return limitDebetu;
    }

    public void setLimitDebetu(int limitDebetu) {
        this.limitDebetu = limitDebetu;
    }
}

// Interfejs do dodawania użytkowników
interface UżytkownikService {
    Użytkownik dodajUżytkownika(String nazwa, int środki);
}

// Implementacja interfejsu

@Service
class SystemUżytkowników implements UżytkownikService {
    private List<Użytkownik> użytkownicy = new ArrayList<>();
    private int ostatniNumer = 0;  // Zmienna do automatycznego generowania numerów

    @Override
    public Użytkownik dodajUżytkownika(String nazwa, int środki) {
        ostatniNumer++;
        Użytkownik nowyUżytkownik = new Użytkownik(ostatniNumer, nazwa, środki);
        użytkownicy.add(nowyUżytkownik);
        System.out.println("Dodano użytkownika: " + nowyUżytkownik);
        return nowyUżytkownik;
    }

    public Użytkownik dodajUżytkownika(String nazwa, int środki, int limitDebetu) {
        ostatniNumer++;
        Użytkownik nowyUżytkownik = new Użytkownik(ostatniNumer, nazwa, środki, limitDebetu);
        użytkownicy.add(nowyUżytkownik);
        System.out.println("Dodano użytkownika: " + nowyUżytkownik);
        return nowyUżytkownik;
    }


    // Wyświetlanie wszystkich użytkowników
    public void pokażUżytkowników() {
        for (Użytkownik użytkownik : użytkownicy) {
            System.out.println(użytkownik);
        }
    }

    public Użytkownik getUzytkownikByName(String nazwa) {
        return użytkownicy
                .stream()
                .filter(użytkownik -> użytkownik.getNazwa().equals(nazwa))
                .findFirst()
                .orElse(null);
    }

    public List<String> wszyscy() {
        return użytkownicy
                .stream()
                .map(u -> u.getNazwa())
                .toList();
    }

}

// Klasa reprezentująca przelew
class Przelew {
    private Użytkownik od;
    private Użytkownik odbiorca;
    private int kwota;

    Przelew(Użytkownik od, Użytkownik odbiorca, int kwota) {
        this.od = od;
        this.odbiorca = odbiorca;
        this.kwota = kwota;
    }

    public boolean isExecutable() {
        return od.stanSrodkow() - kwota >= od.getLimitDebetu();
    }


    public void execute(boolean czySprawdczasKase) {
        if (czySprawdczasKase && !isExecutable()) throw new IllegalStateException("Brak środków");
        od.obciaz(kwota);
        odbiorca.zasil(kwota);
        System.out.println("Wykonano przelew: %d PLN od %s do %s".formatted(kwota, od.getNazwa(), odbiorca.getNazwa()));
    }

    public String toString() {
        return "%s → %s (%d PLN)".formatted(od.getNazwa(), odbiorca.getNazwa(), kwota);
    }

    public Użytkownik getOd() {
        return od;
    }

    public int getKwota() {
        return kwota;
    }

    public Użytkownik getOdbiorca() {
        return odbiorca;
    }
}

// Klasa reprezentująca poczekalnię przelewów
class Poczekalnia {
    List<Przelew> oczekujące = new ArrayList<>();

    public void dodaj(Przelew p) {
        if (p.isExecutable()) {
            p.execute(true);
        } else {
            oczekujące.add(p);
            System.out.println("Dodano do poczekalni: " + p);
        }
    }

    public void przetwórz() {
        System.out.println("\nSprawdzanie możliwych reakcji łańcuchowych...");

        boolean zmiana;
        do {
            zmiana = false;

            // Najpierw spróbuj wykonać łatwe przelewy
            Iterator<Przelew> it = oczekujące.iterator();
            while (it.hasNext()) {
                Przelew p = it.next();
                if (p.isExecutable()) {
                    p.execute(true);
                    it.remove();
                    zmiana = true;
                }
            }

            // Następnie szukaj cykli, które mogą się nawzajem zasilić
            if (!zmiana) {
                zmiana = wykryjIZrealizujCykl();
            }

        } while (zmiana);
    }

    private boolean wykryjIZrealizujCykl() {
        // Zbuduj graf: mapa nadawca -> lista przelewów wychodzących
        Map<Użytkownik, List<Przelew>> graf = new HashMap<>();
        for (Przelew p : oczekujące) {
            graf.computeIfAbsent(p.getOd(), k -> new ArrayList<>()).add(p);
        }

        // DFS do znalezienia cyklu
        for (Użytkownik start : graf.keySet()) {
            Set<Użytkownik> visited = new HashSet<>();
            List<Przelew> ścieżka = new ArrayList<>();
            if (dfs(graf, start, start, visited, ścieżka, 0)) {
                for (Przelew p : ścieżka) {
                    p.execute(false);
                    oczekujące.remove(p);
                }

                return true;
            }
        }


        System.out.println("Poczekalnia wygaszona brak możliwych kombinacji");
        return false;
    }

    // DFS z limitem głębokości by nie szukać nieskończonych pętli
    private boolean dfs(Map<Użytkownik, List<Przelew>> graf, Użytkownik obecny, Użytkownik cel,
                        Set<Użytkownik> visited, List<Przelew> ścieżka, int głębokość) {
        if (głębokość > 10) return false;

        visited.add(obecny);
        List<Przelew> sąsiedzi = graf.getOrDefault(obecny, List.of());

        for (Przelew p : sąsiedzi) {
            if (p.getKwota() > p.getOd().stanSrodkow() + sumujPrzyjęcia(p.getOd(), graf.values().stream().flatMap(Collection::stream).toList())) {
                continue; // Pomijamy niewykonalne w cyklu
            }

            ścieżka.add(p);
            if (p.getOdbiorca() == cel && ścieżka.size() > 1) {
                return true; // cykl zamknięty
            }
            if (!visited.contains(p.getOdbiorca())) {
                if (dfs(graf, p.getOdbiorca(), cel, visited, ścieżka, głębokość + 1)) {
                    return true;
                }
            }
            ścieżka.remove(ścieżka.size() - 1);
        }

        visited.remove(obecny);
        return false;
    }

    // Pomaga oszacować czy użytkownik może otrzymać coś w cyklu
    private int sumujPrzyjęcia(Użytkownik kto, List<Przelew> ścieżka) {
        return ścieżka.stream()
                .filter(p -> p.getOdbiorca() == kto)
                .mapToInt(p -> p.getKwota())
                .sum();
    }

    public int liczbaPrzelewowWKolejce() {
        return oczekujące.size();
    }
}


@RestController
@RequestMapping("/uzytkownicy")
class UzytkownikController {

    private final SystemUżytkowników systemUzytkownikow;

    public UzytkownikController(SystemUżytkowników systemUzytkownikow) {
        this.systemUzytkownikow = systemUzytkownikow;
    }

    // Dodawanie użytkownika (POST)
    @PostMapping
    public Użytkownik dodajUzytkownika(@RequestBody StworzUzytkownikaRequest u) {
        return systemUzytkownikow.dodajUżytkownika(u.name(), u.limit(), 0);
    }

    // Lista użytkowników (GET)
    @GetMapping
    public List<String> getUzytkownicy() {
        return systemUzytkownikow.wszyscy();
    }



}


record StworzUzytkownikaRequest(String name, int limit) { }