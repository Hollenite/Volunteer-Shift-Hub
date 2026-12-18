package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository,
                                 OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        VolunteerShift shift = new VolunteerShift();
        applyFullState(shift, request.getShiftTitle(), request.getDescription(),
                request.getTags(), request.getOwnerId());
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Integer id) {
        return toResponse(requireShift(id));
    }

    public VolunteerShiftResponse replace(Integer id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = requireShift(id);
        applyFullState(shift, request.getShiftTitle(), request.getDescription(),
                request.getTags(), request.getOwnerId());
        return toResponse(shiftRepository.save(shift));
    }

    public VolunteerShiftResponse patch(Integer id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = requireShift(id);

        // Explicit JSON null is treated as omitted: the stored value stays.
        if (request.getShiftTitle() != null) {
            rejectBlank(request.getShiftTitle(), "shiftTitle");
            shift.setShiftTitle(request.getShiftTitle());
        }
        if (request.getDescription() != null) {
            rejectBlank(request.getDescription(), "description");
            shift.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            replaceTags(shift, request.getTags());
        }
        if (request.getOwnerId() != null) {
            shift.setOwner(requireOwner(request.getOwnerId()));
        }

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        rejectBlank(tag, "tag");
        return shiftRepository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Integer ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found");
        }
        return shiftRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private VolunteerShift requireShift(Integer id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private OrganizerProfile requireOwner(Integer ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    }

    private void applyFullState(VolunteerShift shift, String shiftTitle, String description,
                                Set<String> tags, Integer ownerId) {
        shift.setShiftTitle(shiftTitle);
        shift.setDescription(description);
        replaceTags(shift, tags);
        shift.setOwner(requireOwner(ownerId));
    }

    private void replaceTags(VolunteerShift shift, Set<String> tags) {
        shift.getTags().clear();
        shift.getTags().addAll(tags);
    }

    private void rejectBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must not be blank");
        }
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        VolunteerShiftResponse response = new VolunteerShiftResponse();
        response.setId(shift.getId());
        response.setShiftTitle(shift.getShiftTitle());
        response.setDescription(shift.getDescription());
        response.setTags(new HashSet<>(shift.getTags()));
        response.setOwnerId(shift.getOwner().getId());
        return response;
    }
}
