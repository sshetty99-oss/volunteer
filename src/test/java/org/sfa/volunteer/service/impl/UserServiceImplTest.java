package org.sfa.volunteer.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sfa.volunteer.dto.response.AddressStatusResponse;
import org.sfa.volunteer.dto.response.WizardStatusResponse;
import org.sfa.volunteer.exception.UserNotFoundException;
import org.sfa.volunteer.model.Country;
import org.sfa.volunteer.model.State;
import org.sfa.volunteer.model.User;
import org.sfa.volunteer.repository.CountryRepository;
import org.sfa.volunteer.repository.OrganizationRepository;
import org.sfa.volunteer.repository.StateRepository;
import org.sfa.volunteer.repository.UserCategoryRepository;
import org.sfa.volunteer.repository.UserRepository;
import org.sfa.volunteer.repository.UserSignOffReasonRepository;
import org.sfa.volunteer.repository.UserStatusRepository;

/**
 * Unit tests for the wizard-step and address-status APIs from issue #69.
 *
 * <p>The endpoints themselves already exist
 * ({@code GET /0.0.1/users/wizard/{userId}} and
 * {@code GET /0.0.1/users/addressStatus/{userId}}); these tests lock in the
 * service behaviour behind them: the wizard stage comes from
 * {@code promotion_wizard_stage}, and an address counts as available only
 * when country, address line 1, state, city and zip code are all present.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserStatusRepository userStatusRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private UserCategoryRepository userCategoryRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private StateRepository stateRepository;

    @Mock
    private UserSignOffReasonRepository userSignOffReasonRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getWizardStatus_returnsStageFromUser() {
        when(userRepository.findById("u1"))
                .thenReturn(Optional.of(user("u1", 2, "10 Main St", "Springfield", "01101")));

        WizardStatusResponse response = userService.getWizardStatus("u1");

        assertEquals(new WizardStatusResponse("u1", 2), response);
    }

    @Test
    void getWizardStatus_unknownUser_throwsUserNotFoundException() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getWizardStatus("missing"));
    }

    @Test
    void getAddressStatus_trueWhenAllAddressFieldsPresent() {
        when(userRepository.findById("u1"))
                .thenReturn(Optional.of(user("u1", 2, "10 Main St", "Springfield", "01101")));

        AddressStatusResponse response = userService.getAddressStatus("u1");

        assertTrue(response.addressAvailable());
    }

    @Test
    void getAddressStatus_falseWhenAddressLine1Blank() {
        when(userRepository.findById("u1"))
                .thenReturn(Optional.of(user("u1", 2, "   ", "Springfield", "01101")));

        AddressStatusResponse response = userService.getAddressStatus("u1");

        assertFalse(response.addressAvailable());
    }

    @Test
    void getAddressStatus_falseWhenCityBlank() {
        when(userRepository.findById("u1"))
                .thenReturn(Optional.of(user("u1", 2, "10 Main St", null, "01101")));

        AddressStatusResponse response = userService.getAddressStatus("u1");

        assertFalse(response.addressAvailable());
    }

    @Test
    void getAddressStatus_unknownUser_throwsUserNotFoundException() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getAddressStatus("missing"));
    }

    private User user(String id, int stage, String addressLine1, String city, String zipCode) {
        return User.builder()
                .id(id)
                .volunteerStage(stage)
                .addressLine1(addressLine1)
                .city(city)
                .zipCode(zipCode)
                .state(State.builder().stateName("Massachusetts").build())
                .country(Country.builder().countryName("United States").build())
                .build();
    }
}
