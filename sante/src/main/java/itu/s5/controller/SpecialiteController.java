package itu.s5.controller;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.Controller;
import itu.myframework.annotation.RequestModel;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ModelAndView;
import itu.myframework.routing.RequestMethod;
import itu.s5.model.Specialite;
import itu.s5.service.SpecialiteService;

@Controller
@URL("/specialites")
public class SpecialiteController {

    @URL("")
    public ModelAndView list(ApplicationContext ctx) throws Exception {
        return page(new Specialite(), null, ctx);
    }

    @URL(value = "", requestMethod = RequestMethod.POST)
    public ModelAndView create(@RequestModel Specialite specialite, ApplicationContext ctx) throws Exception {
        try {
            ctx.getBean(SpecialiteService.class).create(specialite);
            return new ModelAndView("redirect:/specialites");
        } catch (IllegalArgumentException e) {
            return page(specialite, e.getMessage(), ctx);
        }
    }

    private ModelAndView page(Specialite nouveau, String error, ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("specialites/list");
        mv.addData("specialites", ctx.getBean(SpecialiteService.class).findAll());
        mv.addData("nouveau", nouveau);
        mv.addData("error", error);
        return mv;
    }
}
