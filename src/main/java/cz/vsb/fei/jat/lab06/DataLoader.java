package cz.vsb.fei.jat.lab06;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    private final PersonRepository personRepository;

    public DataLoader(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Load initial data into the database
        personRepository.save(new Person(null, "Linus", "Torvalds", LocalDate.of(1969, 12, 28)));
        personRepository.save(new Person(null, "Bill", "Gates", LocalDate.of(1955, 10, 28)));
        personRepository.save(new Person(null, "Steve", "Jobs", LocalDate.of(1955, 2, 24)));
        personRepository.save(new Person(null, "Ada", "Lovelace", LocalDate.of(1815, 12, 10)));
        personRepository.save(new Person(null, "Alan", "Turing", LocalDate.of(1912, 6, 23)));
        personRepository.save(new Person(null, "Dennis", "Ritchie", LocalDate.of(1941, 9, 9)));
        personRepository.save(new Person(null, "Tim", "Berners-Lee", LocalDate.of(1955, 6, 8)));
        personRepository.save(new Person(null, "Guido", "van Rossum", LocalDate.of(1956, 1, 31)));
        personRepository.save(new Person(null, "James", "Gosling", LocalDate.of(1955, 5, 19)));
        personRepository.save(new Person(null, "Margaret", "Hamilton", LocalDate.of(1936, 8, 17)));
    }
}