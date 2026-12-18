package org.springframework.samples.petclinic.bdd;

import java.util.List;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class OwnerStepDefinitions {

	@Autowired
	private org.springframework.transaction.PlatformTransactionManager transactions;

	private org.springframework.transaction.TransactionStatus scenario;

	@io.cucumber.java.Before
	public void beginScenario() {
		scenario = transactions
			.getTransaction(new org.springframework.transaction.support.DefaultTransactionDefinition());
	}

	@io.cucumber.java.After
	public void rollbackScenario() {
		transactions.rollback(scenario);
	}

	@Autowired
	private MockMvc mvc;

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private EntityManager entities;

	private ResultActions response;

	private long countBefore;

	private List<String> registration;

	@Given("I open the owner search form")
	public void searchForm() throws Exception {
		mvc.perform(get("/owners/find")).andExpect(status().isOk()).andExpect(view().name("owners/findOwners"));
	}

	@When("I search for {string}")
	public void search(String lastName) throws Exception {
		response = mvc.perform(get("/owners").param("lastName", lastName));
	}

	private String redirect() throws Exception {
		String url = response.andExpect(status().isFound()).andReturn().getResponse().getRedirectedUrl();
		assertThat(url).matches("/owners/[0-9]+");
		return url;
	}

	private Owner details(String url) throws Exception {
		return (Owner) mvc.perform(get(url))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownerDetails"))
			.andExpect(model().attributeExists("owner"))
			.andReturn()
			.getModelAndView()
			.getModel()
			.get("owner");
	}

	@Then("I am redirected to the details of {string} {string}")
	public void singleMatch(String first, String last) throws Exception {
		assertThat(details(redirect())).extracting(Owner::getFirstName, Owner::getLastName)
			.containsExactly(first, last);
	}

	@Then("the results contain only Betty Davis and Harold Davis")
	public void multipleMatches() throws Exception {
		Object matches = response.andExpect(status().isOk())
			.andExpect(view().name("owners/ownersList"))
			.andReturn()
			.getModelAndView()
			.getModel()
			.get("listOwners");
		assertThat((List<?>) matches).extracting("firstName", "lastName")
			.containsExactlyInAnyOrder(tuple("Betty", "Davis"), tuple("Harold", "Davis"));
	}

	@Then("the search form reports that the last name was not found")
	public void notFound() throws Exception {
		response.andExpect(status().isOk())
			.andExpect(view().name("owners/findOwners"))
			.andExpect(model().attributeHasFieldErrorCode("owner", "lastName", "notFound"));
	}

	@Given("I open the new owner form")
	public void createForm() throws Exception {
		mvc.perform(get("/owners/new"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@When("I register {string} {string} at {string} in {string} with telephone {string}")
	public void register(String first, String last, String address, String city, String phone) throws Exception {
		countBefore = owners.count();
		registration = List.of(first, last, address, city, phone);
		response = mvc.perform(post("/owners/new").param("firstName", first)
			.param("lastName", last)
			.param("address", address)
			.param("city", city)
			.param("telephone", phone));
	}

	private void assertRegistration(Owner owner) {
		assertThat(List.of(owner.getFirstName(), owner.getLastName(), owner.getAddress(), owner.getCity(),
				owner.getTelephone()))
			.isEqualTo(registration);
	}

	@Then("the new owner's details match the saved registration")
	public void saved() throws Exception {
		String url = redirect();
		entities.flush();
		entities.clear();
		assertRegistration(details(url));
		assertThat(owners.count()).isEqualTo(countBefore + 1);
		int id = Integer.parseInt(url.substring("/owners/".length()));
		assertRegistration(owners.findById(id).orElseThrow());
	}

	@Then("the form rejects the telephone without adding an owner")
	public void rejected() throws Exception {
		response.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"))
			.andExpect(model().attributeHasFieldErrorCode("owner", "telephone", "Pattern"));
		assertThat(owners.count()).isEqualTo(countBefore);
	}

}
