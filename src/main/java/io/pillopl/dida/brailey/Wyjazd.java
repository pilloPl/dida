package io.pillopl.dida.brailey;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

class Wyjazd {
    private String nazwa;
    private String miasto;
    private String kraj;
    private int pojemnosc;
    private List<Użytkownik> uczestnicy = new ArrayList<>();

    Wyjazd(String nazwa, String miasto, String kraj, int pojemnosc) {
        this.nazwa = nazwa;
        this.miasto = miasto;
        this.kraj = kraj;
        this.pojemnosc = pojemnosc;
    }

    public String getNazwa() {
        return nazwa;
    }

    public String getMiasto() {
        return miasto;
    }

    public String getKraj() {
        return kraj;
    }

    public int getPojemnosc() {
        return pojemnosc;
    }

    public List<Użytkownik> getUczestnicy() {
        return uczestnicy;
    }

    public boolean zapiszUczestnika(Użytkownik uczestnik) {
        if (uczestnicy.size() < pojemnosc) {
            uczestnicy.add(uczestnik);
            return true;
        }
        return false;
    }

    public int liczbaUczestników() {
        return uczestnicy.size();
    }

    @Override
    public String toString() {
        return String.format("Wyjazd: %s, %s, %s, Uczestnicy: %d/%d",
                nazwa, miasto, kraj, uczestnicy.size(), pojemnosc);
    }
}

class Użytkownik {
    private int id;
    private String nazwa;

    Użytkownik(int id, String nazwa) {
        this.id = id;
        this.nazwa = nazwa;
    }

    public int getId() {
        return id;
    }

    public String getNazwa() {
        return nazwa;
    }

    @Override
    public String toString() {
        return String.format("Użytkownik: %d, %s", id, nazwa);
    }
}

@Service
class SystemWyjazdów {
    private List<Wyjazd> wyjazdy = new ArrayList<>();
    private List<Użytkownik> użytkownicy = new ArrayList<>();
    private int ostatniIdUzytkownika = 0;

    public Użytkownik dodajUżytkownika(String nazwa) {
        ostatniIdUzytkownika++;
        Użytkownik nowyUżytkownik = new Użytkownik(ostatniIdUzytkownika, nazwa);
        użytkownicy.add(nowyUżytkownik);
        return nowyUżytkownik;
    }

    public Wyjazd stwórzWyjazd(String nazwa, String miasto, String kraj, int pojemnosc) {
        Wyjazd nowyWyjazd = new Wyjazd(nazwa, miasto, kraj, pojemnosc);
        wyjazdy.add(nowyWyjazd);
        return nowyWyjazd;
    }

    public Użytkownik znajdzUczestnika(int nazwa) {
        return
                użytkownicy.stream()
                        .filter(u -> u.getId() == nazwa)
                        .findFirst()
                        .orElse(null);
    }

    public Wyjazd znajdzWyjazd(String nazwa) {
        return
                wyjazdy.stream()
                        .filter(u -> u.getNazwa() == nazwa)
                        .findFirst()
                        .orElse(null);
    }

    public boolean zapiszUczestnikaNaWyjazd(Użytkownik użytkownik, Wyjazd wyjazd) {
        boolean rezultat = wyjazd.zapiszUczestnika(użytkownik);
        if (rezultat) {
            System.out.println(użytkownik.getNazwa() + " został zapisany na wyjazd " + wyjazd.getNazwa());
        } else {
            System.out.println("Brak miejsc na wyjazd " + wyjazd.getNazwa());
        }
        return rezultat;
    }

    public List<String> wyświetlWyjazdy() {
        return wyjazdy
                .stream()
                .sorted((w1, w2) -> Integer.compare(w2.liczbaUczestników(), w1.liczbaUczestników()))
                .map(wyjazd -> wyjazd.getNazwa())
                .toList();
    }

    public boolean zapiszUczestnikaNaWyjazd(int idUżytkownika, String nazwaWyjazdu) {
        Użytkownik znaleziony = znajdzUczestnika(idUżytkownika);
        Wyjazd znalezionyWyjazd = znajdzWyjazd(nazwaWyjazdu);
        return zapiszUczestnikaNaWyjazd(znaleziony, znalezionyWyjazd);
    }

    public List<WyjazdDto> getAllWyjazdy() {
        return wyjazdy.stream()
                .map(w -> new WyjazdDto(w.getNazwa(), w.getMiasto(), w.getKraj(),
                        w.getPojemnosc(), w.liczbaUczestników()))
                .toList();
    }

