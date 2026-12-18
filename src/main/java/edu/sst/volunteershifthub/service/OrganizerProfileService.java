package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        rejectTakenEmail(request.getContactEmail(), null);
        OrganizerProfile profile = new OrganizerProfile();
        applyFullState(profile, request.getOrganisationName(), request.getContactEmail(),
                request.getMission(), request.getCauses());
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Integer id) {
        return toResponse(requireProfile(id));
    }

    public OrganizerProfileResponse replace(Integer id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = requireProfile(id);
        rejectTakenEmail(request.getContactEmail(), id);
        applyFullState(profile, request.getOrganisationName(), request.getContactEmail(),
                request.getMission(), request.getCauses());
        return toResponse(repository.save(profile));
    }

    public OrganizerProfileResponse patch(Integer id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = requireProfile(id);

        // Explicit JSON null is treated as omitted: the stored value stays.
        if (request.getOrganisationName() != null) {
            rejectBlank(request.getOrganisationName(), "organisationName");
            profile.setOrganisationName(request.getOrganisationName());
        }
        if (request.getContactEmail() != null) {
            rejectBlank(request.getContactEmail(), "contactEmail");
            rejectTakenEmail(request.getContactEmail(), id);
            profile.setContactEmail(request.getContactEmail());
        }
        if (request.getMission() != null) {
            rejectBlank(request.getMission(), "mission");
            profile.setMission(request.getMission());
        }
        if (request.getCauses() != null) {
            replaceCauses(profile, request.getCauses());
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        rejectBlank(tag, "tag");
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private OrganizerProfile requireProfile(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void rejectTakenEmail(String email, Integer currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
    }

    private void applyFullState(OrganizerProfile profile, String organisationName, String contactEmail,
                                String mission, Set<String> causes) {
        profile.setOrganisationName(organisationName);
        profile.setContactEmail(contactEmail);
        profile.setMission(mission);
        replaceCauses(profile, causes);
    }

    private void replaceCauses(OrganizerProfile profile, Set<String> causes) {
        profile.getCauses().clear();
        profile.getCauses().addAll(causes);
    }

    private void rejectBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must not be blank");
        }
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        OrganizerProfileResponse response = new OrganizerProfileResponse();
        response.setId(profile.getId());
        response.setOrganisationName(profile.getOrganisationName());
        response.setContactEmail(profile.getContactEmail());
        response.setMission(profile.getMission());
        response.setCauses(new HashSet<>(profile.getCauses()));
        return response;
    }
}
