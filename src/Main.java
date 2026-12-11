import models.Contact;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    ArrayList<Contact> contacts = new ArrayList<>();
    Scanner scanner = new Scanner(System.in);
    Path file = Path.of("contacts.txt");

    void main() {
        loadContacts();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readNumber("Välj ett alternativ: ");
            switch (choice) {
                case 1 -> addContact();
                case 2 -> showContacts();
                case 3 -> showOneContact();
                case 4 -> editContact();
                case 5 -> deleteContact();
                case 0 -> running = false;
                default -> IO.println("Okänt val,försök igen.");
            }
        }
        IO.println("programmet avslutas.");
    }

    void printMenu() {
        IO.println();
        IO.println("=== Kontaktbok ===");
        IO.println("1. Lägg till kontakt");
        IO.println("2. Visa alla kontakter");
        IO.println("3. Visa en kontakt");
        IO.println("4. Redigera kontakt");
        IO.println("5. Ta bort kontakt");
        IO.println("0. Avsluta");
    }

    // frågar tills användaren skriver något som inte är tomt eller bara mellanslag
    String readNonBlank(String prompt) {
        while (true) {
            IO.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            IO.println("fältet får inte vara tomt.");
        }
    }

    // frågar tills användaren skriver ett heltal,text ger ett felmeddelande
    int readNumber(String prompt) {
        while (true) {
            IO.print(prompt);
            String text = scanner.nextLine().trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                IO.println("Skriv en siffra, inte text.");
            }
        }
    }

    void addContact() {
        String name = readNonBlank("Namn: ");
        IO.print("E-post: ");
        String email = scanner.nextLine().trim();
        IO.print("Telefon: ");
        String phone = scanner.nextLine().trim();

        contacts.add(new Contact(name, email, phone));
        saveContacts();
        IO.println("Kontakten " + name + " är tillagd.");
    }

    void showContacts() {
        if (contacts.isEmpty()) {
            IO.println("kontaktlistan är tom.");
            return;
        }
        IO.println("--Alla kontakter ---");
        for (int i = 0; i < contacts.size(); i++) {
            IO.println((i + 1) + ". " + contacts.get(i).getName());
        }
    }

    //user väljer en kontakt med nummer,returnerar null om den inte finns
    Contact chooseContact() {
        if (contacts.isEmpty()) {
            IO.println("Kontaktlistan är tom.");
            return null;
        }
        showContacts();
        int number = readNumber("Välj nummer: ");
        if (number < 1 || number > contacts.size()) {
            IO.println("kontakten finns inte.");
            return null;
        }
        return contacts.get(number - 1);
    }

    void printDetails(Contact contact) {
        IO.println("Namn: " + contact.getName());
        IO.println("E-post: " + contact.getEmail());
        IO.println("Telefon: " + contact.getPhone());
    }

    void showOneContact() {
        Contact contact = chooseContact();
        if (contact == null) {
            return;
        }
        printDetails(contact);
    }


    void editContact() {
        Contact contact = chooseContact();
        if (contact == null) {
            return;
        }
        IO.println("Tryck Enter för att behålla det gamla värdet.");

        IO.print("nytt namn (" + contact.getName() + "): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) {
            contact.setName(name);
        }

        IO.print("Ny e-post("+ contact.getEmail() + "): ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) {
            contact.setEmail(email);
        }

        IO.print("nytt telefonnummer(" + contact.getPhone() + "): ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) {
            contact.setPhone(phone);
        }

        saveContacts();
        IO.println("Kontakten är uppdaterad.");
    }

    void deleteContact() {
        Contact contact = chooseContact();
        if (contact == null) {
            return;
        }
        contacts.remove(contact);
        saveContacts();
        IO.println("Kontakten " + contact.getName() + " är borttagen.");
    }

    void saveContacts() {
        try {
            FileOutputStream fileStream = new FileOutputStream(file.toFile());
            ObjectOutputStream objectStream = new ObjectOutputStream(fileStream);
            objectStream.writeObject(contacts);
            objectStream.close();
        } catch (IOException e) {
            IO.println("Kunde inte spara kontakterna.");
        }
    }

    //läser in kontaktrna från filen när programmet startar,om filen finns
    void loadContacts() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            FileInputStream fileStream = new FileInputStream(file.toFile());
            ObjectInputStream objectStream = new ObjectInputStream(fileStream);
            contacts = (ArrayList<Contact>) objectStream.readObject();
            objectStream.close();
            IO.println("Läste in " + contacts.size() + " kontakter.");
        } catch (IOException | ClassNotFoundException e) {
            IO.println("Kunde inte läsa in kontakterna.");
        }
    }
}