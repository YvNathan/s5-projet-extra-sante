package itu.s5.controller;

import java.sql.Date;
import java.time.LocalDate;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.Controller;
import itu.myframework.annotation.PathVariable;
import itu.myframework.annotation.RequestModel;
import itu.myframework.annotation.RequestParam;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ModelAndView;
import itu.myframework.routing.RequestMethod;
import itu.s5.model.Consultation;
import itu.s5.model.Ordonnance;
import itu.s5.model.Patient;
import itu.s5.service.ConsultationService;
import itu.s5.service.EtablissementService;
import itu.s5.service.MedecinService;
import itu.s5.service.MedicamentService;
import itu.s5.service.PatientService;

@Controller
public class ConsultationController {

    @URL("/consultations")
    public ModelAndView list(ApplicationContext ctx) throws Exception {
        ModelAndView mv = new ModelAndView("consultations/list");
        mv.addData("consultations", ctx.getBean(ConsultationService.class).findAll());
        return mv;
    }

    @URL("/patients/{id}/consultations")
    public ModelAndView listByPatient(@PathVariable("id") Integer idPatient, ApplicationContext ctx)
            throws Exception {
        Patient patient = ctx.getBean(PatientService.class).findById(idPatient);
        if (patient == null) {
            return new ModelAndView("redirect:/patients");
        }
        ModelAndView mv = new ModelAndView("consultations/list");
        mv.addData("patient", patient);
        mv.addData("consultations", ctx.getBean(ConsultationService.class).findByPatient(idPatient));
        return mv;
    }

    @URL("/consultations/new")
    public ModelAndView createForm(@RequestParam(value = "patient", required = false) Integer idPatient,
            ApplicationContext ctx) throws Exception {
        Consultation consultation = new Consultation();
        consultation.setDateConsultation(Date.valueOf(LocalDate.now()));
        if (idPatient != null) {
            Patient patient = new Patient();
            patient.setId(idPatient);
            consultation.setPatient(patient);
        }
        return consultationForm(consultation, null, ctx);
    }

    @URL(value = "/consultations", requestMethod = RequestMethod.POST)
    public ModelAndView create(@RequestModel Consultation consultation, ApplicationContext ctx) throws Exception {
        try {
            Consultation saved = ctx.getBean(ConsultationService.class).create(consultation);
            return new ModelAndView("redirect:/consultations/" + saved.getId());
        } catch (IllegalArgumentException e) {
            return consultationForm(consultation, e.getMessage(), ctx);
        }
    }

    @URL("/consultations/{id}")
    public ModelAndView detail(@PathVariable("id") Integer id, ApplicationContext ctx) throws Exception {
        Consultation consultation = ctx.getBean(ConsultationService.class).getDetail(id);
        if (consultation == null) {
            return new ModelAndView("redirect:/consultations");
        }
        ModelAndView mv = new ModelAndView("consultations/detail");
        mv.addData("consultation", consultation);
        return mv;
    }

    @URL("/consultations/{id}/ordonnances/new")
    public ModelAndView ordonnanceForm(@PathVariable("id") Integer id, ApplicationContext ctx) throws Exception {
        return ordonnanceForm(id, new Ordonnance(), null, ctx);
    }

    @URL(value = "/consultations/{id}/ordonnances", requestMethod = RequestMethod.POST)
    public ModelAndView addOrdonnance(@PathVariable("id") Integer id, @RequestModel Ordonnance ordonnance,
            ApplicationContext ctx) throws Exception {
        try {
            ctx.getBean(ConsultationService.class).ajouterOrdonnance(id, ordonnance);
            return new ModelAndView("redirect:/consultations/" + id);
        } catch (IllegalArgumentException e) {
            return ordonnanceForm(id, ordonnance, e.getMessage(), ctx);
        }
    }

    private ModelAndView consultationForm(Consultation consultation, String error, ApplicationContext ctx)
            throws Exception {
        ModelAndView mv = new ModelAndView("consultations/form");
        mv.addData("consultation", consultation);
        mv.addData("patients", ctx.getBean(PatientService.class).findAll());
        mv.addData("medecins", ctx.getBean(MedecinService.class).findAll());
        mv.addData("etablissements", ctx.getBean(EtablissementService.class).findAll());
        mv.addData("error", error);
        return mv;
    }

    private ModelAndView ordonnanceForm(int idConsultation, Ordonnance ordonnance, String error,
            ApplicationContext ctx) throws Exception {
        Consultation consultation = ctx.getBean(ConsultationService.class).getDetail(idConsultation);
        if (consultation == null) {
            return new ModelAndView("redirect:/consultations");
        }
        ModelAndView mv = new ModelAndView("consultations/ordonnance-form");
        mv.addData("consultation", consultation);
        mv.addData("ordonnance", ordonnance);
        mv.addData("medicaments", ctx.getBean(MedicamentService.class).findAll());
        mv.addData("error", error);
        return mv;
    }
}
