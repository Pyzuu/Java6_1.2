public class Student {

    private String Name;
    private int Age;
    private String Date;
    private String AlbumNumber; // nowe pole

    public Student(String name, int age, String date, String albumNumber) {
        Name = name;
        Age = age;
        Date = date;
        AlbumNumber = albumNumber;
    }

    public String GetName() { return Name; }
    public int GetAge() { return Age; }
    public String GetDate() { return Date; }
    public String GetAlbumNumber() { return AlbumNumber; }

    public String ToString() {
        return Name + " " + Integer.toString(Age) + " " + Date + " " + AlbumNumber;
    }

    public static Student Parse(String str) {
        String[] data = str.split(" ");
        // Teraz spodziewamy się 4 elementów w linii pliku db.txt
        if (data.length != 4)
            return new Student("Parse Error", -1, "", "");
        return new Student(data[0], Integer.parseInt(data[1]), data[2], data[3]);
    }
}
