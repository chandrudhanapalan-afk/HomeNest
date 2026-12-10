
package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.User;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public PropertyService(PropertyRepository propertyRepository,
                           UserRepository userRepository) {
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    public Property saveProperty(Property property, String email) {

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        property.setOwner(owner);
        property.setIsAvailable(true);

        return propertyRepository.save(property);
    }

    public List<Property> getAllProperties(String email) {
        return propertyRepository.findAllByOwner_Email(email);
    }

    public Property getPropertyById(Long id, String email) {
        return propertyRepository
                .findByPropertyIdAndOwner_Email(id, email)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));
    }

    public Property updateProperty(
            Long id, Property updatedProperty, String email) {

        Property existingProperty = getPropertyById(id, email);

        existingProperty.setTitle(updatedProperty.getTitle());
        existingProperty.setDescription(updatedProperty.getDescription());
        existingProperty.setPropertyType(updatedProperty.getPropertyType());
        existingProperty.setAddress(updatedProperty.getAddress());
        existingProperty.setCity(updatedProperty.getCity());
        existingProperty.setState(updatedProperty.getState());
        existingProperty.setPincode(updatedProperty.getPincode());
        existingProperty.setRentAmount(updatedProperty.getRentAmount());
        existingProperty.setBedrooms(updatedProperty.getBedrooms());
        existingProperty.setBathrooms(updatedProperty.getBathrooms());
        existingProperty.setArea(updatedProperty.getArea());

        // Availability is controlled by rental request workflow.
        return propertyRepository.save(existingProperty);
    }

    public void deleteProperty(Long id, String email) {
        Property property = getPropertyById(id, email);
        propertyRepository.delete(property);
    }
}
