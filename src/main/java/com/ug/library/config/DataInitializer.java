package com.ug.library.config;

import com.ug.library.entity.Book;
import com.ug.library.entity.Role;
import com.ug.library.entity.User;
import com.ug.library.repository.BookRepository;
import com.ug.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, BookRepository bookRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedBooks();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            System.out.println("Users already seeded. Skipping...");
            return;
        }

        System.out.println("Seeding users...");

        // Create 1 Admin User
        User admin = User.builder()
                .username("admin")
                .email("admin@library.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ROLE_ADMIN)
                .maxLoans(5)
                .isActive(true)
                .build();
        userRepository.save(admin);

        // Create 10 Regular Users
        List<User> users = Arrays.asList(
                User.builder().username("juan_perez").email("juan@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("maria_gomez").email("maria@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("carlos_soto").email("carlos@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(4).isActive(true).build(),
                User.builder().username("ana_martinez").email("ana@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("luis_lopez").email("luis@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("sofia_diaz").email("sofia@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("pedro_ruiz").email("pedro@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(2).isActive(true).build(),
                User.builder().username("laura_torres").email("laura@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("diego_silva").email("diego@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build(),
                User.builder().username("elena_castro").email("elena@gmail.com").password(passwordEncoder.encode("user123")).role(Role.ROLE_USER).maxLoans(3).isActive(true).build()
        );

        userRepository.saveAll(users);
        System.out.println("Seeded " + (users.size() + 1) + " users.");
    }

    private void seedBooks() {
        if (bookRepository.count() > 0) {
            System.out.println("Books already seeded. Skipping...");
            return;
        }

        System.out.println("Seeding books...");

        List<Book> books = Arrays.asList(
                Book.builder().title("Don Quijote de la Mancha").author("Miguel de Cervantes").isbn("9788420669700").publishedYear(1605).genre("Clásico").totalCopies(5).availableCopies(5).build(),
                Book.builder().title("Cien años de soledad").author("Gabriel García Márquez").isbn("9780307474728").publishedYear(1967).genre("Realismo Mágico").totalCopies(4).availableCopies(4).build(),
                Book.builder().title("El código Da Vinci").author("Dan Brown").isbn("9788408175735").publishedYear(2003).genre("Suspenso").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("El principito").author("Antoine de Saint-Exupéry").isbn("9781546893608").publishedYear(1943).genre("Infantil").totalCopies(10).availableCopies(10).build(),
                Book.builder().title("1984").author("George Orwell").isbn("9788499890944").publishedYear(1949).genre("Distopía").totalCopies(6).availableCopies(6).build(),
                Book.builder().title("Fahrenheit 451").author("Ray Bradbury").isbn("9788497593687").publishedYear(1953).genre("Distopía").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Un mundo feliz").author("Aldous Huxley").isbn("9788497594257").publishedYear(1932).genre("Distopía").totalCopies(4).availableCopies(4).build(),
                Book.builder().title("El Hobbit").author("J.R.R. Tolkien").isbn("9788445077078").publishedYear(1937).genre("Fantasía").totalCopies(5).availableCopies(5).build(),
                Book.builder().title("El señor de los anillos: La comunidad del anillo").author("J.R.R. Tolkien").isbn("9788445071755").publishedYear(1954).genre("Fantasía").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Orgullo y prejuicio").author("Jane Austen").isbn("9788497931090").publishedYear(1813).genre("Romance").totalCopies(4).availableCopies(4).build(),
                Book.builder().title("Crimen y castigo").author("Fiódor Dostoyevski").isbn("9788420684291").publishedYear(1866).genre("Clásico").totalCopies(2).availableCopies(2).build(),
                Book.builder().title("El retrato de Dorian Gray").author("Oscar Wilde").isbn("9788420684307").publishedYear(1890).genre("Gótico").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Drácula").author("Bram Stoker").isbn("9788497930383").publishedYear(1897).genre("Terror").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Frankenstein").author("Mary Shelley").isbn("9788420684321").publishedYear(1818).genre("Ciencia Ficción").totalCopies(2).availableCopies(2).build(),
                Book.builder().title("La metamorfosis").author("Franz Kafka").isbn("9788420684338").publishedYear(1915).genre("Ficción").totalCopies(5).availableCopies(5).build(),
                Book.builder().title("Pedro Páramo").author("Juan Rulfo").isbn("9788437601779").publishedYear(1955).genre("Realismo Mágico").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("La ciudad y los perros").author("Mario Vargas Llosa").isbn("9788420471839").publishedYear(1963).genre("Novela").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Rayuela").author("Julio Cortázar").isbn("9788420471853").publishedYear(1963).genre("Novela").totalCopies(4).availableCopies(4).build(),
                Book.builder().title("El túnel").author("Ernesto Sabato").isbn("9788432247958").publishedYear(1948).genre("Existencialismo").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Ficciones").author("Jorge Luis Borges").isbn("9788420633107").publishedYear(1944).genre("Ficción").totalCopies(4).availableCopies(4).build(),
                Book.builder().title("El Aleph").author("Jorge Luis Borges").isbn("9788420633114").publishedYear(1949).genre("Ficción").totalCopies(3).availableCopies(3).build(),
                Book.builder().title("Crónica de una muerte anunciada").author("Gabriel García Márquez").isbn("9788408169123").publishedYear(1981).genre("Realismo Mágico").totalCopies(5).availableCopies(5).build()
        );

        bookRepository.saveAll(books);
        System.out.println("Seeded " + books.size() + " books.");
    }
}
