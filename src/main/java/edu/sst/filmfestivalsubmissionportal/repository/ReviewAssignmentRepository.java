package edu.sst.filmfestivalsubmissionportal.repository;
import edu.sst.filmfestivalsubmissionportal.entity.ReviewAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ReviewAssignmentRepository extends JpaRepository<ReviewAssignment,Long>{List<ReviewAssignment> findByReviewerEmailIgnoreCase(String email); Optional<ReviewAssignment> findByIdAndReviewerEmailIgnoreCase(Long id,String email); boolean existsByEntry_IdAndReviewerEmailIgnoreCase(Long entryId,String email); List<ReviewAssignment> findByEntry_Id(Long entryId);}
