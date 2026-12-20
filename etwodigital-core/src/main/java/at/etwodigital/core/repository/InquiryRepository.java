package at.etwodigital.core.repository;

import at.etwodigital.core.entity.Inquiry;
import at.etwodigital.core.entity.MailStatus;
import java.util.List;

public interface InquiryRepository extends BaseRepository<Inquiry> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Inquiry> findLockedById(Long id);
    List<Inquiry> findTop10ByOfficeMailStatusOrConfirmationMailStatusOrderByIdAsc(MailStatus office, MailStatus confirmation);
}