    public List<UczestnikDto> getAllUczestnicy() {
        return użytkownicy.stream()
                .map(u -> new UczestnikDto(u.getId(), u.getNazwa()))
                .toList();
    }
}

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SystemWyjazdów system = new SystemWyjazdów();

        while (true) {
            System.out.println("\nWybierz opcję:");
            System.out.println("1 - Dodaj użytkownika");
            System.out.println("2 - Stwórz wyjazd");
            System.out.println("3 - Zapisz użytkownika na wyjazd");
            System.out.println("4 - Wyświetl wyjazdy");
            System.out.println("0 - Zakończ program");

            String opcja = scanner.nextLine();

            switch (opcja) {
                case "1":
                    System.out.println("Podaj nazwę użytkownika:");
                    String nazwaUzytkownika = scanner.nextLine();
                    Użytkownik nowyUzytkownik = system.dodajUżytkownika(nazwaUzytkownika);
                    System.out.println("Dodano użytkownika: " + nowyUzytkownik);
                    break;

                case "2":
                    System.out.println("Podaj nazwę wyjazdu:");
                    String nazwaWyjazdu = scanner.nextLine();
                    System.out.println("Podaj miasto:");
                    String miasto = scanner.nextLine();
                    System.out.println("Podaj kraj:");
                    String kraj = scanner.nextLine();
                    System.out.println("Podaj pojemność:");
                    int pojemnosc = Integer.parseInt(scanner.nextLine());

                    Wyjazd nowyWyjazd = system.stwórzWyjazd(nazwaWyjazdu, miasto, kraj, pojemnosc);
                    System.out.println("Stworzono wyjazd: " + nowyWyjazd);
                    break;

                case "3":
                    System.out.println("Podaj ID użytkownika:");
                    int idUzytkownika = Integer.parseInt(scanner.nextLine());

                    Użytkownik użytkownik = system.znajdzUczestnika(idUzytkownika);

                    if (użytkownik == null) {
                        System.out.println("Nie znaleziono użytkownika.");
                        break;
                    }

                    System.out.println("Podaj nazwę wyjazdu:");
                    String nazwaWyjazduZapis = scanner.nextLine();
                    Wyjazd wyjazd = system.znajdzWyjazd(nazwaWyjazduZapis);

                    if (wyjazd == null) {
                        System.out.println("Nie znaleziono wyjazdu.");
                        break;
                    }

                    system.zapiszUczestnikaNaWyjazd(użytkownik, wyjazd);
                    break;

                case "4":
                    system.wyświetlWyjazdy();
                    break;

                case "0":
                    System.out.println("Zakończono program.");
                    scanner.close();
                    return;

                default:
                    System.out.println("Nieznana opcja.");
            }
        }
    }
}

@RestController
@RequestMapping("/api")
class WyjazdController {

    private final SystemWyjazdów service;

    WyjazdController(SystemWyjazdów service) {
        this.service = service;
    }

    @PostMapping("/użytkownicy")
    public Użytkownik dodajUżytkownika(@RequestParam String nazwa) {
        return service.dodajUżytkownika(nazwa);
    }

    @PostMapping("/wyjazdy")
    public Wyjazd stwórzWyjazd(@RequestParam String nazwa,
                               @RequestParam String miasto,
                               @RequestParam String kraj,
                               @RequestParam int pojemnosc) {
        return service.stwórzWyjazd(nazwa, miasto, kraj, pojemnosc);
    }

    @PostMapping("/zapisz")
    public String zapiszUczestnika(@RequestParam int idUżytkownika,
                                   @RequestParam String nazwaWyjazdu) {
        boolean sukces = service.zapiszUczestnikaNaWyjazd(idUżytkownika, nazwaWyjazdu);
        if (sukces) {
            return "Użytkownik zapisany na wyjazd!";
        } else {
            return "Nie udało się zapisać użytkownika!";
        }
    }

    @GetMapping("/wyjazdy")
    public List<String> wyświetlWyjazdy() {
        return service.wyświetlWyjazdy();
    }

    @GetMapping("/wszystkie-wyjazdy")
    public List<WyjazdDto> getAllWyjazdy() {
        return service.getAllWyjazdy();
    }

    @GetMapping("/wszyscy-uczestnicy")
    public List<UczestnikDto> getAllUczestnicy() {
        return service.getAllUczestnicy();
    }

}

class WyjazdDto {
    private String nazwa;
    private String miasto;
    private String kraj;
    private int pojemnosc;
    private int liczbaUczestnikow;

    WyjazdDto(String nazwa, String miasto, String kraj, int pojemnosc, int liczbaUczestnikow) {
        this.nazwa = nazwa;
        this.miasto = miasto;
        this.kraj = kraj;
        this.pojemnosc = pojemnosc;
        this.liczbaUczestnikow = liczbaUczestnikow;
    }

    public String getNazwa() { return nazwa; }
    public String getMiasto() { return miasto; }
    public String getKraj() { return kraj; }
    public int getPojemnosc() { return pojemnosc; }
    public int getLiczbaUczestnikow() { return liczbaUczestnikow; }
}

class UczestnikDto {
    private int id;
    private String nazwa;

    UczestnikDto(int id, String nazwa) {
        this.id = id;
        this.nazwa = nazwa;
    }

    public int getId() { return id; }
    public String getNazwa() { return nazwa; }
}


@SpringBootApplication
class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
