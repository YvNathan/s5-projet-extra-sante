package itu.s5.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.Controller;
import itu.myframework.annotation.RequestModel;
import itu.myframework.annotation.RequestParam;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ModelAndView;
import itu.myframework.routing.RequestMethod;
import itu.s5.model.Etablissement;
import itu.s5.model.Medecin;
import itu.s5.service.EtablissementService;
import itu.s5.service.MedecinService;
import itu.s5.service.SpecialiteService;

@Controller
@URL("/medecins")
public class MedecinController {

    @URL("")
    public ModelAndView list(ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("medecins/list");
        mv.addData("medecins", ctx.getBean(MedecinService.class).findAll());
        return mv;
    }

    @URL("/new")
    public ModelAndView createForm(ApplicationContext ctx) throws Exception {
        return form(new Medecin(), null, ctx);
    }

    @URL(value = "", requestMethod = RequestMethod.POST)
    public ModelAndView create(@RequestModel Medecin medecin,
            @RequestParam(value = "etablissementIds", required = false) List<Integer> etablissementIds,
            ApplicationContext ctx) throws Exception {
        List<Etablissement> etablissements = new ArrayList<>();
        if (etablissementIds != null) {
            for (Integer id : etablissementIds) {
                Etablissement e = new Etablissement();
                e.setId(id);
                etablissements.add(e);
            }
        }
        medecin.setEtablissements(etablissements);
        try {
            ctx.getBean(MedecinService.class).create(medecin);
            return new ModelAndView("redirect:/medecins");
        } catch (IllegalArgumentException e) {
            return form(medecin, e.getMessage(), ctx);
        }
    }

    private ModelAndView form(Medecin medecin, String error, ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("medecins/form");
        mv.addData("medecin", medecin);
        mv.addData("specialites", ctx.getBean(SpecialiteService.class).findAll());
        mv.addData("etablissements", ctx.getBean(EtablissementService.class).findAll());
        mv.addData("error", error);
        return mv;
    }
}
