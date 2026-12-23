package edu.sst.filmfestivalsubmissionportal.repository;
import edu.sst.filmfestivalsubmissionportal.entity.DecisionNotification; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface DecisionNotificationRepository extends JpaRepository<DecisionNotification,Long>{Optional<DecisionNotification> findByEntry_Id(Long entryId);List<DecisionNotification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email);}
