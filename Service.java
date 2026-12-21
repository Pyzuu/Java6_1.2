import java.util.Collection;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Service {

    // Zwraca true jeśli dodano, false jeśli numer albumu już istnieje
    public boolean addStudent(Student student) throws IOException {
        if (findStudentByAlbumNumber(student.GetAlbumNumber()) != null) {
            return false; // numer albumu musi być unikalny
        }
        var f = new FileWriter("db.txt", true);
        var b = new BufferedWriter(f);
        b.append(student.ToString());
        b.newLine();
        b.close();
        return true;
    }

    public Collection<Student> getStudents() throws IOException {
        var ret = new ArrayList<Student>();
        var f = new FileReader("db.txt");
        var reader = new BufferedReader(f);
        String line = "";
        while (true) {
            line = reader.readLine();
            if (line == null)
                break;
            ret.add(Student.Parse(line));
        }
        reader.close();
        return ret;
    }

    // Wyszukiwanie po numerze albumu (zamiast findStudentByName)
    public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
        var students = this.getStudents();
        for (Student current : students) {
            if (current.GetAlbumNumber().equals(albumNumber))
                return current;
        }
        return null;
    }

    // Usuwanie studenta po numerze albumu
    public boolean deleteStudentByAlbumNumber(String albumNumber) throws IOException {
        var students = this.getStudents();
        boolean removed = students.removeIf(s -> s.GetAlbumNumber().equals(albumNumber));
        if (removed) {
            saveAllStudents(students);
        }
        return removed;
    }

    // Aktualizacja danych studenta po numerze albumu
    public boolean updateStudentByAlbumNumber(String albumNumber, String newName, int newAge, String newDate) throws IOException {
        var students = this.getStudents();
        var updatedList = new ArrayList<Student>();
        boolean found = false;

        for (Student current : students) {
            if (current.GetAlbumNumber().equals(albumNumber)) {
                updatedList.add(new Student(newName, newAge, newDate, albumNumber));
                found = true;
            } else {
                updatedList.add(current);
            }
        }

        if (found) {
            saveAllStudents(updatedList);
        }
        return found;
    }

    // Pomocnicza metoda nadpisująca plik db.txt
    private void saveAllStudents(Collection<Student> students) throws IOException {
        var f = new FileWriter("db.txt", false); // false = nadpisz plik od nowa
        var b = new BufferedWriter(f);
        for (Student s : students) {
            b.append(s.ToString());
            b.newLine();
        }
        b.close();
    }
}
