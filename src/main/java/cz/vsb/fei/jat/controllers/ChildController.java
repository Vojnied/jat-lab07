package cz.vsb.fei.jat.controllers;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.repositoris.ChildRepository;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@SessionScoped
@Named
public class ChildController implements Serializable {

    private static final Random RANDOM = new Random();

    private static final String[] names = {
        "Adam",
        "Anna",
        "Jakub",
        "Eliška",
        "Matěj",
        "Tereza",
        "Tomáš",
        "Karolína",
        "Ondřej",
        "Natálie",
        "Filip",
        "Sofie",
        "Vojtěch",
        "Lucie",
        "Jan"
    };

    @Getter
    private Child editedChild;

    @Inject
    private ChildRepository childRepository;

    @PostConstruct
    private void init() {
        for (int i = 0; i < 5; i++) {
            childRepository.save(new Child(null,
                names[RANDOM.nextInt(names.length)],
                LocalDate.now().minusDays(RANDOM.nextInt(2 * 365, 5 * 365)), null));
        }
    }

    public List<Child> getAll() {
        return childRepository.findAll();
    }

    public String delete(Child child) {
        childRepository.delete(child);
        return "";
    }

    public String newChild() {
        editedChild = new Child();
        return "editChild";
    }

    public String edit(Child child) {
        editedChild = child;
        return "editChild";
    }

    public String save() {
        childRepository.save(editedChild);
        editedChild = null;
        return "children";
    }

}
