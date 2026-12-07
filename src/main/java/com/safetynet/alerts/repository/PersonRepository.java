package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.Person;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class PersonRepository {

    private final JsonDataStore dataStore;

    public PersonRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Person> getPersons() {
        return dataStore.data().persons();
    }

    public Person addPerson(Person person) {
        dataStore.changePersons(items -> items.add(person));
        return person;
    }

    public Person updatePerson(Person updatedPerson) {
        boolean updated = dataStore.changePersons(items -> {
            for (int index = 0; index < items.size(); index++) {
                Person existingPerson = items.get(index);

                boolean sameFirstName = existingPerson.firstName().equals(updatedPerson.firstName());
                boolean sameLastName = existingPerson.lastName().equals(updatedPerson.lastName());

                if (sameFirstName && sameLastName) {
                    items.set(index, updatedPerson);
                    return true;
                }
            }
            return false;
        });
        return updated ? updatedPerson : null;
    }

    public boolean deletePerson(Person person) {
        return dataStore.changePersons(items -> items.removeIf(existingPerson ->
                existingPerson.firstName().equals(person.firstName())
                        && existingPerson.lastName().equals(person.lastName())));
    }

    public List<Person> findPersonsByAddresses(Set<String> adresse) {
        List<Person> persons = new ArrayList<>();
        for (Person person : getPersons()) {
            if (adresse.contains(person.address())) {
                persons.add(person);
            }
        }
        return persons;
    }

    public List<Person> findPersonsByAddresses(String adresse) {
        return findPersonsByAddresses(Set.of(adresse));
    }

    public Set<String> findNumberByAddresses(Set<String> adresse) {
        Set<String> numbers = new HashSet<>();
        for (Person person : getPersons()) {
            if (adresse.contains(person.address())) {
                numbers.add(person.phone());
            }
        }
        return numbers;
    }
    public Set<String> findNumberByAddresses(String adresse) {
        return findNumberByAddresses(Set.of(adresse));
    }
}
