/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerTests {

	@Test
	void addPetAddsPersistedPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);

		assertTrue(owner.getPets().contains(pet));
		assertEquals(1, owner.getPets().size());
	}

	@Test
	void addPetDoesNotAddDuplicatePet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);
		owner.addPet(pet);

		assertEquals(1, owner.getPets().size());
	}

	@Test
	void addPetIgnoresNull() {
		Owner owner = new Owner();

		owner.addPet(null);

		assertTrue(owner.getPets().isEmpty());
	}

	@Test
	void addPetAddsNewPetsAndDoesNotTreatNewPetsAsDuplicateIds() {
		Owner owner = new Owner();
		Pet firstPet = new Pet();
		Pet secondPet = new Pet();
		firstPet.setName("Buddy");
		secondPet.setName("Milo");

		owner.addPet(firstPet);
		owner.addPet(secondPet);

		assertEquals(2, owner.getPets().size());
		assertTrue(owner.getPets().contains(firstPet));
		assertTrue(owner.getPets().contains(secondPet));
	}

	@Test
	void addPetDoesNotAddDifferentInstanceWithSamePersistedId() {
		Owner owner = new Owner();
		Pet firstPet = new Pet();
		Pet duplicate = new Pet();
		firstPet.setId(5);
		duplicate.setId(5);

		owner.addPet(firstPet);
		owner.addPet(duplicate);

		assertEquals(1, owner.getPets().size());
		assertSame(firstPet, owner.getPets().get(0));
	}

	@Test
	void getPetFindsByNameAndCanIgnoreNewPets() {
		Owner owner = new Owner();
		Pet newPet = new Pet();
		newPet.setName("Buddy");
		Pet persistedPet = new Pet();
		persistedPet.setId(7);
		persistedPet.setName("Milo");
		owner.addPet(newPet);
		owner.addPet(persistedPet);

		assertSame(newPet, owner.getPet("bUdDy"));
		assertNull(owner.getPet("Buddy", true));
		assertSame(persistedPet, owner.getPet("MILO", true));
		assertNull(owner.getPet("unknown", false));
	}

	@Test
	void getPetFindsByIdAndReturnsNullWhenMissing() {
		Owner owner = new Owner();
		Pet newPet = new Pet();
		newPet.setName("New pet");
		Pet persistedPet = new Pet();
		persistedPet.setId(7);
		owner.addPet(newPet);
		owner.addPet(persistedPet);

		assertSame(persistedPet, owner.getPet(7));
		assertNull(owner.getPet(8));
		assertNull(owner.getPet((Integer) null));
	}

	@Test
	void addVisitAddsVisitToMatchingPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(7);
		Visit visit = new Visit();
		owner.addPet(pet);

		owner.addVisit(7, visit);

		assertTrue(pet.getVisits().contains(visit));
	}

	@Test
	void addVisitRejectsInvalidPetId() {
		Owner owner = new Owner();

		assertThrows(IllegalArgumentException.class, () -> owner.addVisit(7, new Visit()));
	}

	@Test
	void toStringContainsOwnerProperties() {
		Owner owner = new Owner();
		owner.setId(3);
		owner.setFirstName("Sam");
		owner.setLastName("Smith");
		owner.setAddress("1 Main Street");
		owner.setCity("Springfield");
		owner.setTelephone("0123456789");

		String result = owner.toString();

		assertTrue(result.contains("id = 3"));
		assertTrue(result.contains("new = false"));
		assertTrue(result.contains("lastName = 'Smith'"));
		assertTrue(result.contains("firstName = 'Sam'"));
		assertTrue(result.contains("address = '1 Main Street'"));
		assertTrue(result.contains("city = 'Springfield'"));
		assertTrue(result.contains("telephone = '0123456789'"));
	}

}
