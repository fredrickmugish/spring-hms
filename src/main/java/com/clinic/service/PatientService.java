package com.clinic.service;

import com.clinic.model.Patient;
import com.clinic.model.Payment;
import com.clinic.model.PaymentStatus;
import com.clinic.model.PaymentType;
import com.clinic.model.Visit;
import com.clinic.model.VisitStatus;
import com.clinic.repo.PatientRepository;
import com.clinic.repo.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientService {
    private final PatientRepository patientRepository;
    private final VisitRepository visitRepository;
    private final PaymentService paymentService;

    public PatientService(PatientRepository patientRepository, VisitRepository visitRepository, PaymentService paymentService) {
        this.patientRepository = patientRepository;
        this.visitRepository = visitRepository;
        this.paymentService = paymentService;
    }

    public List<Patient> all() { return patientRepository.findAll(); }

    public List<Patient> search(String q) {
        if (q == null || q.isBlank()) return all();
        return patientRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(q, q);
    }

    public Patient get(Long id) { return patientRepository.findById(id).orElse(null); }

    public Patient registerNew(Patient patient, double consultationFee) {
        Patient saved = patientRepository.save(patient);
        Visit visit = new Visit();
        visit.setPatient(saved);
        visit.setStatus(VisitStatus.REGISTERED);
        Visit savedVisit = visitRepository.save(visit);
        
        Payment consult = new Payment();
        consult.setPatient(saved);
        consult.setType(PaymentType.CONSULTATION);
        consult.setAmount(consultationFee);
        consult.setDescription("Consultation fee for visit #" + savedVisit.getId());
        consult.setReferenceType("VISIT");
        consult.setReferenceId(savedVisit.getId());
        consult.setStatus(PaymentStatus.PENDING);
        paymentService.create(consult);
        return saved;
    }

    public Patient save(Patient p) { return patientRepository.save(p); }
    public void delete(Long id) { patientRepository.deleteById(id); }

    public List<Visit> visits(Long patientId) {
        return visitRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
}
