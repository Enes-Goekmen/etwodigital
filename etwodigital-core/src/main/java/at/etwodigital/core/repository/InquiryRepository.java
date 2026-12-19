package at.etwodigital.core.repository;

import at.etwodigital.core.entity.Inquiry;

public interface InquiryRepository extends BaseRepository<Inquiry> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Inquiry> findLockedById(Long id);
}
