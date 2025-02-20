package org.springframework.samples.petclinic.config;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.stereotype.Component;

@Component
public class AITools {

	private static final Logger log = LoggerFactory.getLogger(AITools.class);
	
	@Autowired
	private ClinicService clinicService;

	/* Pet types */
	@Tool(description = "Get all pet types. The input parameter to the function does nothing, you must always pass null.")
	public Collection<PetType> findAllPetTypes() {
		log.info(" -> findAllPetTypes called");
		return this.clinicService.findAllPetTypes();
	}

	@Tool(description = "Fin a pet type by id.")
	PetType getPetTypeByIdFunction(PetType dto) {
		log.info(" -> getPetTypeByIdFunction called: {}", dto.getId());
		return this.clinicService.findPetTypeById(dto.getId());
	}

	@Tool(description = "Insert or update a pet type")
	void savePetTypeFunction(PetType dto) {
		log.info(" -> savePetTypeFunction called: {}", dto);
		dto.setId(null);
		this.clinicService.savePetType(dto);
	}

	@Tool(description = "Delete an existing pet type")
	void deletePetTypeFunction(PetType dto) {
		log.info(" -> deletePetTypeFunction called: {}", dto);
		this.clinicService.deletePetType(dto);
	}

	/* Specialities */
	@Tool(description = "Get all pet types. The input parameter to the function does nothing, you must always pass null.")
	Collection<Specialty> findAllSpecialtiesFunction() {
		log.info(" -> findAllSpecialtiesFunction called: {}");
		return this.clinicService.findAllSpecialties();
	}

	@Tool(description = "Fin a Specialty by id.")
	Specialty getSpecialtyByIdFunction(Specialty dto) {
		log.info(" -> getSpecialtyByIdFunction called: {}", dto.getId());
		return this.clinicService.findSpecialtyById(dto.getId());
	}

	@Tool(description = "Insert or update a Specialty")
	void saveSpecialtyFunction(Specialty dto) {
		log.info(" -> saveSpecialtyFunction called: {}", dto);
		this.clinicService.saveSpecialty(dto);
	}

	@Tool(description = "Delete an existing Specialty")
	void deleteSpecialtyFunction(Specialty dto) {
		log.info(" -> deleteSpecialtyFunction called: {}", dto);
		this.clinicService.deleteSpecialty(dto);
	}

	/* Veterinarians */
	@Tool(description = "Get all Vets. The input parameter to the function does nothing, you must always pass null.")
	Collection<Vet> findAllVetsFunction() {
		log.info(" -> findAllVetsFunction called");
		return this.clinicService.findAllVets();
	}

	@Tool(description = "Fin a Vet by id.")
	Vet getVetByIdFunction(Vet dto) {
		log.info(" -> getVetByIdFunction called: {}", dto.getId());
		return this.clinicService.findVetById(dto.getId());
	}

	@Tool(description = "Insert or update a Vet")
	void saveVetFunction(Vet dto) {
		log.info(" -> saveVetFunction called: {}", dto);
		this.clinicService.saveVet(dto);
	}

	@Tool(description = "Delete an existing Vet")
	void deleteVetFunction(Vet dto) {
		log.info(" -> deleteVetFunction called: {}", dto);
		this.clinicService.deleteVet(dto);
	}

}
