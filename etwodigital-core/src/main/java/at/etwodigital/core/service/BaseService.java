package at.etwodigital.core.service;

import at.etwodigital.core.entity.*;
import at.etwodigital.core.repository.BaseRepository;
import at.etwodigital.core.mapper.BaseMapper;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

public record BaseService<E extends BaseEntity,D>(BaseRepository<E> repo, BaseMapper<E,D> mapper, IntegrityService checks) {
    public List<D> all() {
        return mapper.toDtos(repo.findAll(Sort.by("id").descending()));
    }

    public D save(Long id, D dto) {
        E row = mapper.toEntity(dto);
        if (id != null) {
            E previous = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            row.id = id;
            row.createdAt = previous.createdAt;
            if (previous instanceof Inquiry old && row instanceof Inquiry next) {
                next.customerId = old.customerId;
                next.submissionEmail = old.submissionEmail;
                next.officeMailStatus = old.officeMailStatus;
                next.confirmationMailStatus = old.confirmationMailStatus;
            }
        }
        checks.validate(row);
        return mapper.toDto(repo.saveAndFlush(row));
    }
}
