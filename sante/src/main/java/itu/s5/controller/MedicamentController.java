package itu.s5.controller;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.Controller;
import itu.myframework.annotation.RequestModel;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ModelAndView;
import itu.myframework.routing.RequestMethod;
import itu.s5.model.Medicament;
import itu.s5.service.MedicamentService;

@Controller
@URL("/medicaments")
public class MedicamentController {

    @URL("")
    public ModelAndView list(ApplicationContext ctx) throws Exception {
        return page(new Medicament(), null, ctx);
    }

    @URL(value = "", requestMethod = RequestMethod.POST)
    public ModelAndView create(@RequestModel Medicament medicament, ApplicationContext ctx) throws Exception {
        try {
            ctx.getBean(MedicamentService.class).create(medicament);
            return new ModelAndView("redirect:/medicaments");
        } catch (IllegalArgumentException e) {
            return page(medicament, e.getMessage(), ctx);
        }
    }

    private ModelAndView page(Medicament nouveau, String error, ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("medicaments/list");
        mv.addData("forme_medicaments", ctx.getBean(MedicamentService.class).findAllForme());
        mv.addData("medicaments", ctx.getBean(MedicamentService.class).findAll());
        mv.addData("nouveau", nouveau);
        mv.addData("error", error);
        return mv;
    }
}
