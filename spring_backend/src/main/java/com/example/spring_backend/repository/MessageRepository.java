package com.example.spring_backend.repository;

import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {
    boolean existsBySenderAndReceiverAndContent(AppUser sender, AppUser receiver, String content);

    @Query("""
        select m from Message m
        where (m.sender = :firstUser and m.receiver = :secondUser)
           or (m.sender = :secondUser and m.receiver = :firstUser)
        order by m.timestamp asc
        """)
    List<Message> findConversation(
        @Param("firstUser") AppUser firstUser,
        @Param("secondUser") AppUser secondUser
    );
}
