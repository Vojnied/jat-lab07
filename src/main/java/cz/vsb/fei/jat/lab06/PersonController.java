package cz.vsb.fei.jat.lab06;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.context.annotation.SessionScope;

@Controller
@SessionScope
public class PersonController {

    @Autowired
    private PersonRepository personRepository;

    @GetMapping({"/", ""})
    public String index(Model model) {
        model.addAttribute("persons", personRepository.findAll());
        return "index";
    }

    @GetMapping("delete/{id}")
    public String delete(@PathVariable("id") long id) {
        personRepository.deleteById(id);
        return "redirect:/";
    }
    @GetMapping("edit/{id}")
    public String edit(@PathVariable("id") long id, Model model) {
        model.addAttribute("person", personRepository.findById(id));
        return "edit";
    }
    @PostMapping("save")
    public String save(@ModelAttribute Person person) {
        personRepository.save(person);
        return "redirect:/";
    }

}
