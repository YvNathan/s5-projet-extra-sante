package itu.s5.controller;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.Controller;
import itu.myframework.annotation.RequestModel;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ModelAndView;
import itu.myframework.routing.RequestMethod;
import itu.s5.model.Etablissement;
import itu.s5.service.EtablissementService;

@Controller
@URL("/etablissements")
public class EtablissementController {

    @URL("")
    public ModelAndView list(ApplicationContext ctx) throws Exception {
        return page(new Etablissement(), null, ctx);
    }

    @URL(value = "", requestMethod = RequestMethod.POST)
    public ModelAndView create(@RequestModel Etablissement etablissement, ApplicationContext ctx) throws Exception {
        try {
            ctx.getBean(EtablissementService.class).create(etablissement);
            return new ModelAndView("redirect:/etablissements");
        } catch (IllegalArgumentException e) {
            return page(etablissement, e.getMessage(), ctx);
        }
    }

    private ModelAndView page(Etablissement nouveau, String error, ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("etablissements/list");
        mv.addData("etablissements", ctx.getBean(EtablissementService.class).findAll());
        mv.addData("nouveau", nouveau);
        mv.addData("error", error);
        return mv;
    }
}
