package cz.vsb.fei.jat.controllers;

import cz.vsb.fei.jat.entities.Tricycle;
import cz.vsb.fei.jat.repositoris.TricycleRepository;
import cz.vsb.fei.jat.security.Roles;
import cz.vsb.fei.jat.security.Secure;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

@SessionScoped
@Named
public class TricycleController implements Serializable {

    private static final Random RANDOM = new Random();

    private static final String[] colors = new String[]{"red", "blue", "yelow", "green", "brown", "white", "black"};

    @Getter
    private Tricycle editedTriciycle;

    @Inject
    private TricycleRepository tricycleRepository;

    @PostConstruct
    private void init(){
        for (int i = 0; i < 5; i++) {
            tricycleRepository.save(new Tricycle(null,
                    colors[RANDOM.nextInt(colors.length)],
                    RANDOM.nextBoolean(),
                    RANDOM.nextDouble(10, 50), null));
        }
    }

    @Roles({"student", "teacher"})
    @Secure
    public List<Tricycle> getAll(){
        return tricycleRepository.findAll();
    }

    public String delete(Tricycle tricycle){
        tricycleRepository.delete(tricycle);
        return "";
    }
    public String newTricycle() {
        editedTriciycle = new Tricycle();
        return "editTricycle";
    }

    public String edit(Tricycle tricycle) {
        editedTriciycle = tricycle;
        return "editTricycle";
    }

    public String save(){
        tricycleRepository.save(editedTriciycle);
        editedTriciycle = null;
        return "tricycle";
    }

}
