package app.repositories;

import app.model.UserAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction,Long> {

    @Modifying
    @Query("DELETE FROM UserAction u WHERE u.userId = :userId")
    void deleteByUserId(Long userId);
}

