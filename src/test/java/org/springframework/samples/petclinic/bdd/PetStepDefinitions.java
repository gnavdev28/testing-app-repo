package org.springframework.samples.petclinic.bdd;

import java.time.LocalDate;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class PetStepDefinitions {

	private static final String FORM_URL = "/owners/{ownerId}/pets/new";

	private static final String FORM_VIEW = "pets/createOrUpdatePetForm";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private EntityManager entities;

	private ResultActions response;

	private int ownerId;

	private int countBefore;

	private String name;

	private String type;

	private LocalDate birthDate;

	@Given("I open the new pet form for owner {string} {string}")
	public void openForm(String first, String last) throws Exception {
		// The controller attaches a blank pet to the managed owner; without this, the
		// scenario's shared transaction would flush it before the next query.
		entities.setFlushMode(FlushModeType.COMMIT);
		Owner owner = owners.findByLastNameStartingWith(last, Pageable.unpaged())
			.stream()
			.filter(candidate -> first.equals(candidate.getFirstName()) && last.equals(candidate.getLastName()))
			.findFirst()
			.orElseThrow();
		ownerId = owner.getId();
		countBefore = owner.getPets().size();
		mvc.perform(get(FORM_URL, ownerId)).andExpect(status().isOk()).andExpect(view().name(FORM_VIEW));
		entities.clear();
	}

	@When("I add a {string} named {string} born {int} days from today")
	public void add(String type, String name, int days) throws Exception {
		this.type = type;
		this.name = name;
		birthDate = LocalDate.now().plusDays(days);
		response = mvc.perform(post(FORM_URL, ownerId).param("name", name)
			.param("type", type)
			.param("birthDate", birthDate.toString()));
	}

	@Then("the pet is saved with the submitted details")
	public void saved() throws Exception {
		response.andExpect(status().isFound()).andExpect(redirectedUrl("/owners/" + ownerId));
		// No flush here: it would save the pet even if the controller did not.
		entities.clear();
		Owner owner = owners.findById(ownerId).orElseThrow();
		assertThat(owner.getPets()).hasSize(countBefore + 1);
		Pet pet = owner.getPet(name);
		assertThat(pet).isNotNull();
		assertThat(pet.getName()).isEqualTo(name);
		assertThat(pet.getType().getName()).isEqualTo(type);
		assertThat(pet.getBirthDate()).isEqualTo(birthDate);
	}

	@Then("the pet form rejects {string} with code {string} without adding a pet")
	public void rejected(String field, String code) throws Exception {
		response.andExpect(status().isOk())
			.andExpect(view().name(FORM_VIEW))
			.andExpect(model().attributeErrorCount("pet", 1))
			.andExpect(model().attributeHasFieldErrorCode("pet", field, code));
		entities.clear();
		assertThat(owners.findById(ownerId).orElseThrow().getPets()).hasSize(countBefore);
	}

}
