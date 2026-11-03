package cz.vsb.fei.jat.lab06;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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

    @Secured("ROLE_ADMIN")
    @GetMapping("edit/{id}")
    public String edit(@PathVariable("id") long id, Model model) {
        model.addAttribute("person", personRepository.findById(id));
        return "edit";
    }

//    @PreAuthorize("")
    @PostMapping("save")
    public String save(@ModelAttribute  @Valid Person person,  BindingResult personBindingResult, Model model) {
        if(personBindingResult.hasErrors()) {
            model.addAttribute("person", person);
            return "edit";
        }
        personRepository.save(person);
        return "redirect:/";
    }

}
