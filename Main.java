import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.InputMismatchException;
import java.util.Scanner;

class WrongStudentName extends Exception { }
class WrongAge extends Exception { }
class WrongDateOfBirth extends Exception { }
class WrongAlbumNumber extends Exception { }

class Main {
    public static Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            try {
                int ex = menu();
                switch (ex) {
                    case 1: exercise1(); break;
                    case 2: exercise2(); break;
                    case 3: exercise3(); break;
                    case 4: exercise4(); break;
                    case 5: exercise5(); break;
                    default: return;
                }
            } catch (IOException e) {
                System.out.println("Błąd operacji na pliku db.txt!");
            } catch (InputMismatchException e) {
                System.out.println("Błąd: wprowadź poprawną liczbę z menu!");
                scan.nextLine(); // czyści błędny wpis
            }
        }
    }

    public static int menu() {
        System.out.println("\nWciśnij:");
        System.out.println("1 - aby dodać studenta");
        System.out.println("2 - aby wypisać wszystkich studentów");
        System.out.println("3 - aby wyszukać studenta po numerze albumu");
        System.out.println("4 - aby usunąć studenta po numerze albumu");
        System.out.println("5 - aby zaktualizować dane studenta po numerze albumu");
        System.out.println("0 - aby wyjść z programu");
        return scan.nextInt();
    }

    // Walidacja imienia (niepuste i bez spacji) + ponowne wprowadzanie
    public static String ReadName() {
        while (true) {
            try {
                System.out.println("Podaj imię: ");
                String name = scan.nextLine().trim();
                if (name.isEmpty() || name.contains(" ")) {
                    throw new WrongStudentName();
                }
                return name;
            } catch (WrongStudentName e) {
                System.out.println("Błąd: imię nie może być puste ani zawierać spacji! Spróbuj ponownie.");
            }
        }
    }

    // Walidacja wieku (liczba całkowita 16–100) + ponowne wprowadzanie
    public static int ReadAge() {
        while (true) {
            try {
                System.out.println("Podaj wiek (16-100): ");
                String input = scan.nextLine().trim();
                int age = Integer.parseInt(input);
                if (age < 16 || age > 100) {
                    throw new WrongAge();
                }
                return age;
            } catch (NumberFormatException e) {
                System.out.println("Błąd: wiek musi być liczbą całkowitą! Spróbuj ponownie.");
            } catch (WrongAge e) {
                System.out.println("Błąd: wiek musi być z przedziału od 16 do 100! Spróbuj ponownie.");
            }
        }
    }

    // Walidacja daty (poprawna data w formacie YYYY-MM-DD) + ponowne wprowadzanie
    public static String ReadDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);
        while (true) {
            try {
                System.out.println("Podaj datę urodzenia (YYYY-MM-DD): ");
                String date = scan.nextLine().trim();
                LocalDate.parse(date, formatter); // sprawdza format ORAZ np. czy nie ma 30 lutego
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Błąd: niepoprawna data! Wymagany format YYYY-MM-DD (np. 2004-05-20). Spróbuj ponownie.");
            }
        }
    }

    // Walidacja numeru albumu (niepusty, bez spacji)
    public static String ReadAlbumNumber() {
        while (true) {
            try {
                System.out.println("Podaj numer albumu: ");
                String album = scan.nextLine().trim();
                if (album.isEmpty() || album.contains(" ")) {
                    throw new WrongAlbumNumber();
                }
                return album;
            } catch (WrongAlbumNumber e) {
                System.out.println("Błąd: numer albumu nie może być pusty ani zawierać spacji! Spróbuj ponownie.");
            }
        }
    }

    // Walidacja unikalnego numeru albumu (przy dodawaniu)
    public static String ReadUniqueAlbumNumber(Service service) throws IOException {
        while (true) {
            String album = ReadAlbumNumber();
            if (service.findStudentByAlbumNumber(album) != null) {
                System.out.println("Błąd: student o podanym numerze albumu już istnieje! Podaj inny.");
            } else {
                return album;
            }
        }
    }

    // 1 - Dodawanie studenta
    public static void exercise1() throws IOException {
        scan.nextLine(); // czyści bufor po nextInt() z menu
        Service service = new Service();

        String name = ReadName();
        int age = ReadAge();
        String date = ReadDate();
        String albumNumber = ReadUniqueAlbumNumber(service);

        service.addStudent(new Student(name, age, date, albumNumber));
        System.out.println("Dodano studenta.");
    }

    // 2 - Wypisanie wszystkich
    public static void exercise2() throws IOException {
        var students = (new Service()).getStudents();
        if (students.isEmpty()) {
            System.out.println("Brak studentów w bazie.");
            return;
        }
        for (Student current : students) {
            System.out.println(current.ToString());
        }
    }

    // 3 - Wyszukiwanie po numerze albumu
    public static void exercise3() throws IOException {
        scan.nextLine();
        String albumNumber = ReadAlbumNumber();
        var wanted = (new Service()).findStudentByAlbumNumber(albumNumber);
        if (wanted == null) {
            System.out.println("Nie znaleziono...");
        } else {
            System.out.println("Znaleziono: ");
            System.out.println(wanted.ToString());
        }
    }

    // 4 - Usuwanie po numerze albumu
    public static void exercise4() throws IOException {
        scan.nextLine();
        String albumNumber = ReadAlbumNumber();
        boolean removed = (new Service()).deleteStudentByAlbumNumber(albumNumber);
        if (removed) {
            System.out.println("Usunięto studenta.");
        } else {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
        }
    }

    // 5 - Aktualizacja danych po numerze albumu
    public static void exercise5() throws IOException {
        scan.nextLine();
        String albumNumber = ReadAlbumNumber();
        Service service = new Service();

        if (service.findStudentByAlbumNumber(albumNumber) == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            return;
        }

        System.out.println("--- Podaj nowe dane studenta ---");
        String newName = ReadName();
        int newAge = ReadAge();
        String newDate = ReadDate();

        service.updateStudentByAlbumNumber(albumNumber, newName, newAge, newDate);
        System.out.println("Zaktualizowano dane studenta.");
    }
}
