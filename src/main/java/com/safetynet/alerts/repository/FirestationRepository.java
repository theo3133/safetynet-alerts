package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.Firestation;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class FirestationRepository {

    private final JsonDataStore dataStore;

    public FirestationRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Firestation> getFirestations() {
        return dataStore.data().firestations();
    }

    public Firestation addFirestation(Firestation firestation) {
        dataStore.changeFirestations(items -> items.add(firestation));
        return firestation;
    }

    public Firestation updateFirestation(Firestation updatedFirestation) {
        boolean updated = dataStore.changeFirestations(items -> {
            for (int index = 0;
                 index < items.size();
                 index++) {

                Firestation existingFirestation =
                        items.get(index);

                if (existingFirestation.address()
                        .equals(updatedFirestation.address())) {

                    items.set(index, updatedFirestation);
                    return true;
                }
            }
            return false;
        });
        return updated ? updatedFirestation : null;
    }

    public boolean removeAddressFirestation(String address) {
        return dataStore.changeFirestations(items -> items.removeIf(existingFirestation ->
                existingFirestation.address().equals(address)));
    }

    public boolean removeStationFirestation(String station) {
        return dataStore.changeFirestations(items -> items.removeIf(existingFirestation ->
                existingFirestation.station().equals(station)));
    }

    public Set<String>  findAddressesByStation(String station){
        Set<String> adresses = new HashSet<>();
        for (Firestation currentFirestation : getFirestations()) {
            if(currentFirestation.station().equals(station)){
                adresses.add(currentFirestation.address());
            }
        }
        return adresses;
    }

    public String findStationByAddress(String address){
        for (Firestation currentFirestation : getFirestations()) {
            if(currentFirestation.address().equals(address)) {
                return currentFirestation.station();
            }
        }
        return null;
    }
}
