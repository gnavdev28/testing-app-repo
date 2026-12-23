package org.springframework.samples.petclinic.bdd;

import java.time.LocalDate;
import java.util.List;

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
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class VisitStepDefinitions {

	private static final String FORM_URL = "/owners/{ownerId}/pets/{petId}/visits/new";

	private static final String FORM_VIEW = "pets/createOrUpdateVisitForm";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private EntityManager entities;

	private ResultActions response;

	private int ownerId;

	private int petId;

	private List<Integer> visitIdsBefore;

	private long rowsBefore;

	private LocalDate date;

	private String description;

	@Given("I open the new visit form for pet {string} of owner {string} {string}")
	public void openForm(String petName, String first, String last) throws Exception {
		// The controller attaches a blank visit to the managed pet; without this, the
		// scenario's shared transaction would flush it before the next query.
		entities.setFlushMode(FlushModeType.COMMIT);
		Owner owner = owners.findByLastNameStartingWith(last, Pageable.unpaged())
			.stream()
			.filter(candidate -> first.equals(candidate.getFirstName()) && last.equals(candidate.getLastName()))
			.findFirst()
			.orElseThrow();
		Pet pet = owner.getPet(petName);
		assertThat(pet).isNotNull();
		ownerId = owner.getId();
		petId = pet.getId();
		visitIdsBefore = pet.getVisits().stream().map(Visit::getId).toList();
		rowsBefore = visitRows();
		mvc.perform(get(FORM_URL, ownerId, petId)).andExpect(status().isOk()).andExpect(view().name(FORM_VIEW));
		entities.clear();
	}

	@When("I book a visit {int} days from today described as {string}")
	public void book(int days, String description) throws Exception {
		date = LocalDate.now().plusDays(days);
		this.description = description;
		response = mvc
			.perform(post(FORM_URL, ownerId, petId).param("date", date.toString()).param("description", description));
	}

	// Counts inserted rows without flushing, so only visits the controller saved count.
	private long visitRows() {
		return entities.createQuery("select count(v) from Visit v", Long.class).getSingleResult();
	}

	@Then("the visit is saved with the submitted details")
	public void saved() throws Exception {
		response.andExpect(status().isFound()).andExpect(redirectedUrl("/owners/" + ownerId));
		assertThat(visitRows()).isEqualTo(rowsBefore + 1);
		entities.flush();
		entities.clear();
		Pet pet = owners.findById(ownerId).orElseThrow().getPet(petId);
		assertThat(pet).isNotNull();
		List<Visit> visits = List.copyOf(pet.getVisits());
		assertThat(visits).hasSize(visitIdsBefore.size() + 1);
		assertThat(visits).filteredOn(visit -> !visitIdsBefore.contains(visit.getId()))
			.singleElement()
			.satisfies(visit -> {
				assertThat(visit.getDate()).isEqualTo(date);
				assertThat(visit.getDescription()).isEqualTo(description);
			});
	}

	@Then("the visit form rejects {string} with code {string} without adding a visit")
	public void rejected(String field, String code) throws Exception {
		response.andExpect(status().isOk())
			.andExpect(view().name(FORM_VIEW))
			.andExpect(model().attributeErrorCount("visit", 1))
			.andExpect(model().attributeHasFieldErrorCode("visit", field, code));
		assertThat(visitRows()).isEqualTo(rowsBefore);
	}

}
