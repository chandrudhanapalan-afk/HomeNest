package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.PropertyImage;
import com.homenest.repository.PropertyImageRepository;
import com.homenest.repository.PropertyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PropertyImageService {

    private final PropertyImageRepository propertyImageRepository;
    private final PropertyRepository propertyRepository;

    public PropertyImageService(
            PropertyImageRepository propertyImageRepository,
            PropertyRepository propertyRepository) {
        this.propertyImageRepository = propertyImageRepository;
        this.propertyRepository = propertyRepository;
    }

    public PropertyImage addImage(
            Long propertyId, String imageUrl, String email) {

        Property property = propertyRepository
                .findByPropertyIdAndOwner_Email(propertyId, email)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        PropertyImage image = new PropertyImage();
        image.setImageUrl(imageUrl);
        image.setProperty(property);

        return propertyImageRepository.save(image);
    }

    public List<PropertyImage> getPropertyImages(
            Long propertyId, String email) {

        propertyRepository
                .findByPropertyIdAndOwner_Email(propertyId, email)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        return propertyImageRepository
                .findByProperty_PropertyId(propertyId);
    }
}